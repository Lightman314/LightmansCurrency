package io.github.lightman314.lightmanscurrency.api.bank_account.resources;

import io.github.lightman314.lightmanscurrency.api.bank_account.BankAccount;
import io.github.lightman314.lightmanscurrency.api.helpers.keys.DualKey;
import io.github.lightman314.lightmanscurrency.api.money.resource.SortableMoneyResourceHandler;
import io.github.lightman314.lightmanscurrency.api.money.values.MoneyValue;
import io.github.lightman314.lightmanscurrency.api.notifications.Notification;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.List;

public class InteractionNotificationWrapper implements SortableMoneyResourceHandler {

    private final BankNotificationGenerator generator;
    private final BankAccount account;

    public InteractionNotificationWrapper(BankNotificationGenerator generator,BankAccount account) {
        this.generator = generator;
        this.account = account;
    }

    @Override
    public Component getMoneyCategoryTitle() { return this.account.getMoneyCategoryTitle(); }

    @Override
    public List<MoneyValue> getAllResources() { return this.account.getAllResources(); }

    @Override
    public MoneyValue getResource(DualKey key) {
        return this.account.getResource(key);
    }

    @Override
    public MoneyValue insert(MoneyValue value, TransactionContext transaction) {
        MoneyValue inserted = this.account.insert(value,transaction);
        if(!inserted.isEmpty()) {
            //Create the journal, let the snapshot save as empty
            InteractionJournal journal = new InteractionJournal(true);
            journal.updateSnapshots(transaction);
            journal.amount = inserted;
        }
        return inserted;
    }

    @Override
    public MoneyValue extract(MoneyValue value,TransactionContext transaction) {
        MoneyValue extracted = this.account.extract(value,transaction);
        if(!extracted.isEmpty()) {
            //Create the journal, let the snapshot save as empty
            InteractionJournal journal = new InteractionJournal(false);
            journal.updateSnapshots(transaction);
            journal.amount = extracted;
        }
        return extracted;
    }

    private class InteractionJournal extends SnapshotJournal<MoneyValue> {

        private final boolean deposit;
        private MoneyValue amount = MoneyValue.empty();
        public InteractionJournal(boolean deposit) { this.deposit = deposit; }

        @Override
        protected MoneyValue createSnapshot() { return this.amount; }

        @Override
        protected void revertToSnapshot(MoneyValue snapshot) { this.amount = snapshot; }

        protected BankNotificationGenerator getGenerator() { return InteractionNotificationWrapper.this.generator; }
        protected BankAccount getAccount() { return InteractionNotificationWrapper.this.account; }

        @Override
        protected void onRootCommit(MoneyValue originalState) {
            if(this.amount.isEmpty())
                return;
            BankAccount account = this.getAccount();
            Notification notification = this.getGenerator().createAccountInteractionNotification(this.getAccount(),this.deposit,this.amount);
            if(notification != null)
                account.postNotification(notification,false);
        }

    }

}