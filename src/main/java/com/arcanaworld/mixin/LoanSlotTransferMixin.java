package com.arcanaworld.mixin;
import com.arcanaworld.item.*;
import com.arcanaworld.runtime.ArcanaRuntime;
import net.minecraft.network.packet.c2s.play.*;
import net.minecraft.server.network.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class LoanSlotTransferMixin {
    @Shadow public ServerPlayerEntity player;
    @Inject(method="onClickSlot",at=@At("HEAD"),cancellable=true)
    private void arcanaworld$loanTransfer(ClickSlotC2SPacket packet,CallbackInfo callback){
        if(ArcanaRuntime.enabled()&&player.getServer().isOnThread()&&LoanInventoryPolicy.blockedClick(player,packet)){player.currentScreenHandler.syncState();callback.cancel();}
    }
    @Inject(method="onCreativeInventoryAction",at=@At("HEAD"),cancellable=true)
    private void arcanaworld$loanCreativeCopy(CreativeInventoryActionC2SPacket packet,CallbackInfo callback){
        if(!ArcanaRuntime.enabled()||!player.getServer().isOnThread())return;
        int index=packet.slot();boolean existing=index>=0&&index<player.playerScreenHandler.slots.size()&&LoanComponents.borrowed(player.playerScreenHandler.getSlot(index).getStack());
        if(existing||LoanComponents.borrowed(packet.stack())){player.currentScreenHandler.syncState();callback.cancel();}
    }
    @Inject(method="onPlayerAction",at=@At("HEAD"),cancellable=true)
    private void arcanaworld$loanDropSync(PlayerActionC2SPacket packet,CallbackInfo callback){
        if(!ArcanaRuntime.enabled()||!player.getServer().isOnThread())return;
        if((packet.getAction()==PlayerActionC2SPacket.Action.DROP_ITEM||packet.getAction()==PlayerActionC2SPacket.Action.DROP_ALL_ITEMS)&&LoanComponents.borrowed(player.getMainHandStack())){player.currentScreenHandler.syncState();callback.cancel();}
    }
}
