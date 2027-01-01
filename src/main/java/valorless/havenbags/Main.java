package valorless.havenbags;

import org.bukkit.command.CommandExecutor;
import org.bukkit.command.TabCompleter;
import org.bukkit.event.HandlerList;
import org.bukkit.scheduler.BukkitTask;
import valorless.havenbags.annotations.DoNotCall;
import valorless.havenbags.commands.CommandListener;
import valorless.havenbags.configconversion.*;
import valorless.havenbags.database.*;
import valorless.havenbags.features.*;
import valorless.havenbags.features.bag.*;
import valorless.havenbags.gui.FeaturesGUI;
import valorless.havenbags.gui.FoodGUI;
import valorless.havenbags.gui.UpgradeGUI;
import valorless.havenbags.gui.VoidGUI;
import valorless.havenbags.hooks.*;
import valorless.havenbags.prevention.*;
import valorless.havenbags.utils.NoteBlockUtils;
import valorless.havenbags.utils.UpdateChecker;
import valorless.valorlessutils.Metrics;
import valorless.valorlessutils.Server;
import valorless.valorlessutils.Standalone;
import valorless.havenbags.logging.Log;
import valorless.havenbags.config.Config;
import valorless.valorlessutils.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import javax.annotation.Nullable;
import java.util.*;

/**
 * Main plugin bootstrap and runtime utility entry point for HavenBags.
 */
public final class Main extends JavaPlugin implements Listener {
	private static boolean shutdown = false;
	private static Boolean standalone = false;

	/** Active plugin instance. */
	public static JavaPlugin plugin;
	/** Primary plugin configuration. */
	public static Config config;
	//public static Config timeTable;
	/** Weight configuration map. */
	public static Config weight;
	/** Item blacklist configuration. */
	public static Config blacklist;
	/** Integration/plugin feature configuration. */
	public static Config plugins;
	/** Texture/material preset configuration. */
	public static Config textures;
	/** Bag effects configuration. */
	public static Config effects;
	/** Insurance feature configuration. */
	public static Config insurance;
	public static Config eventCommands;
	static PlaceholderAPI papi;
	Boolean uptodate = true;
	int newupdate = 9999999;
	String newVersion = null;
	/** Shared translator used for plugin text localization. */
	public static Translator translator;
	
	/** Root command aliases handled by the plugin. */
	public String[] commands = { "havenbags", "bags", "bag" };
	
	/**
	 * Performs early plugin initialization before enable.
	 */
	public void onLoad() {
		plugin = this;
		standalone = PluginConfig.isStandalone();

		if(standalone){
			standalone = true;
			Standalone.onLoad(this);
			Log.info("Detected server version: " + Server.resolveVersion());
		}else {
			// Check if a correct version of ValorlessUtils is in use, otherwise don't run the rest of the code.
			if (!valorlessUtils()) return;
		}


		validateConfigs();
	}

	private void validateConfigs() {
		config = new Config("config.yml").checkValidity(List.of(
				"custom-data.9.example",
				"custom-data.9.example2",
				"custom-data.18.example"
		));
		Lang.lang = new Config("lang.yml").checkValidity();
		AutoPickup.filter = new Config("filtering.yml"); // no validation
		Crafting.config = new Config("recipes.yml"); // no validation
		weight = new Config("weight.yml").checkValidity();
		blacklist = new Config("blacklist.yml").checkValidity();
		plugins = new Config("plugins.yml").checkValidity();
		textures = new Config("textures.yml"); // no validation
		effects = new Config("effects.yml"); // no validation
		insurance = new Config("insurance.yml").checkValidity();
		eventCommands = new Config("event-commands.yml");

		//old validation
		ConfigValidation.validate();
	}
	
