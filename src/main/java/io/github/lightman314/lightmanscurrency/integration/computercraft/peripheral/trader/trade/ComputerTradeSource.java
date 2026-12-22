package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.trade;

import dan200.computercraft.api.lua.LuaException;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.TraderNodeType;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.templates.TradingNode;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.TradeData;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractTraderPeripheral;

public interface ComputerTradeSource<T extends TradeData> {

    T getTrade() throws LuaException;

    static <T extends TradeData> ComputerTradeSource<T> withContext(AbstractTraderPeripheral trader,T trade,Class<T> tradeClass) throws LuaException {
        TradingNode<?> node = trade.getHolder();
        if(node != null)
            return ofIndex(trader,node.getType(),node.getTrades().indexOf(trade),tradeClass);
        else
            throw new LuaException("Trade is not attached to its trader!");
    }
    static <T extends TradeData> ComputerTradeSource<T> ofIndex(AbstractTraderPeripheral trader,TraderNodeType<?> type,int index,Class<T> tradeClass) throws LuaException {
        if(index < 0)
            throw new LuaException("Trade is not attached to its trader!");
        return () -> {
            TraderData t = trader.getTrader();
            if(t.getNode(type) instanceof TradingNode<?> node) {
                if(index >= node.getTradeCount())
                    throw new LuaException("An unexpected error occurred trying to access the trade!");
                TradeData trade = node.getTrade(index);
                if(tradeClass.isInstance(trade))
                    return tradeClass.cast(trade);
            }
            throw new LuaException("An unexpected error occurred trying to access the trade!");
        };
    }

}
