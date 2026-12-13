package valorless.havenbags;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import valorless.havenbags.logging.Log;
import valorless.havenbags.utils.Reflect;
import valorless.valorlessutils.translate.Language;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * HavenBags translation wrapper that supports loading plugin custom language files.
 */
public class Translator extends valorless.valorlessutils.translate.Translator {

    /**
     * Creates a new {@code Translator} and immediately loads translations for the
     * specified language.
     *
     * @param language the {@code Language} to load translations for
     */
    public Translator() {
        super(Language.getLanguage(Main.config.getString("language")));
        Log.debug("Initializing custom Translator.");
        loadCustomLanguages();
    }

    /**
     * Translates a given translation key into the currently active language.
     *
     * <p>If the translation key is not found in the active language file, the
     * method will return the original translation key as a fallback.
     *
     * @param translationKey the translation key to translate
     * @return the translated string in the active language, or the original key if not found
     */
    public String translate(String translationKey) {
        String result = super.translate(translationKey);
        return result == null || result.equalsIgnoreCase("null") ? translationKey : result;
    }

    /**
     * Adds a set of translations to the in-memory cache.
     *
     * @param translations a map of translation keys to their corresponding translated strings
     */
    public void addTranslations(Map<String, String> translations) {
        languageMap.putAll(translations);
    }

    /**
     * Adds a single translation to the in-memory cache.
     *
     * @param key   the translation key
     * @param value the translated string
     */
    public void addTranslation(String key, String value) {
        languageMap.put(key, value);
    }

    /**
     * Loads custom language files from the "custom_langs" folder.
     */
    void loadCustomLanguages(){
        File folder = new File(Main.plugin.getDataFolder(), "custom_langs");
        if (!folder.exists()) {
            folder.mkdirs();
            Main.plugin.saveResource("custom_langs\\readme.txt", true);
        }

        List<File> langsFiles = folder.listFiles() != null ?
                List.of(
                        Arrays.stream(folder.listFiles()).filter(
                        file -> file.isFile() &&
                                file.getName().endsWith(".json")).toArray(File[]::new)
                ) : List.of();

        for (File langFile : langsFiles) {
            try {
                Path filePath = Path.of(langFile.getAbsolutePath());
                String jsonContent = Files.readString(filePath);
                Type mapType = new TypeToken<Map<String, String>>() {}.getType();
                Map<String, String> customTranslations = new Gson().fromJson(jsonContent, mapType);
                addTranslations(customTranslations);
                Log.info(String.format("Loaded custom language file: %s", langFile.getName()));
            } catch (IOException e) {
                Log.error(String.format("Failed to load custom language file: %s", langFile.getName()));
                e.printStackTrace();
            }
        }
    }
}
