package com.arcanaworld.combat;

/** File08 §2.2 is domain authority, superseding the conflicting short matrix in File03. */
public record BossControl(int applications,long windowEnd,long immuneUntil,long resetAt){
    public enum Rank { ORDINARY, MINI_BOSS, WORLD_BOSS }
    public record Resolution(BossControl state,int durationTicks){}
    public BossControl{if(applications<0||applications>2||windowEnd<0||immuneUntil<0||resetAt<0)throw new IllegalArgumentException("Invalid boss CC state");}
    public static BossControl fresh(){return new BossControl(0,0,0,0);}
    public Resolution apply(long now,int requested,Rank rank,boolean phaseTransition){
        if(now<0||requested<0||rank==null)throw new IllegalArgumentException("Invalid CC event");
        if(rank==Rank.ORDINARY)return new Resolution(this,requested);
        if(phaseTransition||requested==0)return new Resolution(this,0);
        int count=applications;long reset=resetAt;
        if(now<immuneUntil)return new Resolution(new BossControl(count,windowEnd,immuneUntil,Math.addExact(now,100)),0);
        if(immuneUntil>0){
            // Need five complete seconds without a hard-CC attempt AFTER Unstoppable ends.
            if(reset<immuneUntil+100)reset=immuneUntil+100;
            if(now<reset)return new Resolution(new BossControl(count,windowEnd,immuneUntil,Math.addExact(now,100)),0);
            count=0;
        }else if(now>=windowEnd)count=0;
        if(count==2){long end=Math.addExact(now,200);return new Resolution(new BossControl(2,windowEnd,end,end+100),0);}
        int capped=Math.min(requested,rank==Rank.MINI_BOSS?50:30);
        return new Resolution(new BossControl(count+1,count==0?now+200:windowEnd,0,0),count==0?capped:capped/2);
    }
}
