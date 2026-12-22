package io.github.lightman314.lightmanscurrency.core;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.ColorHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.registry.DeferredHolderBundle;
import io.github.lightman314.lightmanscurrency.api.helpers.registry.DeferredHolderBundle2;
import io.github.lightman314.lightmanscurrency.api.helpers.registry.types.VanillaColor;
import io.github.lightman314.lightmanscurrency.api.helpers.registry.types.WoodType;
import io.github.lightman314.lightmanscurrency.features.atm.ATMBlock;
import io.github.lightman314.lightmanscurrency.features.cash_register.CashRegisterBlock;
import io.github.lightman314.lightmanscurrency.features.cash_register.CashRegisterItem;
import io.github.lightman314.lightmanscurrency.features.cash_register.TraderPositionSet;
import io.github.lightman314.lightmanscurrency.features.coin_mint.CoinMintBlock;
import io.github.lightman314.lightmanscurrency.features.coins.FallingCoinBlock;
import io.github.lightman314.lightmanscurrency.features.coins.FallingCoinPile;
import io.github.lightman314.lightmanscurrency.features.colors.ColorDisplay;
import io.github.lightman314.lightmanscurrency.features.network_terminal.TradingTerminalBlock;
import io.github.lightman314.lightmanscurrency.features.tickets.TicketStationBlock;
import io.github.lightman314.lightmanscurrency.features.trader.item.blocks.special.ArmorTraderBlock;
import io.github.lightman314.lightmanscurrency.features.trader.item.blocks.special.FreezerBlock;
import io.github.lightman314.lightmanscurrency.features.trader.item.blocks.special.TicketKioskBlock;
import io.github.lightman314.lightmanscurrency.features.trader.item.blocks.specific.*;
import io.github.lightman314.lightmanscurrency.features.trader.paygate.blocks.PaygateBlock;
import net.minecraft.util.Util;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.*;

public final class LCBlocks {

    private LCBlocks() {}

    public static final DeferredRegister.Blocks REGISTER = DeferredRegister.createBlocks(LCApi.MODID);

    //Coin Piles
    public static final DeferredBlock<FallingCoinPile> COIN_PILE_COPPER = register("copper_coin_pile",FallingCoinPile::new,p ->
            p.mapColor(MapColor.COLOR_ORANGE)
                    .strength(3f,6f)
                    .sound(SoundType.METAL));
    public static final DeferredBlock<FallingCoinPile> COIN_PILE_IRON = register("iron_coin_pile",FallingCoinPile::new,p ->
            p.mapColor(MapColor.METAL)
                    .strength(3f,6f)
                    .sound(SoundType.METAL));
    public static final DeferredBlock<FallingCoinPile> COIN_PILE_GOLD = register("gold_coin_pile",FallingCoinPile::new,p ->
            p.mapColor(MapColor.GOLD)
                    .strength(3f,6f)
                    .sound(SoundType.METAL));
    public static final DeferredBlock<FallingCoinPile> COIN_PILE_EMERALD = register("emerald_coin_pile",FallingCoinPile::new,p ->
            p.mapColor(MapColor.EMERALD)
                    .strength(3f,6f)
                    .sound(SoundType.METAL));
    public static final DeferredBlock<FallingCoinPile> COIN_PILE_DIAMOND = register("diamond_coin_pile",FallingCoinPile::new,p ->
            p.mapColor(MapColor.DIAMOND)
                    .strength(3f,6f)
                    .sound(SoundType.METAL));
    public static final DeferredBlock<FallingCoinPile> COIN_PILE_NETHERITE = register("netherite_coin_pile",FallingCoinPile::new,p ->
            p.mapColor(MapColor.COLOR_BLACK)
                    .strength(3f,6f)
                    .sound(SoundType.METAL),
            Item.Properties::fireResistant);

