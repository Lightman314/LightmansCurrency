package io.github.lightman314.lightmanscurrency.api.client.gui.widget;

import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.GhostSlot;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.interfaces.IGhostSlotProvider;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.icon.ItemToIconCycler;
import io.github.lightman314.lightmanscurrency.api.icon.client.IconRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class IconDefinitionWidget extends FancyWidget implements IGhostSlotProvider {

    private final Identifier backgroundSprite;
    private final Supplier<IconData> currentIcon;
    private final Supplier<ItemStack> heldItem;
    private final Consumer<IconData> handler;

    protected IconDefinitionWidget(Builder builder) {
        super(builder);
        this.backgroundSprite = builder.backgroundSprite;
        this.currentIcon = builder.icon;
        this.heldItem = builder.heldItem;
        this.handler = builder.handler;
    }

    @Override
    public void onClick(MouseButtonEvent event,boolean doubleClick) {
        if(this.isMouseOver(event.x(),event.y()))
            this.handleItemClick(this.heldItem.get());
    }

    @Override
    protected boolean isValidClickButton(MouseButtonInfo buttonInfo) {
        //Allow both left and right-click interactions
        return buttonInfo.button() == 0 || buttonInfo.button() == 1;
    }

    @Override
    protected void extractRenderState(FancyGuiExtractor gui,ScreenArea area) {
        //Draw the background
        gui.blitSprite(this.backgroundSprite,area);
        if(this.isHovered)
            gui.blitSlotHighlightBack(0,0);
        //Now draw the icon
        IconRenderer.extractState(gui,this.currentIcon.get(),1,1);
        if(this.isHovered)
            gui.blitSlotHighlightFront(0,0);
    }

    public static Builder builder() { return new Builder(); }

    @Nullable
    @Override
    public List<GhostSlot<?>> getGhostSlots() {
        //Only has a ghost slot if this widget is active
        if(this.isActive())
            return List.of(new GhostSlot<>(this.getArea(),this::handleItemClick,ItemStack.class));
        return List.of();
    }

    private void handleItemClick(ItemStack item) {
        IconData current = this.currentIcon.get();
        IconData newIcon = ItemToIconCycler.getNextIconInCycle(item,current.asOptional());
        this.handler.accept(newIcon);
    }

    public static final class Builder extends AbstractBuilder<Builder,IconDefinitionWidget> {

        private Builder() { super(18,18); }

        @Override
        protected Builder getSelf() { return this; }

        private Identifier backgroundSprite = FancyGuiExtractor.SLOT_NORMAL;
        private Supplier<IconData> icon = IconData::empty;
        private Supplier<ItemStack> heldItem = () -> Minecraft.getInstance().player.containerMenu.getCarried();
        private Consumer<IconData> handler = i -> {};

        public Builder withBackground(Identifier sprite) { this.backgroundSprite = sprite; return this; }

        public Builder withIcon(Supplier<IconData> icon) { this.icon = icon; return this; }

        public Builder withHeldItem(AbstractContainerMenu menu) { return this.withHeldItem(menu::getCarried); }
        public Builder withHeldItem(Supplier<ItemStack> carried) { this.heldItem = carried; return this; }

        public Builder withHandler(Consumer<IconData> handler) { this.handler = handler; return this; }

        @Override
        public IconDefinitionWidget build() { return new IconDefinitionWidget(this); }
    }

}