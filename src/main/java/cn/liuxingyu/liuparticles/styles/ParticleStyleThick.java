package cn.liuxingyu.liuparticles.styles;

import dev.rosewood.rosegarden.config.CommentedFileConfiguration;
import cn.liuxingyu.liuparticles.particles.PParticle;
import cn.liuxingyu.liuparticles.particles.ParticlePair;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bukkit.Location;

public class ParticleStyleThick extends ConfiguredParticleStyle {

    private int multiplier;

    protected ParticleStyleThick() {
        super("thick", true, true, 0);
    }

    @Override
    public List<PParticle> getParticles(ParticlePair particle, Location location) {
        List<PParticle> particles = new ArrayList<>();

        for (int i = 0; i < this.multiplier; i++)
            particles.addAll(DefaultStyles.NORMAL.getParticles(particle, location));

        return particles;
    }

    @Override
    public void updateTimers() {

    }

    @Override
    protected List<String> getGuiIconMaterialNames() {
        return Arrays.asList("COBWEB", "WEB");
    }

    @Override
    protected void setDefaultSettings(CommentedFileConfiguration config) {
        this.setIfNotExists("multiplier", 1, "粒子生成数量倍率", "此样式使用与 normal（普通）样式相同的生成方式");
    }

    @Override
    protected void loadSettings(CommentedFileConfiguration config) {
        this.multiplier = config.getInt("multiplier");
    }

}
