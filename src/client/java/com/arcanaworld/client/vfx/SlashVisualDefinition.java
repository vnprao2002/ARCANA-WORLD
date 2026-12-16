package com.arcanaworld.client.vfx;

import com.arcanaworld.data.ContentCatalog;
import com.google.gson.JsonObject;

/** Cosmetic composition data; never supplies gameplay damage, timing, range or unlocks. */
public record SlashVisualDefinition(double bodyHalfWidth,double coreHalfWidth,int releaseEmbers,int releaseSmoke,int impactEmbers,int impactSmoke) {
    public static SlashVisualDefinition read(JsonObject json){
        double body=ContentCatalog.number(json,"body_half_width",.12,.22),core=ContentCatalog.number(json,"core_half_width",.02,.06);
        if(core>=body)throw new IllegalArgumentException("Invalid flame core width");
        return new SlashVisualDefinition(body,core,ContentCatalog.integer(json,"release_embers",0,24),ContentCatalog.integer(json,"release_smoke",0,8),ContentCatalog.integer(json,"impact_embers",0,24),ContentCatalog.integer(json,"impact_smoke",0,8));
    }
}
