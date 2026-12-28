package valorless.havenbags.datamodels;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import valorless.havenbags.Database;
import valorless.havenbags.HavenBags;
import valorless.havenbags.annotations.DoNotCall;
import valorless.havenbags.database.BagCache;
import valorless.havenbags.enums.BagSource;
import valorless.havenbags.gui.BagGUI;
import valorless.havenbags.persistentdatacontainer.PDC;

/**
 * Data model representing a HavenBag's persistent and runtime state.
 * Includes identity (uuid/owner/creator), visual configuration (material, name,
 * texture, custom model), inventory contents, feature flags (autopickup, weight,
 * autosort, magnet, refill, whitelist/blacklist), and transient GUI/viewer state.
 * Mutator methods generally mark the instance as changed for persistence.
 */
public class Bag {
    /** Unique identifier of the bag */
	String uuid = "null";
	/** Source of the bag (e.g., regular, custom, no-update) */
	BagSource source = BagSource.REGULAR;
	/** Owner UUID of the bag */
	String owner = "null";
	/** UUID of the player who created the bag (may differ from owner) */
	String creator;
	/** Inventory size (number of slots) */
	int size;
	/** Base64 texture string for custom head/icon */
	String texture;
	/*/ Material used for bag display */
	private Material material;
	/** Custom name of the bag */
	private String name = "";
	/** Custom model data integer */
	Integer modeldata = null;
	/** Item model identifier string */
	String itemmodel;
	/** List of trusted player UUIDs */
	List<String> trusted = new ArrayList<>();
	/** Autopickup mode string */
	String autopickup = "null";
	/** Current weight of the bag */
	double weight;
	/** Maximum weight capacity of the bag */
	double weightMax;
	/** List of ItemStacks representing bag contents */
	List<ItemStack> content = new ArrayList<>();
	/** Auto-sort enabled flag */
	private boolean autosort = false;
	/** Blacklist entries */
	private List<String> blacklist = new ArrayList<>();
	/** Whitelist mode flag */
	private boolean whitelist = false;
	/** Ignore global blacklist flag */
	private boolean ignoreglobalblacklist = false;
	/** Magnet feature enabled flag */
	private boolean magnet = false;
	/** Refill feature enabled flag */
	private boolean refill = false;
	/** Effect identifier string */
	private String effect = "null";
	/** Tooltip style string */
	private String tooltipStyle = null;
	/** Auto-crafting feature enabled flag */
	private boolean autocraft = false;
	/** Custom GUI title for the bag */
	private String guiTitle = null;

	/** Item filters configured for the bag's Auto-Void feature. */
	private List<ItemStack> voided = new ArrayList<>();
	/** Food stacks configured for the bag's Auto-Eat feature. */
	private List<ItemStack> food = new ArrayList<>();

	/** Indicates if the data has changed since last save */
	boolean changed = false;
	/** Indicates if the bag is currently open */
	boolean isOpen = false;

	/** Current viewer of the bag */
	Player viewer = null;
	/** Associated GUI instance for the bag */
	BagGUI gui;
	
	/**
	 * Construct a Data object with mandatory uuid and owner.
	 * @param uuid bag UUID
	 * @param owner owner UUID
	 */
	public Bag(@NotNull String uuid, @NotNull String owner) {
		this.setUuid(uuid); this.setOwner(owner);
	}
	/**
	 * Construct a Data object with uuid, owner and material.
	 * @param uuid bag UUID
	 * @param owner owner UUID
	 * @param material display material
	 */
	public Bag(@NotNull String uuid, @NotNull String owner, @NotNull Material material) {
		this.setUuid(uuid); this.setOwner(owner); this.setMaterial(material);
	}

	/**
	 * Get the bag UUID.
	 * @return uuid string
	 */
	public String getUuid() {
		return uuid;
	}

	/**
	 * Set the bag UUID.
	 * @param uuid new UUID
	 */
	@DoNotCall("Should not be changed after creation, may cause database issues.")
	public void setUuid(@NotNull String uuid) {
		this.changed = true;
		this.uuid = uuid;
	}

	/**
	 * Gets the bag source.
	 * @return bag source enum
	 */
	public BagSource getSource() {
		return source;
	}

	/**
	 * Set the bag source.
	 * @param source new bag source
	 */
	@DoNotCall("Should not be changed after creation, may cause database issues.")
	public void setSource(@NotNull BagSource source) {
		this.changed = true;
		this.source = source;
	}

	/**
	 * Gets the owner UUID.
	 * @return owner UUID
	 */
	public String getOwner() {
		return owner;
	}

