package com.arcanaworld.equipment;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import java.util.Objects;
import java.util.Set;

/** Server adapter boundary: absence, unknown context, and adapter failures are all denials. */
public final class ConstructionProtection {
    public enum Verdict { ALLOW, DENY, UNSUPPORTED }

    /** A deployment's audited adapter must cover all claim, dungeon and live arena restrictions. */
    @FunctionalInterface
    public interface Adapter {
        Verdict check(ServerPlayerEntity player,ServerWorld world,BlockPos support,BlockPos destination,BlockState block);
    }

    public static final String LOCAL_PREVIEW_PROPERTY="arcanaworld.constructionWandLocalPreview";
    private static final Set<String> CORE_MODS=Set.of("minecraft","java","fabricloader","fabric-api","mixinextras","arcanaworld");
    private static volatile Adapter adapter;
    private ConstructionProtection(){}

    /** Called during server initialization by the selected region-protection integration. */
    public static synchronized void register(Adapter approved){
        Objects.requireNonNull(approved,"Construction protection adapter");
        if(adapter!=null)throw new IllegalStateException("Construction protection adapter already registered");
        adapter=approved;
    }

    static Verdict check(ServerPlayerEntity player,ServerWorld world,BlockPos support,BlockPos destination,BlockState material){
        var provider=adapter;
        if(provider!=null){
            var result=provider.check(player,world,support,destination,material);
            return result==null?Verdict.UNSUPPORTED:result;
        }
        return localPreview(player,world)?Verdict.ALLOW:Verdict.UNSUPPORTED;
    }

    private static boolean localPreview(ServerPlayerEntity player,ServerWorld world){
        var server=world.getServer();
        return Boolean.getBoolean(LOCAL_PREVIEW_PROPERTY)&&!server.isDedicated()&&!server.isRemote()
            &&server.isHost(player.getGameProfile())&&server.getPlayerManager().getPlayerList().size()==1
            &&world.getRegistryKey().equals(World.OVERWORLD)
            &&FabricLoader.getInstance().getAllMods().stream().allMatch(ConstructionProtection::knownCore);
    }

    private static boolean knownCore(ModContainer mod){
        if(CORE_MODS.contains(mod.getMetadata().getId()))return true;
        // Trust official Fabric API's nested modules, but not arbitrary `fabric-*` mod names.
        return mod.getContainingMod().filter(parent->"fabric-api".equals(parent.getMetadata().getId())).isPresent();
    }
}
