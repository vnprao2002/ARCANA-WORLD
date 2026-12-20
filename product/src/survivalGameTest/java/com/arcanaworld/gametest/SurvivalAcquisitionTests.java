package com.arcanaworld.gametest;

import com.arcanaworld.equipment.ProductItems;
import com.arcanaworld.progression.CultivationAuraRules;
import com.arcanaworld.progression.CultivationContent;
import com.arcanaworld.progression.CultivationCrafting;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.Properties;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

public final class SurvivalAcquisitionTests {
    private static final BlockPos INCENSE=new BlockPos(4,2,4);

    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE)
    public void liveHarvestGatesAllNativeOreVariants(TestContext ctx){
        var player=ctx.createMockCreativeServerPlayerInWorld();
        var manager=player.interactionManager;
        var ores=List.of("aquamarine_ore","deepslate_aquamarine_ore","verdant_ore","deepslate_verdant_ore");
        try{
            // The built-in helper supplies an in-memory network handler. Harvest mode is
            // checked by the real server interaction manager, not by the helper's entity mode.
            manager.changeGameMode(GameMode.SURVIVAL);
            ctx.assertEquals(GameMode.SURVIVAL,manager.getGameMode(),"Harvest interaction must run in Survival");
            for(int i=0;i<ores.size();i++){
                var pos=new BlockPos(1+4*(i%2),2,1+4*(i/2));
                var absolute=ctx.getAbsolutePos(pos);
                var key=id(ores.get(i));
                var block=Registries.BLOCK.get(key);
                var drop=i<2?CultivationCrafting.RAW_AQUAMARINE:ProductItems.RAW_VERDANT;
                ctx.assertFalse(block==Blocks.AIR,"Missing ore: "+key);
                ctx.setBlockState(pos.down(),Blocks.STONE);
                ctx.setBlockState(pos,block);
                player.setStackInHand(Hand.MAIN_HAND,Items.STONE_PICKAXE.getDefaultStack());
                ctx.assertTrue(manager.tryBreakBlock(absolute),"Stone should break "+key+" without harvesting");
                ctx.expectBlock(Blocks.AIR,pos);
                ctx.dontExpectItemAt(drop,pos,1.25);
                ctx.setBlockState(pos,block);
                player.setStackInHand(Hand.MAIN_HAND,Items.IRON_PICKAXE.getDefaultStack());
                ctx.assertTrue(manager.tryBreakBlock(absolute),"Iron could not break "+key);
                ctx.expectBlock(Blocks.AIR,pos);
                ctx.expectItemsAt(drop,pos,1.25,1);
            }
        }finally{
            ctx.getWorld().getServer().getPlayerManager().remove(player);
        }
        ctx.complete();
    }

    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE)
    public void loadedRecipesResolveTheirIngredientChains(TestContext ctx){
        checkRecipe(ctx,"cultivation_meditation_mat",CultivationContent.CULTIVATION_MEDITATION_MAT_ITEM,
            Items.WHITE_WOOL,Items.WHITE_WOOL,Items.WHITE_WOOL,Items.WHITE_WOOL,
            ProductItems.RAW_VERDANT,ProductItems.RAW_VERDANT,CultivationCrafting.RAW_AQUAMARINE);
        checkRecipe(ctx,"qi_gathering_incense",CultivationCrafting.QI_GATHERING_INCENSE_ITEM,
            Items.OAK_PLANKS,Items.SPRUCE_PLANKS,ProductItems.RAW_VERDANT,Items.CHARCOAL);
        ctx.complete();
    }

    private static void checkRecipe(TestContext ctx,String path,Item result,Item... ingredients){
        var grid=new ArrayList<ItemStack>(9);
        for(var ingredient:ingredients)grid.add(ingredient.getDefaultStack());
        while(grid.size()<9)grid.add(ItemStack.EMPTY);
        var world=ctx.getWorld();
        var input=CraftingRecipeInput.create(3,3,grid);
        var recipe=world.getRecipeManager().getFirstMatch(RecipeType.CRAFTING,input,world).orElse(null);
        ctx.assertTrue(recipe!=null,"Loaded recipe did not match: "+path);
        ctx.assertEquals(id(path),recipe.id(),"Unexpected recipe matched for "+path);
        var output=recipe.value().craft(input,world.getRegistryManager());
        ctx.assertTrue(output.isOf(result)&&output.getCount()==1,"Unexpected output for "+path);
    }

    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=24)
    public void nativeIncenseLightsAndExpires(TestContext ctx){
        var world=ctx.getWorld();
        var absolute=ctx.getAbsolutePos(INCENSE);
        ctx.setBlockState(INCENSE.down(),Blocks.STONE);
        ctx.setBlockState(INCENSE,CultivationCrafting.QI_GATHERING_INCENSE);
        ctx.expectBlockProperty(INCENSE,Properties.LIT,false);
        var player=ctx.createMockPlayer(GameMode.SURVIVAL);
        player.setStackInHand(Hand.MAIN_HAND,Items.FLINT_AND_STEEL.getDefaultStack());
        var overworld=world.getServer().getOverworld();
        long litAt=overworld.getTime();
        ctx.useBlock(INCENSE,player);
        ctx.expectBlockProperty(INCENSE,Properties.LIT,true);

        var entity=world.getBlockEntity(absolute);
        ctx.assertTrue(entity!=null,"Lit incense lost its block entity");
        var registries=world.getRegistryManager();
        var saved=entity.createNbt(registries);
        ctx.assertEquals(litAt+CultivationAuraRules.BURN_TICKS,saved.getLong("burn_end"),"Normal ignition duration");
        // Set only this test entity near expiry through its real serialization path.
        saved.putLong("burn_end",litAt+5);
        entity.read(saved,registries);
        long start=ctx.getTick();
        ctx.runAtTick(start+2,()->ctx.expectBlockProperty(INCENSE,Properties.LIT,true));
        ctx.runAtTick(start+8,()->{
            ctx.expectBlock(Blocks.AIR,INCENSE);
            ctx.dontExpectItemAt(CultivationCrafting.QI_GATHERING_INCENSE_ITEM,INCENSE,1.25);
            ctx.complete();
        });
    }

    private static Identifier id(String path){return Identifier.of("arcanaworld",path);}
}
