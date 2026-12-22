package io.github.lightman314.lightmanscurrency.integration.computercraft;

import dan200.computercraft.api.ComputerCraftAPI;
import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaValues;
import dan200.computercraft.api.peripheral.PeripheralCapability;
import io.github.lightman314.lightmanscurrency.api.LCTags;
import io.github.lightman314.lightmanscurrency.api.stats.StatKey;
import io.github.lightman314.lightmanscurrency.api.trader.event.TraderEvent;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.*;
import io.github.lightman314.lightmanscurrency.api.trader.permissions.Permission;
import io.github.lightman314.lightmanscurrency.api.trader.world.block_entity.TraderBlockEntity;
import io.github.lightman314.lightmanscurrency.core.LCBlockEntities;
import io.github.lightman314.lightmanscurrency.core.LCBlocks;
import io.github.lightman314.lightmanscurrency.features.tickets.nodes.TicketStubStorageNode;
import io.github.lightman314.lightmanscurrency.features.trader.item.nodes.ArmorTradesNode;
import io.github.lightman314.lightmanscurrency.features.trader.item.nodes.ItemTradesNode;
import io.github.lightman314.lightmanscurrency.features.trader.item.nodes.TicketTradesNode;
import io.github.lightman314.lightmanscurrency.features.trader.item_common.ItemStorageNode;
import io.github.lightman314.lightmanscurrency.features.trader.paygate.nodes.PaygateTradesNode;
import io.github.lightman314.lightmanscurrency.integration.computercraft.apis.LuaMoneyAPI;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.permissions.BuiltInPermissionHelper;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.permissions.PermissionValueHelper;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.misc.ATMPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.misc.TerminalPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.stats.BuiltInStatReader;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.stats.StatValueReader;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.BlockTraderPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons.TraderMethods;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons.TraderNodeMethods;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractTraderPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.core.*;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.item.*;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.paygate.PaygateTradeNodeMethods;
import io.github.lightman314.lightmanscurrency.integration.computercraft.pocket_upgrades.LCPocketUpgrades;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;

public final class LCComputerHelper {

    private static final List<TraderMethods.Source> nodeSources = new ArrayList<>();
    private static final List<StatValueReader> statReaders = new ArrayList<>();
    private static final List<PermissionValueHelper> permissionReaders = new ArrayList<>();

    private LCComputerHelper() {}

    static void setup(IEventBus modBus) {
        LCPocketUpgrades.REGISTER.register(modBus);
        //Register Event Listener
        modBus.addListener(LCComputerHelper::registerCapabilities);
        modBus.addListener(LCComputerHelper::commonSetup);
        NeoForge.EVENT_BUS.addListener(LCComputerHelper::addTraderAttachments);
    }

    public static void registerTraderMethods(TraderMethods.Source source) { nodeSources.add(source); }

    public static List<TraderMethods> getTraderNodeMethods(AbstractTraderPeripheral peripheral) {
        List<TraderMethods> results = new ArrayList<>();
        for(TraderMethods.Source s : new ArrayList<>(nodeSources))
            s.addTraderNodeMethods(peripheral,results::add);
        return List.copyOf(results);
    }

    public static void registerStatReader(StatValueReader reader) { statReaders.add(reader); }

    public static Object getStatDisplay(StatKey<?,?> key, Object value, HolderLookup.Provider registryAccess) {
        for(StatValueReader reader : statReaders) {
            try {
                Object result = reader.tryParseStat(key,value,registryAccess);
                if(result != null)
                    return result;
            } catch (LuaException ignored) {}
        }
        return value;
    }

    public static void registerPermissionReader(PermissionValueHelper reader) { permissionReaders.add(reader); }

    public static Object getPermissionDisplay(Permission<?> permission,Object value,HolderLookup.Provider registryAccess) {
        for(PermissionValueHelper reader : permissionReaders) {
            try {
                Object result = reader.tryParsePermission(permission,value,registryAccess);
                if(result != null)
                    return result;
            } catch (LuaException ignored) {}
        }
        return value;
    }

