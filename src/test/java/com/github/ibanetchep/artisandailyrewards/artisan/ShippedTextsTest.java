package com.github.ibanetchep.artisandailyrewards.artisan;

import net.artisanmc.modules.api.template.TemplateDeclaration;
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

/** The module's translations also serve legacy menus on upgraded servers. */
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
    void aNewServersProjectReceivesTheTextsItsMenusName() {
        var template = ModuleFiles.template(ShippedTextsTest.class.getClassLoader());
        for (String lang : LANGUAGES) {
            Map<String, Object> received = new Yaml().load(new String(template.getFile("lang/" + lang + ".yml"), StandardCharsets.UTF_8));
            for (String key : shippedKeys()) assertTrue(valueAt(received, key) instanceof String, lang + " " + key);
        }
    }

    @Test
    void theShippedTextsAreTheModulesOwnKeys() {
        for (String key : shippedKeys()) assertTrue(key.startsWith("daily."), key);
    }

    private static Set<String> shippedKeys() {
        var loader = ShippedTextsTest.class.getClassLoader();
        var legacy = TemplateDeclaration.fromResourceFolder(loader, "legacy", "legacy", 1).build();
        Set<String> keys = new TreeSet<>();
        for (var files : List.of(ModuleFiles.template(loader), legacy)) {
            for (String path : files.getPaths()) {
                if (!path.contains("menus/")) continue;
                Matcher m = KEY.matcher(new String(files.getFile(path), StandardCharsets.UTF_8));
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
