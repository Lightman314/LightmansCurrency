package io.github.lightman314.lightmanscurrency.api.stats.interfaces;

import io.github.lightman314.lightmanscurrency.api.stats.StatKey;

public interface StatListener {

    <T> void addToStat(StatKey<?,T> key, T addValue);

    interface Slave extends StatListener {
        StatListener getStatParent();

        @Override
        default <T> void addToStat(StatKey<?,T> key,T addValue) { this.getStatParent().addToStat(key,addValue); }
    }

}
