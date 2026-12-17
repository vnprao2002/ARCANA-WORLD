package com.arcanaworld.client;

import com.arcanaworld.entities.ArcanaNpcEntity;
import com.arcanaworld.entities.CausticSpiderEntity;
import com.arcanaworld.entities.ProductEntities;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.model.SpiderEntityModel;
import net.minecraft.util.Identifier;

/** The official is interactable and the dev-only training actors can render on the product client. */
final class ArcanaActorRenderers {
    private ArcanaActorRenderers(){}
    static void register(){
        EntityRendererRegistry.register(ProductEntities.ARCANA_NPC,Official::new);
        EntityRendererRegistry.register(ProductEntities.CAUSTIC_SPIDER,Spider::new);
        EntityRendererRegistry.register(ProductEntities.CAUSTIC_ACID_PROJECTILE,FlyingItemEntityRenderer::new);
    }
    private static final class Official extends MobEntityRenderer<ArcanaNpcEntity,PlayerEntityModel<ArcanaNpcEntity>> {
        private static final Identifier TEXTURE=Identifier.of("arcanaworld","textures/entity/ui_support/official.png");
        Official(EntityRendererFactory.Context context){super(context,new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER),false),.36f);}
        @Override public Identifier getTexture(ArcanaNpcEntity entity){return TEXTURE;}
    }
    private static final class Spider extends MobEntityRenderer<CausticSpiderEntity,SpiderEntityModel<CausticSpiderEntity>> {
        private static final Identifier TEXTURE=Identifier.of("arcanaworld","textures/entity/ui_support/caustic_spider.png");
        Spider(EntityRendererFactory.Context context){super(context,new SpiderEntityModel<>(context.getPart(EntityModelLayers.SPIDER)),.7f);}
        @Override public Identifier getTexture(CausticSpiderEntity entity){return TEXTURE;}
    }
}
