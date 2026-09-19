package cn.liuxingyu.liuparticles.styles;

import cn.liuxingyu.liuparticles.LiuParticles;
import dev.rosewood.rosegarden.config.CommentedFileConfiguration;
import cn.liuxingyu.liuparticles.manager.DataManager;
import cn.liuxingyu.liuparticles.manager.ParticleManager;
import cn.liuxingyu.liuparticles.particles.PParticle;
import cn.liuxingyu.liuparticles.particles.PPlayer;
import cn.liuxingyu.liuparticles.particles.ParticlePair;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

public class ParticleStyleHurt extends ConfiguredParticleStyle implements Listener {

    private int thickMultiplier;

    protected ParticleStyleHurt() {
        super("hurt", false, false, 0);
    }

    @Override
    public List<PParticle> getParticles(ParticlePair particle, Location location) {
        List<PParticle> particles = new ArrayList<>();

        for (int i = 0; i < this.thickMultiplier; i++)
            particles.addAll(DefaultStyles.THICK.getParticles(particle, location));

        return particles;
    }

    @Override
    public void updateTimers() {

    }

    @Override
    protected List<String> getGuiIconMaterialNames() {
        return Collections.singletonList("CACTUS");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        ParticleManager particleManager = LiuParticles.getInstance().getManager(ParticleManager.class);

        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            PPlayer pplayer = LiuParticles.getInstance().getManager(DataManager.class).getPPlayer(player.getUniqueId());
            if (pplayer != null) {
                for (ParticlePair particle : pplayer.getActiveParticlesForStyle(DefaultStyles.HURT)) {
                    Location loc = player.getLocation().add(0, 1, 0);
                    particleManager.displayParticles(pplayer, player.getWorld(), particle, DefaultStyles.HURT.getParticles(particle, loc), false);
                }
            }
        }
    }

    @Override
    protected void setDefaultSettings(CommentedFileConfiguration config) {
        this.setIfNotExists("thick-multiplier", 3, "粒子数量倍率", "此样式使用与 thick（浓密）样式相同的生成方式");
    }

    @Override
    protected void loadSettings(CommentedFileConfiguration config) {
        this.thickMultiplier = config.getInt("thick-multiplier");
    }

}
