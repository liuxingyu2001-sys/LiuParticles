package cn.liuxingyu.liuparticles.config;

import cn.liuxingyu.liuparticles.LiuParticles;
import cn.liuxingyu.liuparticles.util.ParticleUtils;
import dev.rosewood.rosegarden.config.RoseSetting;
import dev.rosewood.rosegarden.config.SettingHolder;
import dev.rosewood.rosegarden.config.SettingSerializer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import static dev.rosewood.rosegarden.config.SettingSerializers.*;

public final class Settings implements SettingHolder {

    public static final SettingHolder INSTANCE = new Settings();
    private static final List<RoseSetting<?>> SETTINGS = new ArrayList<>();

    public static final RoseSetting<Boolean> MESSAGES_ENABLED = create("message-enabled", BOOLEAN, true, "使用其他插件执行命令时，可以关闭消息提示");
    public static final RoseSetting<Boolean> USE_MESSAGE_PREFIX = create("use-message-prefix", BOOLEAN, true, "消息是否显示前缀");
    public static final RoseSetting<Boolean> GUI_ENABLED = create("gui-enabled", BOOLEAN, true, "是否启用 /pp gui 菜单命令", "使用其他插件提供的菜单时可以关闭");
    public static final RoseSetting<Boolean> GUI_REQUIRE_PERMISSION = create("gui-require-permission", BOOLEAN, false, "打开菜单是否需要 playerparticles.gui 权限");
    public static final RoseSetting<Boolean> GUI_REQUIRE_EFFECTS_AND_STYLES = create("gui-require-effects-and-styles", BOOLEAN, true, "是否要求玩家至少拥有一种粒子类型", "和一种样式的权限才能打开菜单");
    public static final RoseSetting<Boolean> GUI_PRESETS_ONLY = create("gui-presets-only", BOOLEAN, false, "菜单中是否仅显示预设粒子组", "玩家需要拥有至少一个可用预设组才能打开菜单");
    public static final RoseSetting<Boolean> GUI_PRESETS_HIDE_PARTICLES_DESCRIPTIONS = create("gui-presets-hide-particles-descriptions", BOOLEAN, false, "是否隐藏预设组按钮中的粒子说明");
    public static final RoseSetting<Boolean> GUI_CLOSE_AFTER_GROUP_SELECTED = create("gui-close-after-group-selected", BOOLEAN, true, "选择已保存组或预设组后是否关闭菜单");
    public static final RoseSetting<Boolean> GUI_BUTTON_SOUND = create("gui-button-sound", BOOLEAN, true, "点击菜单按钮时是否播放声音");
    public static final RoseSetting<String> TOGGLE_ON_MOVE = create("toggle-on-move", STRING, "NONE", "可选值：DISPLAY_FEET、DISPLAY_NORMAL、DISPLAY_OVERHEAD、HIDE、NONE", "DISPLAY_FEET：移动时使用脚底样式", "DISPLAY_NORMAL：移动时使用普通样式", "DISPLAY_OVERHEAD：移动时使用头顶样式", "HIDE：移动时隐藏粒子", "NONE：不改变粒子显示", "可在各样式配置文件中设置是否跟随此选项");
    public static final RoseSetting<Integer> TOGGLE_ON_MOVE_DELAY = create("toggle-on-move-delay", INTEGER, 9, "玩家停止移动后判定为静止的等待时间（游戏刻）", "未启用移动切换时此项无效", "数值必须为正整数");
    public static final RoseSetting<Boolean> TOGGLE_ON_COMBAT = create("toggle-on-combat", BOOLEAN, false, "玩家战斗时是否完全隐藏粒子", "可在各样式配置文件中设置是否跟随此选项");
    public static final RoseSetting<Integer> TOGGLE_ON_COMBAT_DELAY = create("toggle-on-combat-delay", INTEGER, 15, "未受到伤害或攻击后退出战斗状态的等待时间（秒）", "关闭 toggle-on-combat 时此项无效", "数值必须为正整数");
    public static final RoseSetting<Boolean> TOGGLE_ON_COMBAT_INCLUDE_MOBS = create("toggle-on-combat-include-mobs", BOOLEAN, false, "战斗检测是否包含生物");
    public static final RoseSetting<List<String>> DISABLED_WORLDS = create("disabled-worlds", STRING_LIST, Collections.singletonList("disabled_world_name"), "禁止显示粒子的世界列表");
    public static final RoseSetting<Boolean> CHECK_PERMISSIONS_ON_LOGIN = create("check-permissions-on-login", BOOLEAN, false, "登录时是否删除玩家已无权使用的粒子");
    public static final RoseSetting<Integer> MAX_PARTICLES = create("max-particles", INTEGER, 3, "每个玩家可同时装备的粒子数量上限", "菜单最多显示 21 个，请勿超过此值");
    public static final RoseSetting<Integer> MAX_GROUPS = create("max-groups", INTEGER, 10, "每个玩家可保存的粒子组数量上限", "菜单最多显示 21 个，请勿超过此值");
    public static final RoseSetting<Integer> MAX_FIXED_EFFECTS = create("max-fixed-effects", INTEGER, 5, "每个玩家的定点特效数量上限");
    public static final RoseSetting<Integer> MAX_FIXED_EFFECT_CREATION_DISTANCE = create("max-fixed-effect-creation-distance", INTEGER, 32, "创建定点特效的最大距离", "限制玩家与创建的定点特效之间的距离", "单位为方块", "设为 0 表示不限距离");
    public static final RoseSetting<Long> TICKS_PER_PARTICLE = create("ticks-per-particle", LONG, 1L, "粒子刷新间隔（游戏刻）", "增大数值可减少粒子刷新开销，但会降低动画流畅度", "必须使用大于或等于 1 的整数", "大于 3 时动画可能明显不连贯");
    public static final RoseSetting<Boolean> DISPLAY_WHEN_INVISIBLE = create("display-when-invisible", BOOLEAN, false, "玩家隐身时是否显示粒子", "包括旁观模式和隐身药水效果");
    public static final RoseSetting<Integer> PARTICLE_RENDER_RANGE_PLAYER = create("particle-render-range-player", INTEGER, 48, "玩家能看到其他玩家粒子的最大距离（方块）");
    public static final RoseSetting<Integer> PARTICLE_RENDER_RANGE_FIXED_EFFECT = create("particle-render-range-fixed-effect", INTEGER, 192, "玩家能看到定点特效的最大距离（方块）");
    public static final RoseSetting<Integer> RAINBOW_CYCLE_SPEED = create("rainbow-cycle-speed", INTEGER, 2, "每游戏刻在 360 度色相环上前进的步数", "数值越大，彩虹颜色变化越快", "必须是正整数");
    public static final RoseSetting<Float> DUST_SIZE = create("dust-size", FLOAT, 1.0F, "粉尘粒子的大小", "可以使用小数", "仅适用于 1.13 及以上版本");
    public static final RoseSetting<Boolean> TRAIL_MOVE_TO_PLAYER = create("trail-move-to-player", BOOLEAN, false, "追踪尾迹粒子是否以玩家位置为目标", "仅适用于 1.20.2 及以上版本");
    public static final RoseSetting<String> GUI_GROUP_CREATION_MESSAGE_DISPLAY_AREA = create("gui-group-creation-message-display-area", STRING, "ACTION_BAR", "可选值：ACTION_BAR（动作栏）、TITLE（标题）、CHAT（聊天栏）", "创建粒子组的倒计时提示位置", "低于 1.11.2 的服务端始终使用 CHAT");
    public static final RoseSetting<Boolean> GUI_GROUP_CREATION_BUNGEE_SUPPORT = create("gui-group-creation-bungee-support", BOOLEAN, false, "启用后，在聊天栏提示玩家输入保存命令", "使用跨服聊天插件时可能需要启用此项");
    public static final RoseSetting<Boolean> PRESET_GROUPS_ALLOW_OVERLAPPING = create("preset-groups-allow-overlapping", BOOLEAN, false, "启用后，装备预设组时保留当前粒子", "叠加不检查粒子数量上限权限，请合理设置");
    public static final RoseSetting<Boolean> PRESET_GROUPS_OVERLAPPING_ONE_PER_STYLE = create("preset-groups-overlapping-one-per-style", BOOLEAN, false, "允许叠加预设组时，每种样式只保留一个粒子", "已有的同样式粒子将被替换", "关闭 preset-groups-allow-overlapping 时此项无效");
    public static final RoseSetting<Boolean> DELETE_INVALID_FIXED_EFFECTS = create("delete-invalid-fixed-effects", BOOLEAN, false, "玩家登录时，是否删除世界、粒子类型或样式已不存在的定点特效");

