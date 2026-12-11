package io.github.lightman314.lightmanscurrency.api.client.gui.helpers;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.client.gui.sprites.HorizontalSizedSprite;
import io.github.lightman314.lightmanscurrency.api.client.gui.sprites.SizedSprite;
import io.github.lightman314.lightmanscurrency.api.client.gui.sprites.VerticalSizedSprite;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenPosition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public final class FancyGuiExtractor {

    public static final WidgetSprites DEFAULT_BUTTON_SPRITES = new WidgetSprites(
            Identifier.withDefaultNamespace("widget/button"),
            Identifier.withDefaultNamespace("widget/button_disabled"),
            Identifier.withDefaultNamespace("widget/button_highlighted")
    );

    public static final Identifier SLOT_HIGHLIGHT_BACK_SPRITE = Identifier.withDefaultNamespace("container/slot_highlight_back");
    public static final Identifier SLOT_HIGHLIGHT_FRONT_SPRITE = Identifier.withDefaultNamespace("container/slot_highlight_front");

    public static final Identifier SLOT_NORMAL = Identifier.withDefaultNamespace("container/slot");
    public static final Identifier SLOT_YELLOW = LCApi.id("container/slot_yellow");
    public static final Identifier SLOT_GREEN = LCApi.id("container/slot_green");

    private final GuiGraphicsExtractor gui;
    public GuiGraphicsExtractor getGui() { return this.gui; }
    public Matrix3x2fStack getPose() { return this.gui.pose(); }
    private final ScreenPosition mousePos;
    public ScreenPosition getMousePos() { return this.mousePos; }
    public ScreenPosition getRelativeMousePos() { return this.mousePos.relativeTo(this.getOffset()); }
    private final float partial;
    public float getPartialTicks() { return this.partial; }
    private final Minecraft mc = Minecraft.getInstance();
    public Minecraft minecraft() { return this.mc; }

    private final List<ScreenPosition> offset = new ArrayList<>();
    public ScreenPosition getOffset() { return this.offset.isEmpty() ? ScreenPosition.ZERO : this.offset.getLast(); }
    public ScreenPosition getPosition(int x,int y) { return this.getOffset().offset(x,y); }
    public ScreenPosition getPosition(ScreenPosition position) { return this.getOffset().offset(position); }

    private final Font font = Minecraft.getInstance().font;
    public Font getFont() { return this.font; }

    public FancyGuiExtractor(GuiGraphicsExtractor gui,float partial) { this(gui,-1,-1,partial); }
    public FancyGuiExtractor(GuiGraphicsExtractor gui,int mouseX,int mouseY,float partial)
    {
        this.gui = gui;
        this.mousePos = ScreenPosition.of(mouseX,mouseY);
        this.partial = partial;
    }

    public String fitTextToWidth(Component text,int width) {
        String shortenedText = text.getString();
        if(this.font.width(shortenedText) <= width)
            return text.getString();
        while(!shortenedText.isEmpty() && this.font.width(shortenedText + "...") > width)
            shortenedText = shortenedText.substring(0,shortenedText.length() - 1);
        return shortenedText;
    }

    //Offset push/pops
    public FancyGuiExtractor push(ScreenPosition position) { this.offset.add(position); return this; }
    public FancyGuiExtractor pushZero() { return this.push(ScreenPosition.ZERO); }
    public FancyGuiExtractor popPush(ScreenPosition position) { return this.pop().push(position); }
    public FancyGuiExtractor pop() { this.offset.removeLast(); return this; }

    //Scissor
    public void enableScissor(ScreenArea area) { this.enableScissor(area.x,area.y,area.width,area.height); }
    public void enableScissor(int x,int y,int width,int height) {
        ScreenPosition p = this.getPosition(x,y);
        this.gui.enableScissor(p.x,p.y,p.x + width,p.y + height);
    }
    public void disableScissor() { this.gui.disableScissor(); }
    public boolean pointInScissor(int x,int y) {
        ScreenPosition p = this.getPosition(x,y);
        return this.gui.containsPointInScissor(p.x,p.y);
    }

    public void fill(ScreenArea area,int color) { this.fill(RenderPipelines.GUI,area,color); }
    public void fill(RenderPipeline pipeline,ScreenArea area,int color) {
        this.push(area.pos);
        this.fill(RenderPipelines.GUI,0,0,area.width,area.height,color);
        this.pop();
    }
    public void fill(int x,int y,int width,int height,int color) { this.fill(RenderPipelines.GUI,x,y,width,height,color);}
    public void fill(RenderPipeline pipeline,int x,int y,int width,int height,int color) {
        ScreenPosition p = this.getPosition(x,y);
        this.gui.fill(pipeline,p.x,p.y,p.x + width,p.y + height,color);
    }

    //Text
    public void text(String text,int x,int y,int color,boolean shadow) {
        ScreenPosition p = this.getPosition(x,y);
        this.gui.text(this.font,text,p.x,p.y,color,shadow);
    }
    public void text(FormattedCharSequence text,int x,int y,int color,boolean shadow) {
        ScreenPosition p = this.getPosition(x,y);
        this.gui.text(this.font,text,p.x,p.y,color,shadow);
    }
    public void text(Component text,int x,int y,int color,boolean shadow) {
        ScreenPosition p = this.getPosition(x,y);
        this.gui.text(this.font,text,p.x,p.y,color,shadow);
    }
    public void centeredText(String text,int centerX,int y,int color,boolean shadow) {
        ScreenPosition p = this.getPosition(centerX,y);
        this.gui.text(this.font,text,p.x - (this.font.width(text) / 2),p.y,color,shadow);
    }
    public void centeredText(FormattedCharSequence text,int centerX,int y,int color,boolean shadow) {
        ScreenPosition p = this.getPosition(centerX,y);
        this.gui.text(this.font,text,p.x - (this.font.width(text) / 2),p.y,color,shadow);
    }
    public void centeredText(Component text,int centerX,int y,int color,boolean shadow) {
        ScreenPosition p = this.getPosition(centerX,y);
        this.gui.text(this.font,text,p.x - (this.font.width(text) / 2),p.y,color,shadow);
    }

    public void centeredTextWithWordWrap(String text,int centerX,int y,int width,int color,boolean shadow) {
        this.centeredTextWithWordWrap(Component.literal(text),centerX,y,width,centerX,shadow);
    }
    public void centeredTextWithWordWrap(Component text,int centerX,int y,int width,int color,boolean shadow) {
        for(FormattedCharSequence line : this.font.split(text,width)) {
            this.centeredText(line,centerX,y,color,shadow);
            y += 10;
        }
    }
    public void textWithWordWrap(FormattedText text,int x,int y,int width,int color,boolean shadow) {
        ScreenPosition p = this.getPosition(x,y);
        int yOff = 0;
        for(FormattedCharSequence line : this.font.split(text,width))
        {
            this.gui.text(this.font,line,p.x,p.y + yOff,color,shadow);
            yOff += this.font.lineHeight;
        }
    }
    public void textWithScrollingOverflow(String text,int x,int y,int width,int color,boolean shadow) { this.textWithScrollingOverflow(Component.literal(text),x,y,width,color,shadow); }
    public void textWithScrollingOverflow(Component text,int x,int y,int width,int color,boolean shadow) {
        if(this.font.width(text) > width) //Give a little extra space in the y-direction in case of sprites
            this.scrollingText(text,x,y - 4,width,this.font.lineHeight + 7,color,shadow);
        else
            this.text(text,x,y,color,shadow);
    }
    public void scrollingText(Component text,int x, int y, int width, int height, int color,boolean shadow) {

        //Calculate the text position
        int textTop = (y + (y + height) - this.font.lineHeight) / 2 + 1;
        int lineWidth = this.font.width(text);
        if(lineWidth > width)
        {
            //Enable scissor for the area
            this.enableScissor(x,y,width,height);
            //Calculate the scrolling
            int maxPosition = lineWidth - width;
            double time = Util.getMillis() / 1000.0;
            double period = Math.max(maxPosition * 0.5, 3.0);
            double alpha = Math.sin((Math.PI / 2) * Math.cos((Math.PI * 2) * time / period)) / 2.0 + 0.5;
            double pos = Mth.lerp(alpha,0.0,maxPosition);
            //Render the text
            this.text(text,x - (int)pos,textTop,color,shadow);
            //Disable scissor
            this.disableScissor();
        }
        else
        {
            //Otherwise just draw the text centered
            this.centeredText(text,x + (width / 2),textTop,color,shadow);
        }
    }

    public ActiveTextCollector textRendererForWidget(AbstractWidget owner,GuiGraphicsExtractor.HoveredTextEffects effects) { return this.gui.textRendererForWidget(owner,effects); }
    public ActiveTextCollector textRenderer() { return this.gui.textRenderer(); }
    public ActiveTextCollector textRenderer(GuiGraphicsExtractor.HoveredTextEffects effects) { return this.gui.textRenderer(effects); }

    //Blit
    public void blit(Identifier texture,int x,int y,int u,int v,int width,int height) { this.blit(RenderPipelines.GUI_TEXTURED,texture,x,y,u,v,width,height,256,256); }
    public void blit(Identifier texture,int x,int y,int u,int v,int width,int height,int textureWidth,int textureHeight) { this.blit(RenderPipelines.GUI_TEXTURED,texture,x,y,u,v,width,height,textureWidth,textureHeight); }
    public void blit(RenderPipeline pipeline,Identifier texture,int x,int y,int u,int v,int width,int height,int textureWidth,int textureHeight) {
        ScreenPosition p = this.getPosition(x,y);
        this.gui.blit(pipeline,texture,p.x,p.y,u,v,width,height,textureWidth,textureHeight);
    }
    public void blitButtonSprite(int x,int y,int width,int height,boolean active,boolean hoveredOrFocused) { this.blitButtonSprite(x,y,width,height,active,hoveredOrFocused,-1); }
    public void blitButtonSprite(int x,int y,int width,int height,boolean active,boolean hoveredOrFocused,int color) {
        this.blitSprite(DEFAULT_BUTTON_SPRITES.get(active,hoveredOrFocused),x,y,width,height,color);
    }
    public void blitSprite(Identifier sprite,ScreenArea area) { this.blitSprite(RenderPipelines.GUI_TEXTURED,sprite,area); }
    public void blitSprite(RenderPipeline pipeline,Identifier sprite,ScreenArea area) {
        this.push(area.pos);
        this.blitSprite(pipeline,sprite,0,0,area.width,area.height);
        this.pop();
    }
    public void blitSprite(Identifier sprite,ScreenArea area,int color) { this.blitSprite(RenderPipelines.GUI_TEXTURED,sprite,area,color); }
    public void blitSprite(RenderPipeline pipeline,Identifier sprite,ScreenArea area,int color) {
        this.push(area.pos);
        this.blitSprite(pipeline,sprite,0,0,area.width,area.height,color);
        this.pop();
    }
    public void blitSprite(Identifier sprite,int x,int y,int width,int height) { this.blitSprite(RenderPipelines.GUI_TEXTURED,sprite,x,y,width,height); }
    public void blitSprite(RenderPipeline pipeline,Identifier sprite,int x,int y,int width,int height) {
        ScreenPosition p = this.getPosition(x,y);
        this.gui.blitSprite(pipeline,sprite,p.x,p.y,width,height);
    }
    public void blitSprite(Identifier sprite,int x,int y,int width,int height,int color) { this.blitSprite(RenderPipelines.GUI_TEXTURED,sprite,x,y,width,height,color); }
    public void blitSprite(RenderPipeline pipeline,Identifier sprite,int x,int y,int width,int height,int color) {
        ScreenPosition p = this.getPosition(x,y);
        this.gui.blitSprite(pipeline,sprite,p.x,p.y,width,height,color);
    }
    public void blitSprite(TextureAtlasSprite sprite, int x, int y, int width, int height) { this.blitSprite(RenderPipelines.GUI_TEXTURED,sprite,x,y,width,height); }
    public void blitSprite(RenderPipeline pipeline,TextureAtlasSprite sprite,int x,int y,int width,int height) {
        ScreenPosition p = this.getPosition(x,y);
        this.gui.blitSprite(pipeline,sprite,p.x,p.y,width,height);
    }

    //Sized Sprite quick-blits
    public void blitSprite(SizedSprite sprite,int x,int y) { this.blitSprite(RenderPipelines.GUI_TEXTURED,sprite,x,y); }
    public void blitSprite(RenderPipeline pipeline,SizedSprite sprite,int x,int y) {
        this.blitSprite(pipeline,sprite.sprite(),x,y,sprite.width(),sprite.height());
    }
    public void blitSprite(SizedSprite sprite,int x,int y,int color) { this.blitSprite(RenderPipelines.GUI_TEXTURED,sprite,x,y,color); }
    public void blitSprite(RenderPipeline pipeline,SizedSprite sprite,int x,int y,int color) {
        this.blitSprite(pipeline,sprite.sprite(),x,y,sprite.width(),sprite.height(),color);
    }
    public void blitSprite(SizedSprite sprite,int x,int y,boolean active,boolean hovered) { this.blitSprite(RenderPipelines.GUI_TEXTURED,sprite,x,y,active,hovered); }
    public void blitSprite(RenderPipeline pipeline,SizedSprite sprite,int x,int y,boolean active,boolean hovered) {
        if(sprite instanceof SizedSprite.WithContext c)
            c.defineContext(active,hovered);
        this.blitSprite(pipeline,sprite.sprite(),x,y,sprite.width(),sprite.height());
    }
    public void blitSprite(SizedSprite sprite,int x,int y,int color,boolean active,boolean hovered) { this.blitSprite(RenderPipelines.GUI_TEXTURED,sprite,x,y,color,active,hovered); }
    public void blitSprite(RenderPipeline pipeline,SizedSprite sprite,int x,int y,int color,boolean active,boolean hovered) {
        if(sprite instanceof SizedSprite.WithContext c)
            c.defineContext(active,hovered);
        this.blitSprite(pipeline,sprite.sprite(),x,y,sprite.width(),sprite.height(),color);
    }

    public void blitSpriteFadeHoriz(SizedSprite sprite,int x,int y,float progress) { this.blitSpriteFadeHoriz(RenderPipelines.GUI_TEXTURED,sprite,x,y,progress); }
    public void blitSpriteFadeHoriz(RenderPipeline pipeline,SizedSprite sprite,int x,int y,float progress) {
        ScreenPosition p = this.getPosition(x,y);
        int progressWidth = Mth.ceil(progress * (float)sprite.width());
        this.gui.blitSprite(pipeline,sprite.sprite(),sprite.width(),sprite.height(),0,0,p.x,p.y,progressWidth,sprite.height());
    }

    public void blitSpriteFadeVert(SizedSprite sprite,int x,int y,float progress) { this.blitSpriteFadeVert(RenderPipelines.GUI,sprite,x,y,progress); }
    public void blitSpriteFadeVert(RenderPipeline pipeline,SizedSprite sprite,int x,int y,float progress) {
        ScreenPosition p = this.getPosition(x,y);
        int height = Mth.ceil(progress * (float)sprite.height());
        this.gui.blitSprite(pipeline,sprite.sprite(),sprite.width(),sprite.height(),0,0,p.x,p.y,sprite.width(),height);
    }

    //Horizontal Sprite quick-blits
    public void blitSprite(HorizontalSizedSprite sprite, int x, int y,int width) { this.blitSprite(RenderPipelines.GUI_TEXTURED,sprite,x,y,width); }
    public void blitSprite(RenderPipeline pipeline,HorizontalSizedSprite sprite,int x,int y,int width) {
        this.blitSprite(pipeline,sprite.sprite(),x,y,width,sprite.height());
    }
    public void blitSprite(HorizontalSizedSprite sprite,int x,int y,int width,int color) { this.blitSprite(RenderPipelines.GUI_TEXTURED,sprite,x,y,width,color); }
    public void blitSprite(RenderPipeline pipeline,HorizontalSizedSprite sprite,int x,int y,int width,int color) {
        this.blitSprite(pipeline,sprite.sprite(),x,y,width,sprite.height(),color);
    }
    public void blitSprite(HorizontalSizedSprite sprite,int x,int y,int width,boolean active,boolean hovered) { this.blitSprite(RenderPipelines.GUI_TEXTURED,sprite,x,y,width,active,hovered); }
    public void blitSprite(RenderPipeline pipeline,HorizontalSizedSprite sprite,int x,int y,int width,boolean active,boolean hovered) {
        if(sprite instanceof HorizontalSizedSprite.WithContext c)
            c.defineContext(active,hovered);
        this.blitSprite(pipeline,sprite.sprite(),x,y,width,sprite.height());
    }
    public void blitSprite(HorizontalSizedSprite sprite,int x,int y,int width,int color,boolean active,boolean hovered) { this.blitSprite(RenderPipelines.GUI_TEXTURED,sprite,x,y,width,color,active,hovered); }
    public void blitSprite(RenderPipeline pipeline,HorizontalSizedSprite sprite,int x,int y,int width,int color,boolean active,boolean hovered) {
        if(sprite instanceof HorizontalSizedSprite.WithContext c)
            c.defineContext(active,hovered);
        this.blitSprite(pipeline,sprite.sprite(),x,y,width,sprite.height(),color);
    }

    //Vertical Sprite quick-blits
    public void blitSprite(VerticalSizedSprite sprite, int x, int y, int height) { this.blitSprite(RenderPipelines.GUI_TEXTURED,sprite,x,y,height); }
    public void blitSprite(RenderPipeline pipeline,VerticalSizedSprite sprite,int x,int y,int height) {
        this.blitSprite(pipeline,sprite.sprite(),x,y,sprite.width(),height);
    }
    public void blitSprite(VerticalSizedSprite sprite,int x,int y,int height,int color) { this.blitSprite(RenderPipelines.GUI_TEXTURED,sprite,x,y,height,color); }
    public void blitSprite(RenderPipeline pipeline,VerticalSizedSprite sprite,int x,int y,int height,int color) {
        this.blitSprite(pipeline,sprite.sprite(),x,y,sprite.width(),height,color);
    }
    public void blitSprite(VerticalSizedSprite sprite,int x,int y,int height,boolean active,boolean hovered) { this.blitSprite(RenderPipelines.GUI_TEXTURED,sprite,x,y,height,active,hovered); }
    public void blitSprite(RenderPipeline pipeline,VerticalSizedSprite sprite,int x,int y,int height,boolean active,boolean hovered) {
        if(sprite instanceof VerticalSizedSprite.WithContext c)
            c.defineContext(active,hovered);
        this.blitSprite(pipeline,sprite.sprite(),x,y,sprite.width(),height);
    }
    public void blitSprite(VerticalSizedSprite sprite,int x,int y,int height,int color,boolean active,boolean hovered) { this.blitSprite(RenderPipelines.GUI_TEXTURED,sprite,x,y,height,color,active,hovered); }
    public void blitSprite(RenderPipeline pipeline,VerticalSizedSprite sprite,int x,int y,int height,int color,boolean active,boolean hovered) {
        if(sprite instanceof VerticalSizedSprite.WithContext c)
            c.defineContext(active,hovered);
        this.blitSprite(pipeline,sprite.sprite(),x,y,sprite.width(),height,color);
    }

    public void blitBackground(Identifier texture,ScreenArea area) {
        this.push(area.pos);
        this.blit(texture,0,0,0,0,area.width,area.height);
        this.pop();
    }

    public void blitSlot(Slot slot) { this.blitSlot(slot,SLOT_NORMAL);}
    public void blitSlot(Slot slot,Identifier sprite) { if(slot.isActive()) this.blitSlot(slot.x - 1,slot.y - 1,sprite); }
    public void blitSlot(int x,int y) { this.blitSlot(x,y,SLOT_NORMAL); }
    public void blitSlot(int x,int y,Identifier sprite) { this.blitSprite(sprite,x,y,18,18); }
    public void blitSlot(ScreenPosition position) { this.blitSlot(position,SLOT_NORMAL); }
    public void blitSlot(ScreenPosition position,Identifier sprite) { this.blitSprite(sprite,position.x,position.y,18,18); }
    public void blitSlots(List<? extends Slot> slots) { this.blitSlots(slots,SLOT_NORMAL); }
    public void blitSlots(List<? extends Slot> slots,Identifier sprite) {
        for(Slot s : slots)
            this.blitSlot(s,sprite);
    }

    public void blitSlotHighlightBack(ScreenPosition position) { this.blitSlotHighlightBack(position.x,position.y);}
    public void blitSlotHighlightBack(int x,int y) {
        this.blitSprite(SLOT_HIGHLIGHT_BACK_SPRITE,x - 3,y - 3,24,24);
    }
    public void blitSlotHighlightFront(ScreenPosition position) { this.blitSlotHighlightFront(position.x,position.y); }
    public void blitSlotHighlightFront(int x,int y) {
        this.blitSprite(SLOT_HIGHLIGHT_FRONT_SPRITE,x - 3,y - 3,24,24);
    }

    //Items
    public void item(ItemStack item,int x,int y) { this.item(item,x,y,null); }
    public void item(ItemStack item,ScreenPosition position) { this.item(item,position,null); }
    public void item(ItemStack item,int x,int y,@Nullable String countText) { this.item(item,ScreenPosition.of(x,y),countText); }
    public void item(ItemStack item,ScreenPosition position,@Nullable String countText) {
        ScreenPosition p = this.getPosition(position);
        this.gui.item(item,p.x,p.y);
        this.gui.itemDecorations(this.font,item,p.x,p.y,countText);
    }
    public void undecoratedItem(ItemStack item,ScreenPosition position) { this.undecoratedItem(item,position.x,position.y); }
    public void undecoratedItem(ItemStack item,int x,int y) {
        ScreenPosition p = this.getPosition(x,y);
        this.gui.fakeItem(item,p.x,p.y);
    }

    //Tooltips
    public void renderItemTooltipAtMouse(ItemStack item) {
        this.gui.setTooltipForNextFrame(this.font,item,this.mousePos.x,this.mousePos.y);
    }
    public void renderItemTooltipAtMouse(ItemStack item,Consumer<List<Component>> modifier) {
        List<Component> tooltips = Screen.getTooltipFromItem(this.mc,item);
        modifier.accept(tooltips);
        this.renderItemTooltipAtMouse(item,tooltips);
    }
    public void renderItemTooltipAtMouse(ItemStack item,List<Component> tooltips) {
        this.gui.setTooltipForNextFrame(this.font,tooltips,item.getTooltipImage(),this.mousePos.x,this.mousePos.y,item.get(DataComponents.TOOLTIP_STYLE));
    }

    public void renderPositionedItemTooltip(ItemStack item,ClientTooltipPositioner positioner) {
        this.renderPositionedItemTooltip(item,l -> {},positioner);
    }
    public void renderPositionedItemTooltip(ItemStack item,Consumer<List<Component>> modifier,ClientTooltipPositioner positioner) {
        List<Component> tooltips = Screen.getTooltipFromItem(this.mc,item);
        modifier.accept(tooltips);
        this.renderPositionedItemTooltip(item,tooltips,positioner);
    }
    public void renderPositionedItemTooltip(ItemStack item,List<Component> tooltips,ClientTooltipPositioner positioner) {
        List<FormattedCharSequence> list = tooltips.stream().map(Component::getVisualOrderText).toList();
        this.gui.setTooltipForNextFrame(this.font,list,item.getTooltipImage(),positioner,this.mousePos.x,this.mousePos.y,true,item.get(DataComponents.TOOLTIP_STYLE));
    }

    public void renderTooltipAtMouse(Component tooltip) { this.renderTooltipAtMouse(List.of(tooltip)); }
    public void renderTooltipAtMouse(List<Component> tooltip) {
        if(tooltip.isEmpty())
            return;
        this.gui.setComponentTooltipForNextFrame(this.font,tooltip,this.mousePos.x,this.mousePos.y);
    }

    public void renderPositionedTooltip(List<Component> tooltip,ClientTooltipPositioner positioner)
    {
        List<FormattedCharSequence> list = tooltip.stream().map(Component::getVisualOrderText).toList();
        this.gui.setTooltipForNextFrame(this.font,list, Optional.empty(),positioner,this.mousePos.x,this.mousePos.y,true,null);
    }

    public void submitPictureInPictureRenderState(PictureInPictureRenderState state) {
        this.gui.submitPictureInPictureRenderState(state);
    }

}