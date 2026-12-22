package io.github.lightman314.lightmanscurrency.api.trader.client.nodes.builtin;

import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.trader.client.nodes.ClientTraderNode;
import io.github.lightman314.lightmanscurrency.api.trader.client.nodes.interfaces.ISettingTabProvider;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.builtin.settings.SettingsTabBuilder;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.builtin.settings.simple.SimpleCheckmarkSetting;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.builtin.settings.simple.SimpleSettingCategory;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.INodeAccess;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.TraderNodeType;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.BankLinkingNode;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.IPermissionAccess;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCPermissions;

import java.util.function.BiConsumer;

public class ClientBankLinkNode extends ClientTraderNode implements ISettingTabProvider {

    public static final ClientBankLinkNode INSTANCE = new ClientBankLinkNode();

    private ClientBankLinkNode() {}

    @Override
    public void addSettingsTab(INodeAccess trader,IPermissionAccess perms,BiConsumer<TraderNodeType<?>,FancyPacketMap> sender,SettingsTabBuilder builder) {

        builder.addSimpleSettingLabel(SimpleSettingCategory.MISC,BankLinkingNode.NAME);
        builder.addSimpleSetting(SimpleSettingCategory.MISC, SimpleCheckmarkSetting.builder()
                .withCurrentValue(trader,BankLinkingNode.TYPE,BankLinkingNode::isLinkedToBank)
                .canEdit(() ->
                    perms.getPermission(LCPermissions.EDIT_SETTINGS) && trader.getNodeValue(BankLinkingNode.TYPE,BankLinkingNode::canLinkBankAccount,false)
                )
                .onPress(sender,BankLinkingNode.TYPE,"linkToAccount")
                .withLabel(BankLinkingNode.GUI_LINK_TO_ACCOUNT)
                .build());
    }

}