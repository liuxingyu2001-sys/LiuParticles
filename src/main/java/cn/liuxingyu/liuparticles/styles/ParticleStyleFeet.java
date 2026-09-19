package cn.liuxingyu.liuparticles.styles;

import dev.rosewood.rosegarden.config.CommentedFileConfiguration;
import cn.liuxingyu.liuparticles.particles.PParticle;
import cn.liuxingyu.liuparticles.particles.ParticlePair;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bukkit.Location;

public class ParticleStyleFeet extends ConfiguredParticleStyle {

    private double feetOffset;
    private double particleSpreadX, particleSpreadY, particleSpreadZ;
    private double particleSpeed;
    private int particlesPerTick;

    protected ParticleStyleFeet() {
        super("feet", true, false, 0.5);
    }

    @Override
    public List<PParticle> getParticles(ParticlePair particle, Location location) {
        List<PParticle> particles = new ArrayList<>();
        for (int i = 0; i < this.particlesPerTick; i++)
            particles.add(PParticle.builder(location.clone().add(0, this.feetOffset, 0)).offsets(this.particleSpreadX, this.particleSpreadY, this.particleSpreadZ).speed(this.particleSpeed).build());
        return particles;
    }

    @Override
    public void updateTimers() {

    }

    @Override
    protected List<String> getGuiIconMaterialNames() {
        return Arrays.asList("GRASS_BLOCK", "GRASS");
    }

    @Override
    protected void setDefaultSettings(CommentedFileConfiguration config) {
        this.setIfNotExists("feet-offset", -0.95, "相对玩家位置的垂直偏移距离");
        this.setIfNotExists("particle-spread-x", 0.4, "X 轴上的粒子扩散范围");
        this.setIfNotExists("particle-spread-y", 0.0, "Y 轴上的粒子扩散范围");
        this.setIfNotExists("particle-spread-z", 0.4, "Z 轴上的粒子扩散范围");
        this.setIfNotExists("particle-speed", 0.0, "粒子速度");
        this.setIfNotExists("particles-per-tick", 1, "每游戏刻生成的粒子数量");
    }

    @Override
    protected void loadSettings(CommentedFileConfiguration config) {
        this.feetOffset = config.getDouble("feet-offset");
        this.particleSpreadX = config.getDouble("particle-spread-x");
        this.particleSpreadY = config.getDouble("particle-spread-y");
        this.particleSpreadZ = config.getDouble("particle-spread-z");
        this.particleSpeed = config.getDouble("particle-speed");
        this.particlesPerTick = config.getInt("particles-per-tick");
    }

}
