package io.github.lightman314.lightmanscurrency.api.icon.client;

import io.github.lightman314.lightmanscurrency.api.LCRegistries;
import io.github.lightman314.lightmanscurrency.api.client.PairedRegistry;
import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenPosition;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.icon.IconType;
import io.github.lightman314.lightmanscurrency.api.icon.client.builtin.EmptyIconRenderer;

import javax.annotation.Nullable;

public abstract class IconRenderer {

    public static final PairedRegistry<IconType<?>,IconRenderer> REGISTRY = PairedRegistry.builder(LCRegistries.Misc.ICON_TYPE,IconRenderer.class)
            .defaultValueBuilder(IconRenderer::getEmpty).build();
    private static IconRenderer getEmpty() { return EmptyIconRenderer.INSTANCE; }

    public static void extractState(FancyGuiExtractor gui,@Nullable IconData icon,ScreenPosition position) { extractState(gui,icon,position.x,position.y); }
    public static void extractState(FancyGuiExtractor gui,@Nullable IconData icon, int x, int y) {
        if(icon == null)
            return;
        IconRenderer r = REGISTRY.getValue(icon.getType());
        r.extractRenderState(gui,icon,x,y);
    }

    protected abstract void extractRenderState(FancyGuiExtractor gui,IconData icon,int x,int y);

}