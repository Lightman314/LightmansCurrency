package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.misc;

import com.google.common.base.Predicates;
import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IPeripheral;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.bank_account.BankAccount;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCArgumentHelper;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import net.minecraft.core.HolderLookup;

import javax.annotation.Nullable;
import java.util.function.Predicate;

public class ATMPeripheral extends LCPeripheral {

    public ATMPeripheral(HolderLookup.Provider registryAccess) {
        this.setRegistryAccess(registryAccess);
    }

    @Override
    public String getType() { return "lc_atm"; }

    @Override
    public boolean equals(@Nullable IPeripheral peripheral) { return peripheral instanceof ATMPeripheral; }

    public LCLuaTable getBankAccount(IArguments args) throws LuaException {
        BankReference br = LCArgumentHelper.parseCustom(args,0,BankReference.CODEC,"account",this.registryAccess());
        BankAccount account = br.get();
        if(account == null)
            throw new LuaException("Bank account for that key could not be found!");
        return this.getBankAccountData(br,account);
    }

    public LCLuaTable searchBankAccounts(IArguments args) throws LuaException {
        String searchText = args.getString(0).toLowerCase();
        return this.getMultiAccountData(account -> account.getName().getString().toLowerCase().contains(searchText));
    }

    public LCLuaTable getAllBankAccounts() throws LuaException { return this.getMultiAccountData(Predicates.alwaysTrue()); }

    private LCLuaTable getMultiAccountData(Predicate<BankAccount> filter) throws LuaException {
        LCLuaTable table = new LCLuaTable();
        for(BankReference br : LCApi.getBankAPI().getAllBankReferences(this)) {
            BankAccount account = br.get();
            if(account != null && filter.test(account))
                table.add(this.getBankAccountData(br,account));
        }
        return table;
    }

    private LCLuaTable getBankAccountData(BankReference br,BankAccount account) throws LuaException{
        LCLuaTable table = new LCLuaTable();
        table.put("key",LCLuaTable.fromValue(br,BankReference.CODEC,this.registryAccess()));
        table.put("name",account.getName().getString());
        table.put("balance",LCLuaTable.fromMoney(account,this.registryAccess()));
        return table;
    }

    @Override
    protected void registerMethods(LCPeripheralMethod.Registration registration) {
        registration.register(LCPeripheralMethod.builder("getBankAccount").withArgs(this::getBankAccount));
        registration.register(LCPeripheralMethod.builder("searchBankAccounts").withArgs(this::searchBankAccounts));
        registration.register(LCPeripheralMethod.builder("getAllBankAccounts").simple(this::getAllBankAccounts));
    }


}
