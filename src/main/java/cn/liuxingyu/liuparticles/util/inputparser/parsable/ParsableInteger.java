package cn.liuxingyu.liuparticles.util.inputparser.parsable;

import cn.liuxingyu.liuparticles.particles.PPlayer;
import cn.liuxingyu.liuparticles.util.inputparser.Parsable;
import java.util.List;

public class ParsableInteger extends Parsable<Integer> {

    public ParsableInteger() {
        super(Integer.class);
    }

    @Override
    public Integer parse(PPlayer pplayer, List<String> inputs) {
        String input = inputs.remove(0);
        return Integer.parseInt(input);
    }

}
