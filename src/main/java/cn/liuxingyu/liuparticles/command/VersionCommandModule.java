package cn.liuxingyu.liuparticles.command;

import cn.liuxingyu.liuparticles.LiuParticles;
import cn.liuxingyu.liuparticles.manager.LocaleManager;
import cn.liuxingyu.liuparticles.particles.PPlayer;
import java.util.ArrayList;
import java.util.List;
import net.md_5.bungee.api.ChatColor;

public class VersionCommandModule implements CommandModule {

    @Override
    public void onCommandExecute(PPlayer pplayer, String[] args) {
        LocaleManager localeManager = LiuParticles.getInstance().getManager(LocaleManager.class);
        localeManager.sendCustomMessage(pplayer.getUnderlyingExecutor(), ChatColor.YELLOW + "流光粒子 当前版本：" + ChatColor.AQUA + "v" + LiuParticles.getInstance().getDescription().getVersion());
        localeManager.sendCustomMessage(pplayer.getUnderlyingExecutor(), ChatColor.YELLOW + "原作者：" + ChatColor.AQUA + "Esophose");
    }

    @Override
    public List<String> onTabComplete(PPlayer pplayer, String[] args) {
        return new ArrayList<>();
    }

    @Override
    public String getName() {
        return "version";
    }

    @Override
    public String getDescriptionKey() {
        return "command-description-version";
    }

    @Override
    public String getArguments() {
        return "";
    }

    @Override
    public boolean requiresEffectsAndStyles() {
        return false;
    }

    @Override
    public boolean canConsoleExecute() {
        return true;
    }

}