	/**
	 * Set owner UUID.
	 * @param owner owner UUID
	 */
	@DoNotCall("Should not be changed after creation, may cause database issues.")
	public void setOwner(@NotNull String owner) {
		this.changed = true;
		this.owner = owner;
	}
	/**
	 * Gets the creator UUID.
	 * @return creator UUID
	 */
	public String getCreator() {
		return creator;
	}

	/**
	 * Set creator UUID.
	 * @param creator creator UUID
	 */
	public void setCreator(String creator) {
		this.changed = true;
		this.creator = creator;
	}

	/**
	 * Gets the configured inventory size.
	 * @return inventory size
	 */
	public int getSize() {
		return size;
	}

	/**
	 * Set inventory size.
	 * @param size slot count
	 */
	public void setSize(int size) {
		this.changed = true;
		this.size = size;
	}
	/**
	 * Replace content list.
	 * @param content new items list
	 */
	public void setContent(List<ItemStack> content){
		this.changed = true;
		this.content = content;
		//return JsonUtils.fromJson(data.GetString("content").replace("◊","'"));
	}

	/**
	 * Current bag contents.
	 * @return mutable list of ItemStacks
	 */
	public List<ItemStack> getContent(){
		return content;
		//return JsonUtils.fromJson(data.GetString("content").replace("◊","'"));
	}
	/**
	 * Gets the head texture as Base64.
	 * @return head/texture base64
	 */
	public String getTexture() {
		return texture;
	}
	
	/**
	 * Set head/texture base64.
	 * @param base64 texture string
	 */
	public void setTexture(String base64) {
		this.changed = true;
		this.texture = base64;
	}

	/**
	 * Gets custom model data.
	 * @return custom model data or {@code 0} if not set
	 */
	public Integer getModeldata() {
		return modeldata != null ? modeldata : 0;
	}

	/**
	 * Set custom model data.
	 * @param modeldata model data value
	 */
	public void setModeldata(int modeldata) {
		this.changed = true;
		this.modeldata = modeldata;
	}

	/**
	 * Gets the item model key.
	 * @return item model key
	 */
	public String getItemmodel() {
		return itemmodel;
	}

	/**
	 * Set item model key.
	 * @param itemmodel model identifier
	 */
	public void setItemmodel(String itemmodel) {
		this.changed = true;
		this.itemmodel = itemmodel;
	}

	/**
	 * Gets all trusted player UUIDs.
	 * @return trusted player UUIDs
	 */
	public List<String> getTrusted() {
		return trusted;
	}
	
	/**
	 * Check if player name is trusted.
	 * @param name player name
	 * @return true if trusted
	 */
	public boolean isPlayerTrusted(String name) {
		if(trusted.isEmpty()) return false;
        for (String s : trusted) {
            if (s.equalsIgnoreCase(name)) {
                return true;
            }
        }
		return false;
	}

	/**
	 * Set trusted UUID list.
	 * @param trusted list of UUIDs
	 */
	public void setTrusted(List<String> trusted) {
		this.changed = true;
		this.trusted = trusted;
	}
	
	/**
	 * Add a trusted player UUID.
	 * @param player player UUID
	 */
	public void addTrusted(String player) {
		if(!trusted.contains(player)) {
			trusted.add(player);
			setTrusted(trusted);
			setChanged(true);
		}
	}
	
	/**
	 * Remove a trusted player UUID.
	 * @param player player UUID
	 */
	public void removeTrusted(String player) {
		if(trusted.isEmpty()) return;
		for(int i = 0; i < trusted.size(); i++) {
			if(trusted.get(i).equalsIgnoreCase(player)) {
				trusted.remove(i);
				setTrusted(trusted);
				setChanged(true);
			}
		}
	}

	/**
	 * Checks whether autopickup is enabled.
	 * @return {@code true} if autopickup is enabled (not null/"null")
	 */
	public boolean hasAutoPickup() {
		return autopickup != null && !autopickup.equalsIgnoreCase("null");
	}

	/**
	 * Gets the autopickup mode string.
	 * @return autopickup mode string
	 */
	public String getAutopickup() {
		return autopickup;
	}

	/**
	 * Set autopickup mode.
	 * @param autopickup mode string
	 */
	public void setAutopickup(String autopickup) {
		this.changed = true;
		this.autopickup = autopickup;
	}

	/**
	 * Resets autopickup mode back to {@code "null"}.
	 */
	public void resetAutopickup() {
		this.changed = true;
		this.autopickup = "null";
	}

	/**
	 * Gets the current bag weight.
	 * @return current weight
	 */
	public double getWeight() {
		return weight;
	}