	boolean valorlessUtils() {
		Log.debug("Checking ValorlessUtils");
		int requiresBuild = 393; // The build number of ValorlessUtils that is required for HavenBags to run.
		if(Bukkit.getPluginManager().getPlugin("ValorlessUtils") == null){
			scheduleSyncDelayedTask(() -> {
				Log.error("HavenBags requires ValorlessUtils but couldnt find it.");
				Log.error("https://www.spigotmc.org/resources/valorlessutils.109586/");
				Bukkit.getPluginManager().disablePlugin(plugin);
			}, 10);
			return false;

		}
		
		String ver = Bukkit.getPluginManager().getPlugin("ValorlessUtils").getDescription().getVersion();
		String[] split = ver.split("[.]");
		int major = Integer.parseInt(split[0]);
		int minor = Integer.parseInt(split[1]);
		int hotfix = Integer.parseInt(split[2]);
		int build = Integer.parseInt(split[3]);
		
		if(build < requiresBuild) {
			scheduleSyncDelayedTask(() -> {
				Log.error(String.format("HavenBags requires ValorlessUtils build %s or newer, found %s. (%s)", requiresBuild, build, ver));
				Log.error("https://www.spigotmc.org/resources/valorlessutils.109586/");
				Bukkit.getPluginManager().disablePlugin(plugin);
    		}, 10);
			return false;
		}
		else return true;
	}
	
	/**
	 * Enables the plugin and initializes integrations, systems, and listeners.
	 */
	@Override
    public void onEnable() {
		if(standalone) {
			Standalone.onEnable(this);
		}

		Log.debug("HavenBags Debugging Enabled!");
		Log.debug(Bukkit.getVersion());
		Log.debug(Bukkit.getBukkitVersion());
		
		registerSoftCrash();

		VaultHook.hook();
		if(PlaceholderAPIHook.hook()) {
			papi = new PlaceholderAPI();
			papi.register();
		}
		new NexoHook();
		new OraxenHook();
		CraftEngineHook.Hook();
		ItemsAdderHook.Hook();
		PvPManagerHook.hook();
		//if(ProtocolLibHook.hook()) {
		//	WeightTooltipProtocollib.registerTooltipListener(this);
		//}

		EssentialsHook.hook();
		try {
			new Insurance(); // Initialize insurance system if enabled in config. Requires Vault to be hooked.
		} catch (Exception e) {
			Log.error("Failed to initialize insurance system: " + e.getMessage());
		}
		
		//OraxenHook.Hook();
		
		Log.debug("[Main] " + System.currentTimeMillis() / 1000L);
		
		translator = new Translator();
		
		validateSizeTextures();
		
		// Config-Version checks
		CV2_BagConversion.check(config); // Config 1 -> 2
		//TimeTableConversion.check(); Would've been Config 2 -> 3
		try {
			CV4_DataConversion.check(config);// Config 3 -> 4
		} catch (InvalidConfigurationException e) {} 
		CV5_TokenConfigConversion.check(config); // Config 4 -> 5
		CV6_ConfigRestructure.check(config); // Config 5 -> 6
		CV7_ConfigRestructure.check(config); // Config 6 -> 7
		CV8_ConfigRestructure.check(config); // Config 7 -> 8

		CustomData.init();
		BagHealth.init();
		Database.init();
		AutoPickup.initiate();
		CustomBags.init();
		EtherealBags.init();
		BagWeight.init();

		registerListeners();
		registerCommands(commands, new CommandListener(), new TabCompletion());

		checkUpdates();
		
		// All you have to do is adding the following two lines in your onEnable method.
        // You can find the plugin ids of your plugins on the page https://bstats.org/what-is-my-plugin-id
        int pluginId = 18791; // <-- Replace with the id of your plugin!
        Metrics metrics = new Metrics(this, pluginId);

        // Optional: Add custom charts
        metrics.addCustomChart(new Metrics.SimplePie("language", () -> config.getString("language")));

		runTaskLater(Eco::init, 20L);
	}

	/**
	 * Performs orderly shutdown and persistence of runtime data.
	 */
	@Override
    public void onDisable() {
    	shutdown = true;
    	closeBags(); // Close all open bags to prevent duping and other issues.

		//Unused but kept for the future.
		BackBag.tracking.forEach((player, backBag) -> backBag.despawn());
		cancelTask(BackBag.cleantask);
		//

    	Database.saveData(true); // Save all bag data on shutdown. The "true" parameter marks this as a shutdown save.
    	Database.shutdown(); // Close all database connections.
    	Crafting.removeRecipes();
    	BagEffects.shutdown(); // Stop the bag effects tasks.
    	UpgradeGUI.OpenGUIs.closeAll(); // Close all open upgrade GUIs.
    	SkinCache.shutdown(); // Save skin cache.
    	EtherealBags.shutdown(); // Close and save ethereal bags.
    	Insurance.shutdown(); // Save insurance data.
		FeaturesGUI.OpenGUIs.closeAll(); // Close all open features GUIs.
		VoidGUI.OpenGUIs.closeAll(); // Close all open void GUIs.
		FoodGUI.OpenGUIs.closeAll(); // Close all open food GUIs.

		listeners.forEach(HandlerList::unregisterAll);
		HandlerList.unregisterAll(plugin);
    }

