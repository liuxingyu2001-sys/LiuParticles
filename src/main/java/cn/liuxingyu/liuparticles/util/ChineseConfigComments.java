package cn.liuxingyu.liuparticles.util;

import dev.rosewood.rosegarden.config.CommentedFileConfiguration;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Properties;

/** 仅翻译框架解析出的注释节点，不修改配置值或密码。 */
public final class ChineseConfigComments {

    private static final Properties TRANSLATIONS = load();

    private ChineseConfigComments() { }

    private static Properties load() {
        Properties translations = new Properties();
        try (InputStream input = ChineseConfigComments.class.getClassLoader()
                .getResourceAsStream("config_comments_zh_CN.properties")) {
            if (input == null)
                throw new IllegalStateException("缺少中文配置说明资源");
            translations.load(new InputStreamReader(input, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("读取中文配置说明失败", e);
        }
        return translations;
    }

    public static boolean apply(CommentedFileConfiguration config) {
        boolean changed = false;
        for (Map.Entry<String, Object> entry : config.getValues(true).entrySet()) {
            String path = entry.getKey();
            String key = path.substring(path.lastIndexOf('.') + 1);
            if (!key.startsWith(CommentedFileConfiguration.COMMENT_KEY_PREFIX)
                    || !(entry.getValue() instanceof String))
                continue;
            String comment = ((String) entry.getValue()).trim();
            String translated = TRANSLATIONS.getProperty(comment);
            if (comment.startsWith("Default: ")) {
                String value = comment.substring("Default: ".length());
                translated = "默认值：" + (value.equals("en_US") ? "zh_CN" : value);
            }
            if (translated != null) {
                config.set(path, " " + translated);
                changed = true;
            }
        }
        return changed;
    }
}
