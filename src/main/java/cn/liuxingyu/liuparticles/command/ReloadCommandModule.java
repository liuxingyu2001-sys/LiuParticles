package cn.liuxingyu.liuparticles.command;

import cn.liuxingyu.liuparticles.LiuParticles;
import cn.liuxingyu.liuparticles.manager.LocaleManager;
import cn.liuxingyu.liuparticles.manager.ParticleStyleManager;
import cn.liuxingyu.liuparticles.manager.PermissionManager;
import cn.liuxingyu.liuparticles.particles.PPlayer;
import cn.liuxingyu.liuparticles.particles.ParticleEffect;
import cn.liuxingyu.liuparticles.styles.DefaultStyles;
import java.util.ArrayList;
import java.util.List;

public class ReloadCommandModule implements CommandModule {

    @Override
    public void onCommandExecute(PPlayer pplayer, String[] args) {
        LiuParticles playerParticles = LiuParticles.getInstance();
        LocaleManager localeManager = playerParticles.getManager(LocaleManager.class);
        if (playerParticles.getManager(PermissionManager.class).canReloadPlugin(pplayer.getUnderlyingExecutor())) {
            playerParticles.reload();
            playerParticles.getScheduler().runTaskLaterAsync(() -> {
                ParticleEffect.reloadSettings();
                DefaultStyles.reloadSettings(playerParticles.getManager(ParticleStyleManager.class));
                localeManager.sendMessage(pplayer, "reload-success");
                playerParticles.getLogger().info("配置已重新加载。");
            }, 10L);
        } else {
            localeManager.sendMessage(pplayer, "reload-no-permission");
        }
    }

    @Override
    public List<String> onTabComplete(PPlayer pplayer, String[] args) {
        return new ArrayList<>();
    }

    @Override
    public String getName() {
        return "reload";
    }

    @Override
    public String getDescriptionKey() {
        return "command-description-reload";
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
