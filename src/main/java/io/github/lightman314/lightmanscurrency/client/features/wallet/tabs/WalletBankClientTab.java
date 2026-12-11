package io.github.lightman314.lightmanscurrency.client.features.wallet.tabs;

import io.github.lightman314.lightmanscurrency.api.bank_account.BankAccount;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.client.gui.screen.menu.tabbed.ClientMenuTab;
import io.github.lightman314.lightmanscurrency.client.features.wallet.WalletBankScreen;
import io.github.lightman314.lightmanscurrency.features.wallet.menu.WalletBankMenu;
import io.github.lightman314.lightmanscurrency.features.wallet.menu.tabs.WalletBankTab;

import javax.annotation.Nullable;

public abstract class WalletBankClientTab<T extends WalletBankTab> extends ClientMenuTab<WalletBankMenu,T,WalletBankTab,WalletBankScreen> {

    protected WalletBankClientTab(T commonTab,WalletBankScreen screen) {
        super(commonTab,screen);
    }

    public boolean drawTitle() { return true; }

    @Nullable
    public BankAccount getBankAccount() { return this.getCommonTab().getAccount(); }
    public BankReference getSelectedAccount() { return this.getCommonTab().getSelectedAccount(); }

}
