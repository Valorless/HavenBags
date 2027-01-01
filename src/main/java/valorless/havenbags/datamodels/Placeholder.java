package valorless.havenbags.datamodels;

/**
 * Simple key/value placeholder pair used in text replacements.
 */
public class Placeholder {
	String key;
	String value;
	
	/**
	 * Creates a placeholder pair.
	 *
	 * @param key placeholder token
	 * @param value replacement value
	 */
	public Placeholder(String key, Object value) {
		this.key = key;
		this.value = String.valueOf(value);
	}

	/**
	 * Returns the placeholder token key.
	 *
	 * @return placeholder key
	 */
	public String getKey() {
		return key;
	}

	/**
	 * Returns the placeholder replacement value.
	 *
	 * @return placeholder value
	 */
	public String getValue() {
		return value;
	}

}
