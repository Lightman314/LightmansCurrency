package io.github.lightman314.lightmanscurrency.features.wallet.menu.tabs;

import io.github.lightman314.lightmanscurrency.api.bank_account.BankAccount;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.world.menu.tabbed.ISortedTab;
import io.github.lightman314.lightmanscurrency.api.world.menu.tabbed.MenuTab;
import io.github.lightman314.lightmanscurrency.features.wallet.menu.WalletBankMenu;
import org.jspecify.annotations.Nullable;

public abstract class WalletBankTab extends MenuTab<WalletBankMenu> implements ISortedTab {
    public WalletBankTab(WalletBankMenu menu) { super(menu); }

    @Nullable
    public BankAccount getAccount() { return this.getSelectedAccount().get(); }
    public BankReference getSelectedAccount() { return this.getMenu().getSelectedAccount(); }

}