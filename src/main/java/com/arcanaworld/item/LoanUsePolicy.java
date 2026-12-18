package com.arcanaworld.item;
import com.arcanaworld.entity.CausticSpiderEntity;
import com.arcanaworld.player.*;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;

/** Server-authoritative usage binding; ordinary owned equipment takes the unmodified path. */
public final class LoanUsePolicy {
    public static boolean active(ServerPlayerEntity player,PlayerStateStore store){
        var contract=player.getMainHandStack().get(LoanComponents.CONTRACT);if(contract==null)return true;
        var progress=store.onboarding(player.getUuid());return contract.owner().equals(player.getUuid())&&contract.loan().equals(progress.loan())&&progress.stage()==OnboardingProgress.Stage.ACTIVE;
    }
    public static boolean target(ServerPlayerEntity player,Entity target,PlayerStateStore store){
        if(!LoanComponents.borrowed(player.getMainHandStack()))return true;
        return active(player,store)&&target instanceof CausticSpiderEntity spider&&player.getUuid().equals(spider.trainingOwner())&&store.onboarding(player.getUuid()).encounter().equals(spider.encounter());
    }
    private LoanUsePolicy(){}
}