    public static final RoseSetting<ConfigurationSection> GUI_GLASS_COLORS = create("gui-border-colors", "菜单边框玻璃颜色", "可用颜色：https://hub.spigotmc.org/javadocs/spigot/org/bukkit/DyeColor.html");
    public static final RoseSetting<String> GUI_GLASS_COLORS_DEFAULT = create("gui-border-colors.default", STRING, "WHITE");
    public static final RoseSetting<String> GUI_GLASS_COLORS_EDIT_DATA = create("gui-border-colors.edit-data", STRING, "MAGENTA");
    public static final RoseSetting<String> GUI_GLASS_COLORS_EDIT_EFFECT = create("gui-border-colors.edit-effect", STRING, "LIGHT_BLUE");
    public static final RoseSetting<String> GUI_GLASS_COLORS_EDIT_PARTICLE = create("gui-border-colors.edit-particle", STRING, "RED");
    public static final RoseSetting<String> GUI_GLASS_COLORS_EDIT_STYLE = create("gui-border-colors.edit-style", STRING, "BLUE");
    public static final RoseSetting<String> GUI_GLASS_COLORS_MANAGE_GROUPS = create("gui-border-colors.manage-groups", STRING, "BROWN");
    public static final RoseSetting<String> GUI_GLASS_COLORS_MANAGE_PARTICLES = create("gui-border-colors.manage-particles", STRING, "ORANGE");
    public static final RoseSetting<String> GUI_GLASS_COLORS_LOAD_PRESET_GROUPS = create("gui-border-colors.load-preset-groups", STRING, "GREEN");

