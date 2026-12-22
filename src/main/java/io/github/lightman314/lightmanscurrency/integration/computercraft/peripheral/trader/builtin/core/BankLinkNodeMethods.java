package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.core;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.BankLinkingNode;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCPermissions;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractTraderPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons.TraderNodeMethods;

import javax.annotation.Nullable;

public class BankLinkNodeMethods extends TraderNodeMethods<BankLinkingNode> {

    public BankLinkNodeMethods(AbstractTraderPeripheral peripheral) {
        super(peripheral,BankLinkingNode.TYPE);
    }

    public boolean hasBankAccount() throws LuaException { return this.getNode().hasBankAccount(); }

    @Nullable
    public Object getLinkedAccount() throws LuaException {
        BankReference br = this.getNode().getBankReference();
        return br == null ? null : LCLuaTable.fromCustom(br,BankReference.CODEC,this.registryAccess());
    }

    public boolean setLinkedToBankAccount(IComputerAccess computer,IArguments args) throws LuaException {
        boolean newState = args.getBoolean(0);
        if(this.getPermission(computer,LCPermissions.EDIT_SETTINGS))
            return this.getNode().setLinkedToBank(this.getFakePlayer(computer),newState);
        return false;
    }

    @Override
    public void registerNodeMethods(LCPeripheralMethod.Registration registration) {
        registration.register(LCPeripheralMethod.builder("hasBankAccount").simple(this::hasBankAccount));
        registration.register(LCPeripheralMethod.builder("getLinkedAccount").simple(this::getLinkedAccount));
        registration.register(LCPeripheralMethod.builder("setLinkedToBankAccount").withContext(this::setLinkedToBankAccount));
    }

}