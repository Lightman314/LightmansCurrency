package io.github.lightman314.lightmanscurrency.api.bank_account.resources;

import io.github.lightman314.lightmanscurrency.api.bank_account.BankAccount;
import io.github.lightman314.lightmanscurrency.api.bank_account.notifications.BankInteractionNotification;
import io.github.lightman314.lightmanscurrency.api.money.values.MoneyValue;
import io.github.lightman314.lightmanscurrency.api.notifications.Notification;
import net.minecraft.network.chat.Component;

import javax.annotation.Nullable;
import java.util.function.Supplier;

public interface BankNotificationGenerator {

    @Nullable
    Notification createAccountInteractionNotification(BankAccount account,boolean deposit,MoneyValue amount);

    BankNotificationGenerator FOR_SERVER = (account, deposit, amount) -> BankInteractionNotification.forServer(account.getName(),deposit,amount);

    static BankNotificationGenerator forMachine(Component machineName) { return forMachine(() -> machineName); }
    static BankNotificationGenerator forMachine(Supplier<Component> machineName) {
        return (account,deposit, amount) -> BankInteractionNotification.forMachine(account.getName(),deposit,amount,machineName.get());
    }

}