    //Coin Blocks
    public static final DeferredBlock<FallingCoinBlock> COIN_BLOCK_COPPER = register("copper_coin_block",FallingCoinBlock::new,p ->
            p.mapColor(MapColor.COLOR_ORANGE)
                    .strength(3f,6f)
                    .sound(SoundType.METAL));
    public static final DeferredBlock<FallingCoinBlock> COIN_BLOCK_IRON = register("iron_coin_block",FallingCoinBlock::new,p ->
            p.mapColor(MapColor.METAL)
                    .strength(3f,6f)
                    .sound(SoundType.METAL));
    public static final DeferredBlock<FallingCoinBlock> COIN_BLOCK_GOLD = register("gold_coin_block",FallingCoinBlock::new,p ->
            p.mapColor(MapColor.GOLD)
                    .strength(3f,6f)
                    .sound(SoundType.METAL));
    public static final DeferredBlock<FallingCoinBlock> COIN_BLOCK_EMERALD = register("emerald_coin_block",FallingCoinBlock::new,p ->
            p.mapColor(MapColor.EMERALD)
                    .strength(3f,6f)
                    .sound(SoundType.METAL));
    public static final DeferredBlock<FallingCoinBlock> COIN_BLOCK_DIAMOND = register("diamond_coin_block",FallingCoinBlock::new,p ->
            p.mapColor(MapColor.DIAMOND)
                    .strength(3f,6f)
                    .sound(SoundType.METAL));
    public static final DeferredBlock<FallingCoinBlock> COIN_BLOCK_NETHERITE = register("netherite_coin_block",FallingCoinBlock::new,p ->
            p.mapColor(MapColor.COLOR_BLACK)
                    .strength(3f,6f)
                    .sound(SoundType.METAL));

    private static final SoundType CHOCOLATE_SOUND = SoundType.MUD_BRICKS;

    public static final DeferredBlock<FallingCoinPile> COIN_PILE_CHOCOLATE_COPPER = register("chocolate_copper_coin_pile",FallingCoinPile::new,p ->
            p.mapColor(MapColor.COLOR_ORANGE)
                    .strength(3f,6f)
                    .sound(CHOCOLATE_SOUND));
    public static final DeferredBlock<FallingCoinPile> COIN_PILE_CHOCOLATE_IRON = register("chocolate_iron_coin_pile",FallingCoinPile::new,p ->
            p.mapColor(MapColor.METAL)
                    .strength(3f,6f)
                    .sound(CHOCOLATE_SOUND));
    public static final DeferredBlock<FallingCoinPile> COIN_PILE_CHOCOLATE_GOLD = register("chocolate_gold_coin_pile",FallingCoinPile::new,p ->
            p.mapColor(MapColor.GOLD)
                    .strength(3f,6f)
                    .sound(CHOCOLATE_SOUND));
    public static final DeferredBlock<FallingCoinPile> COIN_PILE_CHOCOLATE_EMERALD = register("chocolate_emerald_coin_pile",FallingCoinPile::new,p ->
            p.mapColor(MapColor.EMERALD)
                    .strength(3f,6f)
                    .sound(CHOCOLATE_SOUND));
    public static final DeferredBlock<FallingCoinPile> COIN_PILE_CHOCOLATE_DIAMOND = register("chocolate_diamond_coin_pile",FallingCoinPile::new,p ->
            p.mapColor(MapColor.DIAMOND)
                    .strength(3f,6f)
                    .sound(CHOCOLATE_SOUND));
    public static final DeferredBlock<FallingCoinPile> COIN_PILE_CHOCOLATE_NETHERITE = register("chocolate_netherite_coin_pile",FallingCoinPile::new,p ->
            p.mapColor(MapColor.COLOR_BLACK)
                    .strength(3f,6f)
                    .sound(CHOCOLATE_SOUND));

