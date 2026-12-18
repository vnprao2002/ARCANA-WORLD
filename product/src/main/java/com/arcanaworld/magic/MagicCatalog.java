package com.arcanaworld.magic;

import com.google.gson.JsonObject;
import java.util.*;

/** Complete immutable reload candidate. A malformed school cannot partially replace live data. */
public final class MagicCatalog {
    public record School(MagicSchool school,String passiveId,List<SpellSpec> skills){public School{skills=List.copyOf(skills);}}
    private final Map<MagicSchool,School> schools;
    private final Map<String,SpellSpec> skills;
    private MagicCatalog(Map<MagicSchool,School> schools,Map<String,SpellSpec> skills){this.schools=Map.copyOf(schools);this.skills=Map.copyOf(skills);}
    public static MagicCatalog parse(JsonObject json){
        fields(json,"format_version","source","source_sha256","schools");
        if(integer(json,"format_version")!=1)throw new IllegalArgumentException("Unknown magic catalog version");
        if(!text(json,"source").equals("docs/integrated_rework/03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md")||!text(json,"source_sha256").matches("[a-f0-9]{64}"))
            throw new IllegalArgumentException("Invalid magic source metadata");
        var schools=new EnumMap<MagicSchool,School>(MagicSchool.class);var skills=new LinkedHashMap<String,SpellSpec>();var passives=new HashSet<String>();
        for(var element:json.getAsJsonArray("schools")){
            var schoolJson=element.getAsJsonObject();var school=MagicSchool.byId(schoolJson.get("id").getAsString());
            fields(schoolJson,"id","tier","passive_id","passive_architecture","skills");
            if(integer(schoolJson,"tier")!=school.tier()||!text(schoolJson,"passive_architecture").equals(school.passiveType().name()))
                throw new IllegalArgumentException("School tier/passive architecture mismatch: "+school);
            String passive=text(schoolJson,"passive_id");
            if(!passive.matches("arcanaworld:[a-z_]+")||!passives.add(passive))throw new IllegalArgumentException("Invalid/duplicate passive: "+passive);
            var kit=new ArrayList<SpellSpec>();
            for(var skillElement:schoolJson.getAsJsonArray("skills")){
                var s=skillElement.getAsJsonObject();var types=new ArrayList<CastArchetype>();
                fields(s,"id","name_vi","slot","cast_ticks","mana_cost","cooldown_ticks","archetypes","role_spec","geometry_spec","damage_spec","behavior_spec");
                for(var code:s.getAsJsonArray("archetypes")){
                    if(!code.isJsonPrimitive()||!code.getAsJsonPrimitive().isNumber()||code.getAsDouble()!=Math.rint(code.getAsDouble()))throw new IllegalArgumentException("Archetype must be an integer");
                    types.add(CastArchetype.numbered(code.getAsInt()));
                }
                if(types.stream().distinct().count()!=types.size())throw new IllegalArgumentException("Repeated cast archetype");
                var spec=new SpellSpec(text(s,"id"),school,integer(s,"slot"),integer(s,"cast_ticks"),integer(s,"mana_cost"),
                    integer(s,"cooldown_ticks"),types,text(s,"name_vi"),text(s,"role_spec"),text(s,"geometry_spec"),text(s,"damage_spec"),text(s,"behavior_spec"));
                if(spec.slot()!=kit.size()+1||skills.putIfAbsent(spec.id(),spec)!=null)throw new IllegalArgumentException("Duplicate/out-of-order skill: "+spec.id());kit.add(spec);
            }
            if(kit.size()!=4||schools.putIfAbsent(school,new School(school,passive,kit))!=null)throw new IllegalArgumentException("Incomplete/duplicate school: "+school);
        }
        if(schools.size()!=17||skills.size()!=68||passives.size()!=17)throw new IllegalArgumentException("Complete magic catalog required");
        return new MagicCatalog(schools,skills);
    }
    public Map<MagicSchool,School> schools(){return schools;}
    public Map<String,SpellSpec> skills(){return skills;}
    public SpellSpec skill(String id){var value=skills.get(id);if(value==null)throw new IllegalArgumentException("Unknown skill: "+id);return value;}
    public SpellSpec slot(MagicSchool school,int slot){if(slot<1||slot>4)throw new IllegalArgumentException("Slot");return schools.get(school).skills().get(slot-1);}
    private static void fields(JsonObject value,String... expected){
        if(!value.keySet().equals(Set.of(expected)))throw new IllegalArgumentException("Unexpected/missing magic fields: "+value.keySet());
        for(String key:expected)if(value.get(key).isJsonNull())throw new IllegalArgumentException("Required magic field: "+key);
    }
    private static String text(JsonObject value,String key){
        var node=value.get(key);if(!node.isJsonPrimitive()||!node.getAsJsonPrimitive().isString()||node.getAsString().isBlank())throw new IllegalArgumentException("Expected text: "+key);
        return node.getAsString();
    }
    private static int integer(JsonObject value,String key){
        var node=value.get(key);if(!node.isJsonPrimitive()||!node.getAsJsonPrimitive().isNumber())throw new IllegalArgumentException("Expected integer: "+key);
        double number=node.getAsDouble();if(!Double.isFinite(number)||number!=Math.rint(number)||number<0||number>Integer.MAX_VALUE)throw new IllegalArgumentException("Invalid integer: "+key);
        return (int)number;
    }
}
