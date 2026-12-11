package io.github.lightman314.lightmanscurrency.features.atm.tabs;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.bank_account.BankAccount;
import io.github.lightman314.lightmanscurrency.api.bank_account.notifications.BankInteractionNotification;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.money.resource.MoneyResourceHandler;
import io.github.lightman314.lightmanscurrency.api.money.values.MoneyValue;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.features.atm.ATMMenu;
import io.github.lightman314.lightmanscurrency.features.atm.ATMTab;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import javax.annotation.Nullable;
import java.util.List;

public class AccountInteractionTab extends ATMTab {

    public static final Identifier CLIENT_KEY = LCApi.id("account_interaction");

    public static final TextEntry TOOLTIP = TextEntry.tooltip(LCApi.MODID,"atm.interact");
    public static final TextEntry GUI_NO_SELECTED_ACCOUNT = TextEntry.button(LCApi.MODID,"atm.interaction.no_selection");
    public static final TextEntry BUTTON_DEPOSIT = TextEntry.button(LCApi.MODID,"atm.interaction.deposit");
    public static final TextEntry BUTTON_WITHDRAW = TextEntry.button(LCApi.MODID,"atm.interaction.withdraw");

    public AccountInteractionTab(ATMMenu menu) { super(menu); }

    @Override
    public boolean usesMoneySlots() { return true; }

    @Override
    public Identifier getClientTabKey() { return CLIENT_KEY; }

    public boolean hasMoneyInSlots() { return !this.getMoneyResource().isEmpty(); }

    public void depositMoney(MoneyValue amount) {
        if(this.isClient()) {
            this.send(FancyPacketMap.map().setMoney("depositMoney",amount));
            return;
        }
        MoneyResourceHandler depositResources;
        if(amount.isEmpty())
            depositResources = this.getMoneyResource();
        else
            depositResources = this.getMoneyAndPlayerResources();
        depositMoney(this.getAccount(),amount,depositResources,this.getPlayerReference());
    }

    public static void depositMoney(@Nullable BankAccount account, MoneyValue amount, MoneyResourceHandler resources, PlayerReference player) {
        if(account == null)
            return;
        //Collect the data on what we should attempt to deposit, and what money we have available
        List<MoneyValue> toDeposit;
        //If no deposit amount defined, deposit all money currently contained within
        if(amount.isEmpty())
            toDeposit = resources.getAllResources();
        else
            toDeposit = List.of(amount);
        for(MoneyValue deposit : toDeposit) {
            try(Transaction transaction = Transaction.openRoot()) {
                MoneyValue taken = resources.extract(deposit,transaction);
                if(!taken.isEmpty()) {
                    MoneyValue given = account.insert(taken,transaction);
                    if(given.equals(taken)) {
                        //Commit the transaction
                        transaction.commit();
                        //Log the interaction
                        account.pushLocalNotification(BankInteractionNotification.forPlayer(account.getName(),true,taken,player));
                    }
                }
            }
        }
    }

    public void withdrawMoney(MoneyValue amount) {
        if(this.isClient()) {
            this.send(FancyPacketMap.map().setMoney("withdrawMoney",amount));
            return;
        }
        withdrawMoney(this.getAccount(),amount,this.getMoneyAndPlayerResources(),this.getPlayerReference());
    }

    public static void withdrawMoney(@Nullable BankAccount account,MoneyValue amount,MoneyResourceHandler resources,PlayerReference player) {
        if(account == null || amount.isEmpty())
            return;
        try(Transaction transaction = Transaction.openRoot()) {
            MoneyValue taken = account.withdrawMoney(amount,transaction);
            if(!taken.isEmpty()) {
                MoneyValue given = resources.insert(taken,transaction);
                if(given.equals(taken)) {
                    //Commit the transaction
                    transaction.commit();
                    //Log the interaction
                    account.pushLocalNotification(BankInteractionNotification.forPlayer(account.getName(),false,taken,player));
                }
            }
        }
    }

    @Override
    public void handleMessage(FancyPacketMap message) {
        if(message.contains("depositMoney"))
            this.depositMoney(message.getMoney("depositMoney"));
        if(message.contains("withdrawMoney"))
            this.withdrawMoney(message.getMoney("withdrawMoney"));

    }
}
