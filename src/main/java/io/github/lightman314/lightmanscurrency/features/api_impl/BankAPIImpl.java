package io.github.lightman314.lightmanscurrency.features.api_impl;

import io.github.lightman314.lightmanscurrency.api.bank_account.BankAPI;
import io.github.lightman314.lightmanscurrency.api.bank_account.BankAccount;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.bank_account.source.BankAccountSource;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.features.api_impl.data.PlayerBankDataCache;
import io.github.lightman314.lightmanscurrency.network.message.bank.SPacketSyncAdvancedBankData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.*;
import java.util.function.Consumer;

@EventBusSubscriber
public final class BankAPIImpl implements BankAPI {

    public static final BankAPIImpl INSTANCE = new BankAPIImpl();
    private Set<BankReference> changedAccounts = new HashSet<>();
    private BankAPIImpl() {}

    private final Set<BankAccountSource> sources = new HashSet<>();

    @Override
    public void registerBankAccountSource(BankAccountSource source) { this.sources.add(source); }

    @Override
    public List<BankAccount> getAllBankAccounts(ISidedContext context) {
        List<BankAccount> accounts = new ArrayList<>();
        this.sources.forEach(source -> accounts.addAll(source.collectAllBankAccounts(context)));
        return accounts;
    }

    @Override
    public List<BankReference> getAllBankReferences(ISidedContext context) {
        List<BankReference> accounts = new ArrayList<>();
        this.sources.forEach(source -> accounts.addAll(source.collectAllReferences(context)));
        return accounts;
    }

    @Override
    public BankReference getPlayersSelectedAccount(Player player) { return PlayerBankDataCache.TYPE.get(ISidedContext.wrap(player)).getSelectedAccount(player); }

    @Override
    public void setAccountsAdvancedDataChanged(BankReference account) { this.changedAccounts.add(account); }

    public void forEachSource(Consumer<BankAccountSource> action) { this.sources.forEach(action); }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    private static void serverTick(ServerTickEvent.Post event) {
        Set<BankReference> changed = INSTANCE.changedAccounts;
        INSTANCE.changedAccounts = new HashSet<>();
        PlayerList playerList = event.getServer().getPlayerList();
        for(BankReference reference : changed) {
            BankAccount account = reference.get();
            if(account != null) {
                FancyPacketMap data = account.getAndCleanAdvancedPacket();
                if(data.isEmpty())
                    continue;
                SPacketSyncAdvancedBankData packet = new SPacketSyncAdvancedBankData(reference,data);
                for(UUID player : account.getTrackingPlayers()) {
                    ServerPlayer sp = playerList.getPlayer(player);
                    if(sp != null)
                        packet.sendTo(sp);
                    else
                        account.forgetPlayer(player);
                }
            }
        }
    }

    @SubscribeEvent
    private static void onPlayerLeave(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        for(BankAccount account : INSTANCE.getAllBankAccounts(ISidedContext.LOGICAL_SERVER))
            account.forgetPlayer(player);
    }

}