package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.trade;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.DescriptionData;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.IDescriptionTrade;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.TradeData;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.TradeDataType;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;

public abstract class DescriptionTradeWrapper<T extends TradeData & IDescriptionTrade> extends TradeWrapper<T> {

    public DescriptionTradeWrapper(ComputerTradeSource<T> trade, TradeDataType<T> type) {
        super(trade, type);
    }

    public String getDescription() throws LuaException { return this.getTrade().getDescription(); }
    public boolean setDescription(IComputerAccess computer, IArguments args) throws LuaException {
        String newDescription = args.getString(0);
        T trade = this.getTrade();
        if(this.canEditTrades(computer) && !trade.getDescription().equals(newDescription)) {
            trade.setDescription(newDescription);
            return true;
        }
        return false;
    }

    public LCLuaTable getTooltip() throws LuaException {
        String tooltip = this.getTrade().getTooltip();
        if(tooltip.isBlank())
            return new LCLuaTable();
        LCLuaTable table = new LCLuaTable();
        table.put("raw",tooltip);
        table.put("lines",LCLuaTable.fromList(DescriptionData.splitTooltipText(tooltip)));
        return table;
    }
    public boolean setTooltip(IComputerAccess computer,IArguments args) throws LuaException {
        StringBuilder tooltipBuilder = new StringBuilder();
        for(int i = 0; i < args.count();++i) {
            if(i > 0)
                tooltipBuilder.append("\\n");
            tooltipBuilder.append(args.getString(i));
        }
        String newTooltip = tooltipBuilder.toString();
        T trade = this.getTrade();
        if(this.canEditTrades(computer) && !trade.getTooltip().equals(newTooltip)) {
            trade.setTooltip(newTooltip);
            return true;
        }
        return false;
    }

    @Override
    protected void registerMethods(LCPeripheralMethod.Registration registration) {
        super.registerMethods(registration);
        this.registerDescriptionTradeMethods(registration);
    }

    protected final void registerDescriptionTradeMethods(LCPeripheralMethod.Registration registration) {
        registration.register(LCPeripheralMethod.builder("getDescription").simple(this::getDescription));
        registration.register(LCPeripheralMethod.builder("setDescription").withContext(this::setDescription));
        registration.register(LCPeripheralMethod.builder("getTooltip").simple(this::getTooltip));
        registration.register(LCPeripheralMethod.builder("setTooltip").withContext(this::setTooltip));
    }

}
