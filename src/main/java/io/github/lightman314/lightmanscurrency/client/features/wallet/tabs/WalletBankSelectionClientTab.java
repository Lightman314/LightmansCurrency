package io.github.lightman314.lightmanscurrency.client.features.wallet.tabs;

import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.bank.BankAccountSelectionWidget;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.icon.builtin.ItemIcon;
import io.github.lightman314.lightmanscurrency.client.features.wallet.WalletBankScreen;
import io.github.lightman314.lightmanscurrency.features.atm.tabs.AccountSelectionTab;
import io.github.lightman314.lightmanscurrency.features.wallet.menu.WalletBankMenu;
import io.github.lightman314.lightmanscurrency.features.wallet.menu.tabs.WalletBankSelectionTab;
import io.github.lightman314.lightmanscurrency.features.wallet.menu.tabs.WalletBankTab;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

public class WalletBankSelectionClientTab extends WalletBankClientTab<WalletBankSelectionTab> {

    public static final TabBuilder<WalletBankMenu,WalletBankSelectionTab,WalletBankTab,WalletBankScreen> BUILDER = WalletBankSelectionClientTab::new;

    protected WalletBankSelectionClientTab(WalletBankSelectionTab commonTab,WalletBankScreen screen) {
        super(commonTab,screen);
    }

    @Override
    public IconData getIcon() { return ItemIcon.of(Items.PAPER); }
    @Override
    public Component getName() { return AccountSelectionTab.TOOLTIP.get(); }

    @Override
    protected void initialize(ScreenArea area, FancyPacketMap message) {
        this.addChild(BankAccountSelectionWidget.builder()
                .atPos(area.pos.offset(20 + this.getMenu().halfBonusWidth,6))
                .ofWidth(136)
                .withRows(5)
                .withFilter(this::canAccess)
                .withSelected(this::getSelectedAccount)
                .withHandler(this.getCommonTab()::selectAccount)
                .build());
    }

    @Override
    public void extractBackground(FancyGuiExtractor gui, ScreenArea area) {

    }

    private boolean canAccess(BankReference reference) { return reference.allowedAccess(this.getPlayerReference()); }

}