    public static Object parsePermissionArgument(Permission<?> permission, IArguments args,int index,HolderLookup.Provider registryAccess) throws LuaException {
        for(PermissionValueHelper helper : permissionReaders) {
            try {
                Object value = helper.tryParsePermissionArgument(permission,args,index,registryAccess);
                if(value != null) //Forcibly cast to the actual permission value class
                    return permission.getType().getValueClass().cast(value);
            } catch (ClassCastException ignored) { }
        }
        throw LuaValues.badArgumentOf(args,index,"value");
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        //Create peripherals for all traders
        registerTraderCapability(event,LCBlockEntities.ITEM_TRADER);
        registerTraderCapability(event,LCBlockEntities.FREEZER_TRADER);
        registerTraderCapability(event,LCBlockEntities.ARMOR_TRADER);
        registerTraderCapability(event,LCBlockEntities.TICKET_KIOSK);
        registerTraderCapability(event,LCBlockEntities.PAYGATE);
        //Terminal peripheral
        event.registerBlock(PeripheralCapability.get(),(level,pos,state,be,c) -> new TerminalPeripheral(level.registryAccess()),LCBlocks.TRADING_TERMINAL.get());
        //ATM peripheral
        event.registerBlock(PeripheralCapability.get(),(level,pos,state,be,c) -> new ATMPeripheral(level.registryAccess()),LCBlocks.ATM.get());
    }

    public static void registerTraderCapability(RegisterCapabilitiesEvent event,DeferredHolder<BlockEntityType<?>,? extends BlockEntityType<? extends TraderBlockEntity>> type) { registerTraderCapability(event,type.get()); }
    public static void registerTraderCapability(RegisterCapabilitiesEvent event,BlockEntityType<? extends TraderBlockEntity> type) {
        TraderBlockEntity.registerBlockEntityCapability(event,PeripheralCapability.get(),type,(be,side) -> new BlockTraderPeripheral(be));
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        //Register globals
        ComputerCraftAPI.registerAPIFactory(LuaMoneyAPI.FACTORY);

        //Register Node Methods
        registerTraderMethods(TraderNodeMethods.simpleSource(AlliesNode.TYPE,AllyNodeMethods::new));
        registerTraderMethods(TraderNodeMethods.simpleSource(DisplayNode.TYPE,DisplayNodeMethods::new));
        registerTraderMethods(TraderNodeMethods.simpleSource(NotificationNode.TYPE,NotificationNodeMethods::new));
        registerTraderMethods(TraderNodeMethods.simpleSource(TraderStatsNode.TYPE,StatNodeMethods::new));
        registerTraderMethods(TraderNodeMethods.simpleSource(BankLinkingNode.TYPE,BankLinkNodeMethods::new));
        registerTraderMethods(TraderNodeMethods.simpleSource(ExternalInteractionsNode.TYPE,ExternalInteractionsNodeMethods::new));
        registerTraderMethods(TraderNodeMethods.simpleSource(TicketStubStorageNode.TYPE,TicketStubStorageNodeMethods::new));
        //TODO bank node & taxes node
        //Item Trade Methods
        registerTraderMethods(TraderNodeMethods.simpleSource(ItemStorageNode.TYPE,ItemStorageNodeMethods::new));
        registerTraderMethods(TraderNodeMethods.simpleSource(ItemTradesNode.TYPE,ItemTradeNodeMethods::new));
        registerTraderMethods(TraderNodeMethods.simpleSource(ArmorTradesNode.TYPE,ArmorTradeNodeMethods::new));
        registerTraderMethods(TraderNodeMethods.simpleSource(TicketTradesNode.TYPE,TicketTradeNodeMethods::new));
        //Paygate Methods
        registerTraderMethods(TraderNodeMethods.simpleSource(PaygateTradesNode.TYPE,PaygateTradeNodeMethods::new));

        //Register Custom Stat Displays
        registerStatReader(BuiltInStatReader.INSTANCE);
        registerPermissionReader(BuiltInPermissionHelper.INSTANCE);
    }

    private static void addTraderAttachments(TraderEvent.RegisterNodesEvent event) {
        if(!event.getTraderType().is(LCTags.TraderTypes.NOT_IN_WORLD))
            event.addNode(MachineAccessNode.TYPE);
    }

}