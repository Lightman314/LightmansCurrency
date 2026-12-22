package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.item;

import dan200.computercraft.api.lua.LuaException;
import io.github.lightman314.lightmanscurrency.features.trader.item.nodes.ArmorTradesNode;
import io.github.lightman314.lightmanscurrency.features.trader.item.nodes.ItemTradesNode;
import io.github.lightman314.lightmanscurrency.features.trader.item.trade.ArmorTradeData;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.AccessTrackingPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractTraderPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.item.trade.ArmorTradeWrapper;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons.TradeOfferNodeMethods;

import java.util.function.Consumer;

public class ArmorTradeNodeMethods extends TradeOfferNodeMethods<ArmorTradeData, ArmorTradesNode> {

    public ArmorTradeNodeMethods(AbstractTraderPeripheral peripheral) {
        super(peripheral,ArmorTradesNode.TYPE);
    }

    @Override
    public void addToTypes(Consumer<String> builder) {
        builder.accept(typeKey(ItemTradesNode.TYPE));
    }

    @Override
    protected AccessTrackingPeripheral createTradeWrapper(int index) throws LuaException {
        return new ArmorTradeWrapper(this.getSource(index,ArmorTradeData.class));
    }
}
