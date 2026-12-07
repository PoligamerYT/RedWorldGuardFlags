package de.redstoneworld.redworldguardflags.listener.player;

import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import de.redstoneworld.redworldguardflags.util.RegistrySelectors;
import de.redstoneworld.redworldguardflags.FlagManager;
import de.redstoneworld.redworldguardflags.RedWorldGuardFlags;
import de.redstoneworld.redworldguardflags.flagtypes.StringFlag;
import de.redstoneworld.redworldguardflags.util.WorldGuardUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.Set;

public class EntityDamageByEntity implements Listener {

    private final RedWorldGuardFlags plugin;

    public EntityDamageByEntity(RedWorldGuardFlags plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;
        Player damager = (Player) event.getDamager();
        
        LocalPlayer localPlayer = WorldGuardPlugin.inst().wrapPlayer(damager);
        var targetEntityType = event.getEntityType();
        
        if (!WorldGuardUtil.isRestrictedWorld(localPlayer.getWorld()) || WorldGuardUtil.hasWorldBypassPermission(localPlayer)) return;
        
        ApplicableRegionSet set = WorldGuardUtil.getRegionSet(event.getEntity().getLocation());
        
        // Read the configured selectors without resolving them to Bukkit enums.
        Set<String> allowInteract = set.queryValue(null, StringFlag.ALLOW_ENTITY_DAMAGE);
        Set<String> denyInteract = set.queryValue(null, StringFlag.DENY_ENTITY_DAMAGE);
        
        if (RegistrySelectors.matchesEntity(denyInteract, event.getEntity())) {
            event.setCancelled(true);
            plugin.getLogger().info("Cancelled entity-damage with " + targetEntityType + " because of the regional '" 
                    + FlagManager.FlagEnum.DENY_DAMAGE_ENTITY.getFlagObj().getName() + "' flag result.");
            return;
        }
        
        if (RegistrySelectors.hasSelectors(allowInteract) && !RegistrySelectors.matchesEntity(allowInteract, event.getEntity())) {
            event.setCancelled(true);
            plugin.getLogger().info("Cancelled entity-damage with " + targetEntityType + " because it was not found in the regional '" 
                    + FlagManager.FlagEnum.ALLOW_DAMAGE_ENTITY.getFlagObj().getName() + "' flag result.");
            
        }
    }
    
}