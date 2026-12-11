package io.github.lightman314.lightmanscurrency.features.teams.bank;

import com.mojang.serialization.Codec;
import io.github.lightman314.lightmanscurrency.api.bank_account.BankAccount;
import io.github.lightman314.lightmanscurrency.api.bank_account.salary.SalaryData;
import io.github.lightman314.lightmanscurrency.api.helpers.keys.DualKey;
import io.github.lightman314.lightmanscurrency.api.money.resource.builtin.UnlimitedMoneyStorage;
import io.github.lightman314.lightmanscurrency.api.money.values.MoneyValue;
import io.github.lightman314.lightmanscurrency.api.notifications.holder.NotificationHolder;

import java.util.List;
import java.util.Map;

public class TeamBankAccount extends BankAccount {

    public static final Codec<TeamBankAccount> CODEC = BankAccount.buildCodec(TeamBankAccount::new);

    public TeamBankAccount() { super(); }
    protected TeamBankAccount(UnlimitedMoneyStorage storage,NotificationHolder logger,String ownerName,Map<DualKey,MoneyValue> notificationLevels,int cardValidation,List<SalaryData> salaries) {
        super(storage,logger,ownerName,notificationLevels,cardValidation,salaries);
    }

}