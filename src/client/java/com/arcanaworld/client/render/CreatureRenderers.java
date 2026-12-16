package com.arcanaworld.client.render;

import com.arcanaworld.entity.*;
import com.arcanaworld.registry.CreatureContentRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.*;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public final class CreatureRenderers {
    private static final Identifier SPIDER_TEXTURE=Identifier.of("arcanaworld","textures/entity/authored/caustic_spider.png");
    private static final EntityModelLayer SPIDER_LAYER=new EntityModelLayer(Identifier.of("arcanaworld","caustic_spider"),"main");
    private static final EntityModelLayer OFFICIAL_LAYER=new EntityModelLayer(Identifier.of("arcanaworld","registration_official"),"main");
    public static void initialize(){
        EntityModelLayerRegistry.registerModelLayer(SPIDER_LAYER,()->AuthoredCreatureModel.data("caustic_spider"));
        EntityRendererRegistry.register(CreatureContentRegistry.CAUSTIC_SPIDER,SpiderRenderer::new);
        EntityRendererRegistry.register(CreatureContentRegistry.ACID_BUBBLE,BubbleRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(OFFICIAL_LAYER,()->AuthoredCreatureModel.data("registration_official"));
        EntityRendererRegistry.register(CreatureContentRegistry.ARCANA_NPC,OfficialRenderer::new);
    }
    private static final class SpiderRenderer extends MobEntityRenderer<CausticSpiderEntity,AuthoredCreatureModel<CausticSpiderEntity>> {
        SpiderRenderer(EntityRendererFactory.Context context){super(context,new AuthoredCreatureModel<>(context.getPart(SPIDER_LAYER),"caustic_spider"),.7f);}
        @Override public Identifier getTexture(CausticSpiderEntity entity){return SPIDER_TEXTURE;}
        @Override public void render(CausticSpiderEntity entity,float yaw,float tickDelta,MatrixStack matrices,VertexConsumerProvider vertices,int light){
            super.render(entity,yaw,tickDelta,matrices,vertices,light);
            if(entity.phase()!=CausticSpiderEntity.Phase.ACID_WINDUP&&entity.phase()!=CausticSpiderEntity.Phase.LEAP_WINDUP)return;
            // Essential attack path is stateless geometry, deliberately outside cosmetic particle LOD.
            double angle=Math.toRadians(entity.headYaw);float dx=(float)-Math.sin(angle),dz=(float)Math.cos(angle);
            float length=entity.phase()==CausticSpiderEntity.Phase.ACID_WINDUP?10:6;
            var consumer=vertices.getBuffer(RenderLayer.getLines());var entry=matrices.peek();
            float[][] points={{-dz*.25f,.04f,dx*.25f},{dz*.25f,.04f,-dx*.25f},{dx*length+dz*.25f,.04f,dz*length-dx*.25f},{dx*length-dz*.25f,.04f,dz*length+dx*.25f}};
            for(int i=0;i<4;i++){var a=points[i];var b=points[(i+1)%4];
                consumer.vertex(entry,a[0],a[1],a[2]).color(173,214,96,230).normal(entry,b[0]-a[0],0,b[2]-a[2]);
                consumer.vertex(entry,b[0],b[1],b[2]).color(173,214,96,230).normal(entry,b[0]-a[0],0,b[2]-a[2]);}
        }
    }
    private static final class BubbleRenderer extends EntityRenderer<CausticAcidProjectile> {
        private static final Identifier TEXTURE=Identifier.of("arcanaworld","textures/entity/authored/acid_bubble.png");
        BubbleRenderer(EntityRendererFactory.Context context){super(context);}
        @Override public Identifier getTexture(CausticAcidProjectile entity){return TEXTURE;}
        @Override public void render(CausticAcidProjectile entity,float yaw,float delta,MatrixStack matrices,VertexConsumerProvider vertices,int light){
            matrices.push();matrices.multiply(dispatcher.getRotation());matrices.scale(.35f,.35f,.35f);
            var out=vertices.getBuffer(RenderLayer.getEntityTranslucent(TEXTURE));var entry=matrices.peek();
            vertex(out,entry,-.5f,-.5f,0,1,light);vertex(out,entry,.5f,-.5f,1,1,light);vertex(out,entry,.5f,.5f,1,0,light);vertex(out,entry,-.5f,.5f,0,0,light);
            matrices.pop();super.render(entity,yaw,delta,matrices,vertices,light);
        }
        private static void vertex(VertexConsumer out,MatrixStack.Entry matrix,float x,float y,float u,float v,int light){out.vertex(matrix,x,y,0).color(255,255,255,235).texture(u,v).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(matrix,0,0,1);}
    }
    private static final class OfficialRenderer extends EntityRenderer<RegistrationOfficialEntity> {
        private static final Identifier TEXTURE=Identifier.of("arcanaworld","textures/entity/authored/registration_official.png");
        private final AuthoredCreatureModel<RegistrationOfficialEntity> model;
        OfficialRenderer(EntityRendererFactory.Context context){super(context);model=new AuthoredCreatureModel<>(context.getPart(OFFICIAL_LAYER),"registration_official");shadowRadius=.35f;}
        @Override public Identifier getTexture(RegistrationOfficialEntity entity){return TEXTURE;}
        @Override public void render(RegistrationOfficialEntity entity,float yaw,float delta,MatrixStack matrices,VertexConsumerProvider vertices,int light){
            matrices.push();matrices.scale(-1,-1,1);matrices.translate(0,-1.5,0);
            matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(180-yaw));
            model.setAngles(entity,0,0,entity.age+delta,0,0);
            if(entity.interactionSeconds()<1)model.apply("interact",entity.interactionSeconds(),1);
            model.render(matrices,vertices.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE)),light,OverlayTexture.DEFAULT_UV,-1);
            matrices.pop();super.render(entity,yaw,delta,matrices,vertices,light);
        }
    }
    private CreatureRenderers(){}
}
