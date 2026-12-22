package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.item.trade;

import dan200.computercraft.api.detail.VanillaDetailRegistries;
import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.core.util.ArgumentHelpers;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.TradeDataType;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.TradeDirection;
import io.github.lightman314.lightmanscurrency.features.trader.item.TradeItem;
import io.github.lightman314.lightmanscurrency.features.trader.item.trade.AbstractItemTradeData;
import io.github.lightman314.lightmanscurrency.features.trader.item.trade.ItemTradeData;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCArgumentHelper;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.trade.ComputerTradeSource;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.trade.TradeWrapper;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public abstract class AbstractItemTradeWrapper<I extends TradeItem,T extends AbstractItemTradeData<I>> extends TradeWrapper<T> {

    public AbstractItemTradeWrapper(ComputerTradeSource<T> trade,TradeDataType<T> type) {
        super(trade, type);
    }

    @Override
    public String getType() { return typeKey(ItemTradeData.TYPE); }

    public boolean setDirection(IComputerAccess computer, IArguments args) throws LuaException {
        TradeDirection direction = args.getEnum(0,TradeDirection.class);
        if(direction.isOther())
            throw LCArgumentHelper.badEnumError(args,0);
        AbstractItemTradeData<I> trade = this.getTrade();
        if(this.canEditTrades(computer) && trade.getDirection() != direction) {
            trade.setDirection(direction);
            return true;
        }
        return false;
    }

    public LCLuaTable getItems(IComputerAccess computer) throws LuaException {
        LCLuaTable list = new LCLuaTable();
        AbstractItemTradeData<I> trade = this.getTrade();
        for(int i = 0; i < 2; ++i) {
            I item = trade.getItem(i);
            LCLuaTable entry = new LCLuaTable(VanillaDetailRegistries.ITEM_STACK.getBasicDetails(this.registryAccess(),this.getDirectItem(item)));
            this.addTradeData(computer,item,entry,i);
            list.add(entry);
        }
        return list;
    }

    public LCLuaTable getItemDetails(IComputerAccess computer,IArguments args) throws LuaException {
        int slot = args.getInt(0);
        ArgumentHelpers.assertBetween(slot,1,2,"Slot out of range (%s)");
        AbstractItemTradeData<I> trade = this.getTrade();
        I item = trade.getItem(slot - 1);
        LCLuaTable entry = new LCLuaTable(VanillaDetailRegistries.ITEM_STACK.getDetails(this.registryAccess(),this.getDirectItem(item)));
        this.addTradeData(computer,item,entry,slot - 1);
        return entry;
    }

    public boolean setItem(IComputerAccess computer, IArguments args) throws LuaException {
        int slot = args.getInt(0);
        ArgumentHelpers.assertBetween(slot,1,2,"Slot out of range (%s)");
        ItemStack newItem = LCArgumentHelper.parseItem(args,1,this.registryAccess());
        Optional<Integer> count = args.optInt(2);
        if(count.isPresent()) {
            int c = count.get();
            ArgumentHelpers.assertBetween(c,1,newItem.getMaxStackSize(),"Item count out of range (%s)");
            newItem.setCount(c);
        }
        AbstractItemTradeData<I> trade = this.getTrade();
        if(this.canEditTrades(computer)) {
            trade.getItem(slot - 1).setStack(newItem);
            return true;
        }
        return false;
    }

    public boolean setItemStrict(IComputerAccess computer,IArguments args) throws LuaException {
        int slot = args.getInt(0);
        ArgumentHelpers.assertBetween(slot,1,2,"Slot out of range (%s)");
        boolean newState = args.getBoolean(1);
        AbstractItemTradeData<I> trade = this.getTrade();
        if(this.canEditTrades(computer)) {
            I item = trade.getItem(slot - 1);
            if(item.isStrict() != newState) {
                item.setStrict(newState);
                return true;
            }
        }
        return false;
    }

    public boolean setItemName(IComputerAccess computer,IArguments args) throws LuaException {
        int slot = args.getInt(0);
        ArgumentHelpers.assertBetween(slot,1,2,"Slot out of range (%s)");
        String name = args.getString(1);
        AbstractItemTradeData<I> trade = this.getTrade();
        if(this.canEditTrades(computer)) {
            I item = trade.getItem(slot - 1);
            boolean empty = name.isBlank();
            Optional<String> current = item.getOptionalNameChange();
            if(empty != current.isEmpty() || (current.isPresent() && !current.get().equals(name))) {
                item.setNameChange(name);
                return true;
            }
        }
        return false;
    }

    protected ItemStack getDirectItem(I item) { return item.getStack(); }

    protected void addTradeData(IComputerAccess computer,I item,LCLuaTable table,int slot) {
        table.put("strict",item.isStrict());
        table.put("filter",item.isFilter());
        if(item.hasNameChange())
            table.put("custom_name",item.getNameChange());
    }

    @Override
    protected void registerMethods(LCPeripheralMethod.Registration registration) {
        super.registerMethods(registration);
        registration.register(LCPeripheralMethod.builder("setDirection").withContext(this::setDirection));
        //Item Methods
        registration.register(LCPeripheralMethod.builder("getItems").withContextOnly(this::getItems));
        registration.register(LCPeripheralMethod.builder("getItemDetails").withContext(this::getItemDetails));
        registration.register(LCPeripheralMethod.builder("setItem").withContext(this::setItem));
        registration.register(LCPeripheralMethod.builder("setItemStrict").withContext(this::setItemStrict));
        registration.register(LCPeripheralMethod.builder("setItemName").withContext(this::setItemName));
    }

}