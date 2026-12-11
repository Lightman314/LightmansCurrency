package io.github.lightman314.lightmanscurrency.api.icon.builtin;

import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.icon.IconType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

public class CountOverlayIcon extends IconData {

    public static final IconType<CountOverlayIcon> TYPE = new IconType<>(ComponentSerialization.CODEC.fieldOf("text").xmap(CountOverlayIcon::new,CountOverlayIcon::getText),ComponentSerialization.STREAM_CODEC.map(CountOverlayIcon::new,CountOverlayIcon::getText));

    private final Component text;
    public Component getText() { return this.text; }
    private CountOverlayIcon(Component text) { this.text = text; }

    public static CountOverlayIcon of(Component text) { return new CountOverlayIcon(text); }
    public static CountOverlayIcon of(String text) { return of(Component.literal(text)); }
    public static CountOverlayIcon of(int count) { return of(String.valueOf(count)); }

    public IconData above(IconData other) {
        if(other instanceof MultiIcon mi)
            return mi.withAdditional(this);
        return MultiIcon.of(other,this);
    }

    @Override
    public IconType<?> getType() { return TYPE; }
    @Override
    protected boolean equals(IconData icon) { return icon instanceof CountOverlayIcon other && other.text.equals(this.text); }
    @Override
    protected int hash() { return this.text.hashCode(); }

}
