package io.github.lightman314.lightmanscurrency.features;

import io.github.lightman314.lightmanscurrency.LCConfig;
import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.LCCapabilities;
import io.github.lightman314.lightmanscurrency.api.LCRegistries;
import io.github.lightman314.lightmanscurrency.api.bank_account.BankAccount;
import io.github.lightman314.lightmanscurrency.api.coins.data.ChainData;
import io.github.lightman314.lightmanscurrency.api.helpers.time.TimeHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ITickerClient;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ITickerCommon;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ITickerServer;
import io.github.lightman314.lightmanscurrency.api.helpers.keys.DualKey;
import io.github.lightman314.lightmanscurrency.api.money.values.MoneyValue;
import io.github.lightman314.lightmanscurrency.features.tickets.TicketTradeResources;
import io.github.lightman314.lightmanscurrency.api.trader.event.TraderEvent;
import io.github.lightman314.lightmanscurrency.api.trader.world.block.TraderBlock;
import io.github.lightman314.lightmanscurrency.api.world.block.interfaces.IProtectedBlock;
import io.github.lightman314.lightmanscurrency.core.LCBlockEntities;
import io.github.lightman314.lightmanscurrency.core.LCDataComponents;
import io.github.lightman314.lightmanscurrency.core.LCRecipeTypes;
import io.github.lightman314.lightmanscurrency.core.neoforge.LCDataAttachments;
import io.github.lightman314.lightmanscurrency.features.api_impl.data.PlayerBankDataCache;
import io.github.lightman314.lightmanscurrency.features.enchantments.CoinMagnetEnchantmentHelper;
import io.github.lightman314.lightmanscurrency.features.enchantments.MoneyMendingEnchantmentHelper;
import io.github.lightman314.lightmanscurrency.features.trader.item_common.ItemStorageNode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.TooltipProvider;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.tooltip.TooltipAppender;
import net.neoforged.neoforge.common.tooltip.TooltipLocation;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterTooltipAppendersEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

@EventBusSubscriber
public final class CommonEventListeners {

    private CommonEventListeners() {}

    private static int ticker = 0;

    @SubscribeEvent
    private static void addRegistries(NewRegistryEvent event)
    {
        event.register(LCRegistries.Money.VALUE_TYPE);
        event.register(LCRegistries.Money.VALUE_SOURCE);
        event.register(LCRegistries.Money.VALUE_HELPER);
        event.register(LCRegistries.Coins.VALUE_DISPLAY_SERIALIZER);
        event.register(LCRegistries.Coins.ATM_ICON_TYPE);
        event.register(LCRegistries.Coins.ATM_COMMAND_TYPE);
        event.register(LCRegistries.Bank.REFERENCE_TYPE);
        event.register(LCRegistries.Ownership.OWNER_TYPE);
        event.register(LCRegistries.Ownership.POTENTIAL_OWNER);
        event.register(LCRegistries.Trader.TRADER_TYPES);
        event.register(LCRegistries.Trader.TRADER_NODE_TYPE);
        event.register(LCRegistries.Trader.TRADE_DATA_TYPE);
        event.register(LCRegistries.Trader.TRADE_PRICE_TYPE);
        event.register(LCRegistries.Trader.TRADE_PRICE_RECEIPT_TYPE);
        event.register(LCRegistries.Trader.TRADE_RULE_TYPE);
        event.register(LCRegistries.Trader.PERMISSION_TYPE);
        event.register(LCRegistries.Trader.PERMISSION);
        event.register(LCRegistries.Trader.SETTINGS_ITEM_TRANSFORMER);
        event.register(LCRegistries.Notifications.NOTIFICATION_TYPE);
        event.register(LCRegistries.Notifications.NOTIFICATION_CATEGORY_TYPE);
        event.register(LCRegistries.Upgrades.UPGRADES);
        event.register(LCRegistries.Upgrades.NUMBER_SOURCE);
        event.register(LCRegistries.Misc.MENU_VALIDATOR);
        event.register(LCRegistries.Misc.ICON_TYPE);
        event.register(LCRegistries.Misc.EJECTION_VALIDATOR);
        event.register(LCRegistries.Data.FANCY_DATA);
        event.register(LCRegistries.Data.STAT_TYPE);
        event.register(LCRegistries.Network.PACKET_TYPE);
    }

