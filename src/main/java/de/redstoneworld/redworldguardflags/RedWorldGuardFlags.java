/**
 * This is a plugin that adds some new 
 * WorldGuard flags as a WorldGuard add-on.
 * 
 * @author Robert Rauh alias RedstoneFuture
 */

package de.redstoneworld.redworldguardflags;

import de.redstoneworld.redworldguardflags.listener.environment.*;
import de.redstoneworld.redworldguardflags.listener.player.*;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public class RedWorldGuardFlags extends JavaPlugin {
	
	public void onEnable() {
		
		registerEvents();
	}
	
	public void onLoad() {
        FlagManager flagManager = new FlagManager(this);
        flagManager.registerWorldGuardFlags();
        
	}

	public void onDisable() {
        
    }

	private void registerEvents() {
        PluginManager pluginMgn = getServer().getPluginManager();
        
        // register Events with Bukkit:
        
        pluginMgn.registerEvents(new BlockDispense(), this);
        pluginMgn.registerEvents(new BlockFade(this), this);
        pluginMgn.registerEvents(new BlockForm(this), this);
        pluginMgn.registerEvents(new CreatureSpawn(this), this);
        pluginMgn.registerEvents(new EntityChangeBlock(this), this);
        pluginMgn.registerEvents(new EntityDeath(this), this);
        pluginMgn.registerEvents(new EntityTargetLivingEntity(this), this);
        pluginMgn.registerEvents(new HangingBreak(this), this);
        pluginMgn.registerEvents(new VehicleEntityCollision(this), this);

        pluginMgn.registerEvents(new BlockBreak(this), this);
        pluginMgn.registerEvents(new BlockPlace(this), this);
        pluginMgn.registerEvents(new EntityDamageByEntity(this), this);
        pluginMgn.registerEvents(new EntityToggleGlide(this), this);
        pluginMgn.registerEvents(new InventoryClick(this), this);
        pluginMgn.registerEvents(new PlayerFish(this), this);
        pluginMgn.registerEvents(new PlayerInteractBlock(this), this);
        pluginMgn.registerEvents(new PlayerInteractEntity(this), this);
        pluginMgn.registerEvents(new PlayerInteractLectern(), this);
        pluginMgn.registerEvents(new PlayerInteractSign(this), this);
        
        
        pluginMgn.registerEvents(new PlayerTrade(), this);
		
	}
		
}
