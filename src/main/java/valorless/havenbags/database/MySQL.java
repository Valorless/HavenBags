package valorless.havenbags.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;

import com.google.gson.JsonObject;
import com.mysql.cj.jdbc.exceptions.PacketTooBigException;

import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.utils.FoodComponentFixer;
import valorless.havenbags.Database;
import valorless.havenbags.Main;
import valorless.valorlessutils.Server;
import valorless.valorlessutils.Server.Version;
import valorless.havenbags.logging.Log;
import valorless.valorlessutils.json.JsonUtils;

/**
 * MySQL-backed persistence provider for bag data.
 */
public class MySQL {
	private MySQL mysql;
	private String host, database, username, password;
	private int port;
	private Connection connection;
	
	private int maxChunkSize = 200;
	/**
	 * Gets the configured maximum chunk size used for batched writes.
	 *
	 * @return maximum chunk size
	 */
	public int getMaxChunkSize() {
		return maxChunkSize;
	}

	private int connectTimeout = 30000;
	private int socketTimeout = 60000;

	/**
	 * Creates and initializes the MySQL provider.
	 */
	public MySQL() {
		init();
	}

	void init() {
		mysql = this;
		host = Main.config.getString("mysql.host");
		port = Main.config.getInt("mysql.port");
		database = Main.config.getString("mysql.name");
		username = Main.config.getString("mysql.user");
		password = Main.config.getString("mysql.password");
		connectTimeout = Main.config.getInt("mysql.connect_timeout") * 1000;
		socketTimeout = Main.config.getInt("mysql.socket_timeout") * 1000;
		maxChunkSize = Main.config.getInt("mysql.max_chunk_size");

		try {
			connect();
			Log.info("Connected to MySQL!");
			createTables();
		} catch (SQLException e) {
			Log.error("Could not connect to MySQL!");
			e.printStackTrace();
			Bukkit.getPluginManager().disablePlugin(Main.plugin);
		}
	}

	// Connect to MySQL
	/**
	 * Opens the MySQL connection if needed.
	 *
	 * @throws SQLException if connection fails
	 */
	public void connect() throws SQLException {
		if (connection != null && !connection.isClosed()) return;
		String url = "jdbc:mysql://" + host + ":" + port + "/" + database +
		        "?useSSL=false&autoReconnect=true&connectTimeout=" + connectTimeout + "&socketTimeout=" + socketTimeout;
		connection = DriverManager.getConnection(url, username, password);
	}

	// Disconnect from MySQL
	/**
	 * Closes the active MySQL connection.
	 *
	 * @throws SQLException if closing fails
	 */
	public void disconnect() throws SQLException {
		if (connection != null && !connection.isClosed()) {
			connection.close();
			Log.info("Disconnected from MySQL!");
		}
	}

	// Get the active connection
	/**
	 * Returns the active JDBC connection.
	 *
	 * @return JDBC connection
	 */
	public Connection getConnection() {
		return connection;
	}

