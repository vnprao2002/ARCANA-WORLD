package com.arcanaworld.magic;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** OAD-MAGIC-BALANCE-01 delegates only these previously unspecified tuning parameters. */
public record MagicBalance(String parameterStatus,double projectileSpeedBlocksPerTick,double gentlePullBlocksPerTick,
        int accumulationDecayDelayTicks,int chronoDecayPerSecond,int entropyDecayPerSecond,List<EntropyEffect> entropyOrder){
    public enum EntropyEffect{EXPLOSION,PUSH,SHIELD}
    public static final MagicBalance CURRENT=load();
    public MagicBalance{
        entropyOrder=List.copyOf(entropyOrder);
        if(!"STARTING_VALUE".equals(parameterStatus)||!Double.isFinite(projectileSpeedBlocksPerTick)||projectileSpeedBlocksPerTick<=0
                ||!Double.isFinite(gentlePullBlocksPerTick)||gentlePullBlocksPerTick<=0||accumulationDecayDelayTicks<0
                ||chronoDecayPerSecond<1||entropyDecayPerSecond<1||entropyOrder.size()!=3||entropyOrder.stream().distinct().count()!=3)
            throw new IllegalArgumentException("Invalid delegated magic balance");
    }
    private static MagicBalance load(){
        try(var input=MagicBalance.class.getResourceAsStream("/data/arcanaworld/magic/balance.json")){
            if(input==null)throw new IllegalStateException("Missing magic balance resource");
            return new Gson().fromJson(new InputStreamReader(input,StandardCharsets.UTF_8),MagicBalance.class);
        }catch(java.io.IOException error){throw new IllegalStateException(error);}
    }
}
