package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.core;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import io.github.lightman314.lightmanscurrency.api.LCRegistries;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.AlliesNode;
import io.github.lightman314.lightmanscurrency.api.trader.permissions.Permission;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCPermissions;
import io.github.lightman314.lightmanscurrency.integration.computercraft.LCComputerHelper;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCArgumentHelper;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractTraderPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons.TraderNodeMethods;

public class AllyNodeMethods extends TraderNodeMethods<AlliesNode> {

    public AllyNodeMethods(AbstractTraderPeripheral peripheral) { super(peripheral,AlliesNode.TYPE); }

    public LCLuaTable getAllies() throws LuaException {
        return LCLuaTable.fromList(this.getNode().getAllies().stream().map(p -> p.getName(this)).toList());
    }

    public boolean addAlly(IComputerAccess computer, IArguments args) throws LuaException {
        if(this.getPermission(computer,LCPermissions.ADD_REMOVE_ALLIES)) {
            AlliesNode node = this.getNode();
            PlayerReference player = LCArgumentHelper.parsePlayer(args,0);
            return node.addAlly(player,this.getFakePlayer(computer));
        }
        return false;
    }

    public boolean removeAlly(IComputerAccess computer,IArguments args) throws LuaException {
        if(this.getPermission(computer,LCPermissions.ADD_REMOVE_ALLIES)) {
            AlliesNode node = this.getNode();
            PlayerReference player = LCArgumentHelper.parsePlayer(args,0);
            return node.removeAlly(player,this.getFakePlayer(computer));
        }
        return false;
    }

    public LCLuaTable getAllyPermissions() throws LuaException {
        TraderData trader = this.getTrader();
        AlliesNode node = this.getNode();
        LCLuaTable table = new LCLuaTable();
        node.getPermissionData().forEach((perm,value) -> {
            if(!trader.isPermissionBlocked(perm)) {
                Object pv = value.get();
                table.put(perm.getKey(),LCComputerHelper.getPermissionDisplay(perm,pv,this.registryAccess()));
            }
        });
        return table;
    }

    public Object getAllyPermissionValue(IArguments args) throws LuaException {
        Permission<?> permission = LCArgumentHelper.parseValue(args,0,LCRegistries.Trader.PERMISSION,"permission");
        AlliesNode node = this.getNode();
        //Block permissions as applicable
        Object value = node.getAllyPermissionValue(permission);
        return LCComputerHelper.getPermissionDisplay(permission,value,this.registryAccess());
    }

    public boolean setAllyPermissionLevel(IComputerAccess computer,IArguments args) throws LuaException {
        Permission<?> permission = LCArgumentHelper.parseValue(args,0,LCRegistries.Trader.PERMISSION,"permission");
        Object value = LCComputerHelper.parsePermissionArgument(permission,args,1,this.registryAccess());
        if(this.getPermission(computer,LCPermissions.EDIT_ALLY_PERMS))
            return this.getNode().setAllyPermission(permission,value,this.getFakePlayer(computer));
        return false;
    }

    @Override
    public void registerNodeMethods(LCPeripheralMethod.Registration registration) {
        registration.register(LCPeripheralMethod.builder("getAllies").simple(this::getAllies));
        registration.register(LCPeripheralMethod.builder("addAlly").withContext(this::addAlly));
        registration.register(LCPeripheralMethod.builder("removeAlly").withContext(this::removeAlly));
        registration.register(LCPeripheralMethod.builder("getAllyPermissions").simple(this::getAllyPermissions));
        registration.register(LCPeripheralMethod.builder("getAllyPermissionValue").withArgs(this::getAllyPermissionValue));
        registration.register(LCPeripheralMethod.builder("setAllyPermissionValue").withContext(this::setAllyPermissionLevel));
    }

}