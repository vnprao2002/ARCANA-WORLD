package com.arcanaworld.combat;

/** File 03: an affliction tracks HP lost after it attaches, not its own application hit. */
public record EpidemicMark(double healthAtApplication,double requiredLoss,long expiresAt){
    public enum State { ACTIVE, DETONATE, REMOVE }
    public EpidemicMark{
        if(!Double.isFinite(healthAtApplication)||healthAtApplication<=0||!Double.isFinite(requiredLoss)||requiredLoss<=0||expiresAt<0)
            throw new IllegalArgumentException("Invalid epidemic mark");
    }
    public State evaluate(long now,double health,boolean targetPresent,boolean targetAlive){
        if(!targetPresent||now>expiresAt)return State.REMOVE;
        if(healthAtApplication-health>=requiredLoss)return State.DETONATE;
        return targetAlive&&now<expiresAt?State.ACTIVE:State.REMOVE;
    }
}
