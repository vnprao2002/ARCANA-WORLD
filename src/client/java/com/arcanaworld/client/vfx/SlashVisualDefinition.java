package com.arcanaworld.client.vfx;

import com.arcanaworld.data.ContentCatalog;
import com.google.gson.JsonObject;

/** Cosmetic composition data; never supplies gameplay damage, timing, range or unlocks. */
public record SlashVisualDefinition(double bodyHalfWidth,int releaseEmbers,int releaseSmoke,int impactEmbers,int impactSmoke) {
    public static SlashVisualDefinition read(JsonObject json){
        double body=ContentCatalog.number(json,"body_half_width",.12,.22);
        return new SlashVisualDefinition(body,ContentCatalog.integer(json,"release_embers",0,24),ContentCatalog.integer(json,"release_smoke",0,8),ContentCatalog.integer(json,"impact_embers",0,24),ContentCatalog.integer(json,"impact_smoke",0,8));
    }
}
