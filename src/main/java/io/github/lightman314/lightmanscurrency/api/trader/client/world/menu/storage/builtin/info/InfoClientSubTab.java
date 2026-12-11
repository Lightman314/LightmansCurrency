package io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.builtin.info;

import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.TraderStorageClientTabWithSubTabs;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.TraderNodeType;
import io.github.lightman314.lightmanscurrency.api.trader.world.menu.storage.builtin.InfoTab;

public abstract class InfoClientSubTab extends TraderStorageClientTabWithSubTabs.SubTab<InfoTab> {

    protected InfoClientSubTab(InfoClientTab tab) { super(tab); }

    protected final void sendSettingRequest(TraderNodeType<?> node, FancyPacketMap request) {
        this.getCommonTab().assembleAndHandleSettingRequst(node,request);
    }

}