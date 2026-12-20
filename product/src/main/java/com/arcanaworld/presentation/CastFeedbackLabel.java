package com.arcanaworld.presentation;

import java.util.Locale;

/** Labels existing server feedback without guessing a more specific rejection reason. */
public final class CastFeedbackLabel {
    private static final String PREFIX="hud.arcanaworld.feedback.";
    private CastFeedbackLabel(){}
    public static String key(String result,int slot,boolean yinYang){
        if(yinYang&&slot==0&&result.equals("COOLDOWN"))return PREFIX+"form_cooldown";
        return PREFIX+result.toLowerCase(Locale.ROOT);
    }
}
