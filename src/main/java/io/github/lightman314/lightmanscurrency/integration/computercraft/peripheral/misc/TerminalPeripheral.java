package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.misc;

import dan200.computercraft.api.peripheral.IPeripheral;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;
import io.github.lightman314.lightmanscurrency.api.trader.event.TraderEvent;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.INetworkController;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractMultiTraderPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.DirectTraderPeripheral;
import net.minecraft.core.HolderLookup;

import javax.annotation.Nullable;
import java.util.List;

public class TerminalPeripheral extends AbstractMultiTraderPeripheral {

    public TerminalPeripheral() {}
    public TerminalPeripheral(HolderLookup.Provider registryAccess) {
        this.setRegistryAccess(registryAccess);
    }

    @Override
    public String getType() { return "lc_terminal"; }

    @Override
    protected boolean stillAccessible(TraderData trader) { return INetworkController.visibleToNetwork(trader); }

    @Override
    protected List<TraderData> getAccessibleTraders() { return LCApi.getTraderAPI().getAllNetworkTraders(this); }

    @Override
    protected void registerEventListeners() {
        super.registerEventListeners();
        this.registerEventListener(this::newTraderEvent);
        this.registerEventListener(this::removeTraderEvent);
    }

    private void newTraderEvent(TraderEvent.TraderCreatedEvent event) {
        TraderData trader = event.getTrader();
        if(trader.isServer() && this.stillAccessible(trader)) {
            DirectTraderPeripheral traderPeripheral = new DirectTraderPeripheral(trader);
            traderPeripheral.setParent(this);
            this.queueEvent("lc_trader_created",computer -> new Object[]{traderPeripheral.asTable(computer)});
        }
    }

    private void removeTraderEvent(TraderEvent.TraderDeletedEvent event) {
        TraderData trader = event.getTrader();
        if(trader.isServer() && this.stillAccessible(trader))
            this.queueEvent("lc_trader_removed",trader.getID());
    }

    @Override
    public boolean equals(@Nullable IPeripheral peripheral) { return peripheral instanceof TerminalPeripheral; }

}