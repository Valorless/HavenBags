package valorless.havenbags.datamodels;

import java.util.List;

/**
 * Represents a named item-tag alias mapping to a list of item selectors.
 */
public class CustomItemTag {

    /** Alias key used in filter expressions (without leading '#'). */
    public final String tag;
    /** Item material names, tags, or custom IDs resolved by this alias. */
    public final List<String> items;

    /**
     * Creates a new custom item tag mapping.
     *
     * @param tag alias key
     * @param items item selectors mapped to this alias
     */
    public CustomItemTag(String tag, List<String> items) {
        this.tag = tag;
        this.items = items;
    }

}
