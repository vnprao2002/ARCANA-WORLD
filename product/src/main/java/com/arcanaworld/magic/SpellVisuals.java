package com.arcanaworld.magic;

import com.arcanaworld.network.SpellVisualPayload;
import java.util.HashSet;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public final class SpellVisuals {
    private SpellVisuals(){}
    public static void send(SpellCast cast,UUID instance,byte phase,Vec3d position,Vec3d direction,Vec3d dimensions,int duration){
        var payload=new SpellVisualPayload(cast.id,instance,cast.owner.getUuid(),Identifier.of(cast.spec.id()),cast.world.getRegistryKey().getValue(),phase,position,direction,dimensions,Math.clamp(duration,0,200));
        boolean main=cast.id.equals(instance);
        var viewers=new HashSet<>(PlayerLookup.around(cast.world,position,64));
        if(main&&phase==SpellVisualPayload.END){
            // A moving caster/target can move the end point outside an earlier viewer's 64-block radius.
            for(var id:cast.telegraphViewers){
                var viewer=cast.world.getServer().getPlayerManager().getPlayer(id);
                if(viewer!=null&&viewer.getServerWorld()==cast.world)viewers.add(viewer);
            }
            cast.telegraphViewers.clear();
        }
        for(var viewer:viewers)if(ServerPlayNetworking.canSend(viewer,SpellVisualPayload.ID)){
            ServerPlayNetworking.send(viewer,payload);
            if(main&&phase==SpellVisualPayload.TELEGRAPH)cast.telegraphViewers.add(viewer.getUuid());
        }
    }
    public static void main(SpellCast c,byte phase,Vec3d center,int duration){
        double r=c.parameter("radius",0);
        // Nova's custom art interprets Y as the authored count, not the height of a collider.
        var dimensions=new Vec3d(c.parameter("width",r*2),c.parameter("visual_shards",c.parameter("height",r*2)),c.parameter("length",r*2));
        send(c,c.id,phase,center,c.direction,dimensions,duration);
    }
    public static void impact(SpellCast c,net.minecraft.entity.LivingEntity target){
        if(c.impactVisuals.size()>=16||!c.impactVisuals.add(target.getUuid()))return;
        send(c,UUID.randomUUID(),SpellVisualPayload.IMPACT,target.getBoundingBox().getCenter(),c.direction,new Vec3d(1,1,1),8);
    }
}
