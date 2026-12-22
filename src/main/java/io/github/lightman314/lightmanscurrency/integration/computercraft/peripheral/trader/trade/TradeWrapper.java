package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.trade;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.templates.TradingNode;
import io.github.lightman314.lightmanscurrency.api.trader.permissions.Permission;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.TradeData;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.TradeDataType;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.price.TradePrice;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCPermissions;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCArgumentHelper;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.AccessTrackingPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractTraderPeripheral;

import javax.annotation.Nullable;
import java.util.Set;

public abstract class TradeWrapper<T extends TradeData> extends AccessTrackingPeripheral {

    public static final String BASE_TYPE = "lc_trade";

    private final TradeDataType<T> type;
    private final ComputerTradeSource<T> trade;
    public TradeWrapper(ComputerTradeSource<T> trade,TradeDataType<T> type) {
        this.type = type;
        this.trade = trade;
    }

    public static TradeWrapper<TradeData> createSimple(AbstractTraderPeripheral peripheral,TradeData trade) throws LuaException {
        return new Simple(ComputerTradeSource.withContext(peripheral,trade,TradeData.class));
    }

    @Override
    public String getType() { return typeKey(this.type); }

    public static String typeKey(TradeDataType<?> type) { return LCPeripheral.typeString(type.getKey().withPrefix("lc_trade_")); }

    @Override
    public Set<String> getAdditionalTypes() { return Set.of(BASE_TYPE); }

    public final T getTrade() throws LuaException { return this.trade.getTrade(); }
    @Nullable
    public final T safeGetTrade() {
        try { return this.getTrade();
        } catch (LuaException ignored) { return null; }
    }

    public final TraderData getTrader() throws LuaException {
        T trade = this.getTrade();
        TradingNode<?> node = trade.getHolder();
        if(node == null)
            throw new LuaException("An unexpected error occurred trying to get the traders data!");
        TraderData trader = node.getTrader();
        if(trader == null)
            throw new LuaException("An unexpected error occurred trying to get the traders data!");
        return trader;
    }
    @Nullable
    public final TraderData safeGetTrader() {
        try { return this.getTrader();
        } catch (LuaException ignored) { return null; }
    }

    public final <P> P getPermissionLevel(IComputerAccess computer,Permission<P> permission) {
        return AbstractTraderPeripheral.getPermissionValue(computer,permission,this.safeGetTrader());
    }
    public final boolean canEditTrades(IComputerAccess computer) { return this.getPermissionLevel(computer,LCPermissions.EDIT_TRADES); }

    public boolean isValid() {
        try {
            this.getTrader();
            return true;
        } catch (LuaException ignored) { return false; }
    }

    public LCLuaTable getPrice() throws LuaException {
        return LCLuaTable.fromPrice(this.getTrade().getInternalPrice(),this.registryAccess());
    }
    public boolean setPrice(IComputerAccess computer,IArguments args) throws LuaException {
        TradePrice price = LCArgumentHelper.parseTradePrice(args,0,this.registryAccess());
        TradeData trade = this.getTrade();
        if(this.canEditTrades(computer)) {
            trade.setPrice(price);
            return true;
        }
        return false;
    }

    public long getStock() throws LuaException {
        TradeData trade = this.getTrade();
        TraderData trader = this.getTrader();
        return trade.predictStock(trader,null);
    }

    public String getDirection() throws LuaException { return this.getTrade().getDirection().toString(); }

    public boolean isSale() throws LuaException { return this.getTrade().isSale(); }
    public boolean isPurchase() throws LuaException { return this.getTrade().isPurchase(); }
    public boolean isOther() throws LuaException { return this.getTrade().isOther(); }

    @Override
    protected void registerMethods(LCPeripheralMethod.Registration registration) {
        registration.register(LCPeripheralMethod.builder("isValid").simple(this::isValid));
        registration.register(LCPeripheralMethod.builder("getPrice").simple(this::getPrice));
        registration.register(LCPeripheralMethod.builder("setPrice").withContext(this::setPrice));
        registration.register(LCPeripheralMethod.builder("getStock").simple(this::getStock));
        registration.register(LCPeripheralMethod.builder("getDirection").simple(this::getDirection));
        registration.register(LCPeripheralMethod.builder("isSale").simple(this::isSale));
        registration.register(LCPeripheralMethod.builder("isPurchase").simple(this::isPurchase));
        registration.register(LCPeripheralMethod.builder("isOther").simple(this::isOther));
    }

    private static class Simple extends TradeWrapper<TradeData> {
        public Simple(ComputerTradeSource<TradeData> tradeSource) { super(tradeSource,null); }
        //Only use the base type without
        @Override
        public String getType() { return BASE_TYPE; }
        @Override
        public Set<String> getAdditionalTypes() { return Set.of(); }
    }

}