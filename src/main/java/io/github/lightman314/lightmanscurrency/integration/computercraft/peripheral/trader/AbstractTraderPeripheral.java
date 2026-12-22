package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.api.peripheral.IPeripheral;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.LCRegistries;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.ownership.Owner;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;
import io.github.lightman314.lightmanscurrency.api.trader.event.TradeEvent;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.TraderNodeType;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.AlliesNode;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.MachineAccessNode;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.IDisplayNode;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.INetworkController;
import io.github.lightman314.lightmanscurrency.api.trader.permissions.Permission;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.TradeData;
import io.github.lightman314.lightmanscurrency.integration.computercraft.LCComputerHelper;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCArgumentHelper;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.AccessTrackingPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons.TraderMethods;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons.TradeOfferNodeMethods;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.trade.TradeWrapper;
import net.neoforged.bus.api.EventPriority;

import javax.annotation.Nullable;
import javax.annotation.OverridingMethodsMustInvokeSuper;
import java.util.*;

public abstract class AbstractTraderPeripheral extends AccessTrackingPeripheral.WithEventListeners {

    private List<TraderMethods> nodeMethods = null;
    private Map<TraderNodeType<?>, TradeOfferNodeMethods<?,?>> tradeOfferMethods = null;

    public final <T> T getPermissionValue(IComputerAccess computer,Permission<T> permission) {
        return getPermissionValue(computer,permission,this.safeGetTrader());
    }

    public static <T> T getPermissionValue(IComputerAccess computer,Permission<T> permission,@Nullable TraderData trader) {
        String id = getComputerID(computer);
        if(id == null || trader == null || !trader.hasNode(MachineAccessNode.TYPE))
            return permission.getEmpty();
        //Deny blocked permissions early
        if(trader.isPermissionBlocked(permission))
            return permission.getEmpty();
        MachineAccessNode.AccessLevel access = trader.getNode(MachineAccessNode.TYPE).getAccessLevel(id);
        return switch (access) {
            case NONE -> permission.getEmpty();
            case ALLY -> trader.getNodeValue(AlliesNode.TYPE,n -> n.getAllyPermissionValue(permission),permission.getEmpty());
            case ADMIN -> permission.getMaxValue();
        };
    }

    @Override
    public final String getType() { return typeString("lc_trader"); }

    @Override
    @OverridingMethodsMustInvokeSuper
    public Set<String> getAdditionalTypes() {
        //Confirm initialization
        this.validateMethods();
        Set<String> set = new HashSet<>();
        for(TraderMethods method : this.nodeMethods)
            method.addToTypes(set::add);
        return set;
    }

    public final TraderData getTrader() throws LuaException {
        if(!this.stillValid())
            throw new LuaException("An unexpected error occurred trying to get the traders data!");
        TraderData trader = this.safeGetTrader();
        if(trader == null)
            throw new LuaException("An unexpected error occurred trying to get the traders data!");
        return trader;
    }
    @Nullable
    public abstract TraderData safeGetTrader();

    public final boolean hasNode(TraderNodeType<?> type) {
        TraderData trader = this.safeGetTrader();
        return trader != null && trader.hasNode(type);
    }

    @Override
    @OverridingMethodsMustInvokeSuper
    protected void onAttachment(IComputerAccess computer) {
        super.onAttachment(computer);
        TraderData trader = this.safeGetTrader();
        if(trader != null && trader.hasNode(MachineAccessNode.TYPE))
            trader.getNode(MachineAccessNode.TYPE).flagAttemptedAccess(getComputerID(computer));
    }

    @Override
    protected void registerEventListeners() {
        this.registerEventListener(this::preTradeEvent,true, EventPriority.LOWEST);
        this.registerEventListener(this::postTradeEvent,EventPriority.LOWEST);
    }

    public final boolean isValid() { return this.safeGetTrader() != null; }

    public final long getID() throws LuaException { return this.getTrader().getID(); }

    public final boolean isVisibleOnNetwork() throws LuaException { return INetworkController.visibleToNetwork(this.getTrader()); }

    public final Object getOwner() throws LuaException {
        TraderData trader = this.getTrader();
        Owner owner = trader.getOwner().getValidOwner();
        return LCLuaTable.fromCustom(owner,Owner.CODEC,this.registryAccess());
    }

    public final String getOwnerName() throws LuaException { return this.getTrader().getOwner().getName().getString(); }

    public final String getName() throws LuaException { return IDisplayNode.getTraderName(this.getTrader()).getString(); }

