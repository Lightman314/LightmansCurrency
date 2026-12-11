package io.github.lightman314.lightmanscurrency.api.stats.interfaces;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.stats.StatKey;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import net.minecraft.network.chat.Component;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public interface StatViewer {

    TextEntry GUI_STAT_LABEL = TextEntry.gui(LCApi.MODID,"stats.label");
    TextEntry GUI_STATS_EMPTY = TextEntry.gui(LCApi.MODID,"stats.empty");

    Set<StatKey<?,?>> getStatKeys();
    default List<StatKey<?,?>> getSortedStatKeys() {
        List<StatKey<?,?>> list = new ArrayList<>(this.getStatKeys());
        list.sort(StatKey.SORTER);
        return list;
    }
    <T> T getStat(StatKey<T,?> key);
    Component getStatValueText(StatKey<?,?> key);
    @Nullable
    List<Component> getStatValueTooltip(StatKey<?,?> key);

    interface Slave extends StatViewer {

        StatViewer getStatParent();

        @Override
        default Set<StatKey<?,?>> getStatKeys() { return this.getStatParent().getStatKeys(); }
        @Override
        default List<StatKey<?,?>> getSortedStatKeys() { return this.getStatParent().getSortedStatKeys(); }
        @Override
        default <T> T getStat(StatKey<T,?> key) { return this.getStatParent().getStat(key); }
        @Override
        default Component getStatValueText(StatKey<?,?> key) { return this.getStatParent().getStatValueText(key); }
        @Nullable
        @Override
        default List<Component> getStatValueTooltip(StatKey<?,?> key) { return this.getStatParent().getStatValueTooltip(key); }
    }

}
