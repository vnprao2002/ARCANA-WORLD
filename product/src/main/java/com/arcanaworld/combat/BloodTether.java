package com.arcanaworld.combat;

import java.util.UUID;

/** Transfer arithmetic isolated from hit procs: redirected damage cannot recursively redirect itself. */
public record BloodTether(UUID cast,UUID caster,UUID target,String dimension,long expiresAt,double remainingBudget,
                          double transferFraction,double breakRange){
    public record Transfer(BloodTether tether,double toCaster,double toTarget){}
    public BloodTether(UUID cast,UUID caster,UUID target,String dimension,long expiresAt,double remainingBudget){
        this(cast,caster,target,dimension,expiresAt,remainingBudget,.20,16);
    }
    public BloodTether{
        if(cast==null||caster==null||target==null||caster.equals(target)||dimension==null||expiresAt<0
                ||!Double.isFinite(remainingBudget)||remainingBudget<0||remainingBudget>12
                ||!Double.isFinite(transferFraction)||transferFraction<0||transferFraction>1
                ||!Double.isFinite(breakRange)||breakRange<=0||!Double.isFinite(breakRange*breakRange))
            throw new IllegalArgumentException("Invalid blood tether");
    }
    public boolean valid(long now,String currentDimension,double squaredDistance,boolean casterAlive,boolean targetAlive){
        return now>=0&&now<expiresAt&&dimension.equals(currentDimension)&&Double.isFinite(squaredDistance)
            &&squaredDistance>=0&&squaredDistance<=breakRange*breakRange&&casterAlive&&targetAlive;
    }
    /** Caller supplies the already approved spell budget; do not infer cap-per-hit versus cap-per-cast here. */
    public Transfer transfer(double incoming,boolean redirected){
        if(!Double.isFinite(incoming)||incoming<0)throw new IllegalArgumentException("Invalid incoming damage");
        double amount=redirected?0:Math.min(remainingBudget,incoming*transferFraction);
        return new Transfer(new BloodTether(cast,caster,target,dimension,expiresAt,remainingBudget-amount,transferFraction,breakRange),
            incoming-amount,amount);
    }
}