    public static final RoseSetting<ConfigurationSection> WORLDGUARD_SETTINGS = create("worldguard-settings", "WorldGuard 区域保护设置", "未安装 WorldGuard 时，这些选项无效", "使用 player-particles 标记允许或禁止区域内的所有粒子", "禁止 player-particles-limited 标记时，仅显示未受限制的粒子", "可在各粒子类型和样式的配置文件中设置区域限制");
    public static final RoseSetting<Long> WORLDGUARD_CHECK_INTERVAL = create("worldguard-settings.check-interval", LONG, 10L, "检查玩家所在区域是否允许粒子的间隔", "单位为游戏刻（正常情况下每秒 20 刻）");
    public static final RoseSetting<Boolean> WORLDGUARD_ENABLE_BYPASS_PERMISSION = create("worldguard-settings.enable-bypass-permission", BOOLEAN, false, "是否允许拥有 playerparticles.worldguard.bypass 权限的玩家", "绕过区域限制");

    public static final RoseSetting<ConfigurationSection> GUI_ICON = create("gui-icon",
                     "这些选项用于自定义菜单图标，",
                     "可以使用任意有效的方块或物品。粒子类型",
                     "和样式的图标请在各自配置文件中修改。",
                     "如果方块或物品名称无效，菜单会显示屏障图标，",
                     "表示原图标加载失败。",
                     "物品类型必须使用 Spigot 标准名称，",
                     "完整名称列表见下方链接：",
                     "https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Material.html",
                     "列出多个图标时，后续图标用于兼容旧版 Minecraft"
    );
    public static final RoseSetting<List<String>> GUI_ICON_MISC_PARTICLES = create("gui-icon.misc.particles", STRING_LIST, Collections.singletonList("BLAZE_POWDER"));
    public static final RoseSetting<List<String>> GUI_ICON_MISC_GROUPS = create("gui-icon.misc.groups", STRING_LIST, Collections.singletonList("CHEST"));
    public static final RoseSetting<List<String>> GUI_ICON_MISC_PRESET_GROUPS = create("gui-icon.misc.preset_groups", STRING_LIST, Collections.singletonList("ENDER_CHEST"));
    public static final RoseSetting<List<String>> GUI_ICON_MISC_BACK = create("gui-icon.misc.back", STRING_LIST, Collections.singletonList("ARROW"));
    public static final RoseSetting<List<String>> GUI_ICON_MISC_NEXT_PAGE = create("gui-icon.misc.next_page", STRING_LIST, Collections.singletonList("PAPER"));
    public static final RoseSetting<List<String>> GUI_ICON_MISC_PREVIOUS_PAGE = create("gui-icon.misc.previous_page", STRING_LIST, Collections.singletonList("PAPER"));
    public static final RoseSetting<List<String>> GUI_ICON_MISC_CREATE = create("gui-icon.misc.create", STRING_LIST, Arrays.asList("WRITABLE_BOOK", "BOOK_AND_QUILL"));
    public static final RoseSetting<List<String>> GUI_ICON_MISC_EDIT_EFFECT = create("gui-icon.misc.edit_effect", STRING_LIST, Arrays.asList("FIREWORK_ROCKET", "FIREWORK"));
    public static final RoseSetting<List<String>> GUI_ICON_MISC_EDIT_STYLE = create("gui-icon.misc.edit_style", STRING_LIST, Collections.singletonList("NETHER_STAR"));
    public static final RoseSetting<List<String>> GUI_ICON_MISC_EDIT_DATA = create("gui-icon.misc.edit_data", STRING_LIST, Collections.singletonList("BOOK"));
    public static final RoseSetting<List<String>> GUI_ICON_MISC_RESET = create("gui-icon.misc.reset", STRING_LIST, Collections.singletonList("BARRIER"));

