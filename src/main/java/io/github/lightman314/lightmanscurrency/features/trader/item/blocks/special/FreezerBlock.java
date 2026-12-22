package io.github.lightman314.lightmanscurrency.features.trader.item.blocks.special;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.registry.types.VanillaColor;
import io.github.lightman314.lightmanscurrency.api.trader.world.block.TallRotatableTraderBlock;
import io.github.lightman314.lightmanscurrency.api.trader.world.block_entity.TraderBlockEntity;
import io.github.lightman314.lightmanscurrency.api.world.block.ShapeHelper;
import io.github.lightman314.lightmanscurrency.features.trader.item.blocks.ItemTraderBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

public class FreezerBlock extends TallRotatableTraderBlock implements ItemTraderBlock {

    public static final VoxelShape SHAPE_NORTH = box(0d,0d,3d,16d,32d,16d);
    public static final VoxelShape SHAPE_SOUTH = box(0d,0d,0d,16d,32d,13d);
    public static final VoxelShape SHAPE_EAST = box(0d,0d,0d,13d,32d,16d);
    public static final VoxelShape SHAPE_WEST = box(3d,0d,0d,16d,32d,16d);
    

    private final Identifier doorModel;
    public FreezerBlock(Properties properties,Identifier doorModel) {
        super(properties,ShapeHelper.tallDirectionalShape(SHAPE_NORTH,SHAPE_EAST,SHAPE_SOUTH,SHAPE_WEST));
        this.doorModel = doorModel;
    }

    @Override
    public int defaultTradeCount() { return 8; }

    public Identifier getDoorModel() { return this.doorModel; }

    public static Identifier generateDoorModel(VanillaColor color) { return generateDoorModel(LCApi.id("freezer_doors/"),color); }
    public static Identifier generateDoorModel(Identifier path,VanillaColor color) { return path.withSuffix(color.getResourceSafeName()); }

    @Override
    @Nullable
    public TraderBlockEntity createBlockEntity(BlockPos worldPosition, BlockState blockState) { return new FreezerTraderBlockEntity(worldPosition,blockState); }

}
