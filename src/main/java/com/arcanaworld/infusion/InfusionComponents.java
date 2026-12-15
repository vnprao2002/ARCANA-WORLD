package com.arcanaworld.infusion;

import com.mojang.serialization.Codec;
import net.minecraft.component.ComponentType;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import java.util.List;

/** Typed, persistent item data. No display-name or legacy custom-NBT eligibility. */
public final class InfusionComponents {
    public record Applied(List<String> ids) {
        public Applied {
            ids = List.copyOf(ids);
            if (ids.size() > 3 || ids.stream().distinct().count() != ids.size()
                    || ids.stream().anyMatch(id -> !id.matches("arcanaworld:[a-z0-9_]+")))
                throw new IllegalArgumentException("Invalid infusion list");
            if(!com.arcanaworld.data.InfusionCatalog.definitions().keySet().containsAll(ids)
                ||ids.stream().mapToInt(id->com.arcanaworld.data.InfusionCatalog.definitions().get(id).slotCost()).sum()>3)
                throw new IllegalArgumentException("Unknown infusion or slot budget exceeded");
        }
    }
    public static final Codec<Applied> CODEC = Codec.STRING.listOf().xmap(Applied::new, Applied::ids);
    public static final ComponentType<Applied> APPLIED = ComponentType.<Applied>builder().codec(CODEC).build();
    public static void register() {
        Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of("arcanaworld", "applied_infusions"), APPLIED);
    }
    public static boolean lastStand(ItemStack stack) {
        Applied applied = stack.get(APPLIED);
        return applied != null && applied.ids().contains("arcanaworld:last_stand");
    }
    private InfusionComponents() {}
}
