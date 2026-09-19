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
import org.bukkit.event.block.BlockBreakEvent;

public class ParticleStyleBlockBreak extends ConfiguredParticleStyle implements Listener {

    private int particleAmount;
    private double particleSpread;
    private double particleSpeed;
    private boolean ignoreCancelledEvents;

    protected ParticleStyleBlockBreak() {
        super("blockbreak", false, false, 0);
    }

    @Override
    public List<PParticle> getParticles(ParticlePair particle, Location location) {
        List<PParticle> particles = new ArrayList<>();
        
        location.add(0.5, 0.5, 0.5); // Center around the block

        for (int i = 0; i < this.particleAmount; i++)
            particles.add(PParticle.builder(location).offsets(this.particleSpread, this.particleSpread, this.particleSpread).speed(this.particleSpeed).build());

        return particles;
    }

    @Override
    public void updateTimers() {

    }

    @Override
    protected List<String> getGuiIconMaterialNames() {
        return Collections.singletonList("IRON_PICKAXE");
    }

    @Override
    public boolean hasLongRangeVisibility() {
        return true;
    }

    @Override
    protected void setDefaultSettings(CommentedFileConfiguration config) {
        this.setIfNotExists("particle-amount", 10, "生成的粒子数量");
        this.setIfNotExists("particle-spread", 0.5, "粒子扩散距离");
        this.setIfNotExists("particle-speed", 0.05, "粒子速度");
        this.setIfNotExists("ignore-cancelled-events", false, "方块破坏事件被取消时是否仍然显示粒子");
    }

    @Override
    protected void loadSettings(CommentedFileConfiguration config) {
        this.particleAmount = config.getInt("particle-amount");
        this.particleSpread = config.getInt("particle-spread");
        this.particleSpeed = config.getDouble("particle-speed");
        this.ignoreCancelledEvents = config.getBoolean("ignore-cancelled-events");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.isCancelled() && !this.ignoreCancelledEvents)
            return;

        ParticleManager particleManager = LiuParticles.getInstance().getManager(ParticleManager.class);

        Player player = event.getPlayer();
        PPlayer pplayer = LiuParticles.getInstance().getManager(DataManager.class).getPPlayer(player.getUniqueId());
        if (pplayer == null)
            return;

        for (ParticlePair particle : pplayer.getActiveParticlesForStyle(DefaultStyles.BLOCKBREAK)) {
            Location loc = event.getBlock().getLocation();
            particleManager.displayParticles(pplayer, player.getWorld(), particle, DefaultStyles.BLOCKBREAK.getParticles(particle, loc), false);
        }
    }

}
