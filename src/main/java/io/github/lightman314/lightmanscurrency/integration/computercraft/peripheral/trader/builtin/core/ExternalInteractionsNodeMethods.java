package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.core;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.ExternalInteractionsNode;
import io.github.lightman314.lightmanscurrency.api.world.data.DirectionalSettingsState;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCPermissions;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractTraderPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons.TraderNodeMethods;
import net.minecraft.core.Direction;

import java.util.ArrayList;
import java.util.List;

public class ExternalInteractionsNodeMethods extends TraderNodeMethods<ExternalInteractionsNode> {

    public ExternalInteractionsNodeMethods(AbstractTraderPeripheral peripheral) { super(peripheral,ExternalInteractionsNode.TYPE); }

    public boolean allowsInputs() throws LuaException { return this.getNode().allowInputs(); }
    public boolean allowsInputSide(IArguments args) throws LuaException { return this.getNode().allowInputSide(args.getEnum(0,Direction.class)); }
    public boolean setInputSide(IComputerAccess computer,IArguments args) throws LuaException {
        Direction side = args.getEnum(0,Direction.class);
        boolean newInputState = args.getBoolean(1);
        if(this.getPermission(computer,LCPermissions.EXTERNAL_ACCESS_SETTINGS)) {
            ExternalInteractionsNode node = this.getNode();
            if(node.allowInputSide(side) != newInputState && node.allowInputs()) {
                DirectionalSettingsState oldState = node.getSidedState(side);
                DirectionalSettingsState newState = DirectionalSettingsState.get(newInputState,oldState.allowsOutputs());
                return node.setSidedState(this.getFakePlayer(computer),side,newState);
            }
        }
        return false;
    }
    public LCLuaTable getInputSides() throws LuaException {
        ExternalInteractionsNode node = this.getNode();
        List<String> sides = new ArrayList<>();
        for(Direction side : Direction.values()) {
            if(node.allowInputSide(side))
                sides.add(side.toString());
        }
        return LCLuaTable.fromList(sides);
    }

    public boolean allowsOutputs() throws LuaException { return this.getNode().allowOutputs(); }
    public boolean allowsOutputSide(IArguments args) throws LuaException { return this.getNode().allowOutputSide(args.getEnum(0,Direction.class)); }
    public boolean setOutputSide(IComputerAccess computer,IArguments args) throws LuaException {
        Direction side = args.getEnum(0,Direction.class);
        boolean newOutputState = args.getBoolean(1);
        if(this.getPermission(computer,LCPermissions.EXTERNAL_ACCESS_SETTINGS)) {
            ExternalInteractionsNode node = this.getNode();
            if(node.allowOutputSide(side) != newOutputState && node.allowOutputs()) {
                DirectionalSettingsState oldState = node.getSidedState(side);
                DirectionalSettingsState newState = DirectionalSettingsState.get(oldState.allowsInputs(),newOutputState);
                return node.setSidedState(this.getFakePlayer(computer),side,newState);
            }
        }
        return false;
    }
    public LCLuaTable getOutputSides() throws LuaException {
        ExternalInteractionsNode node = this.getNode();
        List<String> sides = new ArrayList<>();
        for(Direction side : Direction.values()) {
            if(node.allowOutputSide(side))
                sides.add(side.toString());
        }
        return LCLuaTable.fromList(sides);
    }

    public String getSidedState(IArguments args) throws LuaException {
        Direction side = args.getEnum(0,Direction.class);
        return this.getNode().getSidedState(side).toString();
    }
    public boolean setSidedState(IComputerAccess computer,IArguments args) throws LuaException {
        Direction side = args.getEnum(0,Direction.class);
        DirectionalSettingsState newState = args.getEnum(1,DirectionalSettingsState.class);
        if(this.getPermission(computer,LCPermissions.EXTERNAL_ACCESS_SETTINGS))
            return this.getNode().setSidedState(this.getFakePlayer(computer),side,newState);
        return false;
    }

    @Override
    public void registerNodeMethods(LCPeripheralMethod.Registration registration) {
        registration.register(LCPeripheralMethod.builder("allowsInputs").simple(this::allowsInputs));
        registration.register(LCPeripheralMethod.builder("allowsInputSide").withArgs(this::allowsInputSide));
        registration.register(LCPeripheralMethod.builder("setInputSide").withContext(this::setInputSide));
        registration.register(LCPeripheralMethod.builder("getInputSides").simple(this::getInputSides));
        registration.register(LCPeripheralMethod.builder("allowsOutputs").simple(this::allowsOutputs));
        registration.register(LCPeripheralMethod.builder("allowsOutputSide").withArgs(this::allowsOutputSide));
        registration.register(LCPeripheralMethod.builder("setOutputSide").withContext(this::setOutputSide));
        registration.register(LCPeripheralMethod.builder("getOutputSides").simple(this::getOutputSides));
        registration.register(LCPeripheralMethod.builder("getSidedState").withArgs(this::getSidedState));
        registration.register(LCPeripheralMethod.builder("setSidedState").withContext(this::setSidedState));
    }

}