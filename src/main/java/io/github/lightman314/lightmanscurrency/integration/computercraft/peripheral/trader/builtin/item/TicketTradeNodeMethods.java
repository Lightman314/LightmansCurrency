package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.item;

import dan200.computercraft.api.lua.LuaException;
import io.github.lightman314.lightmanscurrency.features.trader.item.nodes.TicketTradesNode;
import io.github.lightman314.lightmanscurrency.features.trader.item.trade.ticket.TicketTradeData;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.AccessTrackingPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractTraderPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.item.trade.TicketTradeWrapper;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons.TradeOfferNodeMethods;

public class TicketTradeNodeMethods extends TradeOfferNodeMethods<TicketTradeData,TicketTradesNode> {

    public TicketTradeNodeMethods(AbstractTraderPeripheral peripheral) { super(peripheral,TicketTradesNode.TYPE); }

    @Override
    protected AccessTrackingPeripheral createTradeWrapper(int index) throws LuaException {
        return new TicketTradeWrapper(this.getSource(index,TicketTradeData.class));
    }
}
