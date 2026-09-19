package cn.liuxingyu.liuparticles.util.inputparser.parsable;

import cn.liuxingyu.liuparticles.particles.PPlayer;
import cn.liuxingyu.liuparticles.particles.data.Vibration;
import cn.liuxingyu.liuparticles.util.inputparser.Parsable;
import java.util.List;

public class ParsableVibration extends Parsable<Vibration> {

    public ParsableVibration() {
        super(Vibration.class);
    }

    @Override
    public Vibration parse(PPlayer pplayer, List<String> inputs) {
        String input = inputs.remove(0);
        return new Vibration(Math.abs(Integer.parseInt(input)));
    }

}
