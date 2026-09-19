package cn.liuxingyu.liuparticles.particles.listener;

import cn.liuxingyu.liuparticles.LiuParticles;
import cn.liuxingyu.liuparticles.config.Settings;
import cn.liuxingyu.liuparticles.manager.DataManager;
import cn.liuxingyu.liuparticles.particles.PPlayer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class PPlayerCombatListener implements Listener {

    private static final int CHECK_INTERVAL = 20;
    private final Map<UUID, Integer> timeSinceCombat = new HashMap<>();

    public PPlayerCombatListener() {
        DataManager dataManager = LiuParticles.getInstance().getManager(DataManager.class);

        LiuParticles.getInstance().getScheduler().runTaskTimer(() -> {
            if (!Settings.TOGGLE_ON_COMBAT.get())
                return;

            List<UUID> toRemove = new ArrayList<>();
            for (UUID uuid : this.timeSinceCombat.keySet()) {
                PPlayer pplayer = dataManager.getPPlayer(uuid);
                if (pplayer == null) {
                    toRemove.add(uuid);
                } else {
                    int idleTime = this.timeSinceCombat.get(uuid);
                    pplayer.setInCombat(idleTime < Settings.TOGGLE_ON_COMBAT_DELAY.get());
                    if (pplayer.isInCombat())
                        this.timeSinceCombat.replace(uuid, idleTime + 1);
                }
            }

            for (UUID uuid : toRemove)
                this.timeSinceCombat.remove(uuid);
        }, 0, CHECK_INTERVAL);
    }

    /**
     * Used to detect if the player is in combat
     *
     * @param event The event
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerAttack(EntityDamageByEntityEvent event) {
        boolean attackedIsPlayer = event.getEntity().getType() == EntityType.PLAYER;
        boolean includeMobs = Settings.TOGGLE_ON_COMBAT_INCLUDE_MOBS.get();
        if (!attackedIsPlayer && !includeMobs)
            return;

        Player attacker = null;
        if (event.getDamager() instanceof Projectile) {
            Projectile projectile = (Projectile) event.getDamager();
            if (projectile.getShooter() instanceof Player)
                attacker = (Player) projectile.getShooter();
        } else if (event.getDamager() instanceof Player) {
            attacker = (Player) event.getDamager();
        }

        if (attackedIsPlayer)
            this.markInCombat((Player) event.getEntity());

        if (attacker != null)
            this.markInCombat(attacker);
    }

    /**
     * Marks the player as in combat
     *
     * @param player The player to mark
     */
    private void markInCombat(Player player) {
        UUID playerUUID = player.getUniqueId();
        if (!this.timeSinceCombat.containsKey(playerUUID)) {
            this.timeSinceCombat.put(playerUUID, 0);
        } else {
            this.timeSinceCombat.replace(playerUUID, 0);
        }
    }

}
