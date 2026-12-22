package io.github.lightman314.lightmanscurrency.api.bank_account;

import java.util.*;
import java.util.function.Consumer;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Products;
import com.mojang.datafixers.util.Function6;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.bank_account.notifications.BankInterestNotification;
import io.github.lightman314.lightmanscurrency.api.bank_account.notifications.LowBalanceNotification;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.bank_account.resources.BankNotificationGenerator;
import io.github.lightman314.lightmanscurrency.api.bank_account.resources.InteractionNotificationWrapper;
import io.github.lightman314.lightmanscurrency.api.bank_account.salary.SalaryData;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.IRegistryAccess;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ITickerServer;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.helpers.tracking.SimpleTrackingSet;
import io.github.lightman314.lightmanscurrency.api.money.resource.MoneyResourceHandler;
import io.github.lightman314.lightmanscurrency.api.money.resource.SortableMoneyResourceHandler;
import io.github.lightman314.lightmanscurrency.api.money.resource.builtin.UnlimitedMoneyStorage;
import io.github.lightman314.lightmanscurrency.api.helpers.keys.DualKey;
import io.github.lightman314.lightmanscurrency.api.money.values.MoneyValue;
import io.github.lightman314.lightmanscurrency.api.notifications.Notification;
import io.github.lightman314.lightmanscurrency.api.notifications.NotificationStack;
import io.github.lightman314.lightmanscurrency.api.notifications.holder.NotificationConsumer;
import io.github.lightman314.lightmanscurrency.api.notifications.holder.NotificationHolder;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCFancyPacketTypes;
import io.github.lightman314.lightmanscurrency.network.message.bank.SPacketSyncAdvancedBankData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import javax.annotation.Nullable;
import javax.annotation.OverridingMethodsMustInvokeSuper;

public class BankAccount extends IRegistryAccess.WithHolder implements SortableMoneyResourceHandler.Deferred, ISidedContext.Mutable<BankAccount>, ITickerServer, NotificationConsumer.ForChat {

    public static final int SALARY_LIMIT = 100;

    public static final TextEntry GUI_BANK_ACCOUNT_NAME = TextEntry.gui(LCApi.MODID,"bank_account");
    public static final TextEntry TOOLTIP_MONEY_SOURCE_BANK = TextEntry.tooltip(LCApi.MODID,"money_source.bank");

    public static final Codec<BankAccount> CODEC = buildCodec(BankAccount::new);

    protected static <T extends BankAccount> Products.P6<RecordCodecBuilder.Mu<T>,UnlimitedMoneyStorage,NotificationHolder,String,Map<DualKey,MoneyValue>,Integer,List<SalaryData>> baseFields(RecordCodecBuilder.Instance<T> builder) {
        return builder.group(
                UnlimitedMoneyStorage.CODEC.fieldOf("money").forGetter(BankAccount::getMoneyStorage),
                NotificationHolder.CODEC.fieldOf("logs").forGetter(a -> a.notifications),
                Codec.STRING.fieldOf("ownerName").forGetter(BankAccount::getOwnersName),
                MoneyValue.SET_CODEC.fieldOf("notificationLevels").forGetter(BankAccount::getNotificationLevels),
                Codec.INT.fieldOf("atmCardCode").forGetter(BankAccount::getCardValidation),
                SalaryData.CODEC.listOf().fieldOf("salaries").forGetter(BankAccount::getSalaries)
        );
    }

    protected static <T extends BankAccount> Codec<T> buildCodec(Function6<UnlimitedMoneyStorage,NotificationHolder,String,Map<DualKey,MoneyValue>,Integer,List<SalaryData>,T> factory) { return RecordCodecBuilder.create(builder -> baseFields(builder).apply(builder,factory)); }

    private final SimpleTrackingSet tracking = new SimpleTrackingSet();
    public final long requestAdvancedData(BankReference reference,Player player) {
        if(this.isClient())
            return -1;
        UUID playerID = player.getUUID();
        boolean sendUpdate = this.tracking.changedSinceLastTracking(playerID);
        long key = this.tracking.requestTracking(playerID);
        if(sendUpdate)
            new SPacketSyncAdvancedBankData(reference,this.getInitialAdvancedPacket()).sendTo(player);
        LightmansCurrency.LogDebug(player.getName().getString() + " is now tracking the advanced data of " + this.getName().getString() + " with id " + key + " (update sent: " + sendUpdate + ")");
        return key;
    }
    public final void endAdvancedDataRequest(long key) {
        this.tracking.endTracking(key);
        LightmansCurrency.LogDebug("Cleared advanced data tracking for " + this.getName().getString() + " with id " + key);
    }
    public final void forgetPlayer(UUID player) { this.tracking.deletePlayer(player); }
    public final void forgetPlayer(Player player) { this.tracking.deletePlayer(player); }
    public final Set<UUID> getTrackingPlayers() { return this.tracking.getTrackingPlayers(); }

