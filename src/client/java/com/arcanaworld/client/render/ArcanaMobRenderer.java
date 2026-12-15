package com.arcanaworld.client.render;

import com.arcanaworld.entity.ArcanaEliteMobEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class ArcanaMobRenderer extends BipedEntityRenderer<ArcanaEliteMobEntity, BipedEntityModel<ArcanaEliteMobEntity>> {

    private static final Identifier EMBER_TEX = Identifier.of("minecraft", "textures/entity/zombie/zombie.png");
    private static final Identifier STORM_TEX = Identifier.of("minecraft", "textures/entity/skeleton/stray.png");
    private static final Identifier CAUSTIC_TEX = Identifier.of("minecraft", "textures/entity/zombie/drowned.png");
    private static final Identifier TERRAN_TEX = Identifier.of("minecraft", "textures/entity/zombie/husk.png");

    public ArcanaMobRenderer(EntityRendererFactory.Context context) {
        super(context, new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER)), 0.5f);
    }

    @Override
    protected void scale(ArcanaEliteMobEntity entity, MatrixStack matrices, float amount) {
        if (entity.getVariant() == ArcanaEliteMobEntity.Variant.TERRAN_HUSK) {
            matrices.scale(1.15f, 1.15f, 1.15f);
        } else if (entity.getVariant() == ArcanaEliteMobEntity.Variant.CAUSTIC_SPIDER) {
            matrices.scale(0.95f, 0.85f, 0.95f);
        }
    }

    @Override
    public Identifier getTexture(ArcanaEliteMobEntity entity) {
        return switch (entity.getVariant()) {
            case EMBER_ZOMBIE -> EMBER_TEX;
            case STORM_SKELETON -> STORM_TEX;
            case CAUSTIC_SPIDER -> CAUSTIC_TEX;
            case TERRAN_HUSK -> TERRAN_TEX;
        };
    }
}
