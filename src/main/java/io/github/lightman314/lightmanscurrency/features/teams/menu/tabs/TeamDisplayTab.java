package io.github.lightman314.lightmanscurrency.features.teams.menu.tabs;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.ownership.MemberLevel;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.api.world.menu.slots.EasyVanillaSlot;
import io.github.lightman314.lightmanscurrency.api.world.menu.slots.IEasySlot;
import io.github.lightman314.lightmanscurrency.api.world.menu.slots.ISlotBuilder;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCFancyPacketTypes;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerMenu;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamSettingsTab;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TeamDisplayTab extends TeamSettingsTab {

    public static final Identifier KEY = LCApi.id("display");

    public static final TextEntry TOOLTIP = TextEntry.tooltip(LCApi.MODID,"team.management.display");
    public static final TextEntry BUTTON_RENAME = TextEntry.button(LCApi.MODID,"team.management.display.rename");
    public static final TextEntry GUI_NAME = TextEntry.gui(LCApi.MODID,"team.management.display.name");
    public static final TextEntry GUI_ICON = TextEntry.gui(LCApi.MODID,"team.management.display.icon");
    public static final TextEntry GUI_ICON_SHOWS_COUNT = TextEntry.gui(LCApi.MODID,"team.management.display.icon.shows_count");

    public TeamDisplayTab(TeamManagerMenu menu) { super(menu); }

    @Override
    protected MemberLevel requiredLevel() { return MemberLevel.ADMINS; }
    @Override
    public Identifier getClientTabKey() { return KEY; }

    private final List<EasyVanillaSlot> inventorySlots = new ArrayList<>();
    public List<EasyVanillaSlot> getInventorySlots() { return Collections.unmodifiableList(this.inventorySlots); }

    @Override
    public void addMenuSlots(ISlotBuilder builder) {
        this.inventorySlots.clear();
        Inventory inventory = this.getPlayer().getInventory();
        for(int y = 0; y < 3; ++y) {
            for(int x = 0; x < 9; ++x) {
                EasyVanillaSlot slot = builder.addSlot(new EasyVanillaSlot(inventory,9 + x + y * 9,20 + x * 18,118 + y * 18));
                this.inventorySlots.add(slot);
                slot.setActive(false);
            }
        }
        for(int x = 0; x < 9; ++x) {
            EasyVanillaSlot slot = builder.addSlot(new EasyVanillaSlot(inventory,x,20 + x * 18,176));
            this.inventorySlots.add(slot);
            slot.setActive(false);
        }
    }

    @Override
    public void onTabOpened(FancyPacketMap additional) { IEasySlot.setActive(this.inventorySlots,true); }
    @Override
    public void onTabClosed() { IEasySlot.setActive(this.inventorySlots,false); }

    public void changeName(String newName) {
        if(newName.isBlank())
            return;
        this.teamAction(team -> {
            team.setName(this.getPlayer(),newName);
            if(this.isClient())
                this.send(FancyPacketMap.map().setString("changeName",newName));
        });
    }

    public void changeIcon(IconData icon) {
        this.teamAction(team -> {
            team.setCustomIcon(this.getPlayer(),icon);
            if(this.isClient())
                this.send(FancyPacketMap.map().set("changeIcon",LCFancyPacketTypes.ICON,icon));
        });
    }

    public void setIconShowsCount(boolean iconShowsCount) {
        this.teamAction(team -> {
            team.setIconShowsMemberCount(this.getPlayer(),iconShowsCount);
            if(this.isClient())
                this.send(FancyPacketMap.map().setBoolean("iconShowsCount",iconShowsCount));
        });
    }

    @Override
    public void handleMessage(FancyPacketMap message) {
        if(message.contains("changeName"))
            this.changeName(message.getString("changeName"));
        if(message.contains("changeIcon"))
            this.changeIcon(message.get("changeIcon",LCFancyPacketTypes.ICON,IconData.empty()));
        if(message.contains("iconShowsCount"))
            this.setIconShowsCount(message.getBoolean("iconShowsCount"));
    }

}