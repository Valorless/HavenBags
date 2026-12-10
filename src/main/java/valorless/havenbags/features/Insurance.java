package valorless.havenbags.features;

import java.util.HashMap;

import org.bukkit.entity.Player;

import valorless.havenbags.Main;
import valorless.havenbags.hooks.Eco;
import valorless.havenbags.hooks.VaultHook;
import valorless.havenbags.logging.Log;
import valorless.valorlessutils.config.Config;
import valorless.valorlessutils.json.JsonUtils;

/**
 * Manages insurance claim cost progression, cooldowns, and persistence.
 */
public class Insurance {
	/**
	 * Supported insurance cost progression models.
	 */
	public enum InsuranceType {
		/** Increases the next claim cost by adding a fixed value. */
		ADD,
		/** Increases the next claim cost by a percentage multiplier. */
		PERCENT;
		
		/**
		 * Parses a configured insurance type string.
		 *
		 * @param str configured insurance type
		 * @return matching insurance type, or {@link #ADD} when invalid
		 */
		public static InsuranceType fromString(String str) {
			for (InsuranceType type : InsuranceType.values()) {
				if (type.name().equalsIgnoreCase(str)) {
					return type;
				}
			}
			Log.error("Invalid insurance type in config: " + str + ". Valid types are: ADD, PERCENT"
					+ "\nDefaulting to ADD.");
			return ADD; // or throw an exception if you prefer
		}
	}
	
	private final Config data;
	private HashMap<Player, Double> playerInsuranceCosts = new HashMap<>();
	private HashMap<Player, Long> lastClaimTimes = new HashMap<>();
	private final long cooldownMillis;
	private final long resetTimeMillis;
	private final double defaultCost;
	private final double incrementValue;
	
	private static Insurance instance;
	/**
	 * Gets the active insurance manager instance.
	 *
	 * @return active instance, or {@code null} if insurance is not initialized
	 */
	public static Insurance getInstance() {
		return instance;
	}
	
	private final InsuranceType type;
	
	/**
	 * Creates and initializes the insurance manager from configuration.
	 */
	public Insurance () {
		this.data = Main.insurance;
		if(data.getBool("enabled") == false ) {
			type = null;
			cooldownMillis = 0;
			resetTimeMillis = 0;
			defaultCost = 0;
			incrementValue = 0;
			return;
		}
		if(!VaultHook.isHooked()) throw new IllegalStateException("Vault must be hooked to use insurance feature.");
		instance = this;
		this.type = InsuranceType.fromString(data.getString("type"));
		this.defaultCost = data.getDouble("default-cost");
		this.incrementValue = data.getDouble("increment-value");
		this.cooldownMillis = data.getInt("cooldown-seconds") * 1000;
		this.resetTimeMillis = data.getInt("reset-time-seconds") * 1000;
		loadData();
	}
	
	/**
	 * Saves insurance state for the active instance.
	 */
	public static void shutdown() {
		if (instance != null) {
			instance.saveData();
		}
	}
	
	private void loadData() {
		playerInsuranceCosts.clear();
		playerInsuranceCosts = data.hasKey("playerInsuranceCosts") ? JsonUtils.fromJson(data.getString("playerInsuranceCosts")) : new HashMap<>();
		lastClaimTimes.clear();
		lastClaimTimes = data.hasKey("lastClaimTimes") ? JsonUtils.fromJson(data.getString("lastClaimTimes")) : new HashMap<>();
	}
	
	private void saveData() {
		data.set("playerInsuranceCosts", !playerInsuranceCosts.isEmpty() ? JsonUtils.toJson(playerInsuranceCosts) : null);
		data.set("lastClaimTimes", !lastClaimTimes.isEmpty() ? JsonUtils.toJson(lastClaimTimes) : null);
		data.saveConfig();
	}
	
	/**
	 * Gets the current claim cost for a player.
	 *
	 * @param player player to evaluate
	 * @return current claim cost, or default cost when reset conditions are met
	 */
	public double getCurrentInsuranceCost(Player player) {
		if(shouldReset(player)) return defaultCost;
		return playerInsuranceCosts.getOrDefault(player, defaultCost);
	}
	
	/**
	 * Gets the base insurance cost from configuration.
	 *
	 * @return default claim cost
	 */
	public double getDefaultCost() {
		return defaultCost;
	}
	
	/**
	 * Checks whether a player can currently make an insurance claim.
	 *
	 * @param player player to check
	 * @return {@code true} when cooldown has elapsed
	 */
	public boolean canClaim(Player player) {
		long currentTime = System.currentTimeMillis();
		long lastClaimTime = lastClaimTimes.getOrDefault(player, 0L);
		return (currentTime - lastClaimTime) >= cooldownMillis;
	}
	
	/**
	 * Checks whether a player's insurance cost should reset to default.
	 *
	 * @param player player to check
	 * @return {@code true} when reset interval has elapsed
	 */
	public boolean shouldReset(Player player) {
		if(resetTimeMillis <= 0) return false; // Reset disabled
		long currentTime = System.currentTimeMillis();
		long lastClaimTime = lastClaimTimes.getOrDefault(player, 0L);
		return (currentTime - lastClaimTime) >= resetTimeMillis;
	}
	
	/**
	 * Attempts to process an insurance claim for a player.
	 *
	 * @param player player making the claim
	 * @return {@code true} when the claim succeeds and funds are withdrawn
	 */
	public boolean claimInsurance(Player player) {
		double currentCost = getCurrentInsuranceCost(player);
		if(!Eco.canAfford(player.getUniqueId(), currentCost)) return false; // Player cannot afford the insurance cost
		
		double newCost = currentCost;
		switch (type) {
			case ADD:
				newCost += incrementValue;
				break;
			case PERCENT:
				newCost *= (1 + incrementValue);
				break;
		}
		playerInsuranceCosts.put(player, newCost);
		lastClaimTimes.put(player, System.currentTimeMillis());
		
		Eco.takeMoney(player.getUniqueId(), currentCost);
		return true;
	}
	
	/**
	 * Resets a player's insurance cost tracking to the default value.
	 *
	 * @param player player to reset
	 */
	public void resetInsurance(Player player) {
		playerInsuranceCosts.put(player, defaultCost);
		lastClaimTimes.put(player, System.currentTimeMillis());
	}

}
