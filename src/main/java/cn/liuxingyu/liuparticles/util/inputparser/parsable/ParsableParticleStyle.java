package cn.liuxingyu.liuparticles.util.inputparser.parsable;

import cn.liuxingyu.liuparticles.particles.PPlayer;
import cn.liuxingyu.liuparticles.styles.ParticleStyle;
import cn.liuxingyu.liuparticles.util.inputparser.Parsable;
import java.util.List;

public class ParsableParticleStyle extends Parsable<ParticleStyle> {

    public ParsableParticleStyle() {
        super(ParticleStyle.class);
    }

    @Override
    public ParticleStyle parse(PPlayer pplayer, List<String> inputs) {
        String input = inputs.remove(0);
        return ParticleStyle.fromName(input);
    }

}
