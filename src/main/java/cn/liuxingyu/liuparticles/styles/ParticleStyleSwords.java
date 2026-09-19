package cn.liuxingyu.liuparticles.styles;

import cn.liuxingyu.liuparticles.LiuParticles;
import cn.liuxingyu.liuparticles.manager.DataManager;
import cn.liuxingyu.liuparticles.manager.ParticleManager;
import cn.liuxingyu.liuparticles.particles.PParticle;
import cn.liuxingyu.liuparticles.particles.PPlayer;
import cn.liuxingyu.liuparticles.particles.ParticlePair;
import dev.rosewood.rosegarden.config.CommentedFileConfiguration;
import dev.rosewood.rosegarden.utils.NMSUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

public class ParticleStyleSwords extends ConfiguredParticleStyle implements Listener {

    private static final List<String> DEFAULT_SWORD_NAMES;

    private int multiplier;
    private List<String> swordNames;

    static {
        DEFAULT_SWORD_NAMES = new ArrayList<>();
        DEFAULT_SWORD_NAMES.addAll(Arrays.asList("WOOD_SWORD", "WOODEN_SWORD", "STONE_SWORD", "IRON_SWORD", "GOLD_SWORD", "GOLDEN_SWORD", "DIAMOND_SWORD", "NETHERITE_SWORD", "TRIDENT"));
    }

    protected ParticleStyleSwords() {
        super("swords", false, false, 0);
    }

    @Override
    public List<PParticle> getParticles(ParticlePair particle, Location location) {
        List<PParticle> particles = new ArrayList<>();

        for (int i = 0; i < this.multiplier; i++)
            particles.addAll(DefaultStyles.NORMAL.getParticles(particle, location));

        return particles;
    }

    @Override
    public void updateTimers() {

    }

    @Override
    protected List<String> getGuiIconMaterialNames() {
        return Collections.singletonList("IRON_SWORD");
    }

    @Override
    public boolean hasLongRangeVisibility() {
        return true;
    }

    @Override
    protected void setDefaultSettings(CommentedFileConfiguration config) {
        this.setIfNotExists("multiplier", 15, "粒子生成数量倍率", "此样式使用与 normal（普通）样式相同的生成方式");
        this.setIfNotExists("sword-materials", DEFAULT_SWORD_NAMES, "视为剑的物品类型", "设为 [] 时，所有物品均视为剑", "加入 AIR 可将空手视为剑");
    }

    @Override
    protected void loadSettings(CommentedFileConfiguration config) {
        this.multiplier = config.getInt("multiplier");
        this.swordNames = config.getStringList("sword-materials");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamageEntity(EntityDamageByEntityEvent event) {
        ParticleManager particleManager = LiuParticles.getInstance().getManager(ParticleManager.class);

        if (event.getDamager() instanceof Player && event.getEntity() instanceof LivingEntity) {
            Player player = (Player) event.getDamager();
            LivingEntity entity = (LivingEntity) event.getEntity();
            PPlayer pplayer = LiuParticles.getInstance().getManager(DataManager.class).getPPlayer(player.getUniqueId());
            if (pplayer == null)
                return;

            if (NMSUtil.getVersionNumber() > 8) {
                if (!this.isSword(player.getInventory().getItemInMainHand()))
                    return;
            } else {
                if (!this.isSword(player.getInventory().getItemInHand()))
                    return;
            }

            for (ParticlePair particle : pplayer.getActiveParticlesForStyle(DefaultStyles.SWORDS)) {
                Location loc = entity.getLocation().add(0, 1, 0);
                particleManager.displayParticles(pplayer, player.getWorld(), particle, DefaultStyles.SWORDS.getParticles(particle, loc), false);
            }
        }
    }

    private boolean isSword(ItemStack itemStack) {
        if (this.swordNames.isEmpty())
            return true;

        if (itemStack == null)
            return this.swordNames.contains("AIR");

        return this.swordNames.contains(itemStack.getType().name());
    }

}
