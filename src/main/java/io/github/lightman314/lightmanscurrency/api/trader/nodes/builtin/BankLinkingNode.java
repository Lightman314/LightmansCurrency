package io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.bank_account.BankAccount;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.bank_account.resources.BankNotificationGenerator;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.INodeAccess;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.TraderNodeType;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.*;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.templates.SimpleSyncedNode;
import io.github.lightman314.lightmanscurrency.api.trader.notifications.settings.ChangeSettingNotification;
import io.github.lightman314.lightmanscurrency.api.trader.settings_storage.SettingsDisplayOutput;
import io.github.lightman314.lightmanscurrency.api.trader.settings_storage.SettingsLoadContext;
import io.github.lightman314.lightmanscurrency.api.trader.tracking.ISyncingContext;
import io.github.lightman314.lightmanscurrency.api.trader.trade.resources.BuiltInResourceTypes;
import io.github.lightman314.lightmanscurrency.api.trader.trade.resources.ResourceCollector;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCPermissions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import javax.annotation.Nullable;

public class BankLinkingNode extends SimpleSyncedNode implements IOwnerListener, ISettingsStorageIONode, ISettingsMessageListener, ITradeResourceProvider {

    private static final MapCodec<BankLinkingNode> MAP_CODEC = Codec.BOOL.fieldOf("linked").xmap(BankLinkingNode::new,BankLinkingNode::isLinkedToBank);

    public static final TraderNodeType<BankLinkingNode> TYPE = TraderNodeType.simple(BankLinkingNode::new,MAP_CODEC);

    public static final TextEntry NAME = TextEntry.traderNode(TYPE);
    public static final TextEntry VALUE_BANK_LINK = TextEntry.traderNodeValue(TYPE,"linked");
    public static final TextEntry GUI_LINK_TO_ACCOUNT = TextEntry.gui(LCApi.MODID,"trader.settings.link_to_account");

    private BankLinkingNode() {}
    private BankLinkingNode(boolean linked) { this.linked = linked; }

    public static boolean hasLinkedBankAccount(INodeAccess trader) { return trader.getNodeValue(TYPE,BankLinkingNode::hasBankAccount,false); }

    private boolean linked = false;
    public boolean isLinkedToBank() { return this.linked; }
    public boolean setLinkedToBank(@Nullable PlayerReference admin,boolean newState) {
        if(newState == this.linked)
            return false;
        this.linked = newState;
        if(this.linked) {
            if(this.getTrader().isInQuarantine())
                this.linked = false;
            else {
                BankAccount account = this.getBankAccount();
                if(account != null) {
                    for(IBankListener listener : this.getNodes(IBankListener.class))
                        listener.afterBankLink(account);
                    if(admin != null)
                        this.postInternalNotification(ChangeSettingNotification.simple(admin,VALUE_BANK_LINK,this.linked));
                    this.setChanged(builder -> builder.setBoolean("linked",this.linked));
                    return true;
                }
                else
                    this.linked = false;
            }
        }
        else {
            this.setChanged(builder -> builder.setBoolean("linked",this.linked));
            return true;
        }
        return false;
    }

    public boolean canLinkBankAccount() {
        TraderData trader = this.getTrader();
        if(trader == null || trader.isInQuarantine())
            return false;
        BankReference reference = trader.getOwner().asBankReference();
        return reference != null && reference.get() != null;
    }

    public boolean hasBankAccount() { return this.getBankAccount() != null; }
    @Nullable
    public BankReference getBankReference() {
        TraderData trader = this.getTrader();
        if(this.linked && !trader.isInQuarantine())
            return trader.getOwner().asBankReference();
        return null;
    }
    @Nullable
    public BankAccount getBankAccount() {
        BankReference reference = this.getBankReference();
        return reference == null ? null : reference.get();
    }

    @Override
    public TraderNodeType<?> getType() { return TYPE; }

    @Override
    public void onOwnerChanged() { this.setLinkedToBank(null,false); }

    @Override
    public void createSyncPacket(FancyPacketMap.Mutable builder, ISyncingContext context) {
        builder.setBoolean("linked",this.linked);
    }

    @Override
    public void onDataSync(FancyPacketMap data) {
        if(data.contains("linked"))
            this.linked = data.getBoolean("linked");
    }

    @Override
    public void handleSettingsChange(Player player,FancyPacketMap message) {
        if(message.contains("linkToAccount") && this.getPermission(player,LCPermissions.EDIT_SETTINGS)) {
            boolean newValue = message.getBoolean("linkToAccount");
            this.setLinkedToBank(PlayerReference.of(player),newValue);
        }
    }

    @Override
    public void encodeSettings(ValueOutput output) {
        output.putBoolean("linked",this.linked);
    }

    @Override
    public void decodeSettings(ValueInput data,SettingsLoadContext context) {
        if(context.getPermission(LCPermissions.EDIT_SETTINGS))
            this.setLinkedToBank(null,data.getBooleanOr("linked",false));
    }

    @Override
    public void appendDisplay(ValueInput data, SettingsDisplayOutput output) {
        output.acceptTitle(NAME);
        output.acceptEntry(VALUE_BANK_LINK,data.getBooleanOr("linked",false));
    }

    @Override
    public void attachResource(ResourceCollector collector) {
        BankAccount account = this.getBankAccount();
        if(account != null)
            collector.addResource(BuiltInResourceTypes.MONEY,account.notifyingHandler(BankNotificationGenerator.forMachine(() -> IDisplayNode.getTraderName(this))));
    }

}