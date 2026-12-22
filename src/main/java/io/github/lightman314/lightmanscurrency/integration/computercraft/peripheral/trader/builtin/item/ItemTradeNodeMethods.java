package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.item;

import dan200.computercraft.api.lua.LuaException;
import io.github.lightman314.lightmanscurrency.features.trader.item.nodes.ItemTradesNode;
import io.github.lightman314.lightmanscurrency.features.trader.item.trade.ItemTradeData;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.AccessTrackingPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractTraderPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons.TradeOfferNodeMethods;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.item.trade.ItemTradeWrapper;

public class ItemTradeNodeMethods extends TradeOfferNodeMethods<ItemTradeData,ItemTradesNode> {

    public ItemTradeNodeMethods(AbstractTraderPeripheral peripheral) { super(peripheral,ItemTradesNode.TYPE); }

    @Override
    protected AccessTrackingPeripheral createTradeWrapper(int index) throws LuaException {
        return new ItemTradeWrapper(this.getSource(index,ItemTradeData.class));
    }

}