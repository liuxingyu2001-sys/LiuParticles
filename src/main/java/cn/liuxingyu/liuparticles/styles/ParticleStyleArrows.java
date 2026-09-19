package cn.liuxingyu.liuparticles.styles;

import cn.liuxingyu.liuparticles.LiuParticles;
import cn.liuxingyu.liuparticles.particles.PParticle;
import cn.liuxingyu.liuparticles.particles.ParticlePair;
import dev.rosewood.rosegarden.config.CommentedFileConfiguration;
import dev.rosewood.rosegarden.utils.NMSUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedDeque;
import org.bukkit.Location;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;

public class ParticleStyleArrows extends ConfiguredParticleStyle implements Listener {

    private final Deque<LaunchedProjectile> projectiles;
    private final boolean is114;

    private int maxArrowsPerPlayer;
    private boolean onlySpawnIfFlying;
    private List<String> projectileEntityNames;
    private int arrowTrackingTime;
    private boolean disableCritParticles;
    private boolean criticalOnly;

    protected ParticleStyleArrows() {
        super("arrows", false, false, 0);

        this.projectiles = new ConcurrentLinkedDeque<>();
        this.is114 = NMSUtil.getVersionNumber() >= 14;

        // Removes all arrows that are considered dead or too old to be tracked
        LiuParticles.getInstance().getScheduler().runTaskTimer(() -> {
            this.projectiles.removeIf(launchedProjectile -> {
                Projectile projectile = launchedProjectile.getProjectile();
                if (!projectile.isValid())
                    return true;
                return !NMSUtil.isFolia() && this.arrowTrackingTime != -1 && projectile.getTicksLived() >= this.arrowTrackingTime;
            });
        }, 0L, 5L);
    }

    @Override
    public List<PParticle> getParticles(ParticlePair particle, Location location) {
        List<PParticle> particles = new ArrayList<>();

        int count = 0;

        for (LaunchedProjectile launchedProjectile : this.projectiles) {
            Projectile projectile = launchedProjectile.getProjectile();
            if (this.onlySpawnIfFlying && projectile.isOnGround())
                continue;

            if (launchedProjectile.getShooter().equals(particle.getOwnerUniqueId())) {
                particles.add(PParticle.builder(projectile.getLocation()).offsets(0.05F, 0.05F, 0.05F).build());
                count++;
            }
            
            if (count >= this.maxArrowsPerPlayer)
                break;
        }

        return particles;
    }

    @Override
    public void updateTimers() {

    }

    @Override
    protected List<String> getGuiIconMaterialNames() {
        return Collections.singletonList("BOW");
    }

    @Override
    public boolean hasLongRangeVisibility() {
        return true;
    }

    /**
     * The event used to get all projectiles fired by players
     * Adds all projectiles fired from players to the queue
     *
     * @param event The ProjectileLaunchEvent
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity().getShooter() instanceof Player))
            return;

        String entityName = event.getEntity().getType().name();
        if (this.projectileEntityNames.contains(entityName)) {
            Projectile projectile = event.getEntity();
            UUID shooter = ((Player) projectile.getShooter()).getUniqueId();
            
            // To disable crit particles, set arrow crit to false, and restore on ProjectileHitEvent
            boolean isCritical = false;
            if (this.disableCritParticles && isArrow(projectile)) {
                isCritical = isArrowCritical(projectile);
                if (this.criticalOnly && !isCritical)
                    return;
                
                setArrowCritical(projectile, false);
            }
            
            this.projectiles.addFirst(new LaunchedProjectile(projectile, shooter, isCritical));
        }
    }
    
    /**
     * Restores the criticality of arrows as they hit something,
     * if the arrow was set no longer critical by the plugin
     *
     * @param event The ProjectileHitEvent
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onProjectileHit(ProjectileHitEvent event) {
        if (!this.disableCritParticles)
            return;
        
        Projectile projectile = event.getEntity();
        if (!isArrow(projectile))
            return;
        
        for (LaunchedProjectile launchedProjectile : this.projectiles) {
            if (!launchedProjectile.getProjectile().equals(projectile))
                continue;
            
            setArrowCritical(projectile, launchedProjectile.isCritical());
            break;
        }
    }
    
    private boolean isArrow(Projectile projectile) {
        return projectile.getType().name().contains("ARROW");
    }
    
    // Should only be called if the entity is an arrow
    private boolean isArrowCritical(Projectile projectile) {
        return is114 ? ((AbstractArrow) projectile).isCritical() : ((Arrow) projectile).isCritical();
    }
    
    // Should only be called if the entity is an arrow
    private void setArrowCritical(Projectile projectile, boolean critical) {
        if (is114) {
            ((AbstractArrow) projectile).setCritical(critical);
        } else {
            ((Arrow) projectile).setCritical(critical);
        }           
    }

    @Override
    protected void setDefaultSettings(CommentedFileConfiguration config) {
        this.setIfNotExists("max-arrows-per-player", 10, "每个玩家同时显示粒子的箭矢数量上限");
        this.setIfNotExists("only-spawn-if-flying", false, "仅在箭矢飞行时生成粒子");
        this.setIfNotExists("arrow-entities", Arrays.asList("ARROW", "SPECTRAL_ARROW", "TIPPED_ARROW"), "视为箭矢的投射物实体名称");
        this.setIfNotExists("arrow-tracking-time", 1200, "跟踪箭矢的最长时间（游戏刻）", "设为 -1 可禁用此限制（不推荐）");
        this.setIfNotExists("disable-crit-particles", false, "禁用弩和满蓄力弓箭的原版暴击粒子，", "使自定义箭矢尾迹更清晰");
        this.setIfNotExists("critical-only", false, "仅在暴击箭矢上显示粒子", "需要先启用 disable-crit-particles");
    }

    @Override
    protected void loadSettings(CommentedFileConfiguration config) {
        this.maxArrowsPerPlayer = config.getInt("max-arrows-per-player");
        this.onlySpawnIfFlying = config.getBoolean("only-spawn-if-flying");
        this.projectileEntityNames = config.getStringList("arrow-entities");
        this.arrowTrackingTime = config.getInt("arrow-tracking-time");
        this.disableCritParticles = config.getBoolean("disable-crit-particles");
        this.criticalOnly = config.getBoolean("critical-only");
    }

    private static class LaunchedProjectile {

        private final Projectile projectile;
        private final UUID shooter;
        private final boolean isCritical;

        public LaunchedProjectile(Projectile projectile, UUID shooter, boolean isCritical) {
            this.projectile = projectile;
            this.shooter = shooter;
            this.isCritical = isCritical;
        }

        public Projectile getProjectile() {
            return this.projectile;
        }

        public UUID getShooter() {
            return this.shooter;
        }
        
        public boolean isCritical() {
            return isCritical;
        }

    }

}
