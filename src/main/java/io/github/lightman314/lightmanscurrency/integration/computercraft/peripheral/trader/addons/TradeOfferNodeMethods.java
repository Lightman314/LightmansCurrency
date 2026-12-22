package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.core.util.ArgumentHelpers;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.TraderNodeType;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.templates.TradingNode;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.TradeData;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.AccessTrackingPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractTraderPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.trade.ComputerTradeSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public abstract class TradeOfferNodeMethods<T extends TradeData,N extends TradingNode<T>> extends TraderNodeMethods<N> {

    private final Map<Integer,AccessTrackingPeripheral> tradeWrappers = new HashMap<>();

    public TradeOfferNodeMethods(AbstractTraderPeripheral peripheral, TraderNodeType<N> type) {
        super(peripheral, type);
    }

    public int tradeCount() throws LuaException { return this.getNode().getTradeCount(); }
    public int validTradeCount() throws LuaException { return this.getNode().getCustomerReadyTradeCount(); }
    public int tradesWithStock() throws LuaException { return this.getNode().getTradesInStock(null); }

    protected final ComputerTradeSource<T> getSource(int index, Class<T> tradeClass) throws LuaException {
        return ComputerTradeSource.ofIndex(this.peripheral,this.type,index,tradeClass);
    }

    private Object getTrade(IComputerAccess computer, IArguments args) throws LuaException
    {
        int slot = args.getInt(0);
        N node = this.getNode();
        ArgumentHelpers.assertBetween(slot,1,node.getTradeCount(),"Trade Slot is out of bounds (%s)");

        return this.wrapTradeUnsafe(node.getTrade(slot - 1)).asTable(computer);
    }

    private LCLuaTable getTrades(IComputerAccess computer) throws LuaException
    {
        N node = this.getNode();
        List<Object> results = new ArrayList<>();
        for(int i = 0; i < node.getTradeCount(); ++i)
            results.add(this.wrapTrade(i).asTable(computer));
        return LCLuaTable.fromList(results);
    }

    protected int getTradeIndex(T trade) {
        N node = this.safeGetNode();
        if(node == null)
            return -1;
        return node.getTrades().indexOf(trade);
    }

    public final AccessTrackingPeripheral wrapTradeUnsafe(TradeData trade) throws LuaException {
        try {
            int index = this.getTradeIndex((T)trade);
            return this.wrapTrade(index);
        } catch (ClassCastException e) { throw new LuaException("Trade is not attached to this trader properly!"); }
    }
    public final AccessTrackingPeripheral wrapTrade(int index) throws LuaException {
        N node = this.getNode();
        if(index < 0 || index >= node.getTradeCount())
            throw new LuaException("Trade is not attached to this trader properly!");
        if(this.tradeWrappers.containsKey(index))
            return this.tradeWrappers.get(index);
        AccessTrackingPeripheral newInstance = this.createTradeWrapper(index);
        this.tradeWrappers.put(index,newInstance);
        return newInstance.setParent(this.peripheral);
    }
    protected abstract AccessTrackingPeripheral createTradeWrapper(int index) throws LuaException;

    @Override
    public void registerNodeMethods(LCPeripheralMethod.Registration registration) {
        registration.register(LCPeripheralMethod.builder("tradeCount").simple(this::tradeCount));
        registration.register(LCPeripheralMethod.builder("validTradeCount").simple(this::validTradeCount));
        registration.register(LCPeripheralMethod.builder("tradesWithStock").simple(this::tradesWithStock));
        registration.register(LCPeripheralMethod.builder("getTrade").withContext(this::getTrade));
        registration.register(LCPeripheralMethod.builder("getTrades").withContextOnly(this::getTrades));
    }

}