package io.github.lightman314.lightmanscurrency.client;

import io.github.lightman314.lightmanscurrency.LCConfig;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.ScreenHelper;
import io.github.lightman314.lightmanscurrency.api.client.gui.sprites.DeferredSizedSprite;
import io.github.lightman314.lightmanscurrency.api.client.gui.sprites.SizedSprite;
import io.github.lightman314.lightmanscurrency.api.client.gui.sprites.WidgetContextSprite;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.button.SpriteButton;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.interfaces.ILateRenderer;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.interfaces.IRenderTick;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.interfaces.TooltipSource;
import io.github.lightman314.lightmanscurrency.api.config.SyncedConfigFile;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenPosition;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.customer.TraderCustomerScreen;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.TraderStorageScreen;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.terminal.TradingTerminalScreen;
import io.github.lightman314.lightmanscurrency.client.features.atm.ATMScreen;
import io.github.lightman314.lightmanscurrency.client.features.coin_mint.CoinMintScreen;
import io.github.lightman314.lightmanscurrency.client.features.ejection.ClientEjectionData;
import io.github.lightman314.lightmanscurrency.client.features.ejection.EjectionManagerScreen;
import io.github.lightman314.lightmanscurrency.client.features.player_data.PlayerDataScreen;
import io.github.lightman314.lightmanscurrency.client.features.rendering.BlockStateRenderState;
import io.github.lightman314.lightmanscurrency.client.features.rendering.BlockStateRenderer;
import io.github.lightman314.lightmanscurrency.client.features.resources.data.item_position.ItemPositionSetManager;
import io.github.lightman314.lightmanscurrency.client.features.resources.data.item_position.ItemPositionManager;
import io.github.lightman314.lightmanscurrency.client.features.teams.menu.TeamManagerScreen;
import io.github.lightman314.lightmanscurrency.client.features.tickets.TicketStationScreen;
import io.github.lightman314.lightmanscurrency.client.features.wallet.WalletBankScreen;
import io.github.lightman314.lightmanscurrency.client.features.wallet.WalletScreen;
import io.github.lightman314.lightmanscurrency.core.LCMenuTypes;
import io.github.lightman314.lightmanscurrency.features.api_impl.MoneyAPIImpl;
import io.github.lightman314.lightmanscurrency.client.features.colors.InvertedDyeColor;
import io.github.lightman314.lightmanscurrency.features.ejection.EjectionManagerMenu;
import io.github.lightman314.lightmanscurrency.features.player_data.PlayerDataMenu;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerMenu;
import io.github.lightman314.lightmanscurrency.mixin.client.CreativeModeInventoryScreenAccessor;
import io.github.lightman314.lightmanscurrency.network.message.menus.CPacketOpenEjectionManagement;
import io.github.lightman314.lightmanscurrency.network.message.menus.CPacketOpenTeamManagement;
import io.github.lightman314.lightmanscurrency.network.message.menus.CPacketViewPlayerData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;

@EventBusSubscriber(Dist.CLIENT)
public class ClientEventListeners {

    private static final SizedSprite.Template<BooleanSupplier> NOTIFICATION_SPRITE = DeferredSizedSprite.toggleAndHoverToggleSprite(LCApi.id("widget/notifications_unseen"),LCApi.id("widget/notifications"),9,9);
    private static final SizedSprite.Builder TEAM_SPRITE = WidgetContextSprite.hoverToggleSprite(LCApi.id("widget/team_manager"),9,9);
    private static final SizedSprite.Builder EJECTION_SPRITE = WidgetContextSprite.hoverToggleSprite(LCApi.id("widget/ejection_manager"),10,10);


    @SubscribeEvent
    private static void onPlayerLeave(ClientPlayerNetworkEvent.LoggingOut event)
    {
        MoneyAPIImpl.INSTANCE.onPlayerLeave(event.getPlayer());
        SyncedConfigFile.onClientLeavesServer();
    }

    @SubscribeEvent
    private static void registerMenuScreens(RegisterMenuScreensEvent event)
    {
        //Machines
        event.register(LCMenuTypes.WALLET.get(),WalletScreen::new);
        event.register(LCMenuTypes.WALLET_BANK.get(),WalletBankScreen::new);
        event.register(LCMenuTypes.COIN_MINT.get(),CoinMintScreen::new);
        event.register(LCMenuTypes.ATM.get(),simpleFactory(ATMScreen::new));
        event.register(LCMenuTypes.TRADING_TERMINAL.get(),simpleFactory(TradingTerminalScreen::new));
        event.register(LCMenuTypes.TICKET_STATION.get(),TicketStationScreen::new);

        //Traders
        event.register(LCMenuTypes.TRADER_DIRECT.get(),simpleFactory(TraderCustomerScreen::new));
        event.register(LCMenuTypes.TRADER_BLOCK_ENTITY.get(),simpleFactory(TraderCustomerScreen::new));
        event.register(LCMenuTypes.TRADER_ALL_NETWORK.get(),simpleFactory(TraderCustomerScreen::new));
        event.register(LCMenuTypes.TRADER_STORAGE.get(),simpleFactory(TraderStorageScreen::new));

        //Misc
        event.register(LCMenuTypes.PLAYER_DATA.get(),simpleFactory(PlayerDataScreen::new));
        event.register(LCMenuTypes.TEAM_MANAGER.get(),simpleFactory(TeamManagerScreen::new));
        event.register(LCMenuTypes.EJECTION_MANAGER.get(),EjectionManagerScreen::new);

    }

