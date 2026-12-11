package io.github.lightman314.lightmanscurrency.api.bank_account;

import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.bank_account.source.BankAccountSource;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public interface BankAPI {

    void registerBankAccountSource(BankAccountSource source);

    default List<BankAccount> getAllBankAccounts(boolean isClient) { return this.getAllBankAccounts(ISidedContext.known(isClient)); }
    List<BankAccount> getAllBankAccounts(ISidedContext context);
    default List<BankReference> getAllBankReferences(boolean isClient) { return this.getAllBankReferences(ISidedContext.known(isClient)); }
    List<BankReference> getAllBankReferences(ISidedContext context);

    BankReference getPlayersSelectedAccount(Player player);

    void setAccountsAdvancedDataChanged(BankReference account);

}