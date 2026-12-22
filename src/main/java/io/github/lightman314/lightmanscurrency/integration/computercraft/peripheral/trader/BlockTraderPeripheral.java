package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader;

import dan200.computercraft.api.peripheral.IPeripheral;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;
import io.github.lightman314.lightmanscurrency.api.trader.world.block_entity.TraderBlockEntity;

import javax.annotation.Nullable;

public class BlockTraderPeripheral extends AbstractTraderPeripheral {

    private final TraderBlockEntity be;
    public BlockTraderPeripheral(TraderBlockEntity be) { this.be = be; this.setRegistryAccess(this.be); }

    @Nullable
    @Override
    public TraderData safeGetTrader() {
        if(this.be.isRemoved())
            return null;
        return this.be.getTrader();
    }

    @Override
    public boolean equals(@Nullable IPeripheral peripheral) {
        return peripheral == this || peripheral instanceof BlockTraderPeripheral other && other.be == this.be;
    }

}