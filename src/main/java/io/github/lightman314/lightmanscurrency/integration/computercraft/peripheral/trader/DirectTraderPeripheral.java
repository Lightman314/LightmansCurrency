package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader;

import dan200.computercraft.api.peripheral.IPeripheral;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;

import javax.annotation.Nullable;

public final class DirectTraderPeripheral extends AbstractTraderPeripheral {

    private final long traderID;
    public DirectTraderPeripheral(TraderData trader) {
        this(trader.getID());
        this.setRegistryAccess(trader);
    }
    public DirectTraderPeripheral(long traderID) { this.traderID = traderID; }

    @Nullable
    @Override
    public TraderData safeGetTrader() { return LCApi.getTraderAPI().getTrader(this,this.traderID); }

    @Override
    public boolean equals(@Nullable IPeripheral peripheral) {
        return peripheral == this || peripheral instanceof DirectTraderPeripheral other && other.traderID == this.traderID;
    }
}
