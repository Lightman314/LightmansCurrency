package io.github.lightman314.lightmanscurrency.client.features.trader.item.block_entity;

import io.github.lightman314.lightmanscurrency.features.trader.item.blocks.special.FreezerBlock;
import io.github.lightman314.lightmanscurrency.features.trader.item.blocks.special.FreezerTraderBlockEntity;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class FreezerTraderRenderState extends ItemTraderRenderState {

    public float doorAngle = 0f;
    public FreezerDoorData doorData = FreezerDoorData.DEFAULT;
    public ItemStackRenderState doorModel = new ItemStackRenderState();

    @Override
    public void clear() {
        super.clear();
        this.doorAngle = 0f;
        this.doorData = FreezerDoorData.DEFAULT;
        this.doorModel.clear();
    }

    public static void extractFreezerRenderState(FreezerTraderBlockEntity be, FreezerTraderRenderState state, ItemModelResolver resolver,float partialTicks) {
        state.doorAngle = be.getDoorAngle(partialTicks);
        //TODO get door data from variant
        if(be.getBlockState().getBlock() instanceof FreezerBlock block) {
            ItemStack dummy = new ItemStack(Items.STICK);
            dummy.set(DataComponents.ITEM_MODEL,block.getDoorModel());
            resolver.updateForTopItem(state.doorModel,dummy, ItemDisplayContext.FIXED,be.getLevel(),null,0);
        }
        else
            state.doorModel.clear();
    }

}