    @Nullable
    private FancyPacketMap.Mutable simpleChangedData = null;
    protected final void setSimpleChangedData(Consumer<FancyPacketMap.Mutable> dataWriter) {
        if(this.simpleChangedData == null)
            this.simpleChangedData = FancyPacketMap.map();
        dataWriter.accept(this.simpleChangedData);
        this.listener.onAccountChanged(false);
    }
    @Nullable
    private FancyPacketMap.Mutable advancedChangedData = null;
    protected final void setAdvancedDataChanged(Consumer<FancyPacketMap.Mutable> dataWriter)
    {
        if(this.advancedChangedData == null)
            this.advancedChangedData = FancyPacketMap.map();
        dataWriter.accept(this.advancedChangedData);
        this.listener.onAccountChanged(true);
        this.tracking.setChanged();
    }

    public void setSalaryChanged(SalaryData salary,Consumer<FancyPacketMap.Mutable> dataWriter) {
        int index = this.salaryData.indexOf(salary);
        if(index >= 0)
            this.setAdvancedDataChanged(builder -> builder.modifyMap("salary_" + index,dataWriter));
    }

    public FancyPacketMap getAndCleanSimplePacket() {
        if(this.simpleChangedData == null)
            return FancyPacketMap.EMPTY;
        FancyPacketMap.Mutable result = this.simpleChangedData;
        this.simpleChangedData = null;
        return result.immutable();
    }

    public FancyPacketMap getAndCleanAdvancedPacket()
    {
        if(this.advancedChangedData == null)
            return FancyPacketMap.EMPTY;
        FancyPacketMap.Mutable result = this.advancedChangedData;
        this.advancedChangedData = null;
        return result.immutable();
    }

    @OverridingMethodsMustInvokeSuper
    public FancyPacketMap getInitialSimplePacket() {
        //All most people need to know is the accounts balance
        return FancyPacketMap.map()
                .setString("name",this.ownerName)
                .setList("money",LCFancyPacketTypes.MONEY,this.storage.getAllResources())
                .setInt("cardValidation",this.cardValidation);
    }

    @OverridingMethodsMustInvokeSuper
    public FancyPacketMap getInitialAdvancedPacket() {
        return FancyPacketMap.map().setList("setSalaries",LCFancyPacketTypes.BANK_SALARY,this.salaryData)
                .setList("notificationLevels",LCFancyPacketTypes.MONEY,List.copyOf(this.notificationLevels.values()))
                .setList("notifications",LCFancyPacketTypes.NOTIFICATION_STACK,this.notifications.getNotifications());
    }

    private ISidedContext context = ISidedContext.LOGICAL_CLIENT;
    @Override
    public boolean isClient() { return this.context.isClient(); }

    @Override
    public BankAccount setSidedContext(ISidedContext context) {
        this.context = context;
        return this;
    }

    private BankAccountListener listener;
    public void setListener(BankAccountListener listener) { this.listener = listener; }

    private final Map<DualKey,NotificationSnapshot> notificationListeners = new HashMap<>();

    private final UnlimitedMoneyStorage storage = new UnlimitedMoneyStorage().withListener(this::onMoneyChanged);

    public UnlimitedMoneyStorage getMoneyStorage() { return this.storage; }

    private void onMoneyChanged() {
        this.setSimpleChangedData(p -> p.setList("money",LCFancyPacketTypes.MONEY,this.storage.getAllResources()));
    }

    public void checkForOnlinePlayers() {
        //TODO
    }

    public List<SalaryData> salaryData = new ArrayList<>();
    public List<SalaryData> getSalaries() { return Collections.unmodifiableList(this.salaryData); }
    public SalaryData createNewSalary() {
        if(this.salaryData.size() >= SALARY_LIMIT)
            return null;
        SalaryData newSalary = new SalaryData().init(this,this.salaryData::indexOf);
        this.salaryData.add(newSalary);
        this.setAdvancedDataChanged(builder -> {
            if(builder.contains("setSalaries"))
                builder.setList("setSalaries",LCFancyPacketTypes.BANK_SALARY,this.salaryData);
            else
                builder.setInt("addSalary",builder.getInt("addSalary") + 1);
        });
        return newSalary;
    }

    public void deleteSalary(SalaryData salary) {
        if(this.salaryData.contains(salary))
        {
            int index = this.salaryData.indexOf(salary);
            this.salaryData.remove(salary);
            this.setAdvancedDataChanged(builder -> builder
                    .remove("addSalary")
                    .setList("setSalaries",LCFancyPacketTypes.BANK_SALARY,this.salaryData));
        }
    }

