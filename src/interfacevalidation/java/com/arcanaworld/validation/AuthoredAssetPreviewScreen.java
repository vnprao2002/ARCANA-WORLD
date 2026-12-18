package com.arcanaworld.validation;

import com.arcanaworld.client.gui.theme.InterfaceTheme;
import com.arcanaworld.client.render.AuthoredCreatureModel;
import com.arcanaworld.registry.CombatContentRegistry;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.*;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** Actual Minecraft-rendered asset inspection only. Does not fabricate an entity/world/gameplay result. */
public final class AuthoredAssetPreviewScreen extends Screen {
    private final String asset;
    private AuthoredCreatureModel<net.minecraft.entity.Entity> model;
    public AuthoredAssetPreviewScreen(String asset){super(Text.literal("ARCANA authored asset · "+asset));this.asset=asset;}
    @Override protected void init(){if(!asset.equals("items"))model=new AuthoredCreatureModel<>(AuthoredCreatureModel.data(asset).createModel(),asset);}
    @Override public void renderBackground(DrawContext context,int x,int y,float delta){
        super.renderBackground(context,x,y,delta);InterfaceTheme.frame(context,"panel",width/2-160,height/2-100,320,200);
        context.drawCenteredTextWithShadow(textRenderer,title,width/2,height/2-88,InterfaceTheme.TEXT);
        context.drawCenteredTextWithShadow(textRenderer,Text.literal("ASSET INSPECTION · gameplay not verified"),width/2,height/2+80,InterfaceTheme.SELECTED);
    }
    @Override public void render(DrawContext context,int mx,int my,float delta){
        super.render(context,mx,my,delta);var matrices=context.getMatrices();
        if(model==null){
            var items=new ItemStack[]{new ItemStack(CombatContentRegistry.ARCANA_SPEAR),new ItemStack(Registries.ITEM.get(Identifier.of("arcanaworld","raw_verdant"))),new ItemStack(CombatContentRegistry.CAUSTIC_MUSHROOM_EXTRACT)};
            for(int i=0;i<3;i++){matrices.push();matrices.translate(width/2-136+i*96,height/2-28,0);matrices.scale(5,5,5);context.drawItem(items[i],0,0);matrices.pop();}
        }else{
            context.draw();matrices.push();matrices.translate(width/2,height/2-(asset.equals("registration_official")?35:66),100);float scale=asset.equals("registration_official")?60:70;matrices.scale(scale,scale,scale);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-12));matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(155));
            model.getPart().traverse().forEach(net.minecraft.client.model.ModelPart::resetTransform);model.apply("idle",(System.nanoTime()%2_000_000_000L)/1e9f,1);
            model.render(matrices,context.getVertexConsumers().getBuffer(RenderLayer.getEntityCutoutNoCull(Identifier.of("arcanaworld","textures/entity/authored/"+asset+".png"))),LightmapTextureManager.MAX_LIGHT_COORDINATE,OverlayTexture.DEFAULT_UV,-1);
            context.draw();matrices.pop();
        }
    }
}
