package io.github.lightman314.lightmanscurrency.integration.jade.common;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.features.trader.paygate.blocks.PaygateBlockEntity;
import io.github.lightman314.lightmanscurrency.features.trader.paygate.blocks.PaygateBlockEntity.OutputVisibilityData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.StreamServerDataProvider;

import javax.annotation.Nullable;
import java.util.List;

public class PaygateDataProvider implements StreamServerDataProvider<BlockAccessor,List<OutputVisibilityData>> {

    public static final Identifier ID = LCApi.id("paygate");
    public static final PaygateDataProvider INSTANCE = new PaygateDataProvider();

    private PaygateDataProvider() {}

    @Override
    public Identifier getUid() { return ID; }

    @Override
    @Nullable
    public List<OutputVisibilityData> streamData(BlockAccessor accessor) {
        if(accessor.getBlockEntity() instanceof PaygateBlockEntity be)
            return be.getVisibilityData();
        return null;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf,List<OutputVisibilityData>> streamCodec() { return OutputVisibilityData.LIST_STREAM_CODEC; }

}