	/**
	 * Set current weight.
	 * @param weight weight value
	 */
	public void setWeight(double weight) {
		this.changed = true;
		this.weight = weight;
	}

	/**
	 * Gets the max allowed bag weight.
	 * @return max weight
	 */
	public double getWeightMax() {
		return weightMax;
	}

	/**
	 * Set max weight.
	 * @param weightMax limit
	 */
	public void setWeightMax(double weightMax) {
		this.changed = true;
		this.weightMax = weightMax;
	}

	/**
	 * Gets the attached GUI controller.
	 * @return GUI instance or {@code null}
	 */
	public BagGUI getGui() {
		return gui;
	}

	/**
	 * Assign GUI instance.
	 * @param gui BagGUI
	 */
	public void setGui(BagGUI gui) {
		this.changed = true;
		this.gui = gui;
	}

	/**
	 * Gets the current viewer.
	 * @return current viewer
	 */
	public Player getViewer() {
		return viewer;
	}

	/**
	 * Set current viewer.
	 * @param viewer player viewing
	 */
	public void setViewer(Player viewer) {
		this.changed = true;
		this.viewer = viewer;
	}

	/**
	 * Indicates whether this bag has unsaved changes.
	 * @return {@code true} if data changed since last save
	 */
	public boolean isChanged() {
		return changed;
	}

	/**
	 * Indicates whether the bag is currently open.
	 * @return {@code true} if bag open
	 */
	public boolean isOpen() {
		return isOpen;
	}

	/**
	 * Set open state.
	 * @param open open flag
	 */
	public void setOpen(boolean open) {
		this.changed = true;
		this.isOpen = open;
	}

	/**
	 * Checks whether auto-sort is enabled.
	 * @return {@code true} if auto-sort enabled
	 */
	public boolean hasAutoSort() {
		return autosort;
	}

	/**
	 * Enable/disable auto-sort.
	 * @param autosort flag
	 */
	public void setAutoSort(boolean autosort) {
		this.changed = true;
		this.autosort = autosort;
	}

	/**
	 * Gets the display material.
	 * @return material used for display
	 */
	public Material getMaterial() {
		return material;
	}

	/**
	 * Set display material.
	 * @param material Material
	 */
	public void setMaterial(Material material) {
		this.changed = true;
		this.material = material;
	}

	/**
	 * Set display material from name (case-insensitive, "null" clears).
	 * @param material material name or "null"
	 */
	public void setMaterial(String material) {
		this.changed = true;
		if(material.equalsIgnoreCase("null")) {
			this.material = null;
			return;
		}
		this.material = Material.valueOf(material.toUpperCase());
	}

	/**
	 * Gets the custom bag name.
	 * @return custom name
	 */
	public String getName() {
		return name;
	}

	/**
	 * Set custom name.
	 * @param name name string
	 */
	public void setName(String name) {
		this.changed = true;
		this.name = name;
	}

	/**
	 * Gets blacklist entries for this bag.
	 * @return blacklist entries
	 */
	public List<String> getBlacklist() {
		return blacklist;
	}

	/**
	 * Set blacklist entries.
	 * @param blacklist list
	 */
	public void setBlacklist(List<String> blacklist) {
		this.changed = true;
		this.blacklist = blacklist;
	}

	/**
	 * Checks whether whitelist mode is enabled.
	 * @return {@code true} if whitelist mode
	 */
	public boolean isWhitelist() {
		return whitelist;
	}

	/**
	 * Set whitelist mode.
	 * @param whitelist flag
	 */
	public void setWhitelist(boolean whitelist) {
		this.changed = true;
		this.whitelist = whitelist;
	}

	/**
	 * Checks whether global blacklist is ignored.
	 * @return {@code true} if ignoring global blacklist
	 */
	public boolean isIngoreGlobalBlacklist() {
		return ignoreglobalblacklist;
	}

	/**
	 * Set ignore global blacklist flag.
	 * @param useglobalblacklist flag
	 */
	public void setIgnoreGlobalBlacklist(boolean useglobalblacklist) {
		this.changed = true;
		this.ignoreglobalblacklist = useglobalblacklist;
	}

	/**
	 * Mark this data to be saved.
	 * 
	 * @param changed true/false
	 */
	public void setChanged(boolean changed) {
		this.changed = changed;
		if ("null".equalsIgnoreCase(this.uuid)) {
			return;
		}
		UUID bagId = UUID.fromString(this.uuid);
		if (changed) {
			Database.changedBags.put(bagId, this);
		} else {
			Database.changedBags.remove(bagId);
		}
	}