    int cardValidation;
    public int getCardValidation() { return this.cardValidation; }
    public boolean isCardValid(int validationLevel) { return validationLevel == this.cardValidation; }
    public void resetCards() {
        this.cardValidation++;
        this.setSimpleChangedData(builder -> builder.setInt("cardValidation",this.cardValidation));
    }

    @Override
    public MoneyResourceHandler getMoneyResourceHandler() { return this.storage; }

    public SortableMoneyResourceHandler notifyingHandler(BankNotificationGenerator generator) { return new InteractionNotificationWrapper(generator,this); }

    private final Map<DualKey,MoneyValue> notificationLevels = new HashMap<>();

    public Map<DualKey,MoneyValue> getNotificationLevels() { return ImmutableMap.copyOf(this.notificationLevels); }

    public MoneyValue getNotificationLevelFor(DualKey type) { return this.notificationLevels.getOrDefault(type, MoneyValue.empty()); }

    public void setNotificationLevel(DualKey type, MoneyValue value) {
        if(value.isEmpty())
            this.notificationLevels.remove(type);
        else
            this.notificationLevels.put(type, value);
        this.setAdvancedDataChanged(builder -> builder.setList("notificationLevels",LCFancyPacketTypes.MONEY,new ArrayList<>(this.notificationLevels.values())));
    }

    private Consumer<Notification> notificationSender;
    public void setNotificationConsumer(Consumer<Notification> notificationSender) { this.notificationSender = notificationSender; }

    public void pushLocalNotification(Notification notification) {
        this.notifications.postNotification(notification);
        this.setAdvancedDataChanged(builder -> builder.addToList("addNotification",LCFancyPacketTypes.NOTIFICATION,notification));
    }
    public void postNotification(Notification notification,boolean notifyPlayers) {
        this.pushLocalNotification(notification);
        if(notifyPlayers && this.notificationSender != null)
            this.notificationSender.accept(notification);
    }

    public static Consumer<Notification> generateNotificationAcceptor(UUID playerID) {
        return (notification) -> LCApi.getNotificationAPI().pushPlayerNotification(playerID,notification);
    }

    protected final NotificationHolder notifications = new NotificationHolder().setSidedContext(this);

    public List<NotificationStack> getNotifications() { return this.notifications.getNotifications(); }

    private String ownerName;
    public String getOwnersName() { return this.ownerName; }
    public void updateOwnersName(String ownerName) { this.ownerName = ownerName; }
    public Component getName() { return GUI_BANK_ACCOUNT_NAME.get(this.ownerName); }
    public Component getOwnerName() { return Component.literal(this.ownerName); }

    public void depositMoney(MoneyValue depositAmount,@Nullable TransactionContext transaction) {
        try(Transaction tx = Transaction.open(transaction)) {
            this.storage.insert(depositAmount,tx);
            tx.commit();
        }
    }

    public MoneyValue withdrawMoney(MoneyValue amount,@Nullable TransactionContext transaction) {
        try(Transaction tx = Transaction.open(transaction)) {
            DualKey type = amount.getKey();
            //Cache the previously stored amount
            long oldValue = this.storage.getResource(type).getInternalValue();
            MoneyValue result = this.storage.extract(amount,tx);
            //Cannot withdraw if none is in storage
            if(result.isEmpty())
                return MoneyValue.empty();
            tx.commit();
            //Check if this interaction triggered a low-balance notification
            MoneyValue notificationLevel = this.getNotificationLevelFor(type);
            long notificationValue = notificationLevel.getInternalValue();
            if(oldValue >= notificationValue && this.storage.getResource(type).getInternalValue() < notificationValue) {
                //Attach a low-balance notification snapshot listener for this entry
                if(!this.notificationListeners.containsKey(result.getKey())) {
                    NotificationSnapshot snapshot = new NotificationSnapshot(result.getKey(),notificationLevel);
                    this.notificationListeners.put(snapshot.key,snapshot);
                    snapshot.updateSnapshots(transaction);
                }
            }
            return result;
        }
    }

    @Override
    public MoneyValue extract(MoneyValue value,TransactionContext transaction) {
        return this.withdrawMoney(value,transaction);
    }

    public BankAccount() {
        this(new UnlimitedMoneyStorage(),new NotificationHolder(),"Unknown",new HashMap<>(),0,new ArrayList<>());
    }

    protected BankAccount(UnlimitedMoneyStorage storage,NotificationHolder logger,String ownerName,Map<DualKey,MoneyValue> notificationLevels,int cardValidation,List<SalaryData> salaries)
    {
        this.storage.copyFrom(storage);
        this.notifications.loadFrom(logger.getNotifications());
        this.ownerName = ownerName;
        this.notificationLevels.putAll(notificationLevels);
        this.cardValidation = cardValidation;
        this.salaryData.addAll(salaries);
        SalaryData.init(this.salaryData,this);
    }