	/**
	 * Reloads the plugin configuration and runtime data.
	 *
	 * @param forced if true, forces a full database reload; otherwise, performs a standard reload
	 */
	@DoNotCall("Meant to be called by HavenBags itself. IF you must run it, never use forced; always false.")
	public static void onReload(boolean forced) {
		Main.closeBags();
		Main.config.reload();
		Lang.lang.reload();
		Main.blacklist.reload();
		Main.plugins.reload();

		if(forced) Database.forceReload();
		else Database.reload();

		Crafting.config.reload();
		Crafting.removeRecipes();
		Crafting.PrepareRecipes();
		AutoPickup.filter.reload();
		AutoPickup.initiate();
		Main.weight.reload();
		BagWeight.reload();
		Encumbering.reload();
		CustomBags.file.reload();
		CustomBags.init();
		Main.textures.reload();
		CustomData.reload();
		BagHealth.reload();
		Quiver.reload();

		Main.translator = new Translator();
	}
	
	/**
	 * Best-effort cleanup path used by crash shutdown hook.
	 */
	public void onCrashDisable() {
    	shutdown = true;
    	closeBags();

		//Unused but kept for the future.
		BackBag.tracking.forEach((player, backBag) -> backBag.despawn());
		cancelTask(BackBag.cleantask);
		//

    	Database.saveData(true);
    	Crafting.removeRecipes();
    	BagEffects.shutdown();
    	UpgradeGUI.OpenGUIs.closeAll();
		VoidGUI.OpenGUIs.closeAll();
		FoodGUI.OpenGUIs.closeAll();
    	SkinCache.shutdown();
    	EtherealBags.shutdown();
    	Insurance.shutdown();
	}
    
	/**
	 * Closes every currently open bag GUI.
	 */
    public static void closeBags() {
		Log.info("Closing all open bags.");
		Database.getOpenBags().forEach(bag -> bag.getGui().close(true));
    }

	void checkUpdates(){
		if(config.getBool("check-updates") == true) {
			Log.info("Checking for updates..");
			new UpdateChecker(this, 110420).getVersion(version -> {
				newVersion = version;
				String update = version.replace(".", "");
				newupdate = Integer.parseInt(update);
				String current = getDescription().getVersion().replace(".", "").replace("-depend", "");
				int v = Integer.parseInt(current);

				if (v < newupdate) {
					Log.warning(String.format("An update has been found! (v%s, you are on v%s) \n", version, getDescription().getVersion()) +
							"This could be bug fixes or additional features.\n" +
							"Please update HavenBags at https://www.spigotmc.org/resources/110420/");

					uptodate = false;
				}
				else Log.info("Up to date.");
			});
		}
	}
    
	void registerListeners() {
		EventListener.init();
    	PlacementBlocker.init();
		BagDamagePrevention.init();
		BagListener.init();
		CloneListener.init();
		InventoryListener.init();
		PickupPrevention.init();
		CraftPrevention.init();
		EquipPrevention.init();
		Crafting.init();
		AutoPickup.init();
		Encumbering.init();
		//BagUpgrade.init();
		//BagSkin.init();
		MinepacksBagRestore.init();
		EpicBackpacksBagRestore.init();
		Quiver.init();
		BagCarryLimit.init();
		Soulbound.init();
		InventoryLock.init();
		//BackBag.init(); needs a lil work
		Magnet.init();
		Refill.init();
		BundlePrevention.init();
		BagEffects.init();
		BagCache.Observer.init();
		SkinCache.init();
		AutoEat.init();

		registerListener(this);
		registerListener(new NoteBlockUtils());
    }

	/**
	 * Notifies players with the appropriate permissions about available updates.
	 *
	 * @param e player join event
	 */
	@EventHandler
	public void updateNotification(PlayerJoinEvent e) {
		scheduleSyncDelayedTask(() -> {
			if (config.getBool("check-updates") && e.getPlayer().isOp() && !uptodate) {
				e.getPlayer().sendMessage(Lang.parse(
						String.format("&7[&aHaven&bBags&7] &fAn update has been found.\n" +
										"Please download version&a %s, &fyou are on version&a %s!",
								newVersion, getDescription().getVersion())
				));
			}
		}, 5L);
		
	}
    
