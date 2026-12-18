package com.arcanaworld.magic;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;

public final class SkillResources implements SimpleSynchronousResourceReloadListener {
    public static final SkillCatalog CATALOG = new SkillCatalog();
    private static volatile MagicCatalog fullCatalog;
    private static volatile Map<String,SpellProgram> programs=Map.of();
    public static SpellProgram program(String id){var result=programs.get(id);if(result==null)throw new IllegalStateException("Spell program not loaded: "+id);return result;}
    public static MagicCatalog fullCatalog(){var catalog=fullCatalog;if(catalog==null)throw new IllegalStateException("Magic catalog not loaded");return catalog;}
    public static void register() {
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new SkillResources());
    }
    @Override public Identifier getFabricId() { return Identifier.of("arcanaworld", "skills"); }
    @Override public void reload(ResourceManager manager) {
        final MagicCatalog candidate;
        var resource=manager.getResource(Identifier.of("arcanaworld","magic/catalog.json"))
            .orElseThrow(()->new IllegalArgumentException("Complete magic/catalog.json resource missing"));
        try(var reader=resource.getReader()){candidate=MagicCatalog.parse(JsonParser.parseReader(reader).getAsJsonObject());}
        catch(Exception error){throw new IllegalArgumentException("magic/catalog.json: "+error.getMessage(),error);}
        Map<String, JsonObject> files = new TreeMap<>();
        for (var entry : manager.findResources("skills", id -> id.getNamespace().equals("arcanaworld")
                && id.getPath().endsWith(".json")).entrySet()) {
            String file = entry.getKey().toString();
            try (var reader = entry.getValue().getReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                String expectedId = "arcanaworld:" + entry.getKey().getPath().substring(7,
                        entry.getKey().getPath().length() - 5);
                if (!json.has("skill_id") || !expectedId.equals(json.get("skill_id").getAsString()))
                    throw new IllegalArgumentException("skill_id must match resource path " + expectedId);
                files.put(file, json);
            } catch (Exception error) {
                throw new IllegalArgumentException(file + ": " + error.getMessage(), error);
            }
        }
        var executable=new TreeMap<String,SpellProgram>();
        for(var entry:manager.findResources("spell_programs",id->id.getNamespace().equals("arcanaworld")&&id.getPath().endsWith(".json")).entrySet()){
            try(var reader=entry.getValue().getReader()){
                var program=SpellProgram.parse(JsonParser.parseReader(reader).getAsJsonObject());
                candidate.skill(program.id());
                if(executable.putIfAbsent(program.id(),program)!=null)throw new IllegalArgumentException("Duplicate spell program: "+program.id());
            }catch(Exception error){throw new IllegalArgumentException(entry.getKey()+": "+error.getMessage(),error);}
        }
        if(!executable.keySet().equals(candidate.skills().keySet()))throw new IllegalArgumentException("Every canonical skill requires its own numeric execution program");
        CATALOG.reload(files);
        fullCatalog=candidate;
        programs=Map.copyOf(executable);
    }
}
