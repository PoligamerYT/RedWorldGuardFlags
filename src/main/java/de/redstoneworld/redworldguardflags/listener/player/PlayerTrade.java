package de.redstoneworld.redworldguardflags.listener.player;

import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.flags.StateFlag;
import de.redstoneworld.redworldguardflags.FlagManager;
import de.redstoneworld.redworldguardflags.util.WorldGuardUtil;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.MerchantInventory;

public class PlayerTrade implements Listener {
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerTrade(InventoryClickEvent event) {
        if (event.getSlotType() != InventoryType.SlotType.RESULT
                || !(event.getClickedInventory() instanceof MerchantInventory inventory)
                || !(inventory.getMerchant() instanceof Entity merchant)
                || !(event.getWhoClicked() instanceof Player player)) return;

        var localPlayer = WorldGuardPlugin.inst().wrapPlayer(player);
        if (!WorldGuardUtil.isRestrictedWorld(localPlayer.getWorld()) || WorldGuardUtil.hasWorldBypassPermission(localPlayer)) return;

        var regions = WorldGuardUtil.getRegionSet(merchant.getLocation());
        if (!regions.testState(localPlayer, (StateFlag) FlagManager.FlagEnum.ALLOW_TRADING.getFlagObj())) {
            event.setCancelled(true);
        }
    }
}
