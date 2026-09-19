package cn.liuxingyu.liuparticles.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Properties;
import org.bukkit.Material;

/** 中文显示名称与内部标识分离，避免改变存档、权限及命令参数。 */
public final class ChineseNames {

    private static final Properties PARTICLES = load("particle_names_zh_CN.properties");
    private static final Properties MATERIALS = load("material_names_zh_CN.properties");

    private ChineseNames() { }

    private static Properties load(String resource) {
        Properties values = new Properties();
        try (InputStream input = ChineseNames.class.getClassLoader().getResourceAsStream(resource)) {
            if (input == null)
                throw new IllegalStateException("缺少中文名称资源：" + resource);
            values.load(new InputStreamReader(input, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("读取中文名称资源失败：" + resource, e);
        }
        return values;
    }

    public static String effect(String name) {
        return PARTICLES.getProperty("effect." + name.toLowerCase(Locale.ROOT), name);
    }

    public static String style(String name) {
        return PARTICLES.getProperty("style." + name.toLowerCase(Locale.ROOT), name);
    }

    public static String material(Material material) {
        String name = material.name().toLowerCase(Locale.ROOT);
        return MATERIALS.getProperty("block.minecraft." + name,
                MATERIALS.getProperty("item.minecraft." + name, "物品（" + name + "）"));
    }

}
