package cn.liuxingyu.liuparticles.styles;

import cn.liuxingyu.liuparticles.LiuParticles;
import cn.liuxingyu.liuparticles.config.Settings;
import cn.liuxingyu.liuparticles.manager.DataManager;
import cn.liuxingyu.liuparticles.manager.ParticleManager;
import cn.liuxingyu.liuparticles.particles.PParticle;
import cn.liuxingyu.liuparticles.particles.PPlayer;
import cn.liuxingyu.liuparticles.particles.ParticlePair;
import dev.rosewood.rosegarden.config.CommentedFileConfiguration;
import dev.rosewood.rosegarden.scheduler.task.ScheduledTask;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

public class ParticleStyleDeath extends ConfiguredParticleStyle implements Listener {

    private String style;
    private List<EntityDamageEvent.DamageCause> causes;
    private int targetDuration;
    private final long ticksPerParticle = Settings.TICKS_PER_PARTICLE.get();

    protected ParticleStyleDeath() {
        super("death", false, false, 0);
    }

    @Override
    public List<PParticle> getParticles(ParticlePair particle, Location location) {
        ParticleStyle style = ParticleStyle.fromName(this.style);
        if (style == null || style == this)
            style = DefaultStyles.WHIRL;

        return style.getParticles(particle, location);
    }

    @Override
    public void updateTimers() {

    }

    @Override
    protected List<String> getGuiIconMaterialNames() {
        return Arrays.asList("TOTEM_OF_UNDYING", "TOTEM", "BED");
    }

    @Override
    public boolean hasLongRangeVisibility() {
        return true;
    }

    @Override
    protected void setDefaultSettings(CommentedFileConfiguration config) {
        this.setIfNotExists("style", "whirl", "样式显示名称");
        this.setIfNotExists("target-duration", 60, "粒子显示持续时间");
        this.setIfNotExists("disabled-causes", Collections.singletonList("DROWNING"), "哪些伤害类型不生成粒子");
    }

    @Override
    protected void loadSettings(CommentedFileConfiguration config) {
        this.style = config.getString("style");
        this.targetDuration = config.getInt("target-duration");
        this.causes = config.getStringList("disabled-causes").stream()
                .map(s -> EntityDamageEvent.DamageCause.valueOf(s.toUpperCase()))
                .collect(Collectors.toList());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        EntityDamageEvent damageEvent = event.getEntity().getLastDamageCause();
        if (damageEvent != null && this.causes.contains(damageEvent.getCause()))
            return;

        ParticleManager particleManager = LiuParticles.getInstance().getManager(ParticleManager.class);
        PPlayer pplayer = LiuParticles.getInstance().getManager(DataManager.class).getPPlayer(event.getEntity().getUniqueId());
        if (pplayer == null)
            return;

        AtomicReference<ScheduledTask> scheduledTask = new AtomicReference<>();
        Location location = event.getEntity().getLocation().add(0, 1, 0);
        scheduledTask.set(LiuParticles.getInstance().getScheduler().runTaskTimer(new Runnable() {
            private long totalDuration = 0;
            @Override
            public void run() {
                for (ParticlePair particle : pplayer.getActiveParticlesForStyle(DefaultStyles.DEATH))
                    particleManager.displayParticles(pplayer, event.getEntity().getWorld(), particle, DefaultStyles.DEATH.getParticles(particle, location), false);

                this.totalDuration += ParticleStyleDeath.this.ticksPerParticle;
                if (this.totalDuration > ParticleStyleDeath.this.targetDuration)
                    scheduledTask.get().cancel();
            }
        }, 0, this.ticksPerParticle));
    }

}
