package com.arcanaworld.client.render;

import com.arcanaworld.entity.ArcanaNpcEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.util.Identifier;

public class ArcanaNpcRenderer extends BipedEntityRenderer<ArcanaNpcEntity, BipedEntityModel<ArcanaNpcEntity>> {
    private static final Identifier TEXTURE = Identifier.of("minecraft", "textures/entity/player/wide/steve.png");

    public ArcanaNpcRenderer(EntityRendererFactory.Context context) {
        super(context, new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER)), 0.5f);
    }

    @Override
    public Identifier getTexture(ArcanaNpcEntity entity) {
        return TEXTURE;
    }
}
