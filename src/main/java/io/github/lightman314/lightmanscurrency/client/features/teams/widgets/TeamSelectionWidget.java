package io.github.lightman314.lightmanscurrency.client.features.teams.widgets;

import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.AbstractMultiWidget;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.scrolling.IScrollable;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.scrolling.ScrollArea;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.scrolling.VerticalScrollBar;
import io.github.lightman314.lightmanscurrency.api.helpers.ListHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenPosition;
import io.github.lightman314.lightmanscurrency.api.teams.LCTeam;
import net.minecraft.util.ARGB;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class TeamSelectionWidget extends AbstractMultiWidget.LateChildren implements IScrollable {

    private final int rows;
    private final int backgroundColor;
    private final Supplier<List<LCTeam>> teamSource;
    private final Supplier<LCTeam> selectedTeam;
    private final Consumer<LCTeam> handler;

    protected TeamSelectionWidget(Builder builder) {
        super(builder);
        this.rows = builder.rows;
        this.backgroundColor = builder.backgroundColor;
        this.teamSource = builder.teams;
        this.selectedTeam = builder.selected;
        this.handler = builder.handler;
        if(builder.oldWidget != null)
            this.scroll = builder.oldWidget.scroll;
    }

    private List<LCTeam> teamCache = List.of();
    @Nullable
    private LCTeam selectedCache = null;

    @Override
    protected void renderTickInternal(ScreenPosition mousePos) {
        this.teamCache = this.teamSource.get();
        this.selectedCache = this.selectedTeam.get();
        this.validateScroll();
    }

    private int scroll = 0;
    @Override
    public int getScroll() { return this.scroll; }
    @Override
    public void setScroll(int scroll) { this.scroll = scroll; }
    @Override
    public int getMaxScroll() { return IScrollable.calculateMaxScroll(this.teamCache.size(),this.rows); }

    @Override
    protected void addLateChildren(ScreenArea area) {
        for(int i = 0; i < this.rows; ++i) {
            final int index = i;
            this.addChild(TeamButton.builder()
                    .atPos(area.pos.offset(0,TeamButton.HEIGHT * i))
                    .ofWidth(this.width)
                    .onPress(() -> this.onTeamSelect(index))
                    .forTeam(() -> this.getTeam(index))
                    .withSelected(() -> this.isSelected(index))
                    .visible(this::isVisible)
                    .build());
        }
        this.addChild(VerticalScrollBar.builder(this)
                .rightOf(this)
                .build());
        this.addChild(ScrollArea.builder()
                .ofArea(area)
                .forScrollable(this)
                .build());
    }

    @Override
    protected void extractRenderState(FancyGuiExtractor gui,ScreenArea area) {
        gui.fill(area,this.backgroundColor);
    }

    @Nullable
    private LCTeam getTeam(int index) { return ListHelper.getOrNull(this.teamCache,index + this.scroll); }
    private boolean isSelected(int index) {
        LCTeam team = this.getTeam(index);
        return team == this.selectedCache;
    }
    private void onTeamSelect(int index) {
        LCTeam team = this.getTeam(index);
        if(team != null)
            this.handler.accept(team);
    }

    public static Builder builder() { return new Builder(); }

    public static final class Builder extends AbstractBuilder<Builder,TeamSelectionWidget> {

        private Builder() { super(156,TeamButton.HEIGHT); }

        @Override
        protected Builder getSelf() { return this; }

        private int rows = 1;
        private Supplier<List<LCTeam>> teams = List::of;
        private Supplier<LCTeam> selected = () -> null;
        private Consumer<LCTeam> handler = t -> {};
        private int backgroundColor = ARGB.opaque(0);
        @Nullable
        private TeamSelectionWidget oldWidget = null;

        public Builder ofWidth(int width) { this.setWidth(width); return this; }
        public Builder withRows(int rows) { this.rows = rows; this.setHeight(rows * TeamButton.HEIGHT); return this; }

        public Builder withBackgroundColor(int backgroundColor) { this.backgroundColor = backgroundColor; return this; }

        public Builder withTeams(Supplier<List<LCTeam>> teams) { this.teams = teams; return this; }
        public Builder withSelected(Supplier<LCTeam> selected) { this.selected = selected; return this; }

        public Builder withHandler(Consumer<LCTeam> handler) { this.handler = handler; return this; }
        public Builder withOldWidget(@Nullable TeamSelectionWidget oldWidget) { this.oldWidget = oldWidget; return this; }

        @Override
        public TeamSelectionWidget build() { return new TeamSelectionWidget(this); }

    }

}