package io.github.lightman314.lightmanscurrency.api.icon.builtin;

import com.mojang.serialization.MapCodec;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.icon.IconType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.List;

public class MultiIcon extends IconData {

    private static final int LIMIT = 256;

    private static final MapCodec<MultiIcon> MAP_CODEC = IconData.CODEC.listOf(1,LIMIT)
            .fieldOf("icons").xmap(MultiIcon::of,mi -> mi.icons);
    private static final StreamCodec<RegistryFriendlyByteBuf,MultiIcon> STREAM_CODEC = IconData.STREAM_CODEC
            .apply(ByteBufCodecs.list(LIMIT)).map(MultiIcon::of,mi -> mi.icons);

    public static final IconType<MultiIcon> TYPE = new IconType<>(MAP_CODEC,STREAM_CODEC);

    public final List<IconData> icons;
    private MultiIcon(List<IconData> icons) {
        this.icons = List.copyOf(icons);
        assertValidList(this.icons);
    }

    @Override
    public IconType<?> getType() { return TYPE; }
    @Override
    protected boolean equals(IconData icon) { return icon instanceof MultiIcon i && i.icons.equals(this.icons); }
    @Override
    protected int hash() { return this.icons.hashCode(); }

    private static void assertValidList(List<IconData> icons) throws IllegalArgumentException {
        if(icons.size() > LIMIT)
            throw new IllegalArgumentException("Cannot make a MultiIcon with more than " + LIMIT + " children!");
        for(IconData icon : icons)
        {
            if(icons instanceof MultiIcon)
                throw new IllegalArgumentException("Cannot nest another MultiIcon within a multi-icon");
        }
    }

    public static MultiIcon of(IconData... icons) { return of(List.of(icons)); }
    public static MultiIcon of(List<IconData> icons) {
        //Unpack any child multi-icons
        List<IconData> result = new ArrayList<>();
        for(IconData icon : icons)
        {
            if(result.size() >= LIMIT)
                break;
            safeAdd(result,icon);
        }
        return new MultiIcon(result);
    }

    public MultiIcon withAdditional(IconData newIcon) {
        List<IconData> newList = new ArrayList<>(this.icons);
        safeAdd(newList,newIcon);
        if(newList.size() == this.icons.size())
            return this;
        return of(newList);
    }

    private static void safeAdd(List<IconData> list,IconData icon) {
        if(list.size() >= LIMIT)
            return;
        if(icon instanceof MultiIcon multi) {
            for(IconData child : multi.icons)
                safeAdd(list,child);
        }
        else
            list.add(icon);
    }

}
