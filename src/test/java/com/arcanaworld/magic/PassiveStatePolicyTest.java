package com.arcanaworld.magic;

import com.arcanaworld.player.PlayerStateStore;
import com.arcanaworld.data.ContentCatalog;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class PassiveStatePolicyTest {
    @Test void chargeConsumptionIsAtomicAndCannotUnderflow(){
        var s=new PlayerStateStore();var id=UUID.randomUUID();s.progress(id,3,"arcanaworld:lightning",4,1);s.combat(id);
        for(int i=0;i<5;i++)assertTrue(s.charge(id,true));assertEquals(100,s.view(id).charge());
        assertTrue(s.consumeCharge(id,100));assertFalse(s.consumeCharge(id,100));assertEquals(0,s.view(id).charge());
        assertThrows(IllegalArgumentException.class,()->s.consumeCharge(id,0));
    }
    @Test void resetByDeathPreservesAllSourceDeadlines(){
        var s=new PlayerStateStore();var id=UUID.randomUUID();s.progress(id,3,"arcanaworld:gravity",4,1);s.toggle(id,false,false);
        s.cooldown(id,"arcanaworld:ice_frost_reaction",160);s.cooldown(id,"arcanaworld:lightning_voltage_reservoir",280);
        var before=s.view(id).cooldowns();s.death(id,new ContentCatalog.Snapshot(1,ContentCatalog.schools(),Map.of()));
        var restored=PlayerStateStore.load(s.save());assertEquals(before,restored.view(id).cooldowns());assertFalse(restored.view(id).stance());
    }
}
