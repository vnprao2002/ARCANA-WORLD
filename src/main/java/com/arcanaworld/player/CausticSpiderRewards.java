package com.arcanaworld.player;
import java.util.UUID;
import java.util.function.DoubleSupplier;

/** OAD-ONBOARDING-01: two independent rolls; immutable result is journalled, never rerolled during replay. */
public final class CausticSpiderRewards {
    public static OnboardingProgress.RewardReceipt roll(DoubleSupplier random){
        double verdant=random.getAsDouble(),extract=random.getAsDouble();
        if(!Double.isFinite(verdant)||!Double.isFinite(extract)||verdant<0||verdant>=1||extract<0||extract>=1)throw new IllegalArgumentException("Invalid loot roll");
        return new OnboardingProgress.RewardReceipt(UUID.randomUUID(),verdant<.5,extract<.35,"");
    }
    private CausticSpiderRewards(){}
}
