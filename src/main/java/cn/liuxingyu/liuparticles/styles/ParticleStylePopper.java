package cn.liuxingyu.liuparticles.styles;

import dev.rosewood.rosegarden.config.CommentedFileConfiguration;
import cn.liuxingyu.liuparticles.particles.PParticle;
import cn.liuxingyu.liuparticles.particles.ParticlePair;
import cn.liuxingyu.liuparticles.util.MathL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.util.Vector;

public class ParticleStylePopper extends ConfiguredParticleStyle {

    private int step = 0;

    private double radius;
    private double grow;
    private double radials;
    private int helices;
    private int maxStep;
    private int popParticleAmount;
    private double popSpread;
    private double popSpeed;
    private double popOffset;

    protected ParticleStylePopper() {
        super("popper", true, true, 0.5);
    }

    @Override
    public List<PParticle> getParticles(ParticlePair particle, Location location) {
        List<PParticle> particles = new ArrayList<>();

        double radius = this.radius * (1 - (double) this.step / this.maxStep);
        for (int i = 0; i < this.helices; i++) {
            double angle = this.step * this.radials + (2 * Math.PI * i / this.helices);
            Vector v = new Vector(MathL.cos(angle) * radius, this.step * this.grow - 1, MathL.sin(angle) * radius);

            particles.add(PParticle.point(location.clone().add(v)));
        }

        if (this.step == this.maxStep - 1)
            for (int i = 0; i < this.popParticleAmount; i++)
                particles.add(PParticle.builder(location.clone().add(0, this.popOffset, 0)).offsets(this.popSpread, this.popSpread, this.popSpread).speed(this.popSpeed).build());

        return particles;
    }

    @Override
    public void updateTimers() {
        this.step = (this.step + 1) % this.maxStep;
    }

    @Override
    protected List<String> getGuiIconMaterialNames() {
        return Arrays.asList("POPPED_CHORUS_FRUIT", "CHORUS_FRUIT_POPPED", "PUMPKIN_SEEDS");
    }

    @Override
    protected void setDefaultSettings(CommentedFileConfiguration config) {
        this.setIfNotExists("radius", 1.0, "漩涡底部半径");
        this.setIfNotExists("grow", 0.08, "每个粒子的高度增量");
        this.setIfNotExists("radials", 16, "粒子向上生长的陡峭程度", "数值越大，上升越快、越高");
        this.setIfNotExists("helices", 2, "围绕玩家旋转的光球数量");
        this.setIfNotExists("step-amount", 32, "到达最高点所需的步数");
        this.setIfNotExists("pop-particle-amount", 10, "到达最高点时生成的粒子数量");
        this.setIfNotExists("pop-particle-spread", 0.5, "绽放粒子的扩散范围");
        this.setIfNotExists("pop-particle-speed", 0.03, "绽放粒子的速度");
        this.setIfNotExists("pop-particle-offset", 1.5, "绽放粒子相对玩家的垂直偏移距离");
    }

    @Override
    protected void loadSettings(CommentedFileConfiguration config) {
        this.radius = config.getDouble("radius");
        this.grow = config.getDouble("grow");
        this.radials = Math.PI / config.getInt("radials");
        this.helices = config.getInt("helices");
        this.maxStep = config.getInt("step-amount");
        this.popParticleAmount = config.getInt("pop-particle-amount");
        this.popSpread = config.getDouble("pop-particle-spread");
        this.popSpeed = config.getDouble("pop-particle-speed");
        this.popOffset = config.getDouble("pop-particle-offset");
    }

}
