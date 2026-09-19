package cn.liuxingyu.liuparticles.styles;

import cn.liuxingyu.liuparticles.LiuParticles;
import cn.liuxingyu.liuparticles.manager.ParticleManager;
import cn.liuxingyu.liuparticles.manager.PermissionManager;
import cn.liuxingyu.liuparticles.particles.FixedParticleEffect;
import cn.liuxingyu.liuparticles.particles.PParticle;
import cn.liuxingyu.liuparticles.particles.PPlayer;
import cn.liuxingyu.liuparticles.particles.ParticleEffect;
import cn.liuxingyu.liuparticles.particles.ParticlePair;
import cn.liuxingyu.liuparticles.util.MathL;
import dev.rosewood.rosegarden.config.CommentedFileConfiguration;
import dev.rosewood.rosegarden.scheduler.task.ScheduledTask;
import dev.rosewood.rosegarden.utils.NMSUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class ParticleStyleCelebration extends ConfiguredParticleStyle {

    private int step = 0;

    private int spawnFrequency;
    private int burstAmount;
    private double baseBurstSize;
    private double burstSizeRandomizer;
    private int baseFuseLength;
    private int fuseLengthRandomizer;
    private double baseDistanceFrom;
    private double distanceFromRandomizer;
    private double fuseSpacing;
    private ParticleEffect fuseEffect;

    protected ParticleStyleCelebration() {
        super("celebration", true, true, 0);
    }

    @Override
    public List<PParticle> getParticles(ParticlePair particle, Location location) {
        return new ArrayList<>();
    }
    
    /**
     * Spawns fireworks every spawnTime number of ticks
     * This style uses two different effects, one is always 'firework'
     */
    @Override
    public void updateTimers() {
        PermissionManager permissionManager = LiuParticles.getInstance().getManager(PermissionManager.class);
        ParticleManager particleManager = LiuParticles.getInstance().getManager(ParticleManager.class);

        this.step++;
        if (this.step == this.spawnFrequency) {
            this.step = 0;
            
            Random random = new Random();
            for (PPlayer pplayer : particleManager.getPPlayers().values()) {
                Player player = pplayer.getPlayer();
                if (player != null && (NMSUtil.getVersionNumber() < 8 || player.getGameMode() != GameMode.SPECTATOR) && permissionManager.isWorldEnabled(player.getWorld().getName()))
                    for (ParticlePair particle : pplayer.getActiveParticles())
                        if (particle.getStyle() == this)
                            this.spawnFirework(player.getLocation(), pplayer, particle, random, false);
                
                for (FixedParticleEffect fixedEffect : pplayer.getFixedParticles())
                    if (fixedEffect.getParticlePair().getStyle() == this && permissionManager.isWorldEnabled(fixedEffect.getLocation().getWorld().getName()))
                        this.spawnFirework(fixedEffect.getLocation(), pplayer, fixedEffect.getParticlePair(), random, true);
            }
        }
    }

    @Override
    protected List<String> getGuiIconMaterialNames() {
        return Arrays.asList("FIREWORK_ROCKET", "FIREWORK");
    }

    @Override
    protected void setDefaultSettings(CommentedFileConfiguration config) {
        this.setIfNotExists("spawn-frequency", 15, "生成间隔（游戏刻）");
        this.setIfNotExists("burst-amount", 40, "每次爆发生成的粒子数量");
        this.setIfNotExists("base-burst-size", 0.6, "粒子爆发的最小大小");
        this.setIfNotExists("burst-size-randomizer", 0.2, "在基础爆发大小上增加的最大随机大小");
        this.setIfNotExists("base-fuse-length", 4, "最短引线长度");
        this.setIfNotExists("fuse-length-randomizer", 3, "在基础引线长度上增加的最大随机长度");
        this.setIfNotExists("base-distance-from", 1.25, "与玩家之间的最小生成距离");
        this.setIfNotExists("distance-from-randomizer", 1.5, "在基础距离上增加的最大随机距离");
        this.setIfNotExists("fuse-spacing", 0.25, "引线粒子之间的垂直距离");
        this.setIfNotExists("fuse-effect", "firework", "引线使用的粒子类型");
    }

    @Override
    protected void loadSettings(CommentedFileConfiguration config) {
        this.spawnFrequency = config.getInt("spawn-frequency");
        this.burstAmount = config.getInt("burst-amount");
        this.baseBurstSize = config.getDouble("base-burst-size");
        this.burstSizeRandomizer = config.getDouble("burst-size-randomizer");
        this.baseFuseLength = config.getInt("base-fuse-length");
        this.fuseLengthRandomizer = config.getInt("fuse-length-randomizer");
        this.baseDistanceFrom = config.getDouble("base-distance-from");
        this.distanceFromRandomizer = config.getDouble("distance-from-randomizer");
        this.fuseSpacing = config.getDouble("fuse-spacing");
        this.fuseEffect = ParticleEffect.fromInternalName(config.getString("fuse-effect"));

        if (this.fuseEffect == null)
            this.fuseEffect = ParticleEffect.FIREWORK;
    }
    
    private void spawnFirework(final Location location, final PPlayer pplayer, final ParticlePair particle, final Random random, boolean ignorePlayerState) {
        double angle = random.nextDouble() * Math.PI * 2;
        double distanceFrom = this.baseDistanceFrom + random.nextDouble() * this.distanceFromRandomizer;
        double dx = MathL.sin(angle) * distanceFrom;
        double dz = MathL.cos(angle) * distanceFrom;
        Location loc = location.clone().add(dx, 1, dz);
        int fuse = this.baseFuseLength + random.nextInt(this.fuseLengthRandomizer);
        ParticleManager particleManager = LiuParticles.getInstance().getManager(ParticleManager.class);

        AtomicReference<ScheduledTask> scheduledTask = new AtomicReference<>();
        scheduledTask.set(LiuParticles.getInstance().getScheduler().runTaskTimer(new Runnable() {
            private final Location location = loc;
            private final int fuseLength = fuse;
            private int fuseTimer = 0;
            private boolean finished = false;

            @Override
            public void run() {
                if (this.finished) {
                    scheduledTask.get().cancel();
                    return;
                }

                if (this.fuseTimer < this.fuseLength) {
                    ParticlePair trail = ParticlePair.getNextDefault(pplayer);
                    trail.setEffect(ParticleStyleCelebration.this.fuseEffect);
                    trail.setStyle(DefaultStyles.CELEBRATION);

                    particleManager.displayParticles(pplayer, this.location.getWorld(), trail, Collections.singletonList(PParticle.point(this.location.clone())), true, ignorePlayerState);

                    this.location.add(0, ParticleStyleCelebration.this.fuseSpacing, 0);
                } else {
                    List<PParticle> particles = new ArrayList<>();
                    for (int i = 0; i < ParticleStyleCelebration.this.burstAmount; i++) {
                        double radius = ParticleStyleCelebration.this.baseBurstSize + random.nextDouble() * ParticleStyleCelebration.this.burstSizeRandomizer;
                        double u = random.nextDouble();
                        double v = random.nextDouble();
                        double theta = 2 * Math.PI * u;
                        double phi = Math.acos(2 * v - 1);
                        double dx = radius * MathL.sin(phi) * MathL.cos(theta);
                        double dy = radius * MathL.sin(phi) * MathL.sin(theta);
                        double dz = radius * MathL.cos(phi);

                        particles.add(PParticle.point(this.location.clone().add(dx, dy, dz)));
                    }
                    particleManager.displayParticles(pplayer, this.location.getWorld(), particle, particles, true, ignorePlayerState);

                    this.finished = true;
                }
                this.fuseTimer++;
            }
        }, 0, 1));
    }

}
