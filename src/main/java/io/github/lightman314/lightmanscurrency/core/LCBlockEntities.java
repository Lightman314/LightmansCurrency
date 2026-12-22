package io.github.lightman314.lightmanscurrency.core;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.features.cash_register.CashRegisterBlockEntity;
import io.github.lightman314.lightmanscurrency.features.coin_mint.CoinMintBlockEntity;
import io.github.lightman314.lightmanscurrency.features.tickets.TicketStationBlockEntity;
import io.github.lightman314.lightmanscurrency.features.trader.item.blocks.ItemTraderBlockEntity;
import io.github.lightman314.lightmanscurrency.features.trader.item.blocks.special.ArmorDisplayTraderBlockEntity;
import io.github.lightman314.lightmanscurrency.features.trader.item.blocks.special.FreezerTraderBlockEntity;
import io.github.lightman314.lightmanscurrency.features.trader.item.blocks.special.TicketKioskBlockEntity;
import io.github.lightman314.lightmanscurrency.features.trader.paygate.blocks.PaygateBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public final class LCBlockEntities {
    private LCBlockEntities() {}

    public static final DeferredRegister<BlockEntityType<?>> REGISTER = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE,LCApi.MODID);

    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<ItemTraderBlockEntity>> ITEM_TRADER = register("item_trader",ItemTraderBlockEntity::new,merge(LCBlocks.DISPLAY_CASE.getFutureSet(),LCBlocks.SINGLE_SHELF.getFutureSet(),LCBlocks.DOUBLE_SHELF.getFutureSet(),LCBlocks.CARD_DISPLAY.getFutureSet(),LCBlocks.VENDING_MACHINE.getFutureSet(),LCBlocks.LARGE_VENDING_MACHINE.getFutureSet(),LCBlocks.ITEM_NETWORK_TRADER.getFutureSet()));
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<FreezerTraderBlockEntity>> FREEZER_TRADER = register("freezer",FreezerTraderBlockEntity::new,LCBlocks.FREEZER.getFutureSet());
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<ArmorDisplayTraderBlockEntity>> ARMOR_TRADER = register("armor_trader", ArmorDisplayTraderBlockEntity::new,easySet(LCBlocks.ARMOR_DISPLAY));
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<TicketKioskBlockEntity>> TICKET_KIOSK = register("ticket_kiosk",TicketKioskBlockEntity::new,easySet(LCBlocks.TICKET_KIOSK));

    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<PaygateBlockEntity>> PAYGATE = register("paygate",PaygateBlockEntity::new,easySet(LCBlocks.PAYGATE));

    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<CoinMintBlockEntity>> COIN_MINT = register("coin_mint",CoinMintBlockEntity::new,easySet(LCBlocks.COIN_MINT));

    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<CashRegisterBlockEntity>> CASH_REGISTER = register("cash_register",CashRegisterBlockEntity::new,easySet(LCBlocks.CASH_REGISTER));
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<TicketStationBlockEntity>> TICKET_STATION = register("ticket_station",TicketStationBlockEntity::new,easySet(LCBlocks.TICKET_STATION));

    @SafeVarargs
    public static Supplier<Set<Block>> easySet(Supplier<? extends Block>... blocks) {
        return () -> {
            Set<Block> set = new HashSet<>();
            for(var sup : blocks)
                set.add(sup.get());
            return set;
        };
    }
    @SafeVarargs
    public static Supplier<Set<Block>> merge(Supplier<Set<Block>>... blockSources) {
        return () -> {
            Set<Block> set = new HashSet<>();
            for(var sup : blockSources)
                set.addAll(sup.get());
            return set;
        };
    }
    public static <T extends BlockEntity> DeferredHolder<BlockEntityType<?>,BlockEntityType<T>> register(String name, BlockEntityType.BlockEntitySupplier<T> factory,Supplier<Set<Block>> blocks) {
        return REGISTER.register(name,() -> new BlockEntityType<>(factory,blocks.get()));
    }

}