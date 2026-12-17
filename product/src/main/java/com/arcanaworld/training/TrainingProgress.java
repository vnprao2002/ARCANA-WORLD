package com.arcanaworld.training;

import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

/** Durable attempt/loan/reward intent; a completed first victory can never be rerolled. */
public record TrainingProgress(State state,UUID encounter,UUID loan,UUID creature,
        Map<UUID,String> deferredMastery,boolean loanRevokePending,boolean rewardDelivered,int verdant,int extract,Spawn spawn) {
    public record Spawn(String dimension,double x,double y,double z){
        public Spawn{if(dimension==null||!Double.isFinite(x)||!Double.isFinite(y)||!Double.isFinite(z))throw new IllegalArgumentException("Invalid encounter spawn");}
    }
    public enum State { NOT_STARTED, PREPARING, ACTIVE, FAILED, CANCELLED, COMPLETED }
    public TrainingProgress {
        deferredMastery=deferredMastery==null?Map.of():Map.copyOf(deferredMastery);
        if(state==null || verdant<0 || verdant>1 || extract<0 || extract>1
                || (state!=State.NOT_STARTED&&(encounter==null||loan==null||creature==null)))throw new IllegalArgumentException("Invalid training progress");
    }
    public static TrainingProgress fresh(){return new TrainingProgress(State.NOT_STARTED,null,null,null,Map.of(),false,false,0,0,null);}
    public TrainingProgress prepare() {
        if(state!=State.NOT_STARTED&&state!=State.FAILED&&state!=State.CANCELLED)throw new IllegalStateException("Retry requires an ended attempt");
        return new TrainingProgress(State.PREPARING,UUID.randomUUID(),loan==null?UUID.randomUUID():loan,UUID.randomUUID(),Map.of(),false,false,0,0,null);
    }
    public TrainingProgress activate(){if(state!=State.PREPARING)throw new IllegalStateException("Attempt not prepared");return copy(State.ACTIVE,deferredMastery,false,false,0,0);}
    public TrainingProgress fail(boolean cancel){if(state!=State.ACTIVE&&state!=State.PREPARING&&!(cancel&&state==State.FAILED))return this;return copy(cancel?State.CANCELLED:State.FAILED,Map.of(),cancel,false,0,0);}
    public TrainingProgress defer(UUID cast,String school){
        if((state!=State.ACTIVE&&state!=State.COMPLETED)||rewardDelivered)return this;var next=new HashMap<>(deferredMastery);next.putIfAbsent(cast,school);return copy(state,next,loanRevokePending,rewardDelivered,verdant,extract);
    }
    public TrainingProgress win(java.util.function.DoubleSupplier random) {
        if(state!=State.ACTIVE)throw new IllegalStateException("No active attempt");
        return copy(State.COMPLETED,deferredMastery,true,false,random.getAsDouble()<.50?1:0,random.getAsDouble()<.35?1:0);
    }
    public TrainingProgress delivered(){if(state!=State.COMPLETED)throw new IllegalStateException("No victory");return copy(state,Map.of(),loanRevokePending,true,verdant,extract);}
    public TrainingProgress revoked(){return copy(state,deferredMastery,false,rewardDelivered,verdant,extract);}
    public TrainingProgress at(Spawn position){if(state!=State.PREPARING||spawn!=null)throw new IllegalStateException("Spawn already fixed");return new TrainingProgress(state,encounter,loan,creature,deferredMastery,loanRevokePending,rewardDelivered,verdant,extract,position);}
    private TrainingProgress copy(State next,Map<UUID,String> mastery,boolean revoke,boolean delivered,int raw,int chemical){return new TrainingProgress(next,encounter,loan,creature,mastery,revoke,delivered,raw,chemical,spawn);}
}
