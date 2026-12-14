package io.github.lightman314.lightmanscurrency.features.trader.item.blocks.special;

import io.github.lightman314.lightmanscurrency.api.trader.world.block.TallRotatableTraderBlock;
import io.github.lightman314.lightmanscurrency.api.trader.world.block_entity.TraderBlockEntity;
import io.github.lightman314.lightmanscurrency.api.world.block.ShapeHelper;
import io.github.lightman314.lightmanscurrency.features.trader.item.blocks.ItemTraderBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.function.BiFunction;

public class TicketKioskBlock extends TallRotatableTraderBlock implements ItemTraderBlock {

    private static final VoxelShape HORIZ_SHAPE = box(3d,0d,1d,13d,32d,15d);
    private static final VoxelShape VERT_SHAPE = box(1d,0d,3d,15d,32d,13d);

    public TicketKioskBlock(Properties properties) { this(properties,ShapeHelper.tallDirectionalShape(VERT_SHAPE,HORIZ_SHAPE,VERT_SHAPE,HORIZ_SHAPE)); }
    public TicketKioskBlock(Properties properties, VoxelShape shape) { super(properties, shape); }
    public TicketKioskBlock(Properties properties, BiFunction<Direction, Boolean, VoxelShape> shape) {
        super(properties, shape);
    }

    @Override
    public int defaultTradeCount() { return 8; }
    @Nullable
    @Override
    public TraderBlockEntity createBlockEntity(BlockPos worldPosition, BlockState blockState) {
        return new TicketKioskBlockEntity(worldPosition,blockState);
    }

}