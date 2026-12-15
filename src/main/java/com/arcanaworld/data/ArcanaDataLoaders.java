package com.arcanaworld.data;

import com.arcanaworld.skill.SkillDefinition;
import com.arcanaworld.skill.SkillRegistry;
import com.arcanaworld.util.ThrottledLogger;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Dynamic data resource loader for Arcana World.
 * Scans and parses JSON data packs under data/arcanaworld/ on server start and /reload.
 * Employs an atomic pointer swap to ensure thread-safe read access.
 * Fault-tolerant: invalid JSON definitions are rejected and logged via ThrottledLogger without crashing the server.
 */
public final class ArcanaDataLoaders implements SimpleSynchronousResourceReloadListener {
    private static final Logger LOGGER = LoggerFactory.getLogger("arcanaworld-dataloaders");
    private static final Identifier ID = Identifier.of("arcanaworld", "data_loaders");

    private static final AtomicReference<Map<Identifier, JsonObject>> LOADED_DATA =
            new AtomicReference<>(Collections.emptyMap());

    public static final ArcanaDataLoaders INSTANCE = new ArcanaDataLoaders();

    private ArcanaDataLoaders() {
    }

    @Override
    public Identifier getFabricId() {
        return ID;
    }

    @Override
    public void reload(ResourceManager manager) {
        Map<Identifier, JsonObject> newMap = new HashMap<>();
        String prefix = "arcanaworld_data";

        for (Map.Entry<Identifier, Resource> entry : manager.findResources(prefix, id -> id.getPath().endsWith(".json")).entrySet()) {
            Identifier fileId = entry.getKey();
            try (Reader reader = new InputStreamReader(entry.getValue().getInputStream(), StandardCharsets.UTF_8)) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                newMap.put(fileId, json);
            } catch (Exception e) {
                ThrottledLogger.warn(LOGGER, "ARC-ERR-DATA-001",
                        "Failed to parse data JSON from {}: {}", fileId, e.getMessage());
            }
        }

        LOADED_DATA.set(Collections.unmodifiableMap(newMap));

        Map<Identifier, SkillDefinition> loadedSkills = new HashMap<>();
        for (Map.Entry<Identifier, Resource> entry : manager.findResources("skills", id -> id.getPath().endsWith(".json")).entrySet()) {
            Identifier fileId = entry.getKey();
            try (Reader reader = new InputStreamReader(entry.getValue().getInputStream(), StandardCharsets.UTF_8)) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                SkillDefinition def = SkillDefinition.fromJson(json);
                loadedSkills.put(def.skillId(), def);
            } catch (Exception e) {
                ThrottledLogger.warn(LOGGER, "ARC-ERR-DATA-002",
                        "Failed to load skill definition from {}: {}", fileId, e.getMessage());
            }
        }
        SkillRegistry.applyLoadedDefinitions(loadedSkills);

        LOGGER.info("[ArcanaDataLoaders] Successfully loaded {} generic data definitions and {} skill definitions",
                newMap.size(), loadedSkills.size());
    }

    public static Map<Identifier, JsonObject> getLoadedData() {
        return LOADED_DATA.get();
    }

    public static JsonObject getData(Identifier id) {
        return LOADED_DATA.get().get(id);
    }

    /**
     * Parsing helper for isolated unit tests without full Minecraft ResourceManager.
     */
    public static JsonObject parseJsonSafely(String jsonString, String debugContext) {
        try {
            return JsonParser.parseString(jsonString).getAsJsonObject();
        } catch (Exception e) {
            ThrottledLogger.warn(LOGGER, "ARC-ERR-DATA-001",
                    "Invalid JSON in context {}: {}", debugContext, e.getMessage());
            return null;
        }
    }
}
