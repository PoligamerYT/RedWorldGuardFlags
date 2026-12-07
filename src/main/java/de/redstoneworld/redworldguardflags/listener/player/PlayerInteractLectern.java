package de.redstoneworld.redworldguardflags.listener.player;

import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.flags.StateFlag;
import de.redstoneworld.redworldguardflags.FlagManager;
import de.redstoneworld.redworldguardflags.util.WorldGuardUtil;
import org.bukkit.Material;
import org.bukkit.block.data.type.Lectern;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

public class PlayerInteractLectern implements Listener {
    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerInteract(PlayerInteractEvent event) {
        var block = event.getClickedBlock();
        var item = event.getItem();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || block == null || item == null
                || block.getType() != Material.LECTERN
                || (item.getType() != Material.WRITABLE_BOOK && item.getType() != Material.WRITTEN_BOOK)
                || !(block.getBlockData() instanceof Lectern lectern) || lectern.hasBook()) return;

        var player = WorldGuardPlugin.inst().wrapPlayer(event.getPlayer());
        if (!WorldGuardUtil.isRestrictedWorld(player.getWorld()) || WorldGuardUtil.hasWorldBypassPermission(player)) return;

        var regions = WorldGuardUtil.getRegionSet(block.getLocation());
        if (!regions.testState(null, (StateFlag) FlagManager.FlagEnum.LECTERN_BOOK_PLACE.getFlagObj())) {
            event.setCancelled(true);
        }
    }
}
