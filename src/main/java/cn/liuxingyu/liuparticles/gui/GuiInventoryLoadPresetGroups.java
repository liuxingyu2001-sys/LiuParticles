package cn.liuxingyu.liuparticles.gui;

import cn.liuxingyu.liuparticles.LiuParticles;
import cn.liuxingyu.liuparticles.internal.ParticleService;
import cn.liuxingyu.liuparticles.config.Settings;
import cn.liuxingyu.liuparticles.config.Settings.GuiIcon;
import cn.liuxingyu.liuparticles.manager.GuiManager;
import cn.liuxingyu.liuparticles.manager.LocaleManager;
import cn.liuxingyu.liuparticles.manager.ParticleGroupPresetManager;
import cn.liuxingyu.liuparticles.particles.PPlayer;
import cn.liuxingyu.liuparticles.particles.ParticleGroup;
import cn.liuxingyu.liuparticles.particles.ParticlePair;
import cn.liuxingyu.liuparticles.particles.preset.ParticleGroupPreset;
import cn.liuxingyu.liuparticles.particles.preset.ParticleGroupPresetPage;
import cn.liuxingyu.liuparticles.util.ParticleUtils;
import dev.rosewood.rosegarden.utils.StringPlaceholders;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.bukkit.Bukkit;

public class GuiInventoryLoadPresetGroups extends GuiInventory {

    public GuiInventoryLoadPresetGroups(PPlayer pplayer, boolean isEndPoint, int pageNumber) {
        super(pplayer, Bukkit.createInventory(pplayer.getPlayer(), INVENTORY_SIZE, LiuParticles.getInstance().getManager(ParticleGroupPresetManager.class).getPresetGroupPages(pplayer).get(pageNumber).getTitle()));

        LiuParticles playerParticles = LiuParticles.getInstance();
        ParticleGroupPresetManager presetManager = playerParticles.getManager(ParticleGroupPresetManager.class);
        LocaleManager localeManager = playerParticles.getManager(LocaleManager.class);
        GuiManager guiManager = playerParticles.getManager(GuiManager.class);

        ParticleGroupPresetPage pageInfo = presetManager.getPresetGroupPages(pplayer).get(pageNumber);
        Map<Integer, BorderColor> extraBorder = pageInfo.getExtraBorder();

        int maxPages = presetManager.getMaxPageNumber(pplayer);

        // Fill borders
        extraBorder.forEach((item, color) -> this.inventory.setItem(item, color.getIcon()));

        // Fill presets
        for (ParticleGroupPreset group : pageInfo.getPresets()) {
            if (!group.canPlayerUse(pplayer))
                continue;

            int slot = group.getGuiSlot();
            if (slot == -1) {
                slot = this.getFirstEmptySlot();
                if (slot == -1)
                    break;
            }

            List<ParticlePair> particles = new ArrayList<>(group.getGroup().getParticles().values());
            particles.sort(Comparator.comparingInt(ParticlePair::getId));

            List<String> lore = new ArrayList<>(group.getLore());
            if (!Settings.GUI_PRESETS_HIDE_PARTICLES_DESCRIPTIONS.get()) {
                lore.add(localeManager.getLocaleMessage("gui-color-subtext") + localeManager.getLocaleMessage("gui-click-to-load", StringPlaceholders.of("amount", particles.size())));
                for (ParticlePair particle : particles) {
                    StringPlaceholders stringPlaceholders = StringPlaceholders.builder("id", particle.getId())
                            .add("effect", ParticleUtils.formatName(particle.getEffect().getName()))
                            .add("style", ParticleUtils.formatName(particle.getStyle().getName()))
                            .add("data", particle.getDataString())
                            .build();
                    lore.add(localeManager.getLocaleMessage("gui-color-info") + localeManager.getLocaleMessage("gui-particle-info", stringPlaceholders));
                }
            }

            // Load Group Buttons
            GuiActionButton groupButton = new GuiActionButton(slot, group.getGuiIcon(), localeManager.getLocaleMessage("gui-color-icon-name") + group.getDisplayName(), lore.toArray(new String[0]), group.getCustomModelData(), (button, isShiftClick) -> {
                pplayer.loadPresetGroup(particles);
                if (Settings.GUI_CLOSE_AFTER_GROUP_SELECTED.get())
                    this.close();
            });
            this.actionButtons.add(groupButton);
        }

        // Previous page button
        if (pageNumber != 1) {
            GuiActionButton previousPageButton = new GuiActionButton(
                    INVENTORY_SIZE - 6,
                    GuiIcon.PREVIOUS_PAGE.get(),
                    localeManager.getLocaleMessage("gui-color-info") + localeManager.getLocaleMessage("gui-previous-page-button", StringPlaceholders.builder("start", pageNumber - 1).add("end", maxPages).build()),
                    new String[]{},
                    (button, isShiftClick) -> guiManager.transition(new GuiInventoryLoadPresetGroups(pplayer, isEndPoint, pageNumber - 1)));
            this.actionButtons.add(previousPageButton);
        }

        // Next page button
        if (pageNumber != maxPages) {
            GuiActionButton nextPageButton = new GuiActionButton(
                    INVENTORY_SIZE - 4,
                    GuiIcon.NEXT_PAGE.get(),
                    localeManager.getLocaleMessage("gui-color-info") + localeManager.getLocaleMessage("gui-next-page-button", StringPlaceholders.builder("start", pageNumber + 1).add("end", maxPages).build()),
                    new String[]{},
                    (button, isShiftClick) -> guiManager.transition(new GuiInventoryLoadPresetGroups(pplayer, isEndPoint, pageNumber + 1)));
            this.actionButtons.add(nextPageButton);
        }

        if (!isEndPoint) {
            // Back Button
            GuiActionButton backButton = new GuiActionButton(
                    INVENTORY_SIZE - 1, GuiIcon.BACK.get(),
                    localeManager.getLocaleMessage("gui-color-info") + localeManager.getLocaleMessage("gui-back-button"),
                    new String[]{},
                    (button, isShiftClick) -> guiManager.transition(new GuiInventoryDefault(pplayer)));
            this.actionButtons.add(backButton);
        } else {
            // Reset Particles Button
            GuiActionButton resetParticles = new GuiActionButton(
                    INVENTORY_SIZE - 5,
                    GuiIcon.RESET.get(),
                    localeManager.getLocaleMessage("gui-color-icon-name") + localeManager.getLocaleMessage("gui-reset-particles"),
                    new String[]{localeManager.getLocaleMessage("gui-color-unavailable") + localeManager.getLocaleMessage("gui-reset-particles-description")},
                    (button, isShiftClick) -> {
                        // Reset particles
                        ParticleService.getInstance().savePlayerParticleGroup(pplayer.getPlayer(), ParticleGroup.getDefaultGroup());
                    });
            this.actionButtons.add(resetParticles);
        }

        this.populate();
    }

}
