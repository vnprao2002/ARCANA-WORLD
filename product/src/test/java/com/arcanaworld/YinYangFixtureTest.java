package com.arcanaworld;

import com.arcanaworld.magic.yinyang.*;
import com.arcanaworld.persistence.PlayerArcanaStore;
import com.arcanaworld.player.*;
import java.nio.file.Path;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static com.arcanaworld.magic.yinyang.YinYangRules.*;
import static org.junit.jupiter.api.Assertions.*;

class YinYangFixtureTest{
    @TempDir Path directory;
    static final Context OK=new Context(true,true,false,false,false);

    @Test void committedManaAndSharedDeadlineSurviveReloadAndDeath() throws Exception{
        var start=PlayerArcana.yinYangFixture();
        var initial=start.magic().yinYang();
        var cast=admit(initial.state(),OK,Form.YIN,4,100,6,4,true,start.mana(),165);
        var spent=start.with(start.mana()-cast.commitment().manaCost(),start.cooldowns(),start.schools(),-160,140)
            .withMagic(start.magic().withYinYang(initial.cast(cast.state())));
        var store=new PlayerArcanaStore(directory.resolve("player.json"));
        store.save(spent);var reload=store.load();
        assertEquals(spent,reload);assertEquals(2835,reload.mana());assertTrue(reload.activeSchool().isEmpty());
        var found=reload.magic().yinYang();
        var shifted=found.shift(toggle(found.state(),OK,135).state());
        assertEquals(Form.YANG,shifted.state().form());assertFalse(shifted.accepts(initial.revision()));
        assertEquals(1200,shifted.state().slotReadyAt(4));assertEquals(1200,shifted.death().state().slotReadyAt(4));
        assertEquals(295,shifted.death().state().toggleReadyAt());assertEquals(Form.YIN,shifted.death().state().form());
        assertNotEquals(shifted.revision(),shifted.death().revision());
    }

    @Test void refundIsLimitedToTheMatchingReservation(){
        var initial=YinYangProfile.fresh();
        var cast=admit(initial.state(),OK,Form.YIN,2,10,6,4,true,100,44);
        var spent=initial.cast(cast.state());
        assertSame(spent,spent.restoreSlot(2,100,0));
        assertEquals(initial,spent.restoreSlot(2,170,0));
        assertEquals(0,spent.restoreSlot(2,170,0).state().slotReadyAt(1));
    }

    @Test void pilotCannotBeAttachedToACanonicalSchool(){
        var normal=PlayerArcana.fullSkillFixture(com.arcanaworld.magic.MagicSchool.FIRE);
        assertThrows(IllegalArgumentException.class,()->normal.withMagic(normal.magic().withYinYang(YinYangProfile.fresh())));
        assertNull(PlayerArcana.unregistered().magic().yinYang());
    }

    @Test void iconAndSharedNativeAimExistForEverySkill() throws Exception{
        var ids=new HashSet<String>();
        for(var form:Form.values())for(var s:skills(form)){
            assertTrue(ids.add(s.id()));assertEquals(s,YinYangRules.find(s.id()).orElseThrow());
            var program=YinYangAim.program(s);
            assertEquals(YinYangAim.placed(s),java.util.Set.of("RECTANGLE_ZONE","ROOT_PATCH").contains(program.shape()));
            try(var png=getClass().getResourceAsStream("/assets/arcanaworld/textures/gui/skills/"+s.id().substring(12)+".png")){
                assertNotNull(png,s.id());var decoded=javax.imageio.ImageIO.read(png);
                assertEquals(32,decoded.getWidth());assertEquals(32,decoded.getHeight());
            }
        }
        assertEquals(8,ids.size());
    }
}
