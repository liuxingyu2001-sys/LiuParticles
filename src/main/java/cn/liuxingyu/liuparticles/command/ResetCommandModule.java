package cn.liuxingyu.liuparticles.command;

import cn.liuxingyu.liuparticles.LiuParticles;
import cn.liuxingyu.liuparticles.internal.ParticleService;
import cn.liuxingyu.liuparticles.manager.LocaleManager;
import cn.liuxingyu.liuparticles.manager.PermissionManager;
import cn.liuxingyu.liuparticles.particles.PPlayer;
import dev.rosewood.rosegarden.utils.StringPlaceholders;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

public class ResetCommandModule implements CommandModule {

    @Override
    public void onCommandExecute(PPlayer pplayer, String[] args) {
        LocaleManager localeManager = LiuParticles.getInstance().getManager(LocaleManager.class);

        boolean isConsole = pplayer.getPlayer() == null;
        if (isConsole && args.length == 0) {
            localeManager.sendCustomMessage(Bukkit.getConsoleSender(), "&c此命令仅限玩家使用。重置其他玩家请使用 /pp reset <玩家名>。");
            return;
        }

        if (args.length == 0 || !LiuParticles.getInstance().getManager(PermissionManager.class).canResetOthers(pplayer)) {
            Integer particleCount = ParticleService.getInstance().resetActiveLiuParticles(pplayer.getPlayer());
            if (particleCount != null)
                localeManager.sendMessage(pplayer, "reset-success", StringPlaceholders.of("amount", particleCount));
        } else {
            ParticleService.getInstance().resetActiveLiuParticles(args[0], success -> {
                if (success) {
                    localeManager.sendMessage(pplayer, "reset-others-success", StringPlaceholders.of("other", args[0]));
                } else {
                    localeManager.sendMessage(pplayer, "reset-others-none", StringPlaceholders.of("other", args[0]));
                }
            });
        }
    }

    @Override
    public List<String> onTabComplete(PPlayer pplayer, String[] args) {
        if (args.length == 1 && LiuParticles.getInstance().getManager(PermissionManager.class).canResetOthers(pplayer)) {
            List<String> replacements = Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList());
            List<String> suggestions = new ArrayList<>();
            StringUtil.copyPartialMatches(args[0], replacements, suggestions);
            return suggestions;
        }
        return new ArrayList<>();
    }

    @Override
    public String getName() {
        return "reset";
    }

    @Override
    public String getDescriptionKey() {
        return "command-description-reset";
    }

    @Override
    public String getArguments() {
        return "[other]";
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