    public void copyFrom(BankAccount other)
    {
        this.storage.copyFrom(other.storage);
        this.notifications.loadFrom(other.getNotifications());
        this.ownerName = other.ownerName;
        this.notificationLevels.clear();
        this.notificationLevels.putAll(other.notificationLevels);
        this.cardValidation = other.cardValidation;
        this.salaryData.clear();
        this.salaryData.addAll(other.salaryData);
        SalaryData.init(this.salaryData,this);
    }

    public final void handlePacket(FancyPacketMap data)
    {
        //Handle Money Storage Sync
        if(data.contains("money"))
            this.storage.copyFrom(data.getList("money",LCFancyPacketTypes.MONEY));
        if(data.contains("name"))
            this.ownerName = data.getString("name");
        //Handle "Add Salary" methods
        int addCount = data.getInt("addSalary");
        for(int i = 0; i < addCount; ++i)
            this.createNewSalary();
        //Handle "Remove Salary" arguments
        if(data.contains("setSalaries"))
        {
            this.salaryData.clear();
            this.salaryData.addAll(data.getList("setSalaries",LCFancyPacketTypes.BANK_SALARY));
            SalaryData.init(this.salaryData,this);
        }
        for(int i = 0; i < this.salaryData.size(); ++i)
        {
            String key = "salary_" + i;
            if(data.contains(key))
                this.salaryData.get(i).handlePacket(data.getMap(key));
        }
        if(data.contains("cardValidation"))
            this.cardValidation = data.getInt("cardValidation");
        if(data.contains("notificationLevels"))
        {
            this.notificationLevels.clear();
            for(MoneyValue value : data.getList("notificationLevels",LCFancyPacketTypes.MONEY))
                this.notificationLevels.put(value.getKey(),value);
        }
        if(data.contains("notifications"))
            this.notifications.loadFrom(data.getList("notifications",LCFancyPacketTypes.NOTIFICATION_STACK));
        if(data.contains("addNotification"))
            data.getList("addNotification",LCFancyPacketTypes.NOTIFICATION).forEach(this.notifications::addClientNotification);
    }

    @Override
    public Component getMoneyCategoryTitle() { return TOOLTIP_MONEY_SOURCE_BANK.get(); }

    public final void applyInterest(double interestMultiplier, Map<DualKey,MoneyValue> limits, List<String> blacklist, boolean forceInterest, boolean notifyPlayers) {
        for(MoneyValue value : this.storage.getAllResources())
        {
            //Don't calculate interest if the value has decided to opt out
            if(!value.allowInterest() || isBlacklisted(blacklist,value))
                continue;
            MoneyValue interest = value.multiplyValue(interestMultiplier);
            if(interest.isEmpty() && forceInterest)
                interest = value.getSmallestValue();
            if(!interest.isEmpty())
            {
                //Check for limits
                if(limits.containsKey(value.getKey())) {
                    MoneyValue limit = limits.get(value.getKey());
                    if(interest.containsValue(limit))
                        interest = limit;
                }
                if(!interest.isEmpty())
                {
                    this.depositMoney(interest,null);
                    this.postNotification(new BankInterestNotification(this.getName(),interest), notifyPlayers);
                }
            }
        }
    }

    @Override
    public void serverTick() {
        //Tick the salaries
        for(SalaryData salary : new ArrayList<>(this.salaryData))
            salary.tick();
    }

    //public Map<String,CustomTarget> extraSalaryTargets() { return Map.of(); }

    //@Nullable
    //public StatTracker getStatTracker() { return null; }

    private static boolean isBlacklisted(List<String> blacklist, MoneyValue value)
    {
        DualKey id = value.getKey();
        return blacklist.stream().anyMatch(entry -> {
            if(entry.endsWith("*"))
                return id.toString().startsWith(entry.substring(0, entry.length() - 1));
            return entry.equals(id.toString());
        });
    }

    private class NotificationSnapshot extends SnapshotJournal<Void> {

        private final DualKey key;
        private final MoneyValue notificationLevel;
        private NotificationSnapshot(DualKey key,MoneyValue notificationLevel) { this.key = key; this.notificationLevel = notificationLevel; }

        @Override
        protected Void createSnapshot() { return null; }
        @Override
        protected void revertToSnapshot(Void snapshot) { }
        @Override
        protected void onRootCommit(Void originalState) {
            BankAccount account = BankAccount.this;
            //Perform the balance check again to ensure that the balance is still too low
            if(account.storage.getResource(this.key).getInternalValue() < this.notificationLevel.getInternalValue())
                account.postNotification(new LowBalanceNotification(account.getName(),this.notificationLevel));
        }
    }

    public interface BankAccountListener {
        void onAccountChanged(boolean advancedData);
    }

}