    /*@SubscribeEvent private static void addDatapackRegistries(DataPackRegistryEvent.NewRegistry event) {}*/

    @SubscribeEvent
    private static void serverTick(ServerTickEvent.Post event) {
        ProfilerFiller filler = Profiler.get();
        //TODO Check the Date Trigger once every minute
        //Enchantments
        ticker++;
        if(ticker >= LCConfig.SERVER.enchantmentTickDelay.get()) {
            filler.push("Lightman's Currency Enchantment Ticks");
            ticker = 0;
            for(ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
                if(!player.isSpectator() && player.isAlive()) {
                    //Wallet Enchantment Ticks (Coin Magnet for now)
                    player.getExistingData(LCDataAttachments.WALLET).ifPresent(attachment -> {
                        //Tick Coin Magnet
                        CoinMagnetEnchantmentHelper.runEntityTick(attachment,player);
                    });
                    //Money Mending Tick
                    MoneyMendingEnchantmentHelper.runEntityTick(player);
                }
            }
            filler.pop();
        }
        //Bank Account Salary Tick
        filler.push("Bank Account Salary Tick");
        List<BankAccount> allAccounts = LCApi.getBankAPI().getAllBankAccounts(ISidedContext.LOGICAL_SERVER);
        for(BankAccount account : allAccounts) {
            account.serverTick();
        }
        filler.pop();
        //Bank Interest Tick
        PlayerBankDataCache bankData = PlayerBankDataCache.TYPE.get(ISidedContext.LOGICAL_SERVER);
        if(LCConfig.SERVER.bankAccountInterestRate.get() > 0 &&
                TimeHelper.timerExpired(bankData.getLastInterestTime(),LCConfig.SERVER.bankAccountInterestTime.get() * TimeHelper.DURATION_MINUTE)) {
            filler.push("Bank Account Interest");
            bankData.flagInterestAsComplete();
            //Collect config values to optimize loop as it's very possible that there could be a lot of bank accounts to loop through
            double rate = LCConfig.SERVER.bankAccountInterestRate.get();
            Map<DualKey,MoneyValue> limits = LCConfig.SERVER.bankAccountInterestLimits.get();
            List<String> blacklist = LCConfig.SERVER.bankAccountInterestBlacklist.get();
            boolean forceInterest = LCConfig.SERVER.bankAccountForceInterest.get();
            boolean pushNotification = LCConfig.SERVER.bankAccountInterestNotification.get();
            for(BankAccount account : allAccounts) {
                try {
                    account.applyInterest(rate,limits,blacklist,forceInterest,pushNotification);
                } catch (Throwable e) {
                    LightmansCurrency.LogError("Error applying bank account interest!",e);
                }
            }
            filler.pop();
        }
    }

    //Tick the players open menu
    @SubscribeEvent
    private static void onPlayerTick(PlayerTickEvent.Pre event)
    {
        Player player = event.getEntity();
        ISidedContext context = ISidedContext.wrap(player);
        if(player.containerMenu instanceof ITickerClient t && context.isClient())
            t.clientTick();
        if(player.containerMenu instanceof ITickerCommon t)
            t.tick();
        if(player.containerMenu instanceof ITickerServer t && context.isServer())
            t.serverTick();
    }

