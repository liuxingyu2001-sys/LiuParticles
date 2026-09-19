package cn.liuxingyu.liuparticles.util.inputparser.parsable;

import cn.liuxingyu.liuparticles.particles.PPlayer;
import cn.liuxingyu.liuparticles.util.ParticleUtils;
import cn.liuxingyu.liuparticles.util.inputparser.Parsable;
import java.util.List;
import org.bukkit.Material;

public class ParsableMaterial extends Parsable<Material> {

    public ParsableMaterial() {
        super(Material.class);
    }

    @Override
    public Material parse(PPlayer pplayer, List<String> inputs) {
        String input = inputs.remove(0);
        return ParticleUtils.closestMatch(input);
    }

}
