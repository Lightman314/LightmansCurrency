package io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces;

import io.github.lightman314.lightmanscurrency.api.bank_account.BankAccount;

public interface IBankListener {

    void afterBankLink(BankAccount account);

}
