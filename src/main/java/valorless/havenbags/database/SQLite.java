package valorless.havenbags.database;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import valorless.havenbags.Main;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.logging.Log;
import valorless.valorlessutils.json.JsonUtils;

/**
 * SQLite-backed persistence provider for bag data.
 */
public class SQLite {
    @SuppressWarnings("unused")
	private SQLite database;
    private Connection connection;
    private final String databaseName = "database.db";

    /**
     * Creates and initializes the SQLite provider.
     */
    public SQLite() {
    	init();
    }
    
    /**
     * Initializes the provider and ensures schema exists.
     */
    public void init() {
        database = this;
        try {
            connect();
			Log.info("Connected to SQLite!");
            setupTables();
        } catch (SQLException e) {
			Log.error("Could not connect to SQLite!");
            e.printStackTrace();
        }
    }

    /**
     * Opens the SQLite connection if needed.
     *
     * @throws SQLException if connection fails
     */
    public void connect() throws SQLException {
        if (connection != null && !connection.isClosed()) return;

        File dbFile = new File(Main.plugin.getDataFolder(), databaseName);
        String url = "jdbc:sqlite:" + dbFile.getAbsolutePath();

        connection = DriverManager.getConnection(url);
        //Log.Info(Main.plugin, "SQLite connected: " + dbFile.getAbsolutePath());
    }

    /**
     * Returns the active JDBC connection.
     *
     * @return JDBC connection
     */
    public Connection getConnection() {
        return connection;
    }

    /**
     * Closes the active SQLite connection.
     *
     * @throws SQLException if close fails
     */
    public void close() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
            Log.info("Disconnected from SQLite!");
        }
    }

    private void setupTables() {
    	try (Connection conn = connection) {

    		conn.createStatement().executeUpdate("CREATE TABLE IF NOT EXISTS bags (" +
    			"uuid TEXT PRIMARY KEY, " +          // UUID (MySQL VARCHAR(36) → SQLite TEXT)
    			"owner TEXT, " +                      // Owner UUID
    			"creator TEXT, " +                    // Creator UUID
    			"size INTEGER, " +                    // TINYINT → INTEGER
    			"texture TEXT, " +                     // Texture
    			"custommodeldata INTEGER, " +         // INT → INTEGER
    			"itemmodel TEXT, " +                   // Item model
    			"trusted TEXT, " +                     // List of trusted players (Stored as JSON?)
    			"auto_pickup TEXT, " +                 // Renamed (no `-` in column names)
    			"weight REAL, " +                      // DOUBLE → REAL (SQLite equivalent)
    			"weight_max REAL, " +                  // DOUBLE → REAL
    			"content TEXT, " +                      // LONGTEXT → TEXT
    			"extra TEXT " +                      // LONGTEXT → TEXT
    			");"
    		);
    	} catch (SQLException e) {
    		e.printStackTrace();
    	}
    }
    
    //addColumnIfNotExists("columnName", "\"TEXT DEFAULT 'value'"\");
    //addColumnIfNotExists("columnName", "\"INTEGER DEFAULT 0"\");
    
    // Use for later, if additional bag data gets added.
    @SuppressWarnings("unused")
	private void addColumnIfNotExists(String columnName, String columnDefinition) {
        String checkColumnExists = "PRAGMA table_info(bags);";
        boolean columnExists = false;

        try {
            if (connection.isClosed()) {
                connect(); // Ensure connection is open
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(checkColumnExists)) {

            while (rs.next()) {
                String existingColumn = rs.getString("name");
                if (existingColumn.equalsIgnoreCase(columnName)) {
                    columnExists = true;
                    break;
                }
            }

            if (!columnExists) {
                String alterTableSQL = "ALTER TABLE bags ADD COLUMN " + columnName + " " + columnDefinition + ";";
                stmt.executeUpdate(alterTableSQL);
                System.out.println("Column '" + columnName + "' added successfully.");
            } else {
                System.out.println("Column '" + columnName + "' already exists.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Saves one bag row to SQLite (insert or update).
     *
     * @param data bag data to persist
     */
    public void saveBag(Bag data) {
        String sql = "INSERT INTO bags (uuid, owner, creator, size, texture, custommodeldata, " +
                     "itemmodel, trusted, auto_pickup, weight, weight_max, content, extra) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                     "ON CONFLICT(uuid) DO UPDATE SET " +
                     "owner = excluded.owner, " +
                     "creator = excluded.creator, " +
                     "size = excluded.size, " +
                     "texture = excluded.texture, " +
                     "custommodeldata = excluded.custommodeldata, " +
                     "itemmodel = excluded.itemmodel, " +
                     "trusted = excluded.trusted, " +
                     "auto_pickup = excluded.auto_pickup, " +
                     "weight = excluded.weight, " +
                     "weight_max = excluded.weight_max, " +
                     "content = excluded.content, " +
        			 "extra = excluded.extra";

        try {
            if (connection.isClosed()) {
                connect(); // Ensure connection is open
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            // INSERT values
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
            stmt.setString(13, DatabaseUtils.extra(data));

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Returns all bag UUIDs stored in SQLite.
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
     * Returns all distinct bag owner UUIDs stored in SQLite.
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
     * Loads one bag from SQLite by UUID.
     *
     * @param uuid bag UUID string
     * @return loaded bag, or {@code null}
     */
    public Bag loadBag(String uuid) {
        String sql = "SELECT * FROM bags WHERE uuid = ?";
        
        try {
			if(connection.isClosed()) {
				connect();
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

        try (Connection conn = connection;
             PreparedStatement stmt = conn.prepareStatement(sql)) {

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
                
                DatabaseUtils.applyExtra(data, rs.getString("extra"));
                
                return data;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Deletes a bag row from SQLite by UUID.
     *
     * @param uuid bag UUID string
     */
    public void deleteBag(String uuid) {
	    String sql = "DELETE FROM bags WHERE uuid = ?";
	    
	    try {
			if(connection.isClosed()) {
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
