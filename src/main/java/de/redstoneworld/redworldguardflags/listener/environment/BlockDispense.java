package de.redstoneworld.redworldguardflags.listener.environment;

import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.StateFlag;
import de.redstoneworld.redworldguardflags.FlagManager;
import de.redstoneworld.redworldguardflags.util.WorldGuardUtil;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDispenseEvent;

public class BlockDispense implements Listener {
    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockDispense(BlockDispenseEvent event) {
        ApplicableRegionSet set = WorldGuardUtil.getRegionSet(event.getBlock().getLocation());

        // Check if the flag applies and if it is set to deny:
        if (!set.testState(null, (StateFlag) FlagManager.FlagEnum.DISPENSE_NBT_SPAWNEGGS.getFlagObj())) {

            var item = event.getItem();
            if (!item.getType().getKey().getKey().endsWith("_spawn_egg") || !item.hasItemMeta()) return;
            var tag = BukkitAdapter.adapt(item).getNbtData();
            if (tag != null && tag.containsKey("EntityTag")) {
                event.setCancelled(true);
            }
        }
    }
}
