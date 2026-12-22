package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.core;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.DisplayNode;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.IDisplayNode;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCPermissions;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCArgumentHelper;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons.TraderNodeMethods;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractTraderPeripheral;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.PlainTextContents;

public class DisplayNodeMethods extends TraderNodeMethods<DisplayNode> {

    public DisplayNodeMethods(AbstractTraderPeripheral peripheral) { super(peripheral,DisplayNode.TYPE); }

    public boolean setName(IComputerAccess computer, IArguments args) throws LuaException {
        Component newName = LCArgumentHelper.parseText(args,0,this.registryAccess());
        if(this.getPermission(computer,LCPermissions.EDIT_DISPLAY)) {
            DisplayNode node = this.getNode();
            if(newName.getContents() instanceof PlainTextContents.LiteralContents contents && contents.text().length() > DisplayNode.MAX_NAME_LENGTH)
                newName = Component.literal(contents.text().substring(0,DisplayNode.MAX_NAME_LENGTH));
            return node.setCustomName(this.getFakePlayer(computer),newName);
        }
        return false;
    }

    public Object getIcon() throws LuaException {
        IconData icon = IDisplayNode.getTraderIcon(this.getTrader());
        return LCLuaTable.fromCustom(icon,IconData.CODEC,this.registryAccess());
    }

    public boolean setIcon(IComputerAccess computer,IArguments args) throws LuaException {
        IconData icon = LCArgumentHelper.parseCustom(args,0,IconData.CODEC,"icon",this.registryAccess());
        if(this.getPermission(computer,LCPermissions.EDIT_DISPLAY)) {
            DisplayNode node = this.getNode();
            if(icon.isEmpty())
                return false;
            return node.setCustomIcon(this.getFakePlayer(computer),icon);
        }
        return false;
    }

    public boolean showsSearchBox() throws LuaException { return this.getNode().alwaysShowSearchBox(); }
    public boolean setShowsSearchBox(IComputerAccess computer,IArguments args) throws LuaException {
        boolean newState = args.getBoolean(0);
        if(this.getPermission(computer,LCPermissions.EDIT_DISPLAY))
            return this.getNode().setAlwaysShowSearchBox(this.getFakePlayer(computer),newState);
        return false;
    }

    @Override
    public void registerNodeMethods(LCPeripheralMethod.Registration registration) {
        registration.register(LCPeripheralMethod.builder("setName").withContext(this::setName));
        registration.register(LCPeripheralMethod.builder("getIcon").simple(this::getIcon));
        registration.register(LCPeripheralMethod.builder("setIcon").withContext(this::setIcon));
        registration.register(LCPeripheralMethod.builder("showsSearchBox").simple(this::showsSearchBox));
        registration.register(LCPeripheralMethod.builder("setShowsSearchBox").withContext(this::setShowsSearchBox));
    }

}