    private Settings() {}

    @Override
    public List<RoseSetting<?>> get() {
        return Collections.unmodifiableList(SETTINGS);
    }

    private static <T> RoseSetting<T> create(String key, SettingSerializer<T> serializer, T defaultValue, String... comments) {
        RoseSetting<T> setting = RoseSetting.ofBackedValue(key, LiuParticles.getInstance(), serializer, defaultValue, comments);
        SETTINGS.add(setting);
        return setting;
    }

    private static RoseSetting<ConfigurationSection> create(String key, String... comments) {
        RoseSetting<ConfigurationSection> setting = RoseSetting.ofBackedSection(key, LiuParticles.getInstance(), comments);
        SETTINGS.add(setting);
        return setting;
    }

    /**
     * Used for grabbing/caching configurable GUI Icons from the config.yml
     */
    public enum GuiIcon {
        PARTICLES(Settings.GUI_ICON_MISC_PARTICLES),
        GROUPS(Settings.GUI_ICON_MISC_GROUPS),
        PRESET_GROUPS(Settings.GUI_ICON_MISC_PRESET_GROUPS),
        BACK(Settings.GUI_ICON_MISC_BACK),
        NEXT_PAGE(Settings.GUI_ICON_MISC_NEXT_PAGE),
        PREVIOUS_PAGE(Settings.GUI_ICON_MISC_PREVIOUS_PAGE),
        CREATE(Settings.GUI_ICON_MISC_CREATE),
        EDIT_EFFECT(Settings.GUI_ICON_MISC_EDIT_EFFECT),
        EDIT_STYLE(Settings.GUI_ICON_MISC_EDIT_STYLE),
        EDIT_DATA(Settings.GUI_ICON_MISC_EDIT_DATA),
        RESET(Settings.GUI_ICON_MISC_RESET);

        private final RoseSetting<List<String>> guiSetting;
        private Material material;

        GuiIcon(RoseSetting<List<String>> guiSetting) {
            this.guiSetting = guiSetting;
        }

        /**
         * Gets the Material for this icon from the 'gui-icon.misc' section in the config.yml
         * Tries to get from cache first, otherwise loads it
         *
         * @return The Material for this Icon
         */
        public Material get() {
            if (this.material != null)
                return this.material;

            List<String> materials = this.guiSetting.get();
            for (String name : materials) {
                this.material = ParticleUtils.closestMatch(name);
                if (this.material != null)
                    break;
            }

            if (this.material == null)
                this.material = ParticleUtils.FALLBACK_MATERIAL;

            return this.material;
        }

        /**
         * Resets the cache for gui icons
         */
        public static void reset() {
            for (GuiIcon icon : GuiIcon.values())
                icon.material = null;
        }

    }

}
