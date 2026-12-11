package io.github.lightman314.lightmanscurrency.features.wallet.menu.tabs;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.money.resource.MoneyResourceHandler;
import io.github.lightman314.lightmanscurrency.api.money.values.MoneyValue;
import io.github.lightman314.lightmanscurrency.features.atm.tabs.AccountInteractionTab;
import io.github.lightman314.lightmanscurrency.features.wallet.menu.WalletBankMenu;
import net.minecraft.resources.Identifier;

public class WalletBankInteractionTab extends WalletBankTab {

    public static final Identifier KEY = LCApi.id("bank_interaction");

    public WalletBankInteractionTab(WalletBankMenu menu) { super(menu); }

    @Override
    public Identifier getClientTabKey() { return KEY; }

    public MoneyResourceHandler getWalletMoney() { return this.getMenu().getWalletStorage().getMoneyResourceHandler(this.getPlayer()); }

    public void depositMoney(MoneyValue amount) {
        if(amount.isEmpty())
            return;
        if(this.isClient()) {
            this.send(FancyPacketMap.map().setMoney("depositMoney",amount));
            return;
        }
        AccountInteractionTab.depositMoney(this.getAccount(),amount,this.getWalletMoney(),this.getPlayerReference());
    }

    public void withdrawMoney(MoneyValue amount) {
        if(this.isClient()) {
            this.send(FancyPacketMap.map().setMoney("withdrawMoney",amount));
            return;
        }
        AccountInteractionTab.withdrawMoney(this.getAccount(),amount,this.getWalletMoney(),this.getPlayerReference());
    }

    @Override
    public void handleMessage(FancyPacketMap message) {
        if(message.contains("depositMoney"))
            this.depositMoney(message.getMoney("depositMoney"));
        if(message.contains("withdrawMoney"))
            this.withdrawMoney(message.getMoney("withdrawMoney"));
    }

    @Override
    public int getTabSortPriority() { return 0; }

}