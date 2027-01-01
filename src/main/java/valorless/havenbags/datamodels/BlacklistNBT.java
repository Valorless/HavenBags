package valorless.havenbags.datamodels;

/**
 * Simple key/value descriptor used for blacklist NBT matching rules.
 */
public class BlacklistNBT {
	/** NBT key to match. */
	public String key;
	/** Expected value for the key. */
	public String value;
	/**
	 * Creates a blacklist NBT rule.
	 *
	 * @param key NBT key
	 * @param value expected value
	 */
	public BlacklistNBT(String key, String value) {
		this.key = key; this.value = value;
	}
}