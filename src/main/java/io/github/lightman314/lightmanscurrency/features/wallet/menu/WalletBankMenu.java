package io.github.lightman314.lightmanscurrency.features.wallet.menu;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.builtin.PlayerBankReference;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.world.menu.tabbed.TabBuilder;
import io.github.lightman314.lightmanscurrency.core.LCMenuTypes;
import io.github.lightman314.lightmanscurrency.features.api_impl.data.PlayerBankDataCache;
import io.github.lightman314.lightmanscurrency.features.wallet.WalletItem;
import io.github.lightman314.lightmanscurrency.features.wallet.menu.tabs.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

public class WalletBankMenu extends AbstractTabbedWalletMenu<WalletBankMenu,WalletBankTab> {

    public static final int BANK_WIDGET_SPACING = 128;

    public WalletBankMenu(int menuID,Player player,int walletSlot) {
        super(LCMenuTypes.WALLET_BANK.get(), menuID, player, walletSlot);
        this.addCoinSlots(BANK_WIDGET_SPACING + 1);
    }

    public BankReference getSelectedAccount() { return LCApi.getBankAPI().getPlayersSelectedAccount(this.getPlayer()); }

    @Override
    public void serverTick() {
        super.serverTick();
        if(!WalletItem.hasBankAbility(this.getWallet()))
            this.openNormalMenu();
        //Forcibly reset the account to one they have non-admin access to if their access has since changed
        else if(!LCApi.getBankAPI().getPlayersSelectedAccount(this.getPlayer()).allowedAccess(this.getPlayerReference()))
            PlayerBankDataCache.TYPE.get(this).setSelectedAccount(this.getPlayer(),PlayerBankReference.of(this.getPlayer()));
    }

    public void openNormalMenu() {
        if(this.isClient()) {
            this.sendToServer(FancyPacketMap.flag("openNormal"));
            return;
        }
        Player player = this.getPlayer();
        player.openMenu(AbstractWalletMenu.buildProvider(WalletMenu::new,walletSlot,false));
    }

    @Override
    protected void addInventorySlots(Inventory inventory) {}

    @Override
    protected void collectTabs(TabBuilder<WalletBankMenu,WalletBankTab> builder) {
        //Interaction as the default tab, with return and selection tabs above
        builder.addTab(new WalletBankInteractionTab(this));
        builder.addTab(new WalletBankSelectionTab(this));
    }

    @Override
    public void handleMessage(FancyPacketMap message) {
        super.handleMessage(message);
        if(message.contains("openNormal"))
            this.openNormalMenu();
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        BankReference account = this.getSelectedAccount();
        if(!account.canPersist(this.getPlayer())) {
            PlayerBankDataCache.TYPE.get(this)
                    .setSelectedAccount(this.getPlayer(),PlayerBankReference.of(this.getPlayer()));
        }
    }
}