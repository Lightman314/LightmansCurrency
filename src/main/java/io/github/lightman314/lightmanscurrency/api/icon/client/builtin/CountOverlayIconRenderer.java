package io.github.lightman314.lightmanscurrency.api.icon.client.builtin;

import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.icon.builtin.CountOverlayIcon;
import io.github.lightman314.lightmanscurrency.api.icon.client.IconRenderer;
import net.minecraft.network.chat.Component;

public class CountOverlayIconRenderer extends IconRenderer {

    public static final IconRenderer INSTANCE = new CountOverlayIconRenderer();
    private CountOverlayIconRenderer() {}

    @Override
    protected void extractRenderState(FancyGuiExtractor gui, IconData icon, int x, int y) {
        if(icon instanceof CountOverlayIcon coi) {
            Component text = coi.getText();
            int textWidth = gui.getFont().width(text);
            gui.text(text,x + 17 - textWidth,y + 9,-1,true);
        }
    }

}