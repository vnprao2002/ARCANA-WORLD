package com.arcanaworld.presentation;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CastFeedbackLabelTest {
    private static final String PREFIX="hud.arcanaworld.feedback.";

    @Test void onlyYinYangSlotZeroRepresentsAFormSwitchCooldown(){
        assertEquals(PREFIX+"form_cooldown",CastFeedbackLabel.key("COOLDOWN",0,true));
        assertEquals(PREFIX+"cooldown",CastFeedbackLabel.key("COOLDOWN",0,false));
        for(int slot=1;slot<=4;slot++)assertEquals(PREFIX+"cooldown",CastFeedbackLabel.key("COOLDOWN",slot,true));
        assertEquals(PREFIX+"invalid_target",CastFeedbackLabel.key("INVALID_TARGET",4,false));
        assertEquals(PREFIX+"cast_failed_insufficient_mana",CastFeedbackLabel.key("CAST_FAILED_INSUFFICIENT_MANA",4,true));
    }

    @Test void bothLocalesHaveDistinctLabelsAndGenericInvalidAimIsNotARangeClaim() throws Exception {
        for(String locale:List.of("en_us","vi_vn")){
            try(var in=getClass().getResourceAsStream("/assets/arcanaworld/lang/"+locale+".json")){
                assertNotNull(in);
                var labels=JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
                String generic=labels.get(PREFIX+"invalid_target").getAsString();
                assertFalse(generic.contains("out of reach")||generic.contains("ngoài tầm"));
                assertNotEquals(labels.get(PREFIX+"cooldown").getAsString(),labels.get(PREFIX+"form_cooldown").getAsString());
            }
        }
    }
}
