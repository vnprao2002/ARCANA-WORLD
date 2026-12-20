package com.arcanaworld.magic;

import com.google.gson.JsonParser;
import net.minecraft.util.math.Vec3d;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SpellAimTest {
    @Test void allNativeSkillsHaveAnExplicitModeAndKeepTheirAnchors() throws Exception {
        try(var stream=getClass().getResourceAsStream("/data/arcanaworld/magic/catalog.json")){
            assertNotNull(stream);
            var catalog=MagicCatalog.parse(JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject());
            int verified=0;
            for(var school:catalog.schools().values())for(var spec:school.skills()){
                try(var resource=getClass().getResourceAsStream("/data/arcanaworld/spell_programs/"+spec.id().substring(spec.id().indexOf(':')+1)+".json")){
                    assertNotNull(resource,spec.id());
                    var program=SpellProgram.parse(JsonParser.parseReader(new InputStreamReader(resource,StandardCharsets.UTF_8)).getAsJsonObject());
                    assertNotNull(SpellAim.mode(program.shape()));verified++;
                }
            }
            assertEquals(68,verified);
        }
        for(var s:List.of("SELF_HEAL","DOME","SELF_SHATTER"))assertEquals(SpellAim.Mode.CASTER,SpellAim.mode(s));
        for(var s:List.of("SWAP","SINGLE","TETHER","PARADOX"))assertEquals(SpellAim.Mode.ENTITY,SpellAim.mode(s));
        for(var s:List.of("BOX","DASH","SELF_CONE","RIFT_LINE","WAVE"))assertEquals(SpellAim.Mode.DIRECTION,SpellAim.mode(s));
        assertEquals(SpellAim.Mode.GROUND,SpellAim.mode("SKYFALL"));
        assertEquals(SpellAim.Mode.POINT,SpellAim.mode("PORTAL_BARRAGE"));
        assertEquals(SpellAim.Mode.WALL,SpellAim.mode("WALL"));
        assertThrows(IllegalArgumentException.class,()->SpellAim.mode("UNDEFINED"));
    }
    @Test void noRangeAllowanceAndOnlyBoundedClientCameraAgreement(){
        assertTrue(SpellAim.within(Vec3d.ZERO,new Vec3d(0,0,8),8));
        assertFalse(SpellAim.within(Vec3d.ZERO,new Vec3d(8.01,0,0),8));
        assertFalse(SpellAim.within(Vec3d.ZERO,new Vec3d(3,7.5,0),8));
        var base=new Vec3d(0,0,1);
        assertTrue(SpellAim.angularAgreement(base,new Vec3d(.10,0,1)));
        assertFalse(SpellAim.angularAgreement(base,new Vec3d(1,0,0)));
        assertFalse(SpellAim.angularAgreement(base,Vec3d.ZERO));
        assertFalse(SpellAim.angularAgreement(base,new Vec3d(Double.NaN,0,1)));
    }
    @Test void exactChunkTraceDoesNotBridgeMissingChunksOrCorner(){
        var start=new Vec3d(15,64,15);
        assertEquals(1,SpellAim.loadedFraction(start,new Vec3d(18,64,18),(x,z)->1));
        assertEquals(0,SpellAim.loadedFraction(start,new Vec3d(18,64,18),(x,z)->0));
        assertTrue(SpellAim.loadedFraction(start,new Vec3d(18,64,18),(x,z)->x==1&&z==0?0:1)<1.0/3);
        assertTrue(SpellAim.loadedFraction(new Vec3d(-15,64,-15),new Vec3d(-18,64,-18),(x,z)->x==-1&&z==-2?0:1)<1.0/3);
    }
    @Test void mixedWallGuideSeparatesPlacementContactAndObstruction(){
        var open=SpellAim.WallCellStatus.classify(false,false);
        var earthOccupied=SpellAim.WallCellStatus.classify(true,false);
        var iceContact=SpellAim.WallCellStatus.classify(true,true);
        assertEquals(SpellAim.WallCellStatus.PLACEABLE,open);
        assertEquals(SpellAim.WallCellStatus.BLOCKED,earthOccupied);
        assertEquals(SpellAim.WallCellStatus.CONTACT_ONLY,iceContact);
        assertEquals(SpellAim.Status.READY,SpellAim.wallAdmission(Stream.of(earthOccupied,open)));
        assertEquals(SpellAim.Status.BLOCKED,SpellAim.wallAdmission(Stream.of(earthOccupied)));
        assertEquals(SpellAim.Status.READY,SpellAim.wallAdmission(Stream.of(iceContact)));
    }
    @Test void earthAndIceWallRangesStayFixedAndDifferent() throws Exception {
        var ids=List.of("earth_bulwark_wall","ice_glacial_wall");
        for(int i=0;i<ids.size();i++){
            try(var resource=getClass().getResourceAsStream("/data/arcanaworld/spell_programs/"+ids.get(i)+".json")){
                assertNotNull(resource);
                var program=SpellProgram.parse(JsonParser.parseReader(new InputStreamReader(resource,StandardCharsets.UTF_8)).getAsJsonObject());
                assertEquals(SpellAim.Mode.WALL,SpellAim.mode(program.shape()));
                assertEquals(3.0+i,program.value("range"));
                assertEquals(5,program.ticks("width"));
                assertEquals(3,program.ticks("height"));
            }
        }
    }
    @Test void rolledBackReservationDoesNotClobberAnotherRegenUpdate(){
        assertEquals(77,SpellRuntime.restoreAimRegen(48,100,140,77));
        assertEquals(200,SpellRuntime.restoreAimRegen(48,100,200,77));
        assertEquals(140,SpellRuntime.restoreAimRegen(18,100,140,77));
    }
}