	/**
	 * Checks whether magnet is active.
	 * @return {@code true} if magnet feature active
	 */
	public boolean hasMagnet() {
		return magnet;
	}

	/**
	 * Enable/disable magnet.
	 * @param magnet flag
	 */
	public void setMagnet(boolean magnet) {
		this.changed = true;
		this.magnet = magnet;
	}

	/**
	 * Checks whether refill is active.
	 * @return {@code true} if refill feature active
	 */
	public boolean hasRefill() {
		return refill;
	}

	/**
	 * Enable/disable refill.
	 * @param refill flag
	 */
	public void setRefill(boolean refill) {
		this.refill = refill;
		this.changed = true;
	}

	/**
	 * Gets the configured effect id.
	 * @return effect string
	 */
	public String getEffect() {
		return effect;
	}

	/**
	 * Set effect string.
	 * @param effect effect id
	 */
	public void setEffect(String effect) {
		this.effect = effect;
		this.changed = true;
	}

	/**
	 * Gets the tooltip style id.
	 * @return tooltip style string
	 */
	public String getTooltipStyle() {
		return tooltipStyle;
	}

	/**
	 * Set tooltip style string.
	 * @param tooltipStyle style string
	 */
	public void setTooltipStyle(String tooltipStyle) {
		this.tooltipStyle = tooltipStyle;
		this.changed = true;
	}

	/**
	 * Checks whether auto-crafting is active.
	 * @return {@code true} if auto-crafting feature active
	 */
	public boolean hasAutoCraft() {
		return autocraft;
	}

	/**
	 * Enable/disable auto-crafting feature.
	 * @param autocraft flag
	 */
	public void setAutoCraft(boolean autocraft) {
		this.autocraft = autocraft;
		this.changed = true;
	}

	/**
	 * Checks whether this bag is currently bound to an owner.
	 * @return {@code true} if bag is bound to an owner
	 */
	public boolean isBound() {
		return this.owner != null && !this.owner.equalsIgnoreCase("null") && !this.owner.equalsIgnoreCase("");
	}

	/**
	 * Checks whether this bag is bound to a specific owner.
	 * @return {@code true} if bag has a specific owner
	 */
	public boolean isBinding(){
		return !owner.equalsIgnoreCase("ownerless");
	}
	
	/**
	 * String representation for debugging/logging.
	 * @return readable summary
	 */
	@Override
		public String toString() {
			return "Bag{" +
					"uuid='" + uuid + '\'' +
					", owner='" + owner + '\'' +
					", creator='" + creator + '\'' +
					", size=" + size +
					", texture='" + texture + '\'' +
					", material=" + (material != null ? material.name() : "null") +
					", name='" + name + '\'' +
					", modeldata=" + modeldata +
					", itemmodel='" + itemmodel + '\'' +
					", trusted=" + trusted +
					", autopickup='" + autopickup + '\'' +
					", weight=" + weight +
					", weightMax=" + weightMax +
					", autosort=" + autosort +
					", blacklist=" + blacklist +
					", whitelist=" + whitelist +
					", ignoreglobalblacklist=" + ignoreglobalblacklist +
					", magnet=" + magnet +
					", refill=" + refill +
					", effect=" + effect +
					", autocraft=" + autocraft +
					", guititle=" + guiTitle +
					", changed=" + changed +
					", isOpen=" + isOpen +
					", viewer=" + (viewer != null ? viewer.getName() : "null") +
					'}';
		}
	
	
	/**
	 * Creates a detached clone for read-only or manipulation without affecting original.
	 * Runtime fields (viewer/gui/open/changed) are reset.
	 * @return deep copy of this Data
	 */
	public Bag clone() {
        Bag copy = new Bag(this.uuid, this.owner);

		copy.setSource(this.source);
	    if(this.creator != null) copy.setCreator(this.creator);
	    copy.setSize(this.size);
	    if(this.texture != null) copy.setTexture(this.texture);
	    if(this.material != null) copy.setMaterial(this.material);
	    if(this.name != null) copy.setName(this.name);
	    if(this.modeldata != null) copy.setModeldata(this.modeldata);
	    if(this.itemmodel != null) copy.setItemmodel(this.itemmodel);

	    // Deep copy trusted list
	    if (this.trusted != null) copy.setTrusted(new ArrayList<>(this.trusted));

	    if(this.autopickup != null) copy.setAutopickup(this.autopickup);
	    copy.setWeight(this.weight);
	    copy.setWeightMax(this.weightMax);
	    copy.setAutoSort(this.autosort);

	    // Deep copy blacklist
	    if (this.blacklist != null) copy.setBlacklist(new ArrayList<>(this.blacklist));

	    copy.setWhitelist(this.whitelist);
	    copy.setIgnoreGlobalBlacklist(this.ignoreglobalblacklist);
	    copy.setMagnet(this.magnet);
	    copy.setRefill(this.refill);
		copy.setAutoCraft(this.autocraft);
	    if(this.effect != null) copy.setEffect(this.effect);
		if(this.tooltipStyle != null) copy.setTooltipStyle(this.tooltipStyle);
		if(this.guiTitle != null) copy.setGuiTitle(this.guiTitle);

	    // Deep copy ItemStacks
	    if (this.content != null) {
	        List<ItemStack> newContent = new ArrayList<>();
	        for (ItemStack item : this.content) {
	            newContent.add(item != null ? item.clone() : null);
	        }
	        copy.setContent(newContent);
	    }

	    // Do NOT copy runtime-only stuff (viewer, GUI, open state)
	    copy.setOpen(false);
	    copy.setGui(null);
	    copy.setViewer(null);

	    // Reset changed state for the clone
	    copy.setChanged(false);

	    return copy;
	}




