package valorless.havenbags.datamodels;

import java.util.List;

/**
 * Defines an item filter configuration and related GUI display options.
 */
public class Filter {
    /** Unique key used to identify this filter. */
    public String key;
    /** Display name shown for this filter in user-facing text. */
    public String displayname;
    /** Material names or entries included by this filter. */
    public List<String> entries;
    /** Icon material shown for this filter in GUI contexts. */
    public String guiIcon;
    /** Base lore lines shown in the GUI for this filter. */
    public List<String> guiLore = List.of(
            "&fItems:"
    );
    /** Format used to render each item line in GUI lore. */
    public String lineFormat = "&7 ⏵ %s";
    /** Format used when additional entries are hidden from lore output. */
    public String andMore = "&7... and %s more";
    /** Maximum amount of entries shown in lore before truncating. */
    public int loreLimit = 10;
    /** Whether this filter should be visible in the GUI. */
    public boolean guiShow = true;
    /** Permission node associated with this filter, if any. */
    public String permissionNode;
    /** Whether permission checks apply when processing this filter. */
    public Boolean permissionApply;
    /** Whether permission checks apply when using this filter in GUI. */
    public Boolean permissionUse;


    /**
     * Creates a filter with default GUI lore and line formatting.
     *
     * @param key filter key
     * @param displayname display name for this filter
     * @param entries filter entries
     */
    public Filter(String key, String displayname, List<String> entries) {
        this.key = key;
        this.displayname = displayname;
        this.entries = entries;
        this.guiIcon = entries.isEmpty() ? "NAME_TAG" : entries.getFirst();
    }

    /**
     * Creates a filter with custom GUI lore and line formatting.
     *
     * @param key filter key
     * @param displayname display name for this filter
     * @param entries filter entries
     * @param guiLore lore lines used by the GUI
     * @param lineFormat line format used for each rendered entry
     */
    public Filter(String key, String displayname, List<String> entries, List<String> guiLore, String lineFormat) {
        this.key = key;
        this.displayname = displayname;
        this.entries = entries;
        this.guiIcon = entries.isEmpty() ? "NAME_TAG" : entries.getFirst();
        this.guiLore = guiLore;
        this.lineFormat = lineFormat;
    }
}
