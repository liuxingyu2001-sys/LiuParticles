package cn.liuxingyu.liuparticles.styles;

import dev.rosewood.rosegarden.config.CommentedFileConfiguration;
import cn.liuxingyu.liuparticles.particles.PParticle;
import cn.liuxingyu.liuparticles.particles.ParticlePair;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.Location;

public class ParticleStyleOverhead extends ConfiguredParticleStyle {

    private double headOffset;
    private double particleSpreadX, particleSpreadY, particleSpreadZ;
    private double particleSpeed;
    private int particlesPerTick;

    protected ParticleStyleOverhead() {
        super("overhead", true, false, -0.5);
    }

    @Override
    public List<PParticle> getParticles(ParticlePair particle, Location location) {
        List<PParticle> particles = new ArrayList<>();

        for (int i = 0; i < this.particlesPerTick; i++)
            particles.add(PParticle.builder(location.clone().add(0, this.headOffset, 0)).offsets(this.particleSpreadX, this.particleSpreadY, this.particleSpreadZ).speed(this.particleSpeed).build());

        return particles;
    }

    @Override
    public void updateTimers() {

    }

    @Override
    protected List<String> getGuiIconMaterialNames() {
        return Collections.singletonList("GLOWSTONE");
    }

    @Override
    protected void setDefaultSettings(CommentedFileConfiguration config) {
        this.setIfNotExists("head-offset", 1.75, "相对玩家位置的垂直偏移距离");
        this.setIfNotExists("particle-spread-x", 0.4, "X 轴上的粒子扩散范围");
        this.setIfNotExists("particle-spread-y", 0.1, "Y 轴上的粒子扩散范围");
        this.setIfNotExists("particle-spread-z", 0.4, "Z 轴上的粒子扩散范围");
        this.setIfNotExists("particle-speed", 0.0, "粒子速度");
        this.setIfNotExists("particles-per-tick", 1, "每游戏刻生成的粒子数量");
    }

    @Override
    protected void loadSettings(CommentedFileConfiguration config) {
        this.headOffset = config.getDouble("head-offset");
        this.particleSpreadX = config.getDouble("particle-spread-x");
        this.particleSpreadY = config.getDouble("particle-spread-y");
        this.particleSpreadZ = config.getDouble("particle-spread-z");
        this.particleSpeed = config.getDouble("particle-speed");
        this.particlesPerTick = config.getInt("particles-per-tick");
    }

}
