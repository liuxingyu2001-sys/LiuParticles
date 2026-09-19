package cn.liuxingyu.liuparticles.util.inputparser.parsable;

import cn.liuxingyu.liuparticles.particles.PPlayer;
import cn.liuxingyu.liuparticles.util.inputparser.Parsable;
import java.util.List;

public class ParsableString extends Parsable<String> {

    public ParsableString() {
        super(String.class);
    }

    @Override
    public String parse(PPlayer pplayer, List<String> inputs) {
        return inputs.remove(0);
    }

}
