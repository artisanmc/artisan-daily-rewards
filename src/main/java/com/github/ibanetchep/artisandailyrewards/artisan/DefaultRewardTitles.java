package com.github.ibanetchep.artisandailyrewards.artisan;

import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** The titles of the default rewards: their translations say nothing of a reward the owner renamed. */
final class DefaultRewardTitles {

    private DefaultRewardTitles() {
    }

    /** {@code translations} without the default titles of the rewards that {@code calendar} names otherwise. */
    static Map<String, Map<String, String>> withoutRenamed(Map<String, Object> calendar,
                                                           Map<String, Map<String, String>> translations) {
        Map<String, Object> defaults = titles(shipped(ModuleFiles.ROOT + "/" + CalendarFiles.REWARDS + ".yml"));
        Map<String, Object> own = titles(calendar);
        List<String> renamed = defaults.keySet().stream()
                .filter(address -> !Objects.equals(defaults.get(address), own.get(address))).toList();
        if (renamed.isEmpty()) return translations;
        Map<String, Map<String, String>> out = new LinkedHashMap<>();
        translations.forEach((lang, texts) -> {
            Map<String, String> shipped = RewardTexts.flatten(shipped(CalendarFiles.LANG + "/" + lang + ".yml"));
            Map<String, String> kept = new LinkedHashMap<>(texts);
            for (String address : renamed) {
                if (shipped.containsKey(address)) kept.remove(address, shipped.get(address));
            }
            out.put(lang, kept);
        });
        return out;
    }

    private static Map<String, Object> titles(Map<?, ?> calendar) {
        Map<String, Object> titles = new LinkedHashMap<>();
        addTitle(titles, RewardTexts.BASE + ".default_day", calendar.get("default_day"));
        if (calendar.get("days") instanceof Map<?, ?> days) {
            days.forEach((day, reward) -> addTitle(titles, RewardTexts.dayAddress(day), reward));
        }
        if (calendar.get("milestones") instanceof List<?> milestones) {
            for (int i = 0; i < milestones.size(); i++) addTitle(titles, RewardTexts.milestoneAddress(i), milestones.get(i));
        }
        return titles;
    }

    private static void addTitle(Map<String, Object> titles, String address, Object reward) {
        if (reward instanceof Map<?, ?> map && map.get("icon") instanceof Map<?, ?> icon && icon.get("title") != null) {
            titles.put(address + ".icon.title", icon.get("title"));
        }
    }

    private static Map<?, ?> shipped(String path) {
        byte[] file = ModuleFiles.resource(DefaultRewardTitles.class.getClassLoader(), path);
        if (file == null) return Map.of();
        return new Yaml(new SafeConstructor(new LoaderOptions())).load(new String(file, StandardCharsets.UTF_8));
    }
}