    public static final DeferredBlock<FallingCoinBlock> COIN_BLOCK_CHOCOLATE_COPPER = register("chocolate_copper_coin_block",FallingCoinBlock::new,p ->
            p.mapColor(MapColor.COLOR_ORANGE)
                    .strength(3f,6f)
                    .sound(CHOCOLATE_SOUND));
    public static final DeferredBlock<FallingCoinBlock> COIN_BLOCK_CHOCOLATE_IRON = register("chocolate_iron_coin_block",FallingCoinBlock::new,p ->
            p.mapColor(MapColor.METAL)
                    .strength(3f,6f)
                    .sound(CHOCOLATE_SOUND));
    public static final DeferredBlock<FallingCoinBlock> COIN_BLOCK_CHOCOLATE_GOLD = register("chocolate_gold_coin_block",FallingCoinBlock::new,p ->
            p.mapColor(MapColor.GOLD)
                    .strength(3f,6f)
                    .sound(CHOCOLATE_SOUND));
    public static final DeferredBlock<FallingCoinBlock> COIN_BLOCK_CHOCOLATE_EMERALD = register("chocolate_emerald_coin_block",FallingCoinBlock::new,p ->
            p.mapColor(MapColor.EMERALD)
                    .strength(3f,6f)
                    .sound(CHOCOLATE_SOUND));
    public static final DeferredBlock<FallingCoinBlock> COIN_BLOCK_CHOCOLATE_DIAMOND = register("chocolate_diamond_coin_block",FallingCoinBlock::new,p ->
            p.mapColor(MapColor.DIAMOND)
                    .strength(3f,6f)
                    .sound(CHOCOLATE_SOUND));
    public static final DeferredBlock<FallingCoinBlock> COIN_BLOCK_CHOCOLATE_NETHERITE = register("chocolate_netherite_coin_block",FallingCoinBlock::new,p ->
            p.mapColor(MapColor.COLOR_BLACK)
                    .strength(3f,6f)
                    .sound(CHOCOLATE_SOUND));


    //Machines
    public static final DeferredBlock<CoinMintBlock> COIN_MINT = register("coin_mint",CoinMintBlock::new,p ->
            p.mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(3.5f)
                    .sound(SoundType.METAL)
                    .noOcclusion());

    public static final DeferredBlock<ATMBlock> ATM = register("atm",ATMBlock::new,p ->
            p.mapColor(MapColor.COLOR_GRAY)
                    .noOcclusion()
                    .strength(3f,6f)
                    .sound(SoundType.METAL));

