package valorless.havenbags.enums;

/**
 * Supported persistence backends for HavenBags.
 */
public enum DatabaseType {

	/** YAML files on disk. */
	FILES,
	/** MySQL database with batched saves. */
	MYSQL,
	/** SQLite database file. */
	SQLITE,
	/** MySQL database with immediate per-bag saves. */
	MYSQLPLUS;

	/**
	 * Resolves a database type from text.
	 *
	 * @param type backend name
	 * @return matching database type
	 */
	public static DatabaseType get(String type) {
        return switch (type.toUpperCase()) {
            case "FILES" -> FILES;
            case "MYSQL" -> MYSQL;
            case "MYSQLPLUS" -> MYSQLPLUS;
            case "SQLITE" -> SQLITE;
            default -> throw new IllegalArgumentException("Cannot resolve Database type: " + type);
        };
    }
}
