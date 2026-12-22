package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.core;

import dan200.computercraft.api.lua.LuaException;
import io.github.lightman314.lightmanscurrency.features.tickets.nodes.TicketStubStorageNode;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractTraderPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons.TraderNodeMethods;
import net.minecraft.core.registries.BuiltInRegistries;

public class TicketStubStorageNodeMethods extends TraderNodeMethods<TicketStubStorageNode> {

    public TicketStubStorageNodeMethods(AbstractTraderPeripheral peripheral) { super(peripheral,TicketStubStorageNode.TYPE); }

    public LCLuaTable getTicketStubStorage() throws LuaException {
        LCLuaTable table = new LCLuaTable();
        TicketStubStorageNode node = this.getNode();
        node.getStubStorage().forEach((item,count) ->
            table.put(BuiltInRegistries.ITEM.getKey(item).toString(),count));
        table.put("count",node.getStubCount());
        return table;
    }

    @Override
    public void registerNodeMethods(LCPeripheralMethod.Registration registration) {
        registration.register(LCPeripheralMethod.builder("getTicketStubStorage").simple(this::getTicketStubStorage));
    }

}