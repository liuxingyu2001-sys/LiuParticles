package cn.liuxingyu.liuparticles;

import cn.liuxingyu.liuparticles.manager.DataManager;
import cn.liuxingyu.liuparticles.util.ChineseNames;
import cn.liuxingyu.liuparticles.util.ChineseConfigComments;
import dev.rosewood.rosegarden.config.CommentedFileConfiguration;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.bukkit.Material;
import org.junit.Test;
import org.yaml.snakeyaml.Yaml;
import static org.junit.Assert.*;

public class ChineseReleaseTest {

    private Map<String, Object> yaml(String resource) {
        return new Yaml().load(new InputStreamReader(
                getClass().getClassLoader().getResourceAsStream(resource), StandardCharsets.UTF_8));
    }

    @Test
    public void oldPluginIdentityAndApiAreAbsent() throws Exception {
        Map<String, Object> plugin = yaml("plugin.yml");
        assertEquals("LiuParticles", plugin.get("name"));
        assertEquals("cn.liuxingyu.liuparticles.LiuParticles", plugin.get("main"));
        assertNull(plugin.get("provides"));
        try {
            Class.forName("dev.esophose.playerparticles.api.PlayerParticlesAPI");
            fail("旧 API 不应再存在");
        } catch (ClassNotFoundException expected) {
            // PlayerTitle 不能通过旧二进制接口取得粒子服务。
        }
    }

    @Test
    public void chineseNamesCoverCommonEffectsStylesAndMaterials() {
        assertEquals("火焰", ChineseNames.effect("flame"));
        assertEquals("翅膀", ChineseNames.style("wings"));
        assertEquals("石头", ChineseNames.material(Material.STONE));
        assertEquals("钻石", ChineseNames.material(Material.DIAMOND));
    }

    @Test
    public void defaultFallbackMessagesAreChineseToo() {
        Map<String, Object> chinese = yaml("locale/zh_CN.yml");
        assertEquals(chinese, yaml("locale/en_US.yml"));
        assertTrue(chinese.get("prefix").toString().contains("流光粒子"));
        assertTrue(chinese.get("gui-select-data-note").toString().contains("音符"));
        assertTrue(chinese.get("command-description-group-unload").toString().contains("卸下"));
        assertTrue(chinese.size() >= 254);
    }

    @Test
    public void renameKeepsExistingDatabaseTables() {
        assertEquals("playerparticles_", new DataManager(null).getTablePrefix());
    }

    @Test
    public void translatingConfigCommentsPreservesValues() {
        CommentedFileConfiguration config = CommentedFileConfiguration.loadConfiguration(new StringReader(
                "# Enable MySQL\nmysql-settings:\n  # MySQL Database User Password\n"
                + "  user-password: 'Example # password: 123'\n  enabled: true\n"));
        ChineseConfigComments.apply(config);
        assertEquals("Example # password: 123", config.getString("mysql-settings.user-password"));
        assertTrue(config.getBoolean("mysql-settings.enabled"));
        assertTrue(config.saveToString().contains("是否启用 MySQL"));
        assertTrue(config.saveToString().contains("MySQL 数据库密码"));
    }
}
