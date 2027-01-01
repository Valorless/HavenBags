package valorless.havenbags.enums;

import valorless.havenbags.datamodels.pairs.Pair;

import java.util.HashMap;
import java.util.Map;

public enum CustomItem {

    None,
    Nexo,
    Oraxen,
    ItemsAdder,
    CraftEngine;

    static final HashMap<String, CustomItem> map = new HashMap<>() {
        {
            put("nexo:", Nexo);
            put("oraxen:", Oraxen);
            put("itemsadder:", ItemsAdder);
            put("craftengine:", CraftEngine);
        }
    };

    public static CustomItem fromKey(String key) {
        return checkMap(key);
    }

    /**
     * Returns a pair of the CustomItem type and the remaining key after the prefix.
     * If no matching prefix is found, returns (None, key).
     *
     * @param key the input key to check
     * @return a Pair containing the getKey() type and the getValue() id
     */
    public static Pair<CustomItem, String> fromKeyAsPair(String key){
        if(fromKey(key) == None) return new Pair<>(None, key);
        if(checkMapGetKey(key) == null) return new Pair<>(None, key);
        return new Pair<>(fromKey(key), checkMapGetKey(key));
    }

    static CustomItem checkMap(String key){
        for(Map.Entry<String, CustomItem> entry : map.entrySet()){
            if(key.startsWith(entry.getKey())){
                return entry.getValue();
            }
        }
        return None;
    }

    static String checkMapGetKey(String key){
        for(Map.Entry<String, CustomItem> entry : map.entrySet()){
            if(key.startsWith(entry.getKey())){
                return key.replace(entry.getKey(), "");
            }
        }
        return null;
    }

}