    public final Object getPlayerPermissionValue(IArguments args) throws LuaException {
        TraderData trader = this.getTrader();
        PlayerReference player = LCArgumentHelper.parsePlayer(args,0);
        Permission<?> permission = LCArgumentHelper.parseValue(args,1,LCApi.MODID,LCRegistries.Trader.PERMISSION,"permission");
        Object value = trader.getPermission(player,permission);
        return LCComputerHelper.getPermissionDisplay(permission,value,this.registryAccess());
    }

    public final Object getMyPermissionValue(IComputerAccess computer,IArguments args) throws LuaException {
        Permission<?> permission = LCArgumentHelper.parseValue(args,0,LCApi.MODID,LCRegistries.Trader.PERMISSION,"permission");
        Object value = this.getPermissionValue(computer,permission);
        return LCComputerHelper.getPermissionDisplay(permission,value,this.registryAccess());
    }

    public final AccessTrackingPeripheral wrapTrade(TradeData trade) throws LuaException {
        this.validateMethods();
        TraderNodeType<?> holderType = trade.getHolder().getType();
        if(this.tradeOfferMethods.containsKey(holderType))
            return this.tradeOfferMethods.get(holderType).wrapTradeUnsafe(trade).setParent(this);
        return TradeWrapper.createSimple(this,trade).setParent(this);
    }

    private void preTradeEvent(TradeEvent.Pre event) {
        TraderData trader = this.safeGetTrader();
        if(event.getTrader() == trader) {
            try {
                AccessTrackingPeripheral tradeWrapper = this.wrapTrade(event.getTrade());
                TraderNodeType<?> tradeNodeType = event.getTrade().getHolder().getType();
                LCLuaTable customer = LCLuaTable.fromCustomer(event.getCustomer());
                boolean canceled = event.isCanceled();
                this.queueEvent("lc_trade_pre",computer -> new Object[]{ this.asTable(computer),event.getTradeIndex(),tradeWrapper.asTable(computer),customer,canceled});
            } catch (NullPointerException | LuaException ignored) {}
        }
    }

    private void postTradeEvent(TradeEvent.Post event) {
        TraderData trader = this.safeGetTrader();
        if(event.getTrader() == trader) {
            try {
                AccessTrackingPeripheral tradeWrapper = this.wrapTrade(event.getTrade());
                LCLuaTable customer = LCLuaTable.fromCustomer(event.getCustomer());
                Object finalPrice = LCLuaTable.fromPrice(event.getPricePaid(),this.registryAccess());
                Object taxesPaid = LCLuaTable.fromMoney(event.getTaxesPaid(),this.registryAccess());
                this.queueEvent("lc_trade_post",computer -> new Object[]{ this.asTable(computer),event.getTradeIndex(),tradeWrapper.asTable(computer),customer,finalPrice,taxesPaid});
            } catch (NullPointerException | LuaException ignored) {}
        }
    }

    @Override
    public abstract boolean equals(@Nullable IPeripheral peripheral);

    @Override
    @OverridingMethodsMustInvokeSuper
    protected void registerMethods(LCPeripheralMethod.Registration registration) {
        //Common Trader Methods that exist regardless of node presence
        registration.register(LCPeripheralMethod.builder("isValid").simple(this::isValid));
        registration.register(LCPeripheralMethod.builder("getID").simple(this::getID));
        registration.register(LCPeripheralMethod.builder("isVisibleOnNetwork").simple(this::isVisibleOnNetwork));
        registration.register(LCPeripheralMethod.builder("getOwner").simple(this::getOwner));
        registration.register(LCPeripheralMethod.builder("getOwnerName").simple(this::getOwnerName));
        registration.register(LCPeripheralMethod.builder("getName").simple(this::getName));

        //Common Permission Methods
        registration.register(LCPeripheralMethod.builder("getPlayerPermissionValue").withArgs(this::getPlayerPermissionValue));
        registration.register(LCPeripheralMethod.builder("getMyPermissionValue").withContext(this::getMyPermissionValue));

        if(this.nodeMethods == null) {
            this.nodeMethods = LCComputerHelper.getTraderNodeMethods(this);
            //Collect trade offer methods
            Map<TraderNodeType<?>,TradeOfferNodeMethods<?,?>> temp = new HashMap<>();
            for(var methods : this.nodeMethods) {
                if(methods instanceof TradeOfferNodeMethods<?,?> offerMethods)
                    temp.put(offerMethods.type,offerMethods);
            }
            this.tradeOfferMethods = Map.copyOf(temp);
        }

        //Register node methods
        for(TraderMethods method : this.nodeMethods)
            method.registerNodeMethods(registration.forChild(method.getType()));
    }

}