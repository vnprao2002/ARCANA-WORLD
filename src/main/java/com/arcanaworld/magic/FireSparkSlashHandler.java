package com.arcanaworld.magic;

import com.arcanaworld.data.ContentCatalog;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.MinecraftServer;
import java.util.Comparator;
import java.util.UUID;

/** Canonical 1.5x1.5x4 forward slash, 8 Fire damage, at most three targets. */
public final class FireSparkSlashHandler implements CastService.Handler {
    public static final String ID="arcanaworld:fire_spark_slash";
    private final MinecraftServer server;
    private final CastService casts;
    private final PassiveService passives;
    private final com.arcanaworld.player.PlayerStateStore store;
    public FireSparkSlashHandler(MinecraftServer server,CastService casts,PassiveService passives,com.arcanaworld.player.PlayerStateStore store){this.server=server;this.casts=casts;this.passives=passives;this.store=store;}
    @Override public boolean validate(UUID player,ContentCatalog.Skill skill){
        var p=server.getPlayerManager().getPlayer(player);
        return p!=null&&p.isAlive()&&!p.isSpectator()&&skill.id().equals(ID)&&com.arcanaworld.item.LoanUsePolicy.active(p,store);
    }
    @Override public void release(UUID player,ContentCatalog.Skill skill,CastService.Identity identity){
        var p=server.getPlayerManager().getPlayer(player);
        if(p==null)throw new IllegalStateException("Validated caster disappeared");
        p.swingHand(net.minecraft.util.Hand.MAIN_HAND,true);
        var aim=casts.aim(identity).orElseThrow();
        var origin=p.getEyePos();
        var volume=new DirectionalHitVolume(origin.x,origin.y,origin.z,aim.x(),aim.y(),aim.z(),1.5,1.5,4);
        p.getServerWorld().getEntitiesByClass(LivingEntity.class,p.getBoundingBox().expand(5),target->{
            if(target==p||!target.isAlive()||!target.isAttackable()||target.isSpectator()||p.isTeammate(target)||!p.canSee(target))return false;
            if(!com.arcanaworld.item.LoanUsePolicy.target(p,target,store))return false;
            var box=target.getBoundingBox();
            return volume.intersects(box.minX,box.minY,box.minZ,box.maxX,box.maxY,box.maxZ);
        }).stream().sorted(Comparator.comparingDouble((LivingEntity target)->target.squaredDistanceTo(p)).thenComparingInt(LivingEntity::getId))
                .limit(3).forEach(target->{if(passives.skillDamage(casts,identity,target,8)){
                    var hit=target.getBoundingBox().getCenter();casts.confirmedVisualHit(identity,hit.x,hit.y,hit.z);
                }});
    }
}
