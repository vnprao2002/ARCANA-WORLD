package com.arcanaworld.player;

import java.util.Set;
import java.util.UUID;

/** Immutable persistent tutorial/receipt state. Inventory effects require a durable coordinator. */
public record OnboardingProgress(Stage stage,UUID loan,UUID encounter,RewardReceipt reward) {
    public enum Stage { NEW, READY, ACTIVE, FAILED, COMPLETED, CANCELLED }
    public record RewardReceipt(UUID id,boolean verdant,boolean extract,String claimedSchool,boolean itemsDelivered) {
        public RewardReceipt(UUID id,boolean verdant,boolean extract,String claimedSchool){this(id,verdant,extract,claimedSchool,false);}
        public RewardReceipt {
            if(id==null||claimedSchool==null||!Set.of("","arcanaworld:poison","arcanaworld:plant").contains(claimedSchool))throw new IllegalArgumentException("Invalid nature reward receipt");
        }
        public int pendingNatureExperience(){return claimedSchool.isEmpty()?25:0;}
        public RewardReceipt claim(String school,Set<String> awakened){
            if(!claimedSchool.isEmpty()||!Set.of("arcanaworld:poison","arcanaworld:plant").contains(school)||!awakened.contains(school))throw new IllegalStateException("Nature receipt cannot be redeemed");
            return new RewardReceipt(id,verdant,extract,school,itemsDelivered);
        }
        public RewardReceipt delivered(){if(itemsDelivered)throw new IllegalStateException("Loot receipt already delivered");return new RewardReceipt(id,verdant,extract,claimedSchool,true);}
    }
    public OnboardingProgress {
        if(stage==null)throw new IllegalArgumentException("Missing tutorial stage");
        if((stage==Stage.NEW)!=(loan==null)||(stage==Stage.ACTIVE)!=(encounter!=null)||(stage==Stage.COMPLETED)!=(reward!=null))throw new IllegalArgumentException("Inconsistent tutorial state");
    }
    public static OnboardingProgress fresh(){return new OnboardingProgress(Stage.NEW,null,null,null);}
    public OnboardingProgress registered(UUID id){
        if(stage!=Stage.NEW||id==null)throw new IllegalStateException("Loan can only be issued once");
        return new OnboardingProgress(Stage.READY,id,null,null);
    }
    public OnboardingProgress start(UUID id){
        if((stage!=Stage.READY&&stage!=Stage.FAILED)||id==null)throw new IllegalStateException("Tutorial cannot start");
        return new OnboardingProgress(Stage.ACTIVE,loan,id,null);
    }
    public OnboardingProgress fail(UUID id){
        if(stage!=Stage.ACTIVE||!encounter.equals(id))throw new IllegalStateException("Stale encounter");
        return new OnboardingProgress(Stage.FAILED,loan,null,null);
    }
    public OnboardingProgress complete(UUID id,RewardReceipt receipt){
        if(stage!=Stage.ACTIVE||!encounter.equals(id)||receipt==null)throw new IllegalStateException("Stale completion");
        return new OnboardingProgress(Stage.COMPLETED,loan,null,receipt);
    }
    public OnboardingProgress cancel(){
        if(stage==Stage.NEW||stage==Stage.CANCELLED||stage==Stage.COMPLETED)throw new IllegalStateException("Tutorial cannot cancel");
        return new OnboardingProgress(Stage.CANCELLED,loan,null,null);
    }
}
