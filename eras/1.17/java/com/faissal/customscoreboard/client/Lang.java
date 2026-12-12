package com.faissal.customscoreboard.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.chat.MutableComponent;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Loads the mod's own translations from the jar, so no extra library (like Fabric API) is required. */
public final class Lang {
    private static final Map<String, Map<String, String>> CACHE = new HashMap<>();

    private Lang() {}

    private static Map<String, String> load(String code) {
        return CACHE.computeIfAbsent(code, c -> {
            Map<String, String> map = new HashMap<>();
            try (InputStream in = Lang.class.getResourceAsStream("/assets/customscoreboard/lang/" + c + ".json")) {
                if (in != null) {
                    JsonObject obj = new com.google.gson.Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), JsonObject.class);
                    obj.entrySet().forEach(e -> map.put(e.getKey(), e.getValue().getAsString()));
                }
            } catch (Exception ignored) {}
            return map;
        });
    }

    /** Translate "customscoreboard." + key. */
    public static String str(String key) {
        String full = "customscoreboard." + key;
        String code = "en_us";
        try { code = Minecraft.getInstance().options.languageCode; } catch (Throwable ignored) {}
        String v = load(code).get(full);
        if (v == null) v = load("en_us").get(full);
        return v != null ? v : full;
    }

    public static MutableComponent tr(String key) {
        return new TextComponent(str(key));
    }
}