    private static <M extends AbstractContainerMenu,U extends Screen & MenuAccess<M>> MenuScreens.ScreenConstructor<M,U> simpleFactory(BiFunction<M,Inventory,U> factory) {
        return (menu,inv,title) -> factory.apply(menu,inv);
    }

    @SubscribeEvent
    private static void triggerInventoryRenderTick(ScreenEvent.Render.Pre event) {
        if(event.getScreen() instanceof InventoryScreen || event.getScreen() instanceof CreativeModeInventoryScreen)
        {
            ScreenPosition mousePos = ScreenPosition.of(event.getMouseX(),event.getMouseY());
            for(Renderable r : event.getScreen().renderables)
            {
                if(r instanceof IRenderTick t)
                    t.renderTick(mousePos);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    private static void triggerLateRenderWidgets(ScreenEvent.Render.Foreground event) {
        //Use forground render event to render above slots, but before the tooltip and carried item (hopefully)
        if(event.getScreen() instanceof InventoryScreen || event.getScreen() instanceof CreativeModeInventoryScreen) {
            FancyGuiExtractor gui = new FancyGuiExtractor(event.getGuiGraphics(),event.getMouseX(),event.getMouseY(),0f);
            for(Renderable r : event.getScreen().renderables) {
                if(r instanceof ILateRenderer lr)
                    lr.extractLateRender(gui);
            }
        }
    }

    @SubscribeEvent
    private static void addInventoryWidgets(ScreenEvent.Init.Post event) {
        if(event.getScreen() instanceof AbstractContainerScreen<?> screen && (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen))
        {
            boolean isCreative = screen instanceof CreativeModeInventoryScreen;

            ScreenPosition corner = ScreenHelper.getScreenCorner(screen);
            if(isCreative)
                corner = corner.offset(LCConfig.CLIENT.notificationAndTeamButtonCreativePosition.get());
            else
                corner = corner.offset(LCConfig.CLIENT.notificationAndTeamButtonPosition.get());

            //Notification Button
            event.addListener(SpriteButton.builder()
                    .atPos(corner.offset(10,0))
                    .withSprite(NOTIFICATION_SPRITE.buildSprite(ClientEventListeners::hasUnseenNotification))
                    .visible(isButtonVisible(isCreative))
                    .tooltip(TooltipSource.simple(PlayerDataMenu.TOOLTIP_OPEN))
                    .onPress(CPacketViewPlayerData::sendToServer)
                    .build());
            //Team Button
            event.addListener(SpriteButton.builder()
                    .atPos(corner.offset(0,0))
                    .withSprite(TEAM_SPRITE)
                    .visible(isButtonVisible(isCreative))
                    .tooltip(TooltipSource.simple(TeamManagerMenu.TOOLTIP_OPEN))
                    .onPress(CPacketOpenTeamManagement::sendToServer)
                    .build());
            //Ejection Button
            event.addListener(SpriteButton.builder()
                    .atPos(corner.offset(-10,0))
                    .withSprite(EJECTION_SPRITE)
                    .visible(() -> isButtonVisible(isCreative).getAsBoolean() && ClientEjectionData.hasEjectionData())
                    .tooltip(TooltipSource.simple(EjectionManagerMenu.TOOLTIP_OPEN))
                    .onPress(CPacketOpenEjectionManagement::sendToServer)
                    .build());

        }
    }

    public static boolean isInventoryTabOpen() {
        return BuiltInRegistries.CREATIVE_MODE_TAB.getKey(CreativeModeInventoryScreenAccessor.getSelectedTab()) == CreativeModeTabs.INVENTORY.identifier();
    }

    private static BooleanSupplier isButtonVisible(boolean isCreative) { return isCreative ? ClientEventListeners::isInventoryTabOpen : () -> true; }

    private static boolean hasUnseenNotification() { return LCApi.getNotificationAPI().getPlayerNotifications(Minecraft.getInstance().player).hasUnseenNotification(); }

    @SubscribeEvent
    private static void registerResourceListeners(AddClientReloadListenersEvent event) {
        event.addListener(LCApi.id("item_position_data"),ItemPositionManager.INSTANCE);
        event.addListener(LCApi.id("item_position_sets"),ItemPositionSetManager.INSTANCE);
    }

    @SubscribeEvent
    private static void registerPipRenderers(RegisterPictureInPictureRenderersEvent event) {
        event.register(BlockStateRenderState.class,BlockStateRenderer::new);
    }

    @SubscribeEvent
    private static void registerItemTintSources(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(LCApi.id("dye_inverted"),InvertedDyeColor.MAP_CODEC);
    }

}
