package io.github.lightman314.lightmanscurrency.integration.jei;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.registry.DeferredHolderBundle;
import io.github.lightman314.lightmanscurrency.api.helpers.registry.DeferredHolderBundle2;
import io.github.lightman314.lightmanscurrency.api.text.LCText;
import io.github.lightman314.lightmanscurrency.api.text.MultiLineTextEntry;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.customer.TraderCustomerScreen;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.TraderStorageScreen;
import io.github.lightman314.lightmanscurrency.client.LCClientRecipeCache;
import io.github.lightman314.lightmanscurrency.client.features.atm.ATMScreen;
import io.github.lightman314.lightmanscurrency.client.features.player_data.PlayerDataScreen;
import io.github.lightman314.lightmanscurrency.client.features.teams.menu.TeamManagerScreen;
import io.github.lightman314.lightmanscurrency.core.LCBlocks;
import io.github.lightman314.lightmanscurrency.core.LCItems;
import io.github.lightman314.lightmanscurrency.core.LCRecipeTypes;
import io.github.lightman314.lightmanscurrency.features.cash_register.CashRegisterBlock;
import io.github.lightman314.lightmanscurrency.features.trader.item.blocks.ItemTraderBlock;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class LCJei implements IModPlugin {

    public static final Identifier UID = LCApi.id("plugin");

    @Override
    public Identifier getPluginUid() { return UID; }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(CoinMintCategory.TYPE,List.copyOf(LCClientRecipeCache.getRecipes(LCRecipeTypes.COIN_MINT.get())));
        registration.addRecipes(TicketStationCategory.TYPE,List.copyOf(LCClientRecipeCache.getRecipes(LCRecipeTypes.TICKET_STATION.get())));
        //Ticket Stub Info
        registration.addItemStackInfo(List.of(new ItemStack(LCItems.TICKET_STUB.asItem()),new ItemStack(LCItems.GOLDEN_TICKET_STUB.asItem())),LCText.Jei.TICKET_STUB.get());
        registerInfo(registration,LCBlocks.DISPLAY_CASE,ItemTraderBlock.TOOLTIP,1);
        registerInfo(registration,LCBlocks.SINGLE_SHELF,ItemTraderBlock.TOOLTIP,1);
        registerInfo(registration,LCBlocks.DOUBLE_SHELF,ItemTraderBlock.TOOLTIP,4);
        registerInfo(registration,LCBlocks.CARD_DISPLAY,ItemTraderBlock.TOOLTIP,4);
        registerInfo(registration,LCBlocks.VENDING_MACHINE,ItemTraderBlock.TOOLTIP,6);
        registerInfo(registration,LCBlocks.LARGE_VENDING_MACHINE,ItemTraderBlock.TOOLTIP,12);
        registerInfo(registration,LCBlocks.FREEZER,ItemTraderBlock.TOOLTIP,8);
        for(int tier = 1; tier <= 4; ++tier)
            registration.addIngredientInfo(LCBlocks.ITEM_NETWORK_TRADER.get(tier),ItemTraderBlock.TOOLTIP.getArray(tier * 4));
        registration.addIngredientInfo(LCBlocks.ARMOR_DISPLAY,ItemTraderBlock.ARMOR_TOOLTIP.getArray(4));
        registration.addIngredientInfo(LCBlocks.TICKET_KIOSK,ItemTraderBlock.TICKET_TOOLTIP.getArray(8));
        registration.addIngredientInfo(LCBlocks.CASH_REGISTER,CashRegisterBlock.TOOLTIP.getArray());
    }
    private static void registerInfo(IRecipeRegistration registration,DeferredHolderBundle<?,?,? extends ItemLike> bundle,MultiLineTextEntry entry,Object... args) {
        List<ItemStack> list = new ArrayList<>();
        for(ItemLike value : bundle.getAllSorted())
            list.add(new ItemStack(value));
        registration.addItemStackInfo(list,entry.getArray(args));
    }
    private static void registerInfo(IRecipeRegistration registration,DeferredHolderBundle2<?,?,?,? extends ItemLike> bundle, MultiLineTextEntry entry, Object... args) {
        List<ItemStack> list = new ArrayList<>();
        for(ItemLike value : bundle.getAllSorted())
            list.add(new ItemStack(value));
        registration.addItemStackInfo(list,entry.getArray(args));
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new CoinMintCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new TicketStationCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(CoinMintCategory.TYPE,LCBlocks.COIN_MINT);
        registration.addCraftingStation(TicketStationCategory.TYPE,LCBlocks.TICKET_STATION);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGenericGuiContainerHandler(TraderCustomerScreen.class,FancyGuiHandlerArea.INSTANCE);
        registration.addGenericGuiContainerHandler(TraderStorageScreen.class,FancyGuiHandlerArea.INSTANCE);
        registration.addGenericGuiContainerHandler(ATMScreen.class,FancyGuiHandlerArea.INSTANCE);
        registration.addGenericGuiContainerHandler(PlayerDataScreen.class,FancyGuiHandlerArea.INSTANCE);
        registration.addGhostIngredientHandler(TraderStorageScreen.class,new FancyGhostIngredientHandler<>());
        registration.addGhostIngredientHandler(TeamManagerScreen.class,new FancyGhostIngredientHandler<>());
    }

}