package io.github.lightman314.lightmanscurrency.client.features.wallet;

import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.screen.menu.tabbed.TabbedMenuScreen;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.button.tabs.TabButton;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.interfaces.TooltipSource;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.positioner.IWidgetPositioner;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.positioner.WidgetFacing;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.positioner.WidgetPositioner;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.icon.builtin.ItemIcon;
import io.github.lightman314.lightmanscurrency.client.features.wallet.tabs.WalletBankClientTab;
import io.github.lightman314.lightmanscurrency.features.wallet.menu.AbstractWalletMenu;
import io.github.lightman314.lightmanscurrency.features.wallet.menu.WalletBankMenu;
import io.github.lightman314.lightmanscurrency.features.wallet.menu.tabs.WalletBankTab;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class WalletBankScreen extends TabbedMenuScreen<WalletBankMenu,WalletBankTab,WalletBankClientTab<?>> {

    public WalletBankScreen(WalletBankMenu menu,Inventory inventory,Component name) {
        super(menu,inventory,name);
    }

    @Override
    protected IWidgetPositioner createTabPositioner() { return WidgetPositioner.leftEdge(this,20); }

    @Override
    protected void initialize(ScreenArea area) {
        area = this.changeSize(176 + this.menu.bonusWidth, WalletBankMenu.BANK_WIDGET_SPACING + this.menu.coinSlotHeight * 18 + 7);
        super.initialize(area);
        IWidgetPositioner positioner = this.getTabPositioner();
        positioner.insertWidgetsFirst(
                this.addChild(TabButton.builder()
                        .withIcon(this::getWalletIcon)
                        .withFacing(WidgetFacing.LEFT)
                        .onPress(this.getMenu()::openNormalMenu)
                        .tooltip(TooltipSource.simple(AbstractWalletMenu.TOOLTIP_WALLET_OPEN_WALLET))
                        .build()));
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {

    }

    private IconData getWalletIcon() { return ItemIcon.of(this.menu.getWallet()); }

    @Override
    protected void extractBackground(FancyGuiExtractor gui,ScreenArea area) {
        //Blit the background
        gui.blitSprite(WalletScreen.BACKGROUND,area);
        //Slots
        gui.blitSlots(this.menu.slots);
        //Tab Rendering
        super.extractBackground(gui, area);
    }

}
