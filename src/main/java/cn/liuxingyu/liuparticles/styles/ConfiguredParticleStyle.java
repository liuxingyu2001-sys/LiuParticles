package cn.liuxingyu.liuparticles.styles;

import com.google.common.collect.ObjectArrays;
import cn.liuxingyu.liuparticles.LiuParticles;
import cn.liuxingyu.liuparticles.util.ChineseNames;
import cn.liuxingyu.liuparticles.util.ChineseConfigComments;
import dev.rosewood.rosegarden.config.CommentedFileConfiguration;
import cn.liuxingyu.liuparticles.pack.ParticlePack;
import cn.liuxingyu.liuparticles.util.ParticleUtils;
import java.io.File;
import java.util.List;
import org.bukkit.Material;

public abstract class ConfiguredParticleStyle implements ParticleStyle {

    protected LiuParticles playerParticles;
    private CommentedFileConfiguration config;
    private boolean changed;

    private final ParticlePack owningPack;
    private final String internalStyleName;
    private final boolean canBeFixedByDefault;
    private final boolean canToggleWithMovementByDefault;
    private final boolean canToggleWithCombatByDefault;
    private final double fixedEffectOffsetByDefault;

    private String styleName;
    private boolean enabled;
    private boolean canBeFixed;
    private boolean canToggleWithMovement;
    private boolean canToggleWithCombat;
    private double fixedEffectOffset;
    private Material guiIconMaterial;
    private boolean hiddenWhenLimited;

    protected ConfiguredParticleStyle(String internalStyleName, boolean canBeFixedByDefault, boolean canToggleWithMovementByDefault, double fixedEffectOffsetByDefault) {
        this(null, internalStyleName, canBeFixedByDefault, canToggleWithMovementByDefault, fixedEffectOffsetByDefault);
    }

    protected ConfiguredParticleStyle(ParticlePack owningPack, String internalStyleName, boolean canBeFixedByDefault, boolean canToggleWithMovementByDefault, double fixedEffectOffsetByDefault) {
        this.owningPack = owningPack;
        this.internalStyleName = internalStyleName;
        this.canBeFixedByDefault = canBeFixedByDefault;
        this.canToggleWithMovementByDefault = canToggleWithMovementByDefault;
        this.canToggleWithCombatByDefault = true;
        this.fixedEffectOffsetByDefault = fixedEffectOffsetByDefault;
        this.playerParticles = LiuParticles.getInstance();
    }

    /**
     * Sets the default settings shared for each style then calls {@link #setDefaultSettings(CommentedFileConfiguration)}
     */
    private void setDefaultSettings() {
        File directory;
        if (this.owningPack == null) {
            directory = new File(this.playerParticles.getDataFolder(), "styles");
        } else {
            directory = this.owningPack.getConfigDirectory();
        }

        directory.mkdirs();

        File file = new File(directory, this.internalStyleName + ".yml");
        this.config = CommentedFileConfiguration.loadConfiguration(file);

        this.changed = false;
        this.setIfNotExists("style-name", ChineseNames.style(this.internalStyleName), "样式显示名称");
        this.setIfNotExists("enabled", true, "是否启用此样式");
        this.setIfNotExists("can-be-fixed", this.canBeFixedByDefault, "是否允许在 /pp fixed 定点特效中使用此样式");
        this.setIfNotExists("can-toggle-with-movement", this.canToggleWithMovementByDefault, "玩家移动时是否切换此样式的显示方式", "还需在 config.yml 中启用对应选项");
        this.setIfNotExists("can-toggle-with-combat", this.canToggleWithCombatByDefault, "玩家战斗时是否隐藏此样式", "还需在 config.yml 中启用对应选项");
        this.setIfNotExists("fixed-effect-offset", this.fixedEffectOffsetByDefault, "定点特效的垂直偏移距离");
        this.setIfNotExists("gui-icon-material", this.getGuiIconMaterialNames(), "菜单图标的物品类型");
        this.setIfNotExists("hide-in-limited-region", false, "区域禁止 player-particles-limited 标记时，是否隐藏此样式");

        this.setDefaultSettings(this.config);

        boolean commentsChanged = ChineseConfigComments.apply(this.config);
        if (this.changed || commentsChanged)
            this.config.save(file);
    }

    /**
     * Loads the settings shared for each style then calls {@link #loadSettings(CommentedFileConfiguration)}
     */
    public final void loadSettings() {
        this.setDefaultSettings();

        this.styleName = this.config.getString("style-name");
        if (this.styleName.equalsIgnoreCase(this.internalStyleName))
            this.styleName = ChineseNames.style(this.internalStyleName);
        this.enabled = this.config.getBoolean("enabled");
        this.canBeFixed = this.config.getBoolean("can-be-fixed");
        this.canToggleWithMovement = this.config.getBoolean("can-toggle-with-movement");
        this.canToggleWithCombat = this.config.getBoolean("can-toggle-with-combat");
        this.fixedEffectOffset = this.config.getDouble("fixed-effect-offset");
        this.guiIconMaterial = ParticleUtils.closestMatchWithFallback(true, this.config.getStringList("gui-icon-material").toArray(new String[0]));
        this.hiddenWhenLimited = this.config.getBoolean("hide-in-limited-region");

        this.loadSettings(this.config);
    }

    /**
     * Sets a value to the config if it doesn't already exist
     *
     * @param setting The setting name
     * @param value The setting value
     * @param comments Comments for the setting
     */
    protected final void setIfNotExists(String setting, Object value, String... comments) {
        if (this.config.get(setting) != null)
            return;

        String defaultMessage = "默认值：";
        if (value instanceof String && ParticleUtils.containsConfigSpecialCharacters((String) value)) {
            defaultMessage += "'" + value + "'";
        } else {
            defaultMessage += value;
        }

        this.config.set(setting, value, ObjectArrays.concat(comments, new String[] { defaultMessage }, String.class));
        this.changed = true;
    }

    @Override
    public final boolean isEnabled() {
        return this.enabled;
    }

    @Override
    public final String getInternalName() {
        return this.internalStyleName;
    }

    @Override
    public final String getName() {
        return this.styleName;
    }

    @Override
    public final Material getGuiIconMaterial() {
        return this.guiIconMaterial;
    }

    @Override
    public final boolean canBeFixed() {
        return this.canBeFixed;
    }

    @Override
    public final boolean canToggleWithMovement() {
        return this.canToggleWithMovement;
    }

    @Override
    public final boolean canToggleWithCombat() {
        return this.canToggleWithCombat;
    }

    @Override
    public final double getFixedEffectOffset() {
        return this.fixedEffectOffset;
    }

    @Override
    public final boolean isHiddenWhenLimited() {
        return this.hiddenWhenLimited;
    }

    /**
     * @return A list of Strings to try to turn into Materials
     */
    protected abstract List<String> getGuiIconMaterialNames();

    /**
     * Sets the default settings for this style
     *
     * @param config The config to save to
     */
    protected abstract void setDefaultSettings(CommentedFileConfiguration config);

    /**
     * Loads the settings for this style
     *
     * @param config The config to load from
     */
    protected abstract void loadSettings(CommentedFileConfiguration config);

}
