package com.arcanaworld.magic;

import java.util.*;
import net.minecraft.util.math.Vec3d;

/** Shared zone interaction, keyed by the actual cast and world, not by a mob-specific classifier. */
public final class SpellFields {
    private record Field(SpellCast cast,Vec3d center,double radius,long end,boolean temporal){}
    private static final List<Field> FIELDS=new ArrayList<>();
    private SpellFields(){}
    public static void add(SpellCast c,Vec3d center,double radius,int duration,boolean temporal){FIELDS.add(new Field(c,center,radius,c.world.getServer().getOverworld().getTime()+duration,temporal));}
    private static void prune(){FIELDS.removeIf(f->!f.cast.ownerPresent()||f.cast.world.getServer().getOverworld().getTime()>f.end);}
    public static boolean temporal(SpellCast c,Vec3d point){prune();return FIELDS.stream().anyMatch(f->f.temporal&&f.cast.world==c.world&&!allied(c,f.cast)&&point.squaredDistanceTo(f.center)<=f.radius*f.radius);}
    public static void gravity(SpellCast c,ProjectileFlight flight,Vec3d point){prune();for(var f:FIELDS)if(!f.temporal&&f.cast.world==c.world&&allied(c,f.cast)&&point.squaredDistanceTo(f.center)<=f.radius*f.radius){
        flight.gravitationalCrossing(f.cast.id,new ProjectileFlight.Vector(f.center.x,f.center.y,f.center.z));return;
    }}
    public static UUID gravityZone(SpellCast c,UUID expected,Vec3d point){
        if(expected==null)return null;
        prune();
        return FIELDS.stream().filter(f->!f.temporal&&expected.equals(f.cast.id)&&f.cast.world==c.world&&allied(c,f.cast)&&point.squaredDistanceTo(f.center)<=f.radius*f.radius).map(f->f.cast.id).findFirst().orElse(null);
    }
    private static boolean allied(SpellCast a,SpellCast b){return a.owner.getUuid().equals(b.owner.getUuid())||a.owner.isTeammate(b.owner);}
    public static void clear(){FIELDS.clear();}
}
