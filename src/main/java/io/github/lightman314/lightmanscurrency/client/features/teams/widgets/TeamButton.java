package io.github.lightman314.lightmanscurrency.client.features.teams.widgets;

import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.sprites.LCSprites;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.button.FancyButton;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.icon.client.IconRenderer;
import io.github.lightman314.lightmanscurrency.api.ownership.Owner;
import io.github.lightman314.lightmanscurrency.api.teams.LCTeam;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.sounds.SoundManager;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class TeamButton extends FancyButton {

    public static final int HEIGHT = 20;

    public static final int TEXT_COLOR = -1;

    private final Supplier<LCTeam> teamSource;
    private final BooleanSupplier selected;

    protected TeamButton(Builder builder) {
        super(builder);
        this.teamSource = builder.team;
        this.selected = builder.selected;
    }

    private WidgetSprites getSprite() {
        if(this.selected.getAsBoolean())
            return LCSprites.BUTTON_GREEN;
        return LCSprites.BUTTON_BROWN;
    }

    @Override
    protected void extractRenderState(FancyGuiExtractor gui, ScreenArea area) {
        LCTeam team = this.teamSource.get();
        if(team == null) {
            //Set as not visible so that it won't attempt to handle the cursor
            this.visible = false;
            return;
        }
        //Render Background
        gui.blitSprite(this.getSprite().get(this.active,this.isHovered),area);
        //Render Team Icon
        IconRenderer.extractState(gui,team.getIcon(),2,2);
        //Render Team Name
        gui.textWithScrollingOverflow(team.getName(),20,2,area.width - 22,-1,false);
        //Team Owner
        gui.textWithScrollingOverflow(Owner.GUI_CURRENT_OWNER.get(team.getOwner().getName(this)),20,11,area.width - 22,-1,false);
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
        if(this.teamSource.get() == null)
            return;
        super.playDownSound(soundManager);
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder extends ButtonBuilder<Builder,TeamButton> {

        private Builder() { super(156,HEIGHT); }

        @Override
        protected Builder getSelf() { return this; }

        private Supplier<LCTeam> team = () -> null;
        private BooleanSupplier selected = () -> false;

        public Builder ofWidth(int width) { this.setWidth(width); return this; }

        public Builder forTeam(Supplier<LCTeam> team) { this.team = team; return this; }
        public Builder withSelected(BooleanSupplier selected) { this.selected = selected; return this; }

        @Override
        public TeamButton build() { return new TeamButton(this); }
    }

}
