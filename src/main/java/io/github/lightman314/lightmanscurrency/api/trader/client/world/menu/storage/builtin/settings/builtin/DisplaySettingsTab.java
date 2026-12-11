package io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.builtin.settings.builtin;

import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.IconDefinitionWidget;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.button.TextButton;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.interfaces.TooltipSource;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.text.TextBoxWrapper;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.icon.builtin.ItemIcon;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.builtin.settings.SettingsClientTab;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.builtin.settings.SettingsSubTab;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.DisplayNode;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.WorldNode;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.INetworkController;
import io.github.lightman314.lightmanscurrency.api.trader.world.block_entity.TraderBlockEntity;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCFancyPacketTypes;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCPermissions;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

public class DisplaySettingsTab extends SettingsSubTab.ForNode<DisplayNode> {

    public DisplaySettingsTab(SettingsClientTab parent) { super(parent,DisplayNode.TYPE); }

    private boolean iconViewable() { return INetworkController.visibleToNetwork(this); }
    private boolean iconEditable() { return this.iconViewable() && this.hasDisplayPermission(); }

    private TextBoxWrapper<String> nameInput;

    @Override
    public IconData getIcon() { return ItemIcon.of(Items.WRITABLE_BOOK); }
    @Override
    public Component getName() { return DisplayNode.NAME.get(); }
    @Override
    public boolean isVisible() { return true; }

    @Override
    protected void initialize(ScreenArea area) {
        DisplayNode node = this.getNode(DisplayNode.TYPE);
        if(node == null)
            return;

        this.nameInput = this.addChild(TextBoxWrapper.stringBuilder()
                .atPos(area.pos.offset(20,25))
                .ofWidth(area.width - 40)
                .withMaxLength(32)
                .withStartingString(node.getInternalCustomName())
                .withOldWidget(this.nameInput)
                .active(this::hasDisplayPermission)
                .build());

        this.addChild(TextButton.builder()
                .atPos(area.pos.offset(20,50))
                .ofWidth(74)
                .withText(DisplayNode.BUTTON_CHANGE_NAME)
                .onPress(this::setCustomName)
                .visible(this::hasDisplayPermission)
                .active(this::canSetName)
                .build());

        this.addChild(TextButton.builder()
                .atPos(area.pos.offset(area.width - 93,50))
                .ofWidth(74)
                .withText(DisplayNode.BUTTON_RESET_NAME)
                .onPress(this::resetName)
                .visible(this::hasDisplayPermission)
                .build());

        //Add Icon Input
        this.addChild(IconDefinitionWidget.builder()
                .atPos(area.pos.offset(area.halfWidth() - 9,95))
                .visible(this::iconViewable)
                .active(this::iconEditable)
                .withIcon(() -> this.getNodeValue(DisplayNode.TYPE,DisplayNode::getCustomIcon,IconData.empty()))
                .withHeldItem(this.getMenu())
                .withHandler(this::changeIcon)
                .build());

        //Add "Destroy Trader" button
        this.addChild(TextButton.builder()
                .atPos(area.pos.offset(20,118))
                .ofWidth(area.width - 40)
                .withText(WorldNode.BUTTON_TRADER_SETTINGS_DESTROY_TRADER)
                .tooltip(TooltipSource.simple(WorldNode.TOOLTIP_TRADER_SETTINGS_DESTROY_TRADER)
                        .withAutoWrap(ChatFormatting.RED,ChatFormatting.BOLD))
                .visible(this::isBlockLoaded)
                .active(this::canDestroyTrader)
                .onPress(this::destroyTrader)
                .build());

    }

    @Override
    public void extractBackground(FancyGuiExtractor gui, ScreenArea area) { }

    private boolean hasDisplayPermission() { return this.getPermission(LCPermissions.EDIT_DISPLAY); }
    private boolean canSetName() {
        DisplayNode node = this.getNode();
        if(node == null || this.nameInput == null)
            return false;
        String input = this.nameInput.getValue();
        return !input.equals(node.getInternalCustomName()) && !input.isBlank();
    }

    private void setCustomName() {
        DisplayNode node = this.getNode();
        if(node == null || this.nameInput == null)
            return;
        String value = this.nameInput.getValue();
        if(!value.equals(node.getInternalCustomName()) && !value.isBlank())
            this.sendSettingRequest(FancyPacketMap.map().setString("changeName",value));
    }

    private void resetName() {
        DisplayNode node = this.getNode();
        if(node == null || this.nameInput == null)
            return;
        if(!node.getInternalCustomName().isEmpty()) {
            this.sendSettingRequest(FancyPacketMap.map().setString("changeName",""));
            this.nameInput.setValue("");
        }
    }

    private void changeIcon(IconData newIcon) {
        this.sendSettingRequest(FancyPacketMap.map().set("changeIcon",LCFancyPacketTypes.ICON,newIcon));
    }

    private boolean isBlockLoaded() {
        TraderBlockEntity be = this.getTrader().getNodeArgValue(WorldNode.TYPE,this.getPlayer().level(),WorldNode::getBlockEntity);
        return be != null;
    }

    private boolean canDestroyTrader() {
        return this.isBlockLoaded() && this.getPermission(LCPermissions.BREAK_TRADER).hasHigherPermission();
    }

    private void destroyTrader() {
        this.sendSettingRequest(WorldNode.TYPE,FancyPacketMap.flag("destroyTrader"));
    }

}