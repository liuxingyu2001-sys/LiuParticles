package cn.liuxingyu.liuparticles.command;

import cn.liuxingyu.liuparticles.LiuParticles;
import cn.liuxingyu.liuparticles.manager.LocaleManager;
import cn.liuxingyu.liuparticles.manager.PermissionManager;
import cn.liuxingyu.liuparticles.particles.PPlayer;
import dev.rosewood.rosegarden.utils.StringPlaceholders;
import java.util.ArrayList;
import java.util.List;

public class WorldsCommandModule implements CommandModule {

    @Override
    public void onCommandExecute(PPlayer pplayer, String[] args) {
        LocaleManager localeManager = LiuParticles.getInstance().getManager(LocaleManager.class);
        PermissionManager permissionManager = LiuParticles.getInstance().getManager(PermissionManager.class);
        if (permissionManager.getDisabledWorlds() == null || permissionManager.getDisabledWorlds().isEmpty()) {
            localeManager.sendMessage(pplayer, "disabled-worlds-none");
            return;
        }

        StringBuilder worlds = new StringBuilder();
        for (String s : permissionManager.getDisabledWorlds()) {
            worlds.append(s).append(", ");
        }
        if (worlds.length() > 2)
            worlds = new StringBuilder(worlds.substring(0, worlds.length() - 2));

        localeManager.sendCustomMessage(pplayer.getUnderlyingExecutor(), localeManager.getLocaleMessage("disabled-worlds", StringPlaceholders.of("worlds", worlds)));
    }

    @Override
    public List<String> onTabComplete(PPlayer pplayer, String[] args) {
        return new ArrayList<>();
    }

    @Override
    public String getName() {
        return "worlds";
    }

    @Override
    public String getDescriptionKey() {
        return "command-description-worlds";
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
