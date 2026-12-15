package com.arcanaworld.client.render;

import com.arcanaworld.entity.ArcanaBossEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class ArcanaBossRenderer extends BipedEntityRenderer<ArcanaBossEntity, BipedEntityModel<ArcanaBossEntity>> {

    private static final Identifier VOID_STALKER_TEX = Identifier.of("minecraft", "textures/entity/skeleton/wither_skeleton.png");
    private static final Identifier FLAME_SERPENT_TEX = Identifier.of("minecraft", "textures/entity/piglin/zombified_piglin.png");
    private static final Identifier ENTROPY_SOVEREIGN_TEX = Identifier.of("minecraft", "textures/entity/skeleton/wither_skeleton.png");

    public ArcanaBossRenderer(EntityRendererFactory.Context context) {
        super(context, new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER)), 0.8f);
    }

    @Override
    protected void scale(ArcanaBossEntity entity, MatrixStack matrices, float amount) {
        float s = switch (entity.getBossType()) {
            case VOID_STALKER -> 1.35f;
            case FLAME_SERPENT_SOVEREIGN -> 1.75f;
            case ENTROPY_SOVEREIGN -> 1.65f;
        };
        matrices.scale(s, s, s);
    }

    @Override
    public Identifier getTexture(ArcanaBossEntity entity) {
        return switch (entity.getBossType()) {
            case VOID_STALKER -> VOID_STALKER_TEX;
            case FLAME_SERPENT_SOVEREIGN -> FLAME_SERPENT_TEX;
            case ENTROPY_SOVEREIGN -> ENTROPY_SOVEREIGN_TEX;
        };
    }
}
