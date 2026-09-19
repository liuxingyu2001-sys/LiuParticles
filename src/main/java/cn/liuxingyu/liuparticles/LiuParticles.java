/*
 * TODO:
 * + Add ability to create/manage fixed effects from the GUI
 * * Convert fixed effect ids into names
 */

package cn.liuxingyu.liuparticles;

import cn.liuxingyu.liuparticles.config.Settings;
import cn.liuxingyu.liuparticles.hook.ParticlePlaceholderExpansion;
import cn.liuxingyu.liuparticles.hook.WorldGuardHook;
import cn.liuxingyu.liuparticles.manager.CommandManager;
import cn.liuxingyu.liuparticles.manager.DataManager;
import cn.liuxingyu.liuparticles.manager.LocaleManager;
import cn.liuxingyu.liuparticles.manager.ParticleGroupPresetManager;
import cn.liuxingyu.liuparticles.manager.ParticleManager;
import cn.liuxingyu.liuparticles.manager.ParticlePackManager;
import cn.liuxingyu.liuparticles.manager.ParticleStyleManager;
import cn.liuxingyu.liuparticles.manager.PermissionManager;
import cn.liuxingyu.liuparticles.particles.listener.PPlayerCombatListener;
import cn.liuxingyu.liuparticles.particles.listener.PPlayerMovementListener;
import dev.rosewood.rosegarden.RosePlugin;
import dev.rosewood.rosegarden.config.SettingHolder;
import dev.rosewood.rosegarden.hook.PlaceholderAPIHook;
import dev.rosewood.rosegarden.manager.Manager;
import java.util.Arrays;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;

/**
 * @author Esophose
 */
public class LiuParticles extends RosePlugin {

    /**
     * The running instance of LiuParticles on the server
     */
    private static LiuParticles INSTANCE;

    public LiuParticles() {
        super(-1, -1, DataManager.class, LocaleManager.class, null);
        INSTANCE = this;
    }

    /**
     * Executes essential tasks for starting up the plugin
     */
    @Override
    protected void enable() {
        if (!this.isSpigot()) {
            this.getLogger().severe("本插件仅支持 Spigot 及其分支（如 Paper），不支持 CraftBukkit，现已停用。");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        PluginManager pm = Bukkit.getPluginManager();
        pm.registerEvents(new PPlayerMovementListener(), this);
        pm.registerEvents(new PPlayerCombatListener(), this);

        if (PlaceholderAPIHook.enabled())
            new ParticlePlaceholderExpansion(this).register();

        Settings.GuiIcon.reset();
    }

    @Override
    protected void disable() {

    }

    @Override
    public void onLoad() {
        if (this.isSpigot())
            WorldGuardHook.initialize();
    }

    @Override
    protected List<Class<? extends Manager>> getManagerLoadPriority() {
        return Arrays.asList(
                ParticlePackManager.class,
                PermissionManager.class,
                CommandManager.class,
                ParticleStyleManager.class,
                ParticleGroupPresetManager.class,
                ParticleManager.class
        );
    }

    @Override
    protected SettingHolder getRoseConfigSettingHolder() {
        return Settings.INSTANCE;
    }

    @Override
    protected String[] getRoseConfigHeader() {
        return new String[] {
                "流光粒子 LiuParticles —— 简体中文独立版",
                "基于 PlayerParticles，原作者 Esophose。",
                "旧版外部 API 已移除；命令 /pp，权限沿用 playerparticles.*。"
        };
    }

    /**
     * Gets the instance of the plugin running on the server
     * 
     * @return The LiuParticles plugin instance
     */
    public static LiuParticles getInstance() {
        return INSTANCE;
    }

    /**
     * @return true if the server is running Spigot or a fork, false otherwise
     */
    private boolean isSpigot() {
        try {
            Class.forName("org.spigotmc.SpigotConfig");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }


}
