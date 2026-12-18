package com.arcanaworld.data;
import com.arcanaworld.infusion.InfusionComponents;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class InfusionCatalogTest {
    @Test void allThirtyEightIdsHaveIndependentSourceMetadataAndRequirements(){
        var entries=InfusionCatalog.definitions();assertEquals(38,entries.size());
        assertEquals(38,entries.values().stream().map(InfusionCatalog.Definition::testRequirement).distinct().count());
        for(var d:entries.values()){assertFalse(d.catalyst().isBlank());assertFalse(d.effect().isBlank());assertFalse(d.limits().isBlank());}
        assertEquals(2,entries.get("arcanaworld:last_stand").slotCost());
        assertThrows(UnsupportedOperationException.class,entries::clear);
    }
    @Test void typedComponentsUseSlotCostAndKnownIdentities(){
        assertThrows(IllegalArgumentException.class,()->new InfusionComponents.Applied(List.of("arcanaworld:last_stand","arcanaworld:eternal_temper")));
        assertThrows(IllegalArgumentException.class,()->new InfusionComponents.Applied(List.of("arcanaworld:unknown_infusion")));
        assertDoesNotThrow(()->new InfusionComponents.Applied(List.of("arcanaworld:last_stand","arcanaworld:bulwark")));
    }
}
