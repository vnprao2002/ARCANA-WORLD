package com.arcanaworld.data;

import com.google.gson.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PassiveParametersTest {
    private JsonObject resource() throws Exception{try(var in=getClass().getResourceAsStream("/passive_effects.json")){return JsonParser.parseReader(new java.io.InputStreamReader(in)).getAsJsonObject();}}
    @Test void samplesUseCanonicalDefaultsWithoutAddingOtherPassiveEffects(){
        var p=PassiveParameters.current();assertEquals(1,p.fire().damagePerSecond());assertEquals(40,p.fire().durationTicks());assertEquals(140,p.gravity().stanceCooldownTicks());
        assertEquals(160,p.ice().cooldownTicks());assertEquals(20,p.lightning().normalCharge());assertEquals(35,p.lightning().ultimateCharge());assertEquals(3,p.lightning().targets());
    }
    @Test void invalidOrOrphanConfigCannotRelaxLockedCaps() throws Exception{
        var orphan=resource();orphan.add("arcanaworld:unknown",new JsonObject());assertThrows(IllegalArgumentException.class,()->PassiveParameters.parse(orphan));
        var invalid=resource();invalid.getAsJsonObject("arcanaworld:lightning_voltage_reservoir").addProperty("capacity",101);assertThrows(IllegalArgumentException.class,()->PassiveParameters.parse(invalid));
    }
}
