package com.arcanaworld.validation.mixin;

import com.arcanaworld.transaction.TransactionJournal;
import com.arcanaworld.validation.RecoveryGameTest;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.nio.file.Path;
import java.util.*;

/** Dev-only crash injection before startup recovery; absent from production JAR. */
@Mixin(TransactionJournal.class)
public abstract class JournalRecoveryMixin {
    @org.spongepowered.asm.mixin.Shadow(remap=false) @org.spongepowered.asm.mixin.Final private Path world;
    @Inject(method="recover",at=@At("HEAD"),remap=false)
    private void recoveryCheckpoint(CallbackInfo ci){
        if("recover_crash".equals(System.getProperty("arcanaworld.recovery.phase")))((TransactionJournal)(Object)this).checkpoint((at,id)->RecoveryGameTest.checkpoint(world,at,id));
    }
    @ModifyVariable(method="execute",at=@At("HEAD"),argsOnly=true,remap=false)
    private List<TransactionJournal.Mutation> reorder(List<TransactionJournal.Mutation> changes){
        String scenario=System.getProperty("arcanaworld.recovery.scenario","");
        if(!scenario.equals("mod_saved")&&!scenario.endsWith("__mod_saved"))return changes;
        var reversed=new ArrayList<>(changes);Collections.reverse(reversed);return reversed;
    }
}