    public static final DeferredBlock<CashRegisterBlock> CASH_REGISTER = register("cash_register",CashRegisterBlock::new,p ->
            p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3f,6f)
                    .sound(SoundType.METAL),
            CashRegisterItem::new,p -> p.component(LCDataComponents.TRADER_POSITIONS,TraderPositionSet.EMPTY));

    public static final DeferredBlock<TicketStationBlock> TICKET_STATION = register("ticket_station",TicketStationBlock::new,p ->
            p.mapColor(MapColor.METAL)
                    .strength(3f,6f)
                    .sound(SoundType.METAL));

    public static final DeferredBlock<TradingTerminalBlock> TRADING_TERMINAL = register("trading_terminal",p -> new TradingTerminalBlock(p,Block.box(1d,0d,1d,15d,16d,15d)),p ->
            p.mapColor(MapColor.METAL)
                    .strength(3f,6f)
                    .sound(SoundType.METAL));

    //Traders
    public static final DeferredHolderBundle<VanillaColor,Block,DisplayCaseBlock> DISPLAY_CASE = registerColored("display_case",DisplayCaseBlock::new,(p, color) ->
            p.mapColor(color.color)
                    .strength(2.0f,Float.POSITIVE_INFINITY)
                    .sound(SoundType.GLASS)
                    .noOcclusion());

    public static final DeferredHolderBundle<WoodType,Block, SingleShelfBlock> SINGLE_SHELF = registerWooden("single_shelf", SingleShelfBlock::new,(p, type) ->
            p.mapColor(type.mapColor)
                    .strength(2f,Float.POSITIVE_INFINITY)
                    .sound(SoundType.WOOD)
                    .noOcclusion(),
            WoodType.Attributes.NEEDS_SLAB);

    public static final DeferredHolderBundle<WoodType,Block,DoubleShelfBlock> DOUBLE_SHELF = registerWooden("double_shelf",DoubleShelfBlock::new,(p, type) ->
                p.mapColor(type.mapColor)
                            .strength(2f,Float.POSITIVE_INFINITY)
                            .sound(SoundType.WOOD)
                            .noOcclusion(),
            WoodType.Attributes.NEEDS_SLAB);

    public static final DeferredHolderBundle2<WoodType,VanillaColor,Block,CardDisplayBlock> CARD_DISPLAY = registerWoodenAndColored("card_display",CardDisplayBlock::new,(p,t,c) ->
            p.mapColor(t.mapColor)
                    .strength(2.0f,Float.POSITIVE_INFINITY)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .overrideDescription(Util.makeDescriptionId("block",LCApi.id(t.generateID("card_display"))))
            ,WoodType.Attributes.NEEDS_LOG_AND_PLANKS,
            (b,p,t,c) -> new BlockItem(b,p),
            (p,type,c) -> p.overrideDescription(Util.makeDescriptionId("block",LCApi.id(type.generateID("card_display"))))
                    .component(LCDataComponents.COLOR_DISPLAY.get(),ColorDisplay.of(c)));

    public static final DeferredHolderBundle<VanillaColor,Block,VendingMachineBlock> VENDING_MACHINE = registerColored("vending_machine",VendingMachineBlock::new,(p,color) ->
            p.mapColor(color.color)
                    .strength(5f,Float.POSITIVE_INFINITY)
                    .sound(SoundType.METAL)
                    .noOcclusion());

    public static final DeferredHolderBundle<VanillaColor,Block,LargeVendingMachineBlock> LARGE_VENDING_MACHINE = registerColored("large_vending_machine",LargeVendingMachineBlock::new,(p,color) ->
            p.mapColor(color.color)
                    .strength(5f,Float.POSITIVE_INFINITY)
                    .sound(SoundType.METAL)
                    .noOcclusion());

    public static final DeferredHolderBundle<VanillaColor,Block,FreezerBlock> FREEZER = registerColored2("freezer",(p,c) -> new FreezerBlock(p,FreezerBlock.generateDoorModel(c)),(p,color) ->
            p.mapColor(color.color)
                    .strength(5f,Float.POSITIVE_INFINITY)
                    .sound(SoundType.METAL)
    );

    public static final DeferredHolderBundle<Integer,Block,ItemNetworkTraderBlock> ITEM_NETWORK_TRADER = registerTieredBlock("item_network_trader", ItemNetworkTraderBlock::new,(p,t) ->
            p.mapColor(MapColor.METAL)
                    .strength(5f,Float.POSITIVE_INFINITY)
                    .sound(SoundType.METAL)
                    .noOcclusion(),
            4);

    //Special Traders
    public static final DeferredBlock<ArmorTraderBlock> ARMOR_DISPLAY = register("armor_display",ArmorTraderBlock::new,p ->
            p.mapColor(MapColor.METAL)
                    .strength(5f,Float.POSITIVE_INFINITY)
                    .sound(SoundType.METAL)
                    .noOcclusion());
    public static final DeferredBlock<TicketKioskBlock> TICKET_KIOSK = register("ticket_kiosk",TicketKioskBlock::new,p ->
            p.mapColor(MapColor.METAL)
                    .strength(3f,Float.POSITIVE_INFINITY)
                    .sound(SoundType.METAL));

    //Paygate
    public static final DeferredBlock<PaygateBlock> PAYGATE = register("paygate",PaygateBlock::new,p ->
            p.mapColor(MapColor.METAL)
                    .strength(5f,Float.POSITIVE_INFINITY)
                    .sound(SoundType.METAL));

    public static <T extends Block> DeferredHolderBundle<VanillaColor,Block,T> registerColored(String name,Function<BlockBehaviour.Properties,T> factory,BiFunction<BlockBehaviour.Properties,VanillaColor,BlockBehaviour.Properties> properties) {
        return registerColored(name,factory,properties,(b,p,c) -> new BlockItem(b,p),(p,c) -> p);
    }
    public static <T extends Block> DeferredHolderBundle<VanillaColor,Block,T> registerColored(String name,Function<BlockBehaviour.Properties,T> factory,BiFunction<BlockBehaviour.Properties,VanillaColor,BlockBehaviour.Properties> properties,Function3<Block,Item.Properties,VanillaColor,Item> itemFactory,BiFunction<Item.Properties,VanillaColor,Item.Properties> itemProperties) {
        DeferredHolderBundle<VanillaColor,Block,T> bundle = new DeferredHolderBundle<>(ColorHelper.COLOR_SORTER);
        for(VanillaColor color : VanillaColor.values())
        {
            DeferredBlock<T> holder = register(name + "_" + color.getResourceSafeName(),factory,p -> properties.apply(p,color),(b,p) -> itemFactory.apply(b,p,color),p -> itemProperties.apply(p,color));
            bundle.put(color,holder);
        }
        return bundle.lock();
    }
    public static <T extends Block> DeferredHolderBundle<VanillaColor,Block,T> registerColored2(String name,BiFunction<BlockBehaviour.Properties,VanillaColor,T> factory,BiFunction<BlockBehaviour.Properties,VanillaColor,BlockBehaviour.Properties> properties) {
        return registerColored2(name,factory,properties,(b,p,c) -> new BlockItem(b,p),(p,c) -> p);
    }
    public static <T extends Block> DeferredHolderBundle<VanillaColor,Block,T> registerColored2(String name,BiFunction<BlockBehaviour.Properties,VanillaColor,T> factory,BiFunction<BlockBehaviour.Properties,VanillaColor,BlockBehaviour.Properties> properties,Function3<Block,Item.Properties,VanillaColor,Item> itemFactory,BiFunction<Item.Properties,VanillaColor,Item.Properties> itemProperties) {
        DeferredHolderBundle<VanillaColor,Block,T> bundle = new DeferredHolderBundle<>(ColorHelper.COLOR_SORTER);
        for(VanillaColor color : VanillaColor.values())
        {
            DeferredBlock<T> holder = register(name + "_" + color.getResourceSafeName(),p -> factory.apply(p,color),p -> properties.apply(p,color),(b,p) -> itemFactory.apply(b,p,color),p -> itemProperties.apply(p,color));
            bundle.put(color,holder);
        }
        return bundle.lock();
    }

    public static <T extends Block> DeferredHolderBundle<WoodType,Block,T> registerWooden(String name,Function<BlockBehaviour.Properties,T> factory,BiFunction<BlockBehaviour.Properties,WoodType,BlockBehaviour.Properties> properties,Predicate<WoodType.Attributes> requirement) {
        return registerWooden(name,factory,properties,requirement,(b,p,t) -> new BlockItem(b,p),(p,t) -> p);
    }
    public static <T extends Block> DeferredHolderBundle<WoodType,Block,T> registerWooden(String name,Function<BlockBehaviour.Properties,T> factory,BiFunction<BlockBehaviour.Properties,WoodType,BlockBehaviour.Properties> properties,Predicate<WoodType.Attributes> requirement,Function3<Block,Item.Properties,WoodType,Item> itemFactory,BiFunction<Item.Properties,WoodType,Item.Properties> itemProperties) {
        DeferredHolderBundle<WoodType,Block,T> bundle = new DeferredHolderBundle<>(WoodType::sortByWood);
        for(WoodType type : WoodType.validValues()) {
            DeferredBlock<T> holder = register(type.generateID(name),factory,p -> properties.apply(p,type),(b,p) -> itemFactory.apply(b,p,type),p -> itemProperties.apply(p,type));
            bundle.put(type,holder);
        }
        return bundle.lock();
    }

    public static <T extends Block> DeferredHolderBundle2<WoodType,VanillaColor,Block,T> registerWoodenAndColored(String name, Function<BlockBehaviour.Properties,T> factory, Function3<BlockBehaviour.Properties,WoodType,VanillaColor,BlockBehaviour.Properties> properties,Predicate<WoodType.Attributes> requirement) {
        return registerWoodenAndColored(name,factory,properties,requirement,(b,p,t,c) -> new BlockItem(b,p),(p,t,c) -> p);
    }
    public static <T extends Block> DeferredHolderBundle2<WoodType,VanillaColor,Block,T> registerWoodenAndColored(String name, Function<BlockBehaviour.Properties,T> factory, Function3<BlockBehaviour.Properties,WoodType,VanillaColor,BlockBehaviour.Properties> properties, Predicate<WoodType.Attributes> requirement, Function4<Block,Item.Properties,WoodType,VanillaColor,Item> itemFactory, Function3<Item.Properties,WoodType,VanillaColor,Item.Properties> itemProperties) {
        DeferredHolderBundle2<WoodType,VanillaColor,Block,T> bundle = new DeferredHolderBundle2<>(WoodType::sortByWood,ColorHelper.COLOR_SORTER);
        for(WoodType type : WoodType.validValues()) {
            for(VanillaColor color : VanillaColor.values()) {
                DeferredBlock<T> holder = register(type.generateID(name) + "_" + color.getResourceSafeName(),factory,p -> properties.apply(p,type,color),(b,p) -> itemFactory.apply(b,p,type,color),p -> itemProperties.apply(p,type,color));
                bundle.put(type,color,holder);
            }
        }
        return bundle.lock();
    }

    public static <T extends Block> DeferredHolderBundle<Integer,Block,T> registerTieredBlock(String name,BiFunction<BlockBehaviour.Properties,Integer,T> factory,BiFunction<BlockBehaviour.Properties,Integer,BlockBehaviour.Properties> properties,int maxTier) { return registerTieredBlock(name,factory,properties,maxTier,(b,p,t) -> new BlockItem(b,p),(p,i) -> p); }
    public static <T extends Block> DeferredHolderBundle<Integer,Block,T> registerTieredBlock(String name,BiFunction<BlockBehaviour.Properties,Integer,T> factory,BiFunction<BlockBehaviour.Properties,Integer,BlockBehaviour.Properties> properties,int maxTier,Function3<Block,Item.Properties,Integer,Item> itemFactory,BiFunction<Item.Properties,Integer,Item.Properties> itemProperties) {
        DeferredHolderBundle<Integer,Block,T> bundle = new DeferredHolderBundle<>(Integer::compareTo);
        for(int tier = 1; tier <= maxTier; ++tier) {
            final int t = tier;
            bundle.put(t,register(name + "_t" + t,p -> factory.apply(p,t),p -> properties.apply(p,t),(b,p) -> itemFactory.apply(b,p,t),p -> itemProperties.apply(p,t)));
        }
        return bundle.lock();
    }

    public static <T extends Block> DeferredBlock<T> register(String name,Function<BlockBehaviour.Properties,T> factory,UnaryOperator<BlockBehaviour.Properties> properties) { return register(name,factory,properties,UnaryOperator.identity()); }
    public static <T extends Block> DeferredBlock<T> register(String name,Function<BlockBehaviour.Properties,T> factory,UnaryOperator<BlockBehaviour.Properties> properties,UnaryOperator<Item.Properties> itemProperties) { return register(name,factory,properties,BlockItem::new,itemProperties); }
    public static <T extends Block> DeferredBlock<T> register(String name,Function<BlockBehaviour.Properties,T> factory,UnaryOperator<BlockBehaviour.Properties> properties,BiFunction<Block,Item.Properties,Item> itemFactory,UnaryOperator<Item.Properties> itemProperties)
    {
        DeferredBlock<T> result = REGISTER.registerBlock(name,factory,properties);
        LCItems.register(name, p -> itemFactory.apply(result.get(),p), p -> itemProperties.apply(p.useBlockDescriptionPrefix()));
        return result;
    }

}
