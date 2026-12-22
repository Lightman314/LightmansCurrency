package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.item.trade;

import io.github.lightman314.lightmanscurrency.features.trader.item.TradeItem;
import io.github.lightman314.lightmanscurrency.features.trader.item.trade.ArmorTradeData;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.trade.ComputerTradeSource;

public class ArmorTradeWrapper extends AbstractItemTradeWrapper<TradeItem,ArmorTradeData> {

    public ArmorTradeWrapper(ComputerTradeSource<ArmorTradeData> trade) { super(trade,ArmorTradeData.TYPE); }

}
