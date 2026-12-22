package io.github.lightman314.lightmanscurrency.client.features.ejection;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.screen.menu.FancyMenuScreen;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.scrolling.IScrollable;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.scrolling.ScrollArea;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.scrolling.VerticalScrollBar;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.features.ejection.EjectionManagerMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class EjectionManagerScreen extends FancyMenuScreen<EjectionManagerMenu> implements IScrollable {

    public static final Identifier GUI_TEXTURE = LCApi.id("textures/gui/container/ejection.png");

    public EjectionManagerScreen(EjectionManagerMenu menu,Inventory inventory,Component title) {
        super(menu,inventory,title,181,168);
    }

    @Override
    public int getScroll() { return this.menu.getScroll(); }
    @Override
    public void setScroll(int scroll) { this.menu.setScroll(scroll);}
    @Override
    public int getMaxScroll() { return this.menu.getMaxScroll(); }

    @Override
    protected void initialize(ScreenArea area) {
        //Scroll Area
        this.addChild(ScrollArea.builder()
                .ofArea(area.ofSize(area.width,71))
                .forScrollable(this)
                .build());
        //Scroll Bar
        this.addChild(VerticalScrollBar.builder(this)
                .atPos(area.pos.offset(169,17))
                .ofHeight(18 * 3)
                .alwaysShow()
                .build());
    }

    @Override
    protected void extractBackground(FancyGuiExtractor gui, ScreenArea area) {
        //Draw the background
        gui.blitBackground(GUI_TEXTURE,area);
    }


}
