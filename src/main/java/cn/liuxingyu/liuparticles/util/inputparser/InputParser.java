package cn.liuxingyu.liuparticles.util.inputparser;

import cn.liuxingyu.liuparticles.particles.PPlayer;
import cn.liuxingyu.liuparticles.particles.ParticleEffect;
import cn.liuxingyu.liuparticles.particles.data.ColorTransition;
import cn.liuxingyu.liuparticles.particles.data.NoteColor;
import cn.liuxingyu.liuparticles.particles.data.OrdinaryColor;
import cn.liuxingyu.liuparticles.particles.data.TransparentColor;
import cn.liuxingyu.liuparticles.particles.data.Vibration;
import cn.liuxingyu.liuparticles.styles.ParticleStyle;
import cn.liuxingyu.liuparticles.util.inputparser.parsable.ParsableColorTransition;
import cn.liuxingyu.liuparticles.util.inputparser.parsable.ParsableInteger;
import cn.liuxingyu.liuparticles.util.inputparser.parsable.ParsableLocation;
import cn.liuxingyu.liuparticles.util.inputparser.parsable.ParsableMaterial;
import cn.liuxingyu.liuparticles.util.inputparser.parsable.ParsableNoteColor;
import cn.liuxingyu.liuparticles.util.inputparser.parsable.ParsableOrdinaryColor;
import cn.liuxingyu.liuparticles.util.inputparser.parsable.ParsableParticleEffect;
import cn.liuxingyu.liuparticles.util.inputparser.parsable.ParsableParticleStyle;
import cn.liuxingyu.liuparticles.util.inputparser.parsable.ParsableString;
import cn.liuxingyu.liuparticles.util.inputparser.parsable.ParsableTransparentColor;
import cn.liuxingyu.liuparticles.util.inputparser.parsable.ParsableVibration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Location;
import org.bukkit.Material;

public class InputParser {

    private static final Map<Class<?>, Parsable<?>> INPUT_TYPES;

    static {
        INPUT_TYPES = new HashMap<Class<?>, Parsable<?>>() {{
            this.put(Integer.class, new ParsableInteger());
            this.put(Location.class, new ParsableLocation());
            this.put(Material.class, new ParsableMaterial());
            this.put(NoteColor.class, new ParsableNoteColor());
            this.put(OrdinaryColor.class, new ParsableOrdinaryColor());
            this.put(TransparentColor.class, new ParsableTransparentColor());
            this.put(ColorTransition.class, new ParsableColorTransition());
            this.put(Vibration.class, new ParsableVibration());
            this.put(ParticleEffect.class, new ParsableParticleEffect());
            this.put(ParticleStyle.class, new ParsableParticleStyle());
            this.put(String.class, new ParsableString());
        }};
    }

    private final PPlayer pplayer;
    private final List<String> input;

    public InputParser(PPlayer pplayer, String[] inputs) {
        this.pplayer = pplayer;
        this.input = new ArrayList<>(Arrays.asList(inputs));
    }

    /**
     * Gets the next input parsed and cast to the desired type
     *
     * @param type The type of input to parse
     * @param <T> The input class type
     * @return The parsed input, cast to the desired type, or null if it was unable to be parsed
     */
    @SuppressWarnings("unchecked")
    public <T> T next(Class<T> type) {
        if (!INPUT_TYPES.containsKey(type))
            throw new IllegalArgumentException("Cannot handle given type: " + type.getName());

        try {
            return (T) INPUT_TYPES.get(type).parse(this.pplayer, this.input);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * @return true if there are remaining inputs to be parsed
     */
    public boolean hasNext() {
        return !this.input.isEmpty();
    }

    /**
     * @return the number of input values remaining
     */
    public int numRemaining() {
        return this.input.size();
    }

}