	/**
	 * Checks whether all available slots are filled with non-air items.
	 * @return {@code true} if the bag has no empty slots
	 */
	public boolean isFull() {
		try {
			int size = getSize();
			List<ItemStack> content = getContent();
			content.removeIf(item -> item.getType() == Material.AIR);
			content.removeIf(Objects::isNull);
			return content.size() >= size;
		}catch(Exception e) {
			return false;
		}
	}

	/**
	 * Checks whether the bag has no non-air items in content.
	 * @return {@code true} if the bag is empty
	 */
	public boolean isEmpty() {
		try {
			int size = getSize();
			List<ItemStack> content = getContent();
			content.removeIf(item -> item.getType() == Material.AIR);
			content.removeIf(Objects::isNull);
			return size == 0 || content.isEmpty();
		}catch(Exception e) {
			return false;
		}
	}

	/**
	 * Calculates the remaining empty slots.
	 * @return number of empty slots
	 */
	public int slotsEmpty() {
		int size = getSize();
		List<ItemStack> content = getContent();
		content.removeIf(Objects::isNull);
		content.removeIf(item -> item.getType() == Material.AIR);
		return size - content.size();
	}

	/**
	 * Calculates used slot capacity percentage.
	 * @return used capacity as a percentage in range 0-100+
	 */
	public double usedCapacity() {
		double size = Double.parseDouble(getSize() + ".0");
		List<ItemStack> used = getContent();
		used.removeIf(Objects::isNull);
		used.removeIf(item -> item.getType() == Material.AIR);
		return (used.size()/size)*100;
	}

	/**
	 * Gets the custom GUI title for the bag.
	 * @return the custom GUI title, or {@code null} if not set
	 */
    public String getGuiTitle() {
        return guiTitle;
    }

    /**
     * Sets the custom GUI title for the bag.
     * @param guiTitle the custom GUI title to set
     */
    public void setGuiTitle(String guiTitle) {
        this.guiTitle = guiTitle;
		this.changed = true;
    }

	/**
	 * Gets the mutable list of item filters configured for Auto-Void.
	 *
	 * @return Auto-Void item filters
	 */
	public List<ItemStack> getVoided() {
        return voided;
    }

	/**
	 * Checks whether at least one valid item filter is configured for Auto-Void.
	 * Null and air entries are ignored.
	 *
	 * @return {@code true} if the list contains a non-null, non-air item
	 */
	public boolean hasVoided() {
		return voided.stream().anyMatch(item -> item != null && item.getType() != Material.AIR);
	}

	/**
	 * Replaces the item filters configured for Auto-Void.
	 *
	 * @param voided new Auto-Void item filters
	 */
    public void setVoided(List<ItemStack> voided) {
        this.voided = voided;
		this.changed = true;
    }

	/**
	 * Gets the mutable list of food stacks configured for Auto-Eat.
	 *
	 * @return Auto-Eat food stacks
	 */
	public List<ItemStack> getFood() {
		return food;
	}

	/**
	 * Replaces the food stacks configured for Auto-Eat.
	 *
	 * @param food new Auto-Eat food stacks
	 */
	public void setFood(List<ItemStack> food) {
		this.food = food;
		this.changed = true;
	}

	/**
	 * Checks whether at least one valid food stack is configured for Auto-Eat.
	 * Null and air entries are ignored.
	 *
	 * @return {@code true} if the list contains a non-null, non-air item
	 */
	public boolean hasFood() {
		return food.stream().anyMatch(item -> item != null && item.getType() != Material.AIR);
	}
}