package io.github.lightman314.lightmanscurrency.core.lightmanscurrency;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.LCRegistries;
import io.github.lightman314.lightmanscurrency.api.bank_account.notifications.*;
import io.github.lightman314.lightmanscurrency.api.notifications.NotificationType;
import io.github.lightman314.lightmanscurrency.api.taxes.notifications.*;
import io.github.lightman314.lightmanscurrency.api.trader.notifications.*;
import io.github.lightman314.lightmanscurrency.api.trader.notifications.settings.*;
import io.github.lightman314.lightmanscurrency.features.trader.item.notifications.ItemTradeNotification;
import io.github.lightman314.lightmanscurrency.features.trader.paygate.notifications.PaygateTradeNotification;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class LCNotificationTypes {
    private LCNotificationTypes() {}

    public static final DeferredRegister<NotificationType<?>> REGISTER = DeferredRegister.create(LCRegistries.Notifications.NOTIFICATION_TYPE,LCApi.MODID);

    static {
        register("out_of_stock",OutOfStockNotification.TYPE);
        register("bank_low_balance",LowBalanceNotification.TYPE);
        register("bank_interaction_player",BankInteractionNotification.ForPlayer.TYPE);
        register("bank_interaction_machine",BankInteractionNotification.ForMachine.TYPE);
        register("bank_interaction_server",BankInteractionNotification.ForServer.TYPE);
        register("bank_transfer_sent",BankTransferNotification.Sent.TYPE);
        register("bank_transfer_received",BankTransferNotification.Received.TYPE);
        register("bank_interest",BankInterestNotification.TYPE);
        register("taxes_paid",TaxesPaidNotification.TYPE);
        register("item_trade",ItemTradeNotification.TYPE);
        register("paygate_trade",PaygateTradeNotification.TYPE);
        register("setting_change_dumb",ChangeSettingNotification.Dumb.TYPE);
        register("setting_change_simple",ChangeSettingNotification.Simple.TYPE);
        register("setting_change_advanced",ChangeSettingNotification.Advanced.TYPE);
        register("add_ally",ChangeAllyNotification.AddAlly.TYPE);
        register("remove_ally",ChangeAllyNotification.RemoveAlly.TYPE);
        register("edit_ally_permissions",ChangeAllyPermissionNotification.TYPE);
        register("edit_machine_access",ChangeMachineAccessNotification.TYPE);
    }

    private static void register(String name,NotificationType<?> type) {
        REGISTER.register(name,() -> type);
    }

}
