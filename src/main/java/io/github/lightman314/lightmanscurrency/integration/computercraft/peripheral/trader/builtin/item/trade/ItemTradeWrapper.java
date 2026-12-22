package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.item.trade;

import io.github.lightman314.lightmanscurrency.features.trader.item.TradeItem;
import io.github.lightman314.lightmanscurrency.features.trader.item.trade.ItemTradeData;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.trade.ComputerTradeSource;

public class ItemTradeWrapper extends AbstractItemTradeWrapper<TradeItem,ItemTradeData> {

    public ItemTradeWrapper(ComputerTradeSource<ItemTradeData> trade) { super(trade,ItemTradeData.TYPE); }

}