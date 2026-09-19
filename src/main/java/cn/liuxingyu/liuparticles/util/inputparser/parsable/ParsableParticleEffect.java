package cn.liuxingyu.liuparticles.util.inputparser.parsable;

import cn.liuxingyu.liuparticles.particles.PPlayer;
import cn.liuxingyu.liuparticles.particles.ParticleEffect;
import cn.liuxingyu.liuparticles.util.inputparser.Parsable;
import java.util.List;

public class ParsableParticleEffect extends Parsable<ParticleEffect> {

    public ParsableParticleEffect() {
        super(ParticleEffect.class);
    }

    @Override
    public ParticleEffect parse(PPlayer pplayer, List<String> inputs) {
        String input = inputs.remove(0);
        return ParticleEffect.fromName(input);
    }

}
