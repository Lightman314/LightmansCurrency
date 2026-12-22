package io.github.lightman314.lightmanscurrency.features.trader.item.blocks.special;

import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ITickerClient;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderType;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.CustomerTrackingNode;
import io.github.lightman314.lightmanscurrency.core.LCBlockEntities;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCTraderTypes;
import io.github.lightman314.lightmanscurrency.features.trader.item.blocks.ItemTraderBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class FreezerTraderBlockEntity extends ItemTraderBlockEntity implements ITickerClient {

    private float doorAngle;
    private float prevDoorAngle;

    public FreezerTraderBlockEntity(BlockPos worldPosition, BlockState blockState) { this(LCBlockEntities.FREEZER_TRADER.get(),worldPosition, blockState); }

    public FreezerTraderBlockEntity(BlockEntityType<?> type,BlockPos worldPosition,BlockState blockState) {
        super(type, worldPosition, blockState);
    }

    public float getDoorAngle(float partialTicks) { return Mth.lerp(partialTicks,this.prevDoorAngle,this.doorAngle); }

    @Override
    protected TraderType getTraderType() { return LCTraderTypes.FREEZER.get(); }

    @Override
    public void clientTick() {
        int userCount = CustomerTrackingNode.getCount(this.getTrader());
        this.prevDoorAngle = this.doorAngle;
        //Play the opening sound
        if(userCount > 0 && this.doorAngle == 0f)
            this.playLocalSound(SoundEvents.CHEST_OPEN);
        if(userCount > 0 && this.doorAngle < 1f)
            this.doorAngle += 0.1f;
        else if(userCount <= 0 && doorAngle > 0f) {
            this.doorAngle -= 0.1f;
            if(this.doorAngle < 0.5f && this.prevDoorAngle >= 0.5f)
                this.playLocalSound(SoundEvents.CHEST_CLOSE);
        }
        if(this.doorAngle > 1f)
            this.doorAngle = 1f;
        if(this.doorAngle < 0f)
            this.doorAngle = 0f;
    }

    private void playLocalSound(SoundEvent event) {
        this.level.playLocalSound(this.worldPosition.getX() + 0.5d,this.worldPosition.getY() + 1d,this.worldPosition.getZ() + 1d,event,SoundSource.BLOCKS,0.5f,this.level.getRandom().nextFloat() * 0.1f + 0.9f,false);
    }

}