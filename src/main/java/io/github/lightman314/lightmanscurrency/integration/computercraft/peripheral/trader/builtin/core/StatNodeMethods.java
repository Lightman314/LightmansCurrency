package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.core;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.TraderStatsNode;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCPermissions;
import io.github.lightman314.lightmanscurrency.integration.computercraft.LCComputerHelper;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons.TraderNodeMethods;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractTraderPeripheral;

public class StatNodeMethods extends TraderNodeMethods<TraderStatsNode> {

    public StatNodeMethods(AbstractTraderPeripheral peripheral) { super(peripheral,TraderStatsNode.TYPE); }

    public LCLuaTable getStats(IComputerAccess computer) throws LuaException {
        LCLuaTable table = new LCLuaTable();
        if(this.getPermission(computer,LCPermissions.VIEW_LOGS).isNone())
            return table;
        TraderStatsNode node = this.getNode();
        for(var key : node.getStats().getSortedStatKeys())
            table.put(key.key().toString(),LCComputerHelper.getStatDisplay(key,node.getStats().getStat(key),this.registryAccess()));
        return table;
    }

    public boolean clearStats(IComputerAccess computer,IArguments args) throws LuaException {
        boolean fullClear = args.optBoolean(0,false);
        if(this.getPermission(computer,LCPermissions.VIEW_LOGS).hasHigherPermission()) {
            //We didn't clear any stats if the key set is already empty
            if(this.getNode().getStats().getStatKeys().isEmpty())
                return false;
            this.getNode().getStats().clearStats(fullClear);
            return true;
        }
        return false;
    }

    @Override
    public void registerNodeMethods(LCPeripheralMethod.Registration registration) {
        registration.register(LCPeripheralMethod.builder("getStats").withContextOnly(this::getStats));
        registration.register(LCPeripheralMethod.builder("clearStats").withContext(this::clearStats));
    }

}
