package io.github.lightman314.lightmanscurrency.api.client.gui.widget.trader.trade_displays;

import com.google.common.collect.ImmutableList;
import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.trader.TradeDisplayEntry;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.trader.TradeTooltipBuilder;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;

import java.util.List;

public class StackedDisplay extends TradeDisplayEntry {

    private final List<TradeDisplayEntry> entries;
    private StackedDisplay(List<TradeDisplayEntry> children) {
        this.entries = children;
    }

    public static TradeDisplayEntry of(TradeDisplayEntry... entries) { return of(List.of(entries)); }
    public static TradeDisplayEntry of(List<TradeDisplayEntry> list) {
        if(list.isEmpty())
            return EmptyDisplay.INSTANCE;
        if(list.size() == 1)
            return list.getFirst();
        for(TradeDisplayEntry entry : list) {
            if(entry instanceof ManualTooltipRender manual)
                return new ManualRender(manual,list);
        }
        return new StackedDisplay(List.copyOf(list));
    }

    @Override
    public int desiredWidth() {
        int maxWidth = 0;
        for(TradeDisplayEntry entry : this.entries)
            maxWidth = Math.max(entry.desiredWidth(),maxWidth);
        return maxWidth;
    }

    @Override
    public void extractContents(FancyGuiExtractor gui, int x, int y) {
        for(TradeDisplayEntry entry : this.entries)
            entry.extractContents(gui,x,y);
    }

    @Override
    public void appendTooltip(TradeTooltipBuilder builder) {
        for(TradeDisplayEntry entry : this.entries)
            entry.appendTooltip(builder);
    }

    private static class ManualRender extends TradeDisplayEntry.ManualTooltipRender {

        private final ManualTooltipRender tooltipRender;
        private final List<TradeDisplayEntry> entries;
        private ManualRender(ManualTooltipRender tooltipRender,List<TradeDisplayEntry> entries) {
            this.tooltipRender = tooltipRender;
            this.entries = entries;
        }

        @Override
        public void renderCustomTooltip(FancyGuiExtractor gui, TradeTooltipBuilder.Results tooltip, ClientTooltipPositioner positioner) {
            this.tooltipRender.renderCustomTooltip(gui,tooltip,positioner);
        }

        @Override
        public int desiredWidth() {
            int maxWidth = 0;
            for(TradeDisplayEntry entry : this.entries)
                maxWidth = Math.max(entry.desiredWidth(),maxWidth);
            return maxWidth;
        }

        @Override
        public void extractContents(FancyGuiExtractor gui, int x, int y) {
            for(TradeDisplayEntry entry : this.entries)
                entry.extractContents(gui,x,y);
        }

        @Override
        public void appendTooltip(TradeTooltipBuilder builder) {
            for(TradeDisplayEntry entry : this.entries)
                entry.appendTooltip(builder);
        }

        @Override
        public boolean shouldRenderTooltip() { return this.tooltipRender.shouldRenderTooltip(); }

    }

}
