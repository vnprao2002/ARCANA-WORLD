package com.arcanaworld.client.render;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.util.Identifier;
import java.util.Map;

/** Select own new presentation assets in the remake profile without overwriting protected files. */
public final class CombatItemModels {
    public static void initialize(){
        var models=Map.of(Identifier.of("arcanaworld","item/raw_verdant"),Identifier.of("arcanaworld","item/materials/raw_verdant"),
                Identifier.of("arcanaworld","item/caustic_mushroom_extract"),Identifier.of("arcanaworld","item/materials/caustic_mushroom_extract"));
        ModelLoadingPlugin.register(plugin->plugin.modifyModelOnLoad().register((original,context)->{
            var replacement=context.resourceId()==null?null:models.get(context.resourceId());
            return replacement==null?original:context.getOrLoadModel(replacement);
        }));
    }
    private CombatItemModels(){}
}
