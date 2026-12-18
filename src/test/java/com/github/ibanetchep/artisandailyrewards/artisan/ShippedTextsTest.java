package com.github.ibanetchep.artisandailyrewards.artisan;

import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The texts of the menus the module ships, kept in its lang files under {@code daily.}. */
class ShippedTextsTest {

    private static final List<String> LANGUAGES = List.of("en", "fr", "es", "pt", "de", "ru", "pl", "zh");
    private static final Pattern KEY = Pattern.compile("\\{i18n:([^}\"]+)}");

    @Test
    void everyShippedTextIsWrittenInEachLanguage() throws Exception {
        Set<String> keys = shippedKeys();
        assertFalse(keys.isEmpty());
        for (String lang : LANGUAGES) {
            Map<String, Object> file = load("/lang/" + lang + ".yml");
            List<String> missing = new ArrayList<>();
            for (String key : keys) if (!(valueAt(file, key) instanceof String)) missing.add(key);
            assertEquals(List.of(), missing, lang);
        }
    }

    @Test
    void theShippedTextsAreTheModulesOwnKeys() throws Exception {
        for (String key : shippedKeys()) assertTrue(key.startsWith("daily."), key);
    }

    private static Set<String> shippedKeys() throws Exception {
        Set<String> keys = new TreeSet<>();
        for (String path : ModuleFiles.PATHS) {
            if (!path.contains("menus/")) continue;
            try (InputStream in = resource("/" + ModuleFiles.ROOT + "/" + path)) {
                Matcher m = KEY.matcher(new String(in.readAllBytes(), StandardCharsets.UTF_8));
                while (m.find()) keys.add(m.group(1).trim());
            }
        }
        return keys;
    }

    private static Object valueAt(Map<String, Object> root, String key) {
        Object node = root;
        for (String segment : key.split("\\.")) {
            if (!(node instanceof Map<?, ?> map)) return null;
            node = map.get(segment);
        }
        return node;
    }

    private static Map<String, Object> load(String path) throws Exception {
        try (InputStream in = resource(path)) {
            return new Yaml().load(in);
        }
    }

    private static InputStream resource(String path) {
        InputStream in = ShippedTextsTest.class.getResourceAsStream(path);
        assertNotNull(in, path);
        return in;
    }
}