	// Create a table for player data
	private void createTables() {
		try (Connection conn = mysql.connection;
				Statement stmt = conn.createStatement()) {
			stmt.executeUpdate("CREATE TABLE IF NOT EXISTS bags (" +
					"uuid VARCHAR(36) PRIMARY KEY, " +
					"owner VARCHAR(36), " +
					"creator VARCHAR(36), " +
					"size TINYINT, " +
					"texture TEXT, " +
					"custommodeldata INT, " +
					"itemmodel TEXT, " +
					"trusted TEXT, " +
					"auto_pickup TEXT, " +
					"weight DOUBLE, " +
					"weight_max DOUBLE, " +
					"content LONGTEXT, " +
					"open BOOLEAN, " +
					"extra LONGTEXT" +
					")");
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Returns this provider instance.
	 *
	 * @return provider instance
	 */
	public MySQL getDatabase() {
		return mysql;
	}
	
	/**
	 * Splits a list into fixed-size chunks.
	 *
	 * @param list source list
	 * @param chunkSize target chunk size
	 * @param <T> element type
	 * @return chunked view of the list
	 */
	public <T> List<List<T>> chunkify(List<T> list, int chunkSize) {
        if (chunkSize <= 0) chunkSize = maxChunkSize; // Fallback to default if invalid size
        List<List<T>> chunks = new ArrayList<>();
        for (int i = 0; i < list.size(); i += chunkSize) {
            chunks.add(list.subList(i, Math.min(list.size(), i + chunkSize)));
        }
        return chunks;
    }

	/**
	 * Returns all bag UUIDs stored in MySQL.
	 *
	 * @return list of bag UUID strings
	 */
	public List<String> getAllBagUUIDs() {
		List<String> uuids = new ArrayList<>();
		String sql = "SELECT uuid FROM bags";
		
		try {
			if(connection.isClosed()) {
				connect();
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		try (PreparedStatement stmt = connection.prepareStatement(sql);
				ResultSet rs = stmt.executeQuery()) {

			while (rs.next()) {
				uuids.add(rs.getString("uuid"));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return uuids;
	}
	
	/**
	 * Returns all distinct bag owner UUIDs stored in MySQL.
	 *
	 * @return list of owner UUID strings
	 */
	public List<String> getBagOwners() {
        List<String> uuids = new ArrayList<>();
        String sql = "SELECT owner FROM bags";
        
        try {
			if(connection.isClosed()) {
				connect();
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
            	if(!uuids.contains(rs.getString("owner"))) {
            		uuids.add(rs.getString("owner"));
            	}
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return uuids;
    }
    
    /**
     * Returns bag UUIDs belonging to a specific owner.
     *
     * @param uuid owner UUID string
     * @return list of bag UUID strings
     */
    public List<String> getPlayerBags(String uuid) {
        List<String> owners = new ArrayList<>();
        String sql = "SELECT uuid FROM bags WHERE owner = ?;";
        
        try {
			if(connection.isClosed()) {
				connect();
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid); // Set UUID parameter

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    owners.add(rs.getString("uuid"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return owners;
    }

	/**
	 * Saves one bag row to MySQL (insert or update).
	 *
	 * @param data bag data to persist
	 */
	public void saveBag(Bag data) {
		Log.debug("[MYSQL] " + "Attempting to write bag " + data.getOwner() + "/" + data.getUuid() + " onto database");
		String sql = "INSERT INTO bags (uuid, owner, creator, size, texture, custommodeldata, " +
				"itemmodel, trusted, auto_pickup, weight, weight_max, content, open, extra) " +
				"VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
				"ON DUPLICATE KEY UPDATE owner=?, creator=?, size=?, texture=?, " +
				"custommodeldata=?, itemmodel=?, trusted=?, auto_pickup=?, weight=?, " +
				"weight_max=?, content=?, open=?, extra=?";

		try {
			if(connection == null || connection.isClosed()) {
				connect();
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
		try (PreparedStatement stmt = connection.prepareStatement(sql)) {

			stmt.setString(1, data.getUuid());
    		stmt.setString(2, data.getOwner());
    		stmt.setString(3, data.getCreator());
    		stmt.setInt(4, data.getSize());
    		stmt.setString(5, data.getTexture());
    		stmt.setInt(6, data.getModeldata());
    		stmt.setString(7, data.getItemmodel());
    		stmt.setString(8, JsonUtils.toJson(data.getTrusted()));
    		stmt.setString(9, data.getAutopickup());
    		stmt.setDouble(10, data.getWeight());
    		stmt.setDouble(11, data.getWeightMax());
    		stmt.setString(12, JsonUtils.toJson(data.getContent()));
    		stmt.setBoolean(13, data.isOpen());
    		stmt.setString(14, "null");

    		// Update values for conflict resolution
    		stmt.setString(15, data.getOwner());
    		stmt.setString(16, data.getCreator());
    		stmt.setInt(17, data.getSize());
    		stmt.setString(18, data.getTexture());
    		stmt.setInt(19, data.getModeldata());
    		stmt.setString(20, data.getItemmodel());
    		stmt.setString(21, JsonUtils.toJson(data.getTrusted()));
    		stmt.setString(22, data.getAutopickup());
    		stmt.setDouble(23, data.getWeight());
    		stmt.setDouble(24, data.getWeightMax());
    		stmt.setString(25, JsonUtils.toJson(data.getContent()));
    		stmt.setBoolean(26, data.isOpen());
    		stmt.setString(27, DatabaseUtils.extra(data));

			stmt.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Saves multiple bags in a single batched SQL statement.
	 *
	 * @param bags bags to persist
	 */
	@SuppressWarnings("unused")
	public void saveBags(List<Bag> bags) {
	    String sql = "INSERT INTO bags (uuid, owner, creator, size, texture, custommodeldata, " +
	                 "itemmodel, trusted, auto_pickup, weight, weight_max, content, open, extra) VALUES ";

	    try {
			if(connection == null || connection.isClosed() || !connection.isValid(connectTimeout)) {
				connect();
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	    
	    List<String> values = new ArrayList<>();
	    for (Bag bag : bags) {
	        values.add("(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
	    }

	    sql += String.join(", ", values) +
	            " ON DUPLICATE KEY UPDATE " +
	            "owner = VALUES(owner), " +
	            "creator = VALUES(creator), " +
	            "size = VALUES(size), " +
	            "texture = VALUES(texture), " +
	            "custommodeldata = VALUES(custommodeldata), " +
	            "itemmodel = VALUES(itemmodel), " +
	            "trusted = VALUES(trusted), " +
	            "auto_pickup = VALUES(auto_pickup), " +
	            "weight = VALUES(weight), " +
	            "weight_max = VALUES(weight_max), " +
	            "content = VALUES(content), " +
        		"open = VALUES(open), " +
        		"extra = VALUES(extra)";

	    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
	        int index = 1;
	        for (Bag bag : bags) {
	            stmt.setString(index++, bag.getUuid());
	            stmt.setString(index++, bag.getOwner());
	            stmt.setString(index++, bag.getCreator());
	            stmt.setInt(index++, bag.getSize());
	            stmt.setString(index++, bag.getTexture());
	            stmt.setInt(index++, bag.getModeldata());
	            stmt.setString(index++, bag.getItemmodel());
	            stmt.setString(index++, JsonUtils.toJson(bag.getTrusted()));
	            stmt.setString(index++, bag.getAutopickup());
	            stmt.setDouble(index++, bag.getWeight());
	            stmt.setDouble(index++, bag.getWeightMax());
	            stmt.setString(index++, JsonUtils.toJson(bag.getContent()));
	            stmt.setBoolean(index++, false); //isOpen()
	            stmt.setString(index++, DatabaseUtils.extra(bag));
	        }
	        stmt.executeUpdate();
	    } catch (PacketTooBigException e) {
	    	Log.error("Failed to save bags: PacketTooBigException. Too much data is being sent at once, consider lowering the 'mysql.max_chunk_size' in config.yml.");
	    	e.printStackTrace();
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}

	/**
	 * Loads one bag from MySQL by UUID.
	 *
	 * @param uuid bag UUID string
	 * @return loaded bag, or {@code null}
	 */
	public Bag loadBag(String uuid) {
		Log.debug("[MYSQL] " + "Attempting to load bag "  + uuid + ".");
		String sql = "SELECT * FROM bags WHERE uuid = ?";

		try {
			if(connection == null || connection.isClosed()) {
				connect();
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
		try (PreparedStatement stmt = connection.prepareStatement(sql)) {

			stmt.setString(1, uuid);
			ResultSet rs = stmt.executeQuery();

			if (rs.next()) {
				Bag data = new Bag(
	                    rs.getString("uuid"),
	                    rs.getString("owner")
	                );
	                data.setCreator(rs.getString("creator"));
	                data.setSize(rs.getInt("size"));
	                data.setTexture(rs.getString("texture"));
	                data.setModeldata(rs.getInt("custommodeldata"));
	                data.setItemmodel(rs.getString("itemmodel"));
	                data.setTrusted(JsonUtils.fromJson(rs.getString("trusted")));
	                data.setAutopickup(rs.getString("auto_pickup"));
	                data.setWeight(rs.getDouble("weight"));
	                data.setWeightMax(rs.getDouble("weight_max"));
	                data.setContent(DatabaseUtils.loadContent(rs.getString("content"), data.getUuid()));
	                data.setOpen(rs.getBoolean("open"));
	                
	                DatabaseUtils.applyExtra(data, rs.getString("extra"));
	                
	                return data;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}
	
	/**
	 * Loads all bags from MySQL.
	 *
	 * @return map of bag UUID to bag data
	 */
	public HashMap<UUID, Bag> loadAllBags() {
		HashMap<UUID, Bag> bags = new HashMap<>();
	    String sql = "SELECT * FROM bags";
	    
	    try {
			if(connection == null || connection.isClosed()) {
				connect();
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

	    try (PreparedStatement stmt = connection.prepareStatement(sql);
	         ResultSet rs = stmt.executeQuery()) {

	        while (rs.next()) {
	        	String uuid = rs.getString("uuid");
	        	Bag data = new Bag(
	                    uuid,
	                    rs.getString("owner")
	                );
	                data.setCreator(rs.getString("creator"));
	                data.setSize(rs.getInt("size"));
	                data.setTexture(rs.getString("texture"));
	                data.setModeldata(rs.getInt("custommodeldata"));
	                data.setItemmodel(rs.getString("itemmodel"));
	                data.setTrusted(JsonUtils.fromJson(rs.getString("trusted")));
	                data.setAutopickup(rs.getString("auto_pickup"));
	                data.setWeight(rs.getDouble("weight"));
	                data.setWeightMax(rs.getDouble("weight_max"));
	                data.setContent(DatabaseUtils.loadContent(rs.getString("content"), data.getUuid()));
	                data.setOpen(rs.getBoolean("open"));
	                
	                DatabaseUtils.applyExtra(data, rs.getString("extra"));
	                
	                bags.put(UUID.fromString(uuid), data);
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return bags;
	}
	
	/**
	 * Deletes a bag row from MySQL by UUID.
	 *
	 * @param uuid bag UUID string
	 */
	public void deleteBag(String uuid) {
	    String sql = "DELETE FROM bags WHERE uuid = ?";

	    try {
			if(connection == null || connection.isClosed()) {
				connect();
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	    
	    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
	        stmt.setString(1, uuid);
	        stmt.executeUpdate();
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}
}
