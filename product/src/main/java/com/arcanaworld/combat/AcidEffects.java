package com.arcanaworld.combat;

import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

/** Multiplicative armor/slow debuff; refreshing never stacks a second modifier. */
public final class AcidEffects {
    private static final Identifier ARMOR=Identifier.of("arcanaworld","caustic_armor");
    private static final Identifier SLOW=Identifier.of("arcanaworld","caustic_slow");
    private static final Map<LivingEntity,Long> ACTIVE=new WeakHashMap<>();
    public static void apply(LivingEntity target,int ticks) {
        if(!(target.getWorld() instanceof ServerWorld world) || !target.isAlive())return;
        ACTIVE.put(target,Math.max(ACTIVE.getOrDefault(target,0L),world.getTime()+ticks));
        var armor=target.getAttributeInstance(EntityAttributes.GENERIC_ARMOR);
        var speed=target.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if(armor!=null){armor.removeModifier(ARMOR);armor.addTemporaryModifier(new EntityAttributeModifier(ARMOR,-.15,EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));}
        if(speed!=null){speed.removeModifier(SLOW);speed.addTemporaryModifier(new EntityAttributeModifier(SLOW,-.40,EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));}
    }
    private static void clear(LivingEntity target) {
        var armor=target.getAttributeInstance(EntityAttributes.GENERIC_ARMOR);if(armor!=null)armor.removeModifier(ARMOR);
        var speed=target.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);if(speed!=null)speed.removeModifier(SLOW);
    }
    public static void read(LivingEntity target,NbtCompound nbt) {
        if(target.getWorld() instanceof ServerWorld world && nbt.contains("arcanaworld:caustic_until")) {
            long until=nbt.getLong("arcanaworld:caustic_until");
            if(until>world.getTime())apply(target,(int)Math.min(Integer.MAX_VALUE,until-world.getTime()));
        }
    }
    public static void write(LivingEntity target,NbtCompound nbt){if(ACTIVE.containsKey(target))nbt.putLong("arcanaworld:caustic_until",ACTIVE.get(target));}
    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server->{
            var iterator=ACTIVE.entrySet().iterator();
            while(iterator.hasNext()) {
                var entry=iterator.next();var entity=entry.getKey();
                if(entity.isRemoved() || !entity.isAlive() || entity.getWorld().getTime()>=entry.getValue()) {clear(entity);iterator.remove();}
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server->ACTIVE.clear());
    }
}