    @SubscribeEvent
    private static void registerTooltipAppenders(RegisterTooltipAppendersEvent event) {
        //Register coin tooltip appender
        event.registerAppender(TooltipLocation.HEAD,ChainData::addCoinTooltips);
        event.registerAppender(TooltipLocation.TAIL,MoneyMendingEnchantmentHelper::addEnchantmentTooltips);
        //Register data component types
        beforeAll(event,LCDataComponents.COLOR_DISPLAY);
        beforeAll(event,LCDataComponents.COPIED_TRADER);
        beforeAll(event,LCDataComponents.STORED_TRADER);
        beforeAll(event,LCDataComponents.UPGRADE_TYPE);
        beforeAll(event,LCDataComponents.TRADER_POSITIONS);
        beforeAll(event,LCDataComponents.TICKET_ID);
        beforeAll(event,LCDataComponents.TICKET_USES);
        //Coupon Code at the bottom since it debug info
        afterAll(event,LCDataComponents.COUPON_CODE);

    }

    private static <T extends TooltipProvider> void beforeAll(RegisterTooltipAppendersEvent event, Supplier<DataComponentType<T>> type) {
        event.registerComponentAppenderBeforeAll(type,TooltipAppender.createComponentAppender(type.get()));
    }

    private static <T extends TooltipProvider> void afterAll(RegisterTooltipAppendersEvent event,Supplier<DataComponentType<T>> type) {
        event.registerComponentAppenderAfterAll(type,TooltipAppender.createComponentAppender(type.get()));
    }

    @SubscribeEvent
    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerEntity(LCCapabilities.Money.ENTITY,EntityType.PLAYER,(p,d) -> LCApi.getMoneyAPI().getPlayersMoneyHandler(p));
        event.registerBlockEntity(Capabilities.Item.BLOCK,LCBlockEntities.COIN_MINT.get(),(be,side) -> be.getItemCapability());
        event.registerBlockEntity(Capabilities.Item.BLOCK,LCBlockEntities.TICKET_STATION.get(),(be,side) -> be.getStorage());

        //Item Storage Capabilities
        TraderBlock.registerCapability(event,Capabilities.Item.BLOCK,LCBlockEntities.ITEM_TRADER,(t,s) -> t.getNodeArgValue(ItemStorageNode.TYPE,s,ItemStorageNode::getCapabilityForSide));
        TraderBlock.registerCapability(event,Capabilities.Item.BLOCK,LCBlockEntities.FREEZER_TRADER,(t,s) -> t.getNodeArgValue(ItemStorageNode.TYPE,s,ItemStorageNode::getCapabilityForSide));
        TraderBlock.registerCapability(event,Capabilities.Item.BLOCK,LCBlockEntities.ARMOR_TRADER,(t,s) -> t.getNodeArgValue(ItemStorageNode.TYPE,s,ItemStorageNode::getCapabilityForSide));
        TraderBlock.registerCapability(event,Capabilities.Item.BLOCK,LCBlockEntities.TICKET_KIOSK,(t,s) -> t.getNodeArgValue(ItemStorageNode.TYPE,s,ItemStorageNode::getCapabilityForSide));
        //TODO same for gacha machine/slot machine

    }

    @SubscribeEvent
    private static void syncRelevantRecipes(OnDatapackSyncEvent event) {
        //Sync for recipe-viewer purposes
        event.sendRecipes(LCRecipeTypes.TICKET_STATION.get());
    }

    @SubscribeEvent
    private static void protectBlocks(PlayerEvent.BreakSpeed event) {
        Optional<BlockPos> pos = event.getPosition();
        if(pos.isPresent() && event.getState().getBlock() instanceof IProtectedBlock block) {
            Player player = event.getEntity();
            if(!block.canBreakBlock(player.level(),event.getState(), pos.get(),player))
                event.setCanceled(true);
        }
    }

    @SubscribeEvent
    private static void protectBlocksFailsafe(BreakBlockEvent event) {
        if(event.getState().getBlock() instanceof IProtectedBlock block) {
            Player player = event.getPlayer();
            if(!block.canBreakBlock(player.level(),event.getState(),event.getPos(),player))
                event.setCanceled(true);
        }
    }

    @SubscribeEvent
    private static void addTicketWrappers(TraderEvent.TraderResourceWrapperEvent event) {
        event.addResourceWrapper(TicketTradeResources.TICKET_WRAPPER);
        event.addResourceWrapper(TicketTradeResources.COUPON_WRAPPER);
    }

}
