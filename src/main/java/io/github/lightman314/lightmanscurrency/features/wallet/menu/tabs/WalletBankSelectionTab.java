package io.github.lightman314.lightmanscurrency.features.wallet.menu.tabs;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCFancyPacketTypes;
import io.github.lightman314.lightmanscurrency.features.api_impl.data.PlayerBankDataCache;
import io.github.lightman314.lightmanscurrency.features.wallet.menu.WalletBankMenu;
import net.minecraft.resources.Identifier;

public class WalletBankSelectionTab extends WalletBankTab {

    public static final Identifier KEY = LCApi.id("account_selection");

    public WalletBankSelectionTab(WalletBankMenu menu) {
        super(menu);
    }

    @Override
    public Identifier getClientTabKey() { return KEY; }

    public void selectAccount(BankReference account) {
        if(account == null)
            return;
        if(this.isClient()) {
            this.send(FancyPacketMap.map()
                    .set("selectAccount",LCFancyPacketTypes.BANK_REFERENCE,account));
        }
        account.setSidedContext(this);
        if(account.allowedAccess(this.getPlayerReference()))
            PlayerBankDataCache.TYPE.get(this).setSelectedAccount(this.getPlayer(),account);
    }

    @Override
    public void handleMessage(FancyPacketMap message) {
        if(message.contains("selectAccount"))
            this.selectAccount(message.get("selectAccount",LCFancyPacketTypes.BANK_REFERENCE));
    }

    @Override
    public int getTabSortPriority() { return -10; }
}