package io.github.lightman314.lightmanscurrency.api.client.gui.widget.text;

import com.google.common.primitives.Ints;
import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.FancyWidget;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.interfaces.IScrollListener;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.scrolling.IScrollable;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenPosition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ScrollingTextDisplay extends FancyWidget implements IScrollable, IScrollListener {

    public static final int LINE_HEIGHT = 12;

    private float scroll = 0f;

    private final int backgroundColor;
    private final int textColor;
    private final boolean textShadows;
    private final Supplier<List<? extends Component>> lines;

    private List<FormattedCharSequence> lineCache = new ArrayList<>();
    private int totalHeight = 0;

    private final Font font;

    public ScrollingTextDisplay(Builder builder) {
        super(builder);
        this.backgroundColor = builder.backgroundColor;
        this.textColor = builder.textColor;
        this.textShadows = builder.shadows;
        this.lines = builder.lines;
        this.font = Minecraft.getInstance().font;
    }

    @Override
    protected void renderTickInternal(ScreenPosition mousePos) {
        this.lineCache = new ArrayList<>();
        for(Component line : this.lines.get())
            this.lineCache.addAll(this.font.split(line,this.width - 4));
        this.totalHeight = this.lineCache.size() * LINE_HEIGHT;
    }

    @Override
    public int getScroll() { return Ints.saturatedCast(Math.round(this.scroll)); }
    @Override
    public void setScroll(int scroll) { this.scroll = scroll; }
    @Override
    public int getMaxScroll() { return Math.max(0,this.totalHeight - this.height); }
    @Override
    public IScrollListener buildScrollListener() { return this; }
    @Override
    public boolean onMouseScrolled(int mouseX,int mouseY,double deltaX,double deltaY) {
        if(deltaY != 0f && this.isMouseOver(mouseX,mouseY)) {
            this.scroll = IScrollable.handlePreciseScrolling(this.scroll,this.getMaxScroll(),(float)deltaY);
            return true;
        }
        return false;
    }

    @Override
    protected void extractRenderState(FancyGuiExtractor gui,ScreenArea area) {
        gui.fill(area,this.backgroundColor);

        gui.enableScissor(area.atOrigin());
        int y = 1 + Math.round(this.scroll) * -1;
        for (FormattedCharSequence formattedCharSequence : this.lineCache) {
            //Don't render if we're above the top
            if (y < -10) {
                y += LINE_HEIGHT;
                continue;
            }
            gui.text(formattedCharSequence, 2, y,this.textColor,this.textShadows);
            y += LINE_HEIGHT;
            //Stop rendering after we're below the floor
            if(y > this.height)
                break;
        }
        gui.disableScissor();
    }

    public static Builder builder() { return new Builder(); }

    public static final class Builder extends FancyWidget.FlexibleSizeBuilder<Builder,ScrollingTextDisplay> {

        private Builder() { super(100,100); }

        private int backgroundColor = 0xFF000000;
        private int textColor = 0xFFFFFFFF;
        private boolean shadows = false;
        private Supplier<List<? extends Component>> lines = List::of;

        public Builder withBackgroundColor(int color) { this.backgroundColor = color; return this; }
        public Builder withTextColor(int color) { this.textColor = color; return this; }
        public Builder withTextShadows(boolean shadows) { this.shadows = shadows; return this; }

        public Builder withText(Supplier<List<? extends Component>> lines) { this.lines = lines; return this; }

        @Override
        protected Builder getSelf() { return this; }
        @Override
        public ScrollingTextDisplay build() { return new ScrollingTextDisplay(this); }

    }

}
