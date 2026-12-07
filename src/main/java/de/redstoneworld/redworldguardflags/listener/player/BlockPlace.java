package de.redstoneworld.redworldguardflags.listener.player;

import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import de.redstoneworld.redworldguardflags.FlagManager;
import de.redstoneworld.redworldguardflags.RedWorldGuardFlags;
import de.redstoneworld.redworldguardflags.flagtypes.StringFlag;
import de.redstoneworld.redworldguardflags.util.BukkitUtil;
import de.redstoneworld.redworldguardflags.util.WorldGuardUtil;
import de.redstoneworld.redworldguardflags.util.RegistrySelectors;
import org.bukkit.block.BlockState;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Set;

public class BlockPlace implements Listener {

    private final RedWorldGuardFlags plugin;

    public BlockPlace(RedWorldGuardFlags plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockPlace(BlockPlaceEvent event) {
        LocalPlayer localPlayer = WorldGuardPlugin.inst().wrapPlayer(event.getPlayer());
        var targetMaterial = event.getBlock().getType();
        
        if (!WorldGuardUtil.isRestrictedWorld(localPlayer.getWorld()) || WorldGuardUtil.hasWorldBypassPermission(localPlayer)) return;
        
        ApplicableRegionSet set = WorldGuardUtil.getRegionSet(event.getBlock().getLocation());
        
        // Read the configured selectors without resolving them to Bukkit enums.
        Set<String> allowPlace = set.queryValue(null, StringFlag.ALLOW_PLACE);
        Set<String> denyPlace = set.queryValue(null, StringFlag.DENY_PLACE);
        
        if (RegistrySelectors.matchesBlock(denyPlace, event.getBlockPlaced())) {
            event.setCancelled(true);
            plugin.getLogger().info("Cancelled block-place of " + targetMaterial + " because of the regional '" 
                    + FlagManager.FlagEnum.DENY_PLACE_BLOCKS.getFlagObj().getName() + "' flag result.");
            return;
        }
        
        if (RegistrySelectors.hasSelectors(allowPlace) && !RegistrySelectors.matchesBlock(allowPlace, event.getBlockPlaced())) {
            event.setCancelled(true);
            plugin.getLogger().info("Cancelled block-place of " + targetMaterial + " because it was not found in the regional '" 
                    + FlagManager.FlagEnum.ALLOW_PLACE_BLOCKS.getFlagObj().getName() + "' flag result.");
            return;
        }
        
        // Check if the Integer flag is set:
        Object resetFlagResult = set.queryValue(null, FlagManager.FlagEnum.RESET_BLOCKS.getFlagObj());
        int resetDelay = 0;
        if (resetFlagResult != null) resetDelay = (int) resetFlagResult;
        
        if (resetDelay > 0) {
            BlockState blockStateCache = event.getBlockReplacedState();
            
            plugin.getLogger().info("Allow temporary block-place of " + targetMaterial + " because of the regional '" 
                    + FlagManager.FlagEnum.RESET_BLOCKS.getFlagObj().getName() + "' flag result.");
            
            new BukkitRunnable() {
                public void run() {
                    
                    BukkitUtil.resetBlock(blockStateCache, event.getBlock().getLocation());
                
                }
            }.runTaskLater(plugin, resetDelay * 20L);
            
        }
    }
    
}