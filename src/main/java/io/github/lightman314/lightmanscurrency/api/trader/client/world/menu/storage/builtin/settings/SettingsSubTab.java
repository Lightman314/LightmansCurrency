package io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.builtin.settings;

import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.TraderStorageClientTabWithSubTabs;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.TraderNode;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.TraderNodeType;
import io.github.lightman314.lightmanscurrency.api.trader.world.menu.storage.builtin.SettingsTab;

import javax.annotation.Nullable;
import java.util.function.Function;

public abstract class SettingsSubTab extends TraderStorageClientTabWithSubTabs.SubTab<SettingsTab> {

    private final SettingsClientTab parentTab;
    public final SettingsClientTab getParentTab() { return this.parentTab; }
    protected SettingsSubTab(SettingsClientTab parent) {
        super(parent);
        this.parentTab = parent;
    }

    @Override
    @Deprecated
    public void sendMessage(FancyPacketMap message) { }

    public boolean displayTitle() { return true; }

    public final void sendSettingRequest(TraderNodeType<?> node,FancyPacketMap message) {
        this.getCommonTab().assembleAndHandleSettingRequst(node,message);
    }

    public abstract static class ForNode<T extends TraderNode> extends SettingsSubTab {

        protected final TraderNodeType<T> nodeType;
        protected ForNode(SettingsClientTab parent,TraderNodeType<T> nodeType) { super(parent); this.nodeType = nodeType; }

        @Nullable
        protected final T getNode() { return this.getNode(this.nodeType); }

        @Nullable
        protected final <X> X getNodeValue(Function<T,X> getter) { return this.getNodeValue(this.nodeType,getter); }
        protected final <X> X getNodeValue(Function<T,X> getter,X defaultValue) { return this.getNodeValue(this.nodeType,getter,defaultValue); }

        public final void sendSettingRequest(FancyPacketMap message) { this.sendSettingRequest(this.nodeType,message); }

    }

}