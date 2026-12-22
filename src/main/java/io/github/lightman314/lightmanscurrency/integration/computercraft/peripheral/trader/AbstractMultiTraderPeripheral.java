package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.api.peripheral.IPeripheral;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;
import io.github.lightman314.lightmanscurrency.api.trader.event.TradeEvent;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.IDisplayNode;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.AccessTrackingPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import net.neoforged.bus.api.EventPriority;

import javax.annotation.OverridingMethodsMustInvokeSuper;
import java.util.*;

public abstract class AbstractMultiTraderPeripheral extends AccessTrackingPeripheral.WithEventListeners {

    public static final String BASE_TYPE = "lc_multi_trader";

    private final Map<Long,AbstractTraderPeripheral> traderCache = new HashMap<>();

    public AbstractMultiTraderPeripheral() {}

    @Override
    public Set<String> getAdditionalTypes() { return Set.of(BASE_TYPE); }

    protected abstract boolean stillAccessible(TraderData trader);

    protected abstract List<TraderData> getAccessibleTraders();

    @Override
    @OverridingMethodsMustInvokeSuper
    protected boolean childStillValid(IPeripheral child) {
        if(child instanceof AbstractTraderPeripheral tp) {
            TraderData trader = tp.safeGetTrader();
            if(trader == null)
                return false;
            return this.stillAccessible(trader);
        }
        return true;
    }

    public LCLuaTable getTraderIDs() {
        List<Long> list = new ArrayList<>();
        for(TraderData trader : this.getAccessibleTraders())
            list.add(trader.getID());
        return LCLuaTable.fromList(list);
    }

    public LCLuaTable getBasicTraderInfo() { return this.collectTraderInfo(this.getAccessibleTraders()); }

    public LCLuaTable searchTraders(IArguments args) throws LuaException { return this.collectTraderInfo(LCApi.getTraderAPI().filterTraders(this.getAccessibleTraders(),args.getString(0),null)); }

    protected LCLuaTable collectTraderInfo(List<TraderData> traders) {
        LCLuaTable table = new LCLuaTable();
        for(TraderData trader : traders) {
            LCLuaTable entry = new LCLuaTable();
            entry.put("name",IDisplayNode.getTraderName(trader));
            entry.put("owner",trader.getOwner().getName().getString());
            entry.put("types",LCLuaTable.fromList(new DirectTraderPeripheral(trader).getTypeList()));
            this.addExtraTraderInfo(entry,trader);
            table.put(trader.getID(),entry);
        }
        return table;
    }

    protected final AbstractTraderPeripheral wrapTrader(TraderData trader) {
        long traderID = trader.getID();
        //Don't make more than one peripheral per trader so that we don't have computers
        // looping through traders and making an unreasonable amount of peripherals
        if(this.traderCache.containsKey(traderID))
            return this.traderCache.get(traderID);
        AbstractTraderPeripheral newTrader = new DirectTraderPeripheral(trader);
        newTrader.setParent(this);
        this.traderCache.put(traderID,newTrader);
        return newTrader;
    }

    protected void addExtraTraderInfo(LCLuaTable entry,TraderData trader) {}

    public LCLuaTable getTrader(IComputerAccess computer,IArguments args) throws LuaException {
        TraderData trader = LCApi.getTraderAPI().getTrader(this,args.getLong(0));
        if(trader == null || !this.stillAccessible(trader))
            return LCLuaTable.fromList(List.of(null,new LuaException("Trader could not be located")));
        AbstractTraderPeripheral result = this.wrapTrader(trader);
        return LCLuaTable.fromList(List.of(result.asTable(computer),null));
    }

    @Override
    protected void registerMethods(LCPeripheralMethod.Registration registration) {
        registration.register(LCPeripheralMethod.builder("getTraderIDs").simple(this::getTraderIDs));
        registration.register(LCPeripheralMethod.builder("getBasicTraderInfo").simple(this::getBasicTraderInfo));
        registration.register(LCPeripheralMethod.builder("searchTraders").withArgs(this::searchTraders));
        registration.register(LCPeripheralMethod.builder("getTrader").withContext(this::getTrader));
    }

    @Override
    protected void registerEventListeners() {
        this.registerEventListener(this::processPreTradeEvent,true,EventPriority.LOWEST);
        this.registerEventListener(this::processPostTradeEvent,EventPriority.LOWEST);
    }

    protected final void processPreTradeEvent(TradeEvent.Pre event) {
        TraderData trader = event.getTrader();
        if(trader.isServer() && this.stillAccessible(trader)) {
            try {
                AbstractTraderPeripheral traderPeripheral = this.wrapTrader(trader);
                AccessTrackingPeripheral tradeWrapper = traderPeripheral.wrapTrade(event.getTrade());
                LCLuaTable customer = LCLuaTable.fromCustomer(event.getCustomer());
                boolean canceled = event.isCanceled();
                this.queueEvent("lc_trade_pre",computer -> new Object[]{ traderPeripheral.asTable(computer),event.getTradeIndex(),tradeWrapper.asTable(computer),customer,canceled});
            } catch (NullPointerException | LuaException ignored) {}
        }
    }

    protected final void processPostTradeEvent(TradeEvent.Post event) {
        TraderData trader = event.getTrader();
        if(trader.isServer() && this.stillAccessible(trader)) {
            try {
                AbstractTraderPeripheral traderPeripheral = this.wrapTrader(trader);
                AccessTrackingPeripheral tradeWrapper = traderPeripheral.wrapTrade(event.getTrade());
                LCLuaTable customer = LCLuaTable.fromCustomer(event.getCustomer());
                Object finalPrice = LCLuaTable.fromPrice(event.getPricePaid(),this.registryAccess());
                Object taxesPaid = LCLuaTable.fromMoney(event.getTaxesPaid(),this.registryAccess());
                this.queueEvent("lc_trade_post",computer -> new Object[]{ traderPeripheral.asTable(computer),event.getTradeIndex(),tradeWrapper.asTable(computer),customer,finalPrice,taxesPaid});
            } catch (NullPointerException | LuaException ignored) {}
        }
    }

}