    /*void TimeTable() {
    	if(config.GetInt("config-version") < 3) {
    		Log.Warning(plugin, "Old configuration found, updating time table!");
    		config.Set("config-version", 3);
    		config.SaveConfig();
    		
    		File directory = new File(String.format("%s/bags", plugin.getDataFolder()));
    		String[] directories = directory.list(new FilenameFilter() {
    		  @Override
    		  public boolean accept(File current, String name) {
    		    return new File(current, name).isDirectory();
    		  }
    		});
			
			for(String folder : directories) {
				try {
					File file = new File(String.format("%s/bags/%s", plugin.getDataFolder(), folder));
					String[] files = file.list();
					for(String f : files) {
						try {
							f = f.replace(".json", "");
							timeTable.Set(folder + "/" + f, System.currentTimeMillis() / 1000L);
						} catch(Exception e) {
							Log.Error(plugin, String.format("Failed to add %s", String.format("/bags/%s/%s", folder, f)));
						}
					}
				} catch(Exception e) {
					Log.Error(plugin, String.format("Failed to add %s", String.format("/bags/%s", folder)));
					e.printStackTrace();
				}
			}
			timeTable.SaveConfig();
    	}
    }*/
    
    void validateSizeTextures() {
    	if(config.getBool("bag-textures.enabled")) {
    		boolean c = false;
    		for(int s = 9; s <= 54; s += 9) {
    			if(Utils.IsStringNullOrEmpty(Main.config.getString("bag-textures.size-" + s))){
    				config.set("bag-textures.size-" + s, config.getString("bag.texture"));
    				c = true;
    			}
			}
    		for(int s = 9; s <= 54; s += 9) {
    			if(Utils.IsStringNullOrEmpty(Main.config.getString("bag-textures.size-ownerless-" + s))){
    				config.set("bag-textures.size-ownerless-" + s, config.getString("bag.texture"));
    				c = true;
    			}
			}
    		
    		if(c) config.saveConfig();
    	}
    }
    
    void registerSoftCrash() {
    	Log.debug("Registering shutdown hook for crash detection.");
    	try {
    		Runtime.getRuntime().addShutdownHook(
    				new Thread(() -> {
						if(shutdown) return;
    					Log.error("Detected possible crash. Attempting to save data, close bags properly and shutting down.");
    					onCrashDisable(); // Attempt to run the onDisable method to save data and close bags properly. This won't work on hard crashes, but should work on soft crashes.
    					Bukkit.getServer().getPluginManager().disablePlugin(this); // Disable the plugin to prevent further issues. Again, this won't work on hard crashes.
    				}, "HavenBags-Shutdown-Hook")
    		);
    		Log.debug("Registered shutdown hook for crash detection.");
        } catch (Exception e) {
        	Log.error("Failed to register shutdown hook for crash detection. Data may not be saved properly on crashes.");
        }
    }

	/**
	 * Returns whether the plugin is running in standalone mode.
	 *
	 * <p>Standalone mode is determined by checking if the plugin version string
	 * contains the suffix "-standalone". This indicates that the plugin is running
	 * without ValorlessUtils.</p>
	 *
	 * @return true if the plugin is running in standalone mode, false otherwise
	 */
	public static boolean isStandalone(){
		return standalone;
	}

	/** Map of scheduled task timers, keyed by their Bukkit task ID, for management and cancellation. */
	private final static HashMap<Integer, BukkitTask> timerTasks = new HashMap<>();

	/** List of all registered event listeners for cleanup on plugin disable. */
	static List<Listener> listeners = new ArrayList<>();

	/**
	 * Registers command executors and optional tab completers for a collection of command names.
	 * <p>
	 * Each command must already be declared in {@code plugin.yml}. If a {@link TabCompleter}
	 * is provided, the first element in the varargs array is used.
	 * </p>
	 *
	 * @param commands      the command names to register
	 * @param listener      the executor that handles all listed commands
	 * @param tabCompleter  optional tab completer (first element used if present)
	 */
	public static void registerCommands(Collection<String> commands, CommandExecutor listener, @Nullable TabCompleter... tabCompleter) {
		commands.forEach(command -> {
			Log.debug("Registering command: " + command);
			plugin.getCommand(command).setExecutor(listener);
			if (tabCompleter != null && tabCompleter.length > 0) {
				plugin.getCommand(command).setTabCompleter(Arrays.stream(tabCompleter).findFirst().get());
			}
		});
	}


	/**
	 * Convenience overload of {@link #registerCommands(Collection, CommandExecutor, TabCompleter...)}
	 * that accepts a {@code String[]} instead of a {@link Collection}.
	 *
	 * @param command       the command names to register
	 * @param listener      the executor that handles all listed commands
	 * @param tabCompleter  optional tab completer (first element used if present)
	 */
	public static void registerCommands(String[] command, CommandExecutor listener, @Nullable TabCompleter... tabCompleter) {
		registerCommands(List.of(command), listener, tabCompleter);
	}

	/**
	 * Registers an event listener under the Ravencrest plugin instance.
	 *
	 * @param listener the listener to register
	 */
	public static void registerListener(Listener listener) {
		Bukkit.getPluginManager().registerEvents(listener, plugin);
		listeners.add(listener);
	}

	/**
	 * Unregisters an event listener from the Ravencrest plugin instance.
	 *
	 * @param listener the listener to unregister
	 */
	public static void unregisterListener(Listener listener) {
		HandlerList.unregisterAll(listener);
		listeners.remove(listener);
	}

	/**
	 * Gets the absolute path to the main world directory.
	 * <p>
	 * This method retrieves the name of the first loaded world and constructs
	 * the path to its directory relative to the plugin's data folder. It handles
	 * both Unix and Windows file separators.
	 * </p>
	 *
	 * @return the absolute path to the main world directory
	 */
	public static String getMainWorldPath() {
		String world = Bukkit.getWorlds().getFirst().getName();
		// /home/container in typical Linux hostings
		String path = plugin.getDataFolder().getAbsolutePath().replace("/plugins/HavenBags", "")
				.replace("\\plugins\\HavenBags", "");
		return String.format("%s/%s", path, world);
	}

	/**
	 * Gets the absolute path to the plugins directory.
	 * <p>
	 * This method constructs the path to the plugins directory relative to the
	 * plugin's data folder. It handles both Unix and Windows file separators.
	 * </p>
	 *
	 * @return the absolute path to the plugins directory
	 */
	public static String getPluginsPath() {
		// /home/container in typical Linux hostings
		return plugin.getDataFolder().getAbsolutePath().replace("/HavenBags", "")
				.replace("\\HavenBags", "");
	}

	/**
	 * Schedules a synchronous task to run on the main server thread.
	 *
	 * @param task the task to run
	 * @return the scheduled BukkitTask, or null if scheduling failed
	 */
	public static BukkitTask runTask(Runnable task) {
		try {
			return Bukkit.getScheduler().runTask(plugin, task);
		} catch (Exception e) {
			Log.error( "Failed to run task: " + e.getMessage());
			return null;
		}
	}

	/**
	 * Schedules a synchronous task to run after a specified delay.
	 *
	 * @param task  the task to run
	 * @param delay the delay in ticks before the task is executed
	 * @return the scheduled BukkitTask, or null if scheduling failed
	 */
	public static BukkitTask runTaskLater(Runnable task,  long delay) {
		try {
			return Bukkit.getScheduler().runTaskLater(plugin, task, delay);
		} catch (Exception e) {
			Log.error( "Failed to run task later: " + e.getMessage());
			return null;
		}
	}

	/**
	 * Schedules a synchronous repeating task to run at a fixed interval.
	 *
	 * @param task     the task to run
	 * @param delay    the initial delay in ticks before the task is first executed
	 * @param interval the interval in ticks between subsequent executions of the task
	 * @return the scheduled BukkitTask, or null if scheduling failed
	 */
	public static BukkitTask runTaskTimer(Runnable task, long delay, long interval) {
		try {
			BukkitTask t = Bukkit.getScheduler().runTaskTimer(plugin, task, delay, interval);
			timerTasks.put(t.getTaskId(), t);
			return t;
		} catch (Exception e) {
			Log.error( "Failed to run task later: " + e.getMessage());
			return null;
		}
	}

	/**
	 * Schedules an asynchronous task to run on a separate thread.
	 *
	 * @param task the task to run
	 * @return the scheduled BukkitTask, or null if scheduling failed
	 */
	public static BukkitTask runAsyncTask(Runnable task) {
		try {
			return Bukkit.getScheduler().runTaskAsynchronously(plugin, task);
		} catch (Exception e) {
			Log.error( "Failed to run async task: " + e.getMessage());
			return null;
		}
	}

	/**
	 * Schedules an asynchronous task to run after a specified delay.
	 *
	 * @param task  the task to run
	 * @param delay the delay in ticks before the task is executed
	 * @return the scheduled BukkitTask, or null if scheduling failed
	 */
	public static BukkitTask runAsyncTaskLater(Runnable task,  long delay) {
		try {
			return Bukkit.getScheduler().runTaskLaterAsynchronously(plugin, task, delay);
		} catch (Exception e) {
			Log.error( "Failed to run async task later: " + e.getMessage());
			return null;
		}
	}

	/**
	 * Schedules an asynchronous repeating task to run at a fixed interval.
	 *
	 * @param task     the task to run
	 * @param delay    the initial delay in ticks before the task is first executed
	 * @param interval the interval in ticks between subsequent executions of the task
	 * @return the scheduled BukkitTask, or null if scheduling failed
	 */
	public static BukkitTask runAsyncTaskTimer(Runnable task, long delay, long interval) {
		try {
			BukkitTask t = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, task, delay, interval);
			timerTasks.put(t.getTaskId(), t);
			return t;
		} catch (Exception e) {
			Log.error( "Failed to run async task later: " + e.getMessage());
			return null;
		}
	}

	/**
	 * Schedules a synchronous delayed task to run after a specified delay.
	 *
	 * @param task  the task to run
	 * @param delay the delay in ticks before the task is executed
	 * @return the task ID of the scheduled task, or -1 if scheduling failed
	 */
	public static int scheduleSyncDelayedTask(Runnable task, long delay) {
		try {
			return Bukkit.getScheduler().scheduleSyncDelayedTask(plugin, task, delay);
		} catch (Exception e) {
			Log.error( "Failed to schedule sync delayed task: " + e.getMessage());
			return -1;
		}
	}

	/**
	 * Cancels a scheduled task timer by its task ID.
	 *
	 * @param taskId the ID of the task to cancel
	 * @return 1 if the task was successfully cancelled, 0 if the task was not found, -1 if an error occurred
	 */
	public static int cancelTaskTimer(Integer taskId){
		if(timerTasks.containsKey(taskId)){
			try {
				timerTasks.get(taskId).cancel();
				timerTasks.remove(taskId);
				return 1;
			} catch (Exception e) {
				Log.error( "Failed to cancel task timer: " + e.getMessage());
				return -1;
			}
		}
		return 0;
	}

	/**
	 * Cancels a scheduled task timer by its BukkitTask instance.
	 *
	 * @param task the BukkitTask instance to cancel
	 * @return 1 if the task was successfully cancelled, 0 if the task was not found, -1 if an error occurred
	 */
	public static int cancelTaskTimer(BukkitTask task){
		if(timerTasks.containsValue(task)){
			try {
				timerTasks.values().forEach(t -> {
					if(t.equals(task)){
						t.cancel();
						timerTasks.remove(t.getTaskId());
					}
				});
				return 1;
			} catch (Exception e) {
				Log.error( "Failed to cancel task timer: " + e.getMessage());
				return -1;
			}
		}
		return 0;
	}

	/**
	 * Cancels a scheduled BukkitTask.
	 *
	 * @param task the BukkitTask instance to cancel
	 * @return true if the task was successfully cancelled, false if the task was null or an error occurred
	 */
	public static boolean cancelTask(BukkitTask task){
		if(task != null){
			try {
				task.cancel();
			} catch (Exception e) {
				Log.error( "Failed to cancel task: " + e.getMessage());
				return false;
			}
			return true;
		}else return false;
	}

	/**
	 * Checks if a task with the given task ID is currently pending in the scheduler.
	 *
	 * @param taskId the ID of the task to check
	 * @return true if the task is pending, false otherwise
	 */
	public static boolean isTaskPending(Integer taskId){
		return Bukkit.getScheduler().getPendingTasks().stream().anyMatch(t -> t.getTaskId() == taskId);
	}

	/**
	 * Retrieves a pending task by its task ID.
	 *
	 * @param taskId the ID of the task to retrieve
	 * @return the BukkitTask instance if found, or null if not found
	 */
	public static BukkitTask getTask(Integer taskId){
		return Bukkit.getScheduler().getPendingTasks().stream().filter(t -> t.getTaskId() == taskId).findFirst().orElse(null);
	}
}
