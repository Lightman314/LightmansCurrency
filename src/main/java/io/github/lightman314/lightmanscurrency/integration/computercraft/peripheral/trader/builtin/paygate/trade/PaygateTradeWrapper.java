package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.paygate.trade;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.core.util.ArgumentHelpers;
import io.github.lightman314.lightmanscurrency.api.helpers.time.TickTimeHelper;
import io.github.lightman314.lightmanscurrency.api.world.data.DirectionalSettingsState;
import io.github.lightman314.lightmanscurrency.features.trader.paygate.trade.PaygateTradeData;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.trade.ComputerTradeSource;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.trade.DescriptionTradeWrapper;
import net.minecraft.core.Direction;
import net.minecraft.world.level.redstone.Redstone;

public class PaygateTradeWrapper extends DescriptionTradeWrapper<PaygateTradeData> {

    public PaygateTradeWrapper(ComputerTradeSource<PaygateTradeData> trade) { super(trade,PaygateTradeData.TYPE); }

    public LCLuaTable getDuration() throws LuaException {
        int duration = this.getTrade().getDuration();
        LCLuaTable table = new LCLuaTable();
        table.put("ticks",duration);
        table.put("text",TickTimeHelper.formatDurationDisplay(duration).getString());
        return table;
    }
    public boolean setDuration(IComputerAccess computer,IArguments args) throws LuaException {
        int newDuration = args.getInt(0);
        ArgumentHelpers.assertBetween(newDuration,1,PaygateTradeData.getMaxDuration(),"Duration is out of range (%s)");
        PaygateTradeData trade = this.getTrade();
        if(this.canEditTrades(computer) && trade.getDuration() != newDuration) {
            trade.setDuration(newDuration);
            return true;
        }
        return false;
    }

    public int getRedstoneLevel() throws LuaException { return this.getTrade().getRedstoneLevel(); }
    public boolean setRedstoneLevel(IComputerAccess computer,IArguments args) throws LuaException {
        int newLevel = args.getInt(0);
        ArgumentHelpers.assertBetween(newLevel,1, Redstone.SIGNAL_MAX,"Redstone level is out of range (%s)");
        PaygateTradeData trade = this.getTrade();
        if(this.canEditTrades(computer) && trade.getRedstoneLevel() != newLevel) {
            trade.setRedstoneLevel(newLevel);
            return true;
        }
        return false;
    }

    public LCLuaTable getOutputSides() throws LuaException {
        PaygateTradeData trade = this.getTrade();
        LCLuaTable table = new LCLuaTable();
        for(Direction side : Direction.values()) {
            if(trade.allowOutputSide(side))
                table.add(side.toString());
        }
        return table;
    }
    public boolean setOutputSide(IComputerAccess computer,IArguments args) throws LuaException {
        Direction side = args.getEnum(0,Direction.class);
        boolean newState = args.getBoolean(1);
        PaygateTradeData trade = this.getTrade();
        if(this.canEditTrades(computer) && trade.allowOutputSide(side) != newState) {
            trade.getOutputSides().setState(side,DirectionalSettingsState.get(false,newState));
            return true;
        }
        return false;
    }

    @Override
    protected void registerMethods(LCPeripheralMethod.Registration registration) {
        super.registerMethods(registration);
        registration.register(LCPeripheralMethod.builder("getDuration").simple(this::getDuration));
        registration.register(LCPeripheralMethod.builder("setDuration").withContext(this::setDuration));
        registration.register(LCPeripheralMethod.builder("getRedstoneLevel").simple(this::getRedstoneLevel));
        registration.register(LCPeripheralMethod.builder("setRedstoneLevel").withContext(this::setRedstoneLevel));
        registration.register(LCPeripheralMethod.builder("getOutputSides").simple(this::getOutputSides));
        registration.register(LCPeripheralMethod.builder("setOutputSide").withContext(this::setOutputSide));
    }

}