package io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.builtin.settings.builtin;

import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.button.TextButton;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.dropdown.DropdownOption;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.dropdown.DropdownWidget;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.interfaces.IRenderTick;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.interfaces.TooltipSource;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.scrolling.IScrollable;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.scrolling.ScrollArea;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.scrolling.VerticalScrollBar;
import io.github.lightman314.lightmanscurrency.api.helpers.EnumHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.ListHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenPosition;
import io.github.lightman314.lightmanscurrency.api.icon.CommonIcons;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.builtin.settings.SettingsClientTab;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.builtin.settings.SettingsSubTab;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.MachineAccessNode;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.MachineAccessNode.AccessLevel;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCPermissions;
import net.minecraft.network.chat.Component;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;

public class MachineAccessSettingsTab extends SettingsSubTab.ForNode<MachineAccessNode> implements IScrollable, IRenderTick {

    public MachineAccessSettingsTab(SettingsClientTab parent) { super(parent,MachineAccessNode.TYPE); }

    public static final int ROWS = 3;

    @Override
    public IconData getIcon() { return CommonIcons.COUNTING; }

    @Override
    public Component getName() { return MachineAccessNode.NAME; }

    @Override
    public boolean isVisible() {
        return this.getPermission(LCPermissions.MACHINE_ACCESS_SETTINGS).hasLowerPermission() && !this.getNodeValue(MachineAccessNode::getAttemptedAccessors,List.of()).isEmpty(); }

    private int scroll = 0;
    @Override
    public int getScroll() { return this.scroll; }
    @Override
    public void setScroll(int scroll) { this.scroll = scroll; }
    @Override
    public int getMaxScroll() { return IScrollable.calculateMaxScroll(this.machineOptions.size(),ROWS); }

    private String selectedMachine = null;
    private DropdownWidget accessSelection;

    private List<String> machineOptions = List.of();

    @Override
    protected void initialize(ScreenArea area) {

        for(int i = 0; i < ROWS; ++i) {
            final int index = i;
            this.addChild(TextButton.builder()
                    .atPos(area.pos.offset(20,20 + (20 * i)))
                    .ofWidth(area.width - 40)
                    .withText(() -> this.getMachineInfo(index))
                    .visible(() -> this.machineExists(index))
                    .active(() -> !this.machineSelected(index))
                    .tooltip(TooltipSource.simple(MachineAccessNode.TOOLTIP_SELECT_MACHINE))
                    .onPress(() -> this.selectMachine(index))
                    .build());
        }

        //Scroll Listener
        this.addChild(ScrollArea.builder()
                .atPosition(area.pos.offset(20,20))
                .ofSize(area.width - 40,20 * ROWS)
                .withListener(this.buildScrollListener())
                .build());
        this.addChild(VerticalScrollBar.builder(this)
                .atPos(area.pos.offset(area.width - 20,20))
                .ofHeight(20 * ROWS)
                .build());

        //Access Level Selection
        this.accessSelection = this.addChild(DropdownWidget.builder()
                .atPos(area.pos.offset(20, 40 + (20 * ROWS)))
                .ofWidth(area.width - 40)
                .withOptions(this.buildAccessOptions())
                .visible(() -> this.selectedMachine != null)
                .withCurrentlySelected(this.getSelectedAccessLevel().ordinal())
                .withHandler(this::changeAccessLevel)
                .build());

    }

    private List<DropdownOption> buildAccessOptions() {
        return List.of(
                new DropdownOption(AccessLevel.NONE.getText()),
                new DropdownOption(AccessLevel.ALLY.getText()),
                new DropdownOption(this::hasAdminAccessPermission,AccessLevel.ADMIN.getText())
        );
    }

    @Override
    public void onTabClosed() {
        super.onTabClosed();
        this.selectedMachine = null;
    }

    @Override
    public void renderTick(ScreenPosition mousePos) {
        MachineAccessNode node = this.getNode();
        this.machineOptions = node == null ? List.of() : node.getAttemptedAccessors();
    }

    private boolean hasAdminAccessPermission() { return this.getPermission(LCPermissions.MACHINE_ACCESS_SETTINGS).hasHigherPermission(); }

    private AccessLevel getSelectedAccessLevel() {
        if(this.selectedMachine == null)
            return AccessLevel.NONE;
        return this.getAccessLevel(this.selectedMachine);
    }
    private AccessLevel getAccessLevel(String key) {
        MachineAccessNode node = this.getNode();
        return node == null ? AccessLevel.NONE : node.getAccessLevel(key);
    }

    @Nullable
    private String getMachineKey(int index) { return ListHelper.getOrNull(this.machineOptions,this.scroll + index); }

    private Component getMachineInfo(int index) {
        String key = this.getMachineKey(index);
        if(key == null)
            return Component.empty();
        AccessLevel level = this.getAccessLevel(key);
        return MachineAccessNode.BUTTON_MACHINE_STATUS.get(key,level.getText());
    }

    public boolean machineExists(int index) { return this.getMachineKey(index) != null; }

    public boolean machineSelected(int index) { return this.selectedMachine != null && Objects.equals(this.getMachineKey(index),this.selectedMachine); }

    @Override
    public void extractBackground(FancyGuiExtractor gui, ScreenArea area) {

    }

    private void selectMachine(int index) {
        this.selectedMachine = this.getMachineKey(index);
        if(this.selectedMachine != null && this.accessSelection != null)
            this.accessSelection.setCurrentlySelected(this.getAccessLevel(this.selectedMachine).ordinal());
    }

    private void changeAccessLevel(int newLevel) {
        AccessLevel level = EnumHelper.enumFromOrdinal(newLevel,AccessLevel.values(),null);
        if(level != null && this.selectedMachine != null) {
            this.sendSettingRequest(FancyPacketMap.map()
                    .setMap("setMachineAccess",FancyPacketMap.map()
                            .setString("machine",this.selectedMachine)
                            .setEnum("level",level)));
        }
    }

}