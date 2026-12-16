package com.arcanaworld.validation;
import com.arcanaworld.data.ContentCatalog;
import com.arcanaworld.magic.SkillContract;
import com.arcanaworld.player.PlayerStateStore;
import com.arcanaworld.magic.CastService;
import com.arcanaworld.magic.OwnedResources;
import com.arcanaworld.network.EventWindow;
import com.arcanaworld.combat.RescuePolicy;
import com.arcanaworld.network.RuntimeMessage;

import com.google.gson.*;
import org.junit.jupiter.api.Test;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class FoundationTest {
    @Test void confirmedHitsStayOnOneReleaseAndCannotBeAddedAfterCompletion() throws Exception {
        var content=catalog();var store=new PlayerStateStore();var player=player(store,"fire",1);
        store.loadout(player,List.of("arcanaworld:fire_spark_slash","","",""),content.current());
        var casts=new CastService(content,store);
        casts.register("arcanaworld:fire_spark_slash",new CastService.Handler(){
            public boolean validate(UUID id,ContentCatalog.Skill skill){return true;}
            public void release(UUID id,ContentCatalog.Skill skill,CastService.Identity cast){
                for(int i=0;i<3;i++)casts.confirmedVisualHit(cast,i,1,2);
                assertThrows(IllegalStateException.class,()->casts.confirmedVisualHit(cast,4,1,2));
            }
        });
        var result=casts.request(player,request(casts,content,1),true,false);assertTrue(result.accepted());
        assertThrows(IllegalStateException.class,()->casts.confirmedVisualHit(result.cast(),0,1,2));
        for(int i=0;i<4;i++){store.tick(List.of());casts.tick();}
        var events=casts.drain();var releases=events.stream().filter(e->e.phase()==CastService.Phase.RELEASE).toList();
        assertEquals(1,releases.size());assertEquals(3,releases.getFirst().hits().size());
        assertEquals(new CastService.VisualHit(2,1,2),releases.getFirst().hits().getLast());
        assertThrows(UnsupportedOperationException.class,()->releases.getFirst().hits().clear());
        assertThrows(IllegalStateException.class,()->casts.confirmedVisualHit(result.cast(),0,1,2));
        assertThrows(IllegalArgumentException.class,()->new CastService.VisualHit(Double.NaN,1,2));
    }
    @Test void corruptClockOverflowAndUnknownSavedLoadoutAreRejected(){
        var store=new PlayerStateStore();var id=UUID.randomUUID();store.view(id);var overflow=store.save();
        overflow.add("clock",new JsonPrimitive(new java.math.BigInteger("18446744073709551616")));
        assertThrows(IllegalArgumentException.class,()->PlayerStateStore.load(overflow));
        var unknown=store.save();unknown.getAsJsonObject("players").getAsJsonObject(id.toString()).getAsJsonArray("loadout").set(0,new JsonPrimitive("arcanaworld:unknown_skill"));
        assertThrows(IllegalArgumentException.class,()->PlayerStateStore.load(unknown));
    }
    @Test void networkIntentRejectsOversizedAndNestedPayloadsBeforeJsonParsing(){
        assertThrows(IllegalArgumentException.class,()->new RuntimeMessage.Intent("x".repeat(2049)));
        assertThrows(IllegalArgumentException.class,()->new RuntimeMessage.Intent("{\"kind\":\"hello\",\"nested\":{\"x\":1}}"));
        assertThrows(IllegalArgumentException.class,()->new RuntimeMessage.Intent("{\"kind\":\"hello\",\"array\":[1]}"));
        assertDoesNotThrow(()->new RuntimeMessage.Intent("{\"kind\":\"stance\"}"));
    }
    @Test void childResourcesSharePlayerCapsAndExpireExactlyOnce(){var r=new OwnedResources();UUID owner=UUID.randomUUID(),session=UUID.randomUUID();var a=new CastService.Identity(session,1);var b=new CastService.Identity(session,2);r.bind(a,owner);r.bind(b,owner);int[] clean={0};
        for(int i=0;i<12;i++)assertTrue(r.acquire(i%2==0?a:b,OwnedResources.Kind.PROJECTILE,0,500,()->clean[0]++).isPresent());
        assertTrue(r.acquire(b,OwnedResources.Kind.PROJECTILE,0,20,()->{}).isEmpty());r.tick(99);assertEquals(12,r.count());r.tick(100);r.tick(200);assertEquals(12,clean[0]);assertEquals(0,r.count());
        r.acquire(a,OwnedResources.Kind.ZONE,200,5,()->clean[0]++);r.cleanup(owner);r.cleanup(owner);assertEquals(13,clean[0]);
    }
    @Test void ordinaryDeathDebitIsIdempotentAcrossRestart(){var s=new PlayerStateStore();var id=UUID.randomUUID();s.credits(id,750);
        var receipt=s.recordOrdinaryDeath(id,1,true);assertTrue(receipt.insured());assertEquals(250,s.view(id).credits());
        var restored=PlayerStateStore.load(s.save());assertEquals(receipt,restored.recordOrdinaryDeath(id,1,true));assertEquals(250,restored.view(id).credits());
        assertFalse(restored.recordOrdinaryDeath(id,2,true).insured());assertEquals(250,restored.view(id).credits());
        assertThrows(IllegalArgumentException.class,()->restored.recordOrdinaryDeath(id,1,true));
    }
    @Test void geometryAndExecutionCannotBeCollapsedIntoLegacyAoe(){
        assertThrows(IllegalStateException.class,()->SkillContract.legacyAudit("arcanaworld:x","arcanaworld:fire",4).requireExecutable());
        var contract=new SkillContract(SkillContract.Selection.DIRECTION,SkillContract.Execution.WALL,SkillContract.Geometry.ORIENTED_BOX,new SkillContract.Timeline(4,20,0),new SkillContract.Presentation("ENVIRONMENTAL",true),new SkillContract.Visuals("wall","earth"));
        assertThrows(IllegalStateException.class,contract::requireExecutable);
    }
    @Test void lightningUsesVoltageRatherThanGenericThreeStacks(){var s=new PlayerStateStore();var id=player(s,"lightning",4);s.combat(id);
        s.charge(id,true,false);s.charge(id,true,true);assertEquals(55,s.view(id).charge());
        var restored=PlayerStateStore.load(s.save());for(int i=0;i<260;i++)restored.tick(List.of(id));assertEquals(50,restored.view(id).charge());
    }
    static List<JsonObject> definitions() throws Exception {
        try(var paths=Files.walk(Path.of("src/main/resources/data/arcanaworld/skills"))){
            List<JsonObject> result=new ArrayList<>();
            for(var p:paths.filter(p->p.toString().endsWith(".json")).toList())result.add(JsonParser.parseString(Files.readString(p)).getAsJsonObject());
            return result;
        }
    }
    static ContentCatalog catalog() throws Exception {var c=new ContentCatalog();c.reload(definitions());return c;}
    static UUID player(PlayerStateStore s,String school,int elemental){UUID id=UUID.randomUUID();s.progress(id,3,"arcanaworld:"+school,elemental,1);return id;}
    @Test void immutableCanonicalSnapshotAndTaxonomy() throws Exception {
        var snapshot=catalog().current();assertEquals(68,snapshot.skills().size());assertEquals(17,snapshot.schools().size());
        assertEquals(6,snapshot.schools().values().stream().filter(s->s.type()==ContentCatalog.PassiveType.C).count());
        assertEquals(ContentCatalog.PassiveType.C,snapshot.schools().get("arcanaworld:ice").type());
        assertThrows(UnsupportedOperationException.class,()->snapshot.skills().clear());
    }
    @Test void reloadRejectsDuplicateMissingOrInvalidWithoutPublishing() throws Exception {
        var c=catalog();var old=c.current();var data=definitions();data.add(data.getFirst().deepCopy());
        assertThrows(IllegalArgumentException.class,()->c.reload(data));assertSame(old,c.current());
        data.removeLast();data.removeLast();assertThrows(IllegalArgumentException.class,()->c.reload(data));assertSame(old,c.current());
        var invalid=definitions();invalid.getFirst().addProperty("mana_cost",2.5);
        assertThrows(IllegalArgumentException.class,()->c.reload(invalid));assertSame(old,c.current());
        var orphan=definitions();orphan.getFirst().addProperty("skill_id","arcanaworld:orphan");orphan.getFirst().getAsJsonObject("presentation").addProperty("vfx_id","arcanaworld:orphan");
        assertThrows(IllegalArgumentException.class,()->c.reload(orphan));assertSame(old,c.current());
    }
    @Test void initialFailureDoesNotCreateEmptyCatalog(){var c=new ContentCatalog();assertThrows(IllegalArgumentException.class,()->c.reload(List.of()));assertThrows(IllegalStateException.class,c::current);}
    @Test void reservationNeverOverspendsAndCannotBeCommittedTwice(){var s=new PlayerStateStore();var id=UUID.randomUUID();var a=UUID.randomUUID();var b=UUID.randomUUID();
        assertTrue(s.reserve(id,a,70));assertFalse(s.reserve(id,b,40));assertEquals(100,s.view(id).mana());
        assertTrue(s.commit(id,a,"skill",20));assertFalse(s.commit(id,a,"skill",20));assertEquals(30,s.view(id).mana());assertEquals(0,s.outstanding(id));}
    @Test void cancelAndSwitchReleaseReservationsWithoutManaCost(){var s=new PlayerStateStore();var id=player(s,"fire",4);var token=UUID.randomUUID();
        s.reserve(id,token,80);s.switchSchool(id,"arcanaworld:fire");assertEquals(0,s.outstanding(id));assertEquals(100,s.view(id).mana());}
    @Test void restartPreservesLogicalClockIcdAndCapsuleWindow(){var s=new PlayerStateStore();var id=player(s,"light",4);
        s.cooldown(id,"rescue:light",18000);assertEquals(60,s.capsule(id,false));
        for(int i=0;i<120;i++)s.tick(List.of());assertEquals(60,s.capsule(id,false));
        var loaded=PlayerStateStore.load(s.save());assertEquals(120,loaded.clock());assertFalse(loaded.ready(id,"rescue:light"));
        for(int i=0;i<120;i++)loaded.tick(List.of());assertEquals(30,loaded.capsule(id,false));
        loaded.death(id,emptySnapshot());assertFalse(loaded.ready(id,"rescue:light"));assertEquals(225,loaded.view(id).mana());}
    static ContentCatalog.Snapshot emptySnapshot(){return new ContentCatalog.Snapshot(1,ContentCatalog.schools(),Map.of());}
    @Test void corruptStateAndFutureSchemaAreRejected(){var s=new PlayerStateStore();var id=player(s,"fire",4);var json=s.save();json.addProperty("schema",222);
        var future=json;assertThrows(IllegalArgumentException.class,()->PlayerStateStore.load(future));json=s.save();json.getAsJsonObject("players").getAsJsonObject(id.toString()).addProperty("mana",-1);
        var invalid=json;assertThrows(IllegalArgumentException.class,()->PlayerStateStore.load(invalid));}
    @Test void passiveStanceSwitchAndTypeCUseSingleActiveSchool(){var s=new PlayerStateStore();var id=player(s,"metal",4);
        assertTrue(s.toggle(id,false,false));assertFalse(s.toggle(id,false,false));assertTrue(s.view(id).stance());
        s.progress(id,3,"arcanaworld:water",4,1);assertFalse(s.view(id).stance());assertFalse(s.toggle(id,false,false));
        assertFalse(s.trigger(id,"arcanaworld:ice_frost_reaction",160,true));assertTrue(s.trigger(id,"arcanaworld:water_tidal_response",160,true));
        assertFalse(s.trigger(id,"arcanaworld:water_tidal_response",160,true));}
    @Test void chargeRequiresHostileCombatAndCannotFarmOutsideCombat(){var s=new PlayerStateStore();var id=player(s,"chaos",4);
        assertFalse(s.charge(id,true));s.combat(id);assertFalse(s.charge(id,false));assertTrue(s.charge(id,true));assertEquals(1,s.view(id).charge());}
    @Test void rescueSelectionDoesNotConsumeAndGraceIsNotDamageImmunity(){var s=new PlayerStateStore();var id=player(s,"light",4);
        assertEquals(RescuePolicy.Source.NONE,RescuePolicy.resolve(s,id,10,9,false,true,true));
        assertEquals(RescuePolicy.Source.LIGHT,RescuePolicy.resolve(s,id,10,10,false,true,true));assertTrue(s.ready(id,"rescue:light"));
        RescuePolicy.succeeded(s,id,RescuePolicy.Source.LIGHT);assertFalse(s.ready(id,"rescue:light"));
        assertEquals(RescuePolicy.Source.NONE,RescuePolicy.resolve(s,id,10,20,false,true,true));
        for(int i=0;i<200;i++)s.tick(List.of());assertEquals(RescuePolicy.Source.PHOENIX,RescuePolicy.resolve(s,id,10,10,false,true,true));
        assertTrue(s.ready(id,"rescue:phoenix"));}
    static CastService.Request request(CastService c,ContentCatalog content,long id){return new CastService.Request(c.session(),content.current().revision(),id,0,"minecraft:overworld",0,0,1);}
    @Test void releaseUsesNormalizedAcceptedAimAndDropsItAfterCompletion() throws Exception {
        var content=catalog();var store=new PlayerStateStore();var player=player(store,"fire",1);
        store.loadout(player,List.of("arcanaworld:fire_spark_slash","","",""),content.current());
        var casts=new CastService(content,store);List<CastService.Aim> observed=new ArrayList<>();
        casts.register("arcanaworld:fire_spark_slash",new CastService.Handler(){
            public boolean validate(UUID id,ContentCatalog.Skill skill){return true;}
            public void release(UUID id,ContentCatalog.Skill skill,CastService.Identity cast){observed.add(casts.aim(cast).orElseThrow());}
        });
        var result=casts.request(player,new CastService.Request(casts.session(),content.current().revision(),1,0,"minecraft:overworld",1,0,1),true,false);
        assertTrue(result.accepted());assertTrue(casts.aim(result.cast()).isEmpty());
        for(int i=0;i<3;i++){store.tick(List.of());casts.tick();}assertTrue(observed.isEmpty());
        store.tick(List.of());casts.tick();
        assertEquals(1,observed.size());assertEquals(Math.sqrt(.5),observed.getFirst().x(),1e-10);
        assertEquals(0,observed.getFirst().y());assertEquals(Math.sqrt(.5),observed.getFirst().z(),1e-10);
        assertTrue(casts.aim(result.cast()).isEmpty());assertEquals(86,store.view(player).mana());
    }
    @Test void unmappedSkillNeverFallsBackOrConsumesMana() throws Exception {var content=catalog();var s=new PlayerStateStore();var id=player(s,"fire",4);s.loadout(id,List.of("arcanaworld:fire_spark_slash","","",""),content.current());
        var c=new CastService(content,s);assertEquals("UNMAPPED_EXECUTION_R4_REQUIRED",c.request(id,request(c,content,1),true,false).reason());assertEquals(100,s.view(id).mana());assertTrue(c.drain().isEmpty());}
    @Test void castCancelReloadAndDuplicateAreIsolated() throws Exception {var content=catalog();var s=new PlayerStateStore();var id=player(s,"fire",4);s.loadout(id,List.of("arcanaworld:fire_spark_slash","","",""),content.current());
        var c=new CastService(content,s);List<Long> released=new ArrayList<>();c.register("arcanaworld:fire_spark_slash",new CastService.Handler(){public boolean validate(UUID p,ContentCatalog.Skill k){return true;}public void release(UUID p,ContentCatalog.Skill k,CastService.Identity cast){released.add(cast.cast());}});
        assertTrue(c.request(id,request(c,content,1),true,false).accepted());assertEquals(14,s.outstanding(id));
        assertEquals("DUPLICATE_REQUEST",c.request(id,request(c,content,1),true,false).reason());c.cancel(id);assertEquals(0,s.outstanding(id));assertEquals(100,s.view(id).mana());assertTrue(released.isEmpty());
        var accepted=c.request(id,request(c,content,2),true,false);assertTrue(accepted.accepted());content.reload(definitions());
        for(int i=0;i<4;i++){s.tick(List.of());c.tick();}assertEquals(1,released.size());assertEquals(86,s.view(id).mana());assertFalse(s.ready(id,"arcanaworld:fire_spark_slash"));
        assertNotEquals(accepted.cast(),c.drain().getFirst().cast());}
    @Test void staleSessionAndIntentAreRejectedBeforeReservation() throws Exception {var content=catalog();var s=new PlayerStateStore();var c=new CastService(content,s);var id=UUID.randomUUID();
        var req=new CastService.Request(UUID.randomUUID(),1,1,0,"minecraft:overworld",0,0,1);assertFalse(c.request(id,req,true,false).accepted());assertEquals(0,s.outstanding(id));}
    @Test void eventWindowAcceptsReorderedUniqueImpactButNotTerminalRevival(){var session=UUID.randomUUID();var id=new CastService.Identity(session,1);var window=new EventWindow(session,"minecraft:overworld",4,100);
        assertTrue(window.accept(new CastService.Event(id,2,2,"minecraft:overworld","x",CastService.Phase.IMPACT,0),1));
        assertTrue(window.accept(new CastService.Event(id,1,1,"minecraft:overworld","x",CastService.Phase.IMPACT,0),1));
        assertFalse(window.accept(new CastService.Event(id,1,1,"minecraft:overworld","x",CastService.Phase.IMPACT,0),1));
        assertTrue(window.accept(new CastService.Event(id,3,3,"minecraft:overworld","x",CastService.Phase.END,1),2));
        assertFalse(window.accept(new CastService.Event(id,4,0,"minecraft:overworld","x",CastService.Phase.START,1),2));}
}
