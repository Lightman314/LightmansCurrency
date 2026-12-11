package io.github.lightman314.lightmanscurrency.api.stats.interfaces;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.stats.StatKey;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;

public interface StatHolder extends StatViewer,StatListener {

    TextEntry BUTTON_CLEAR_STATS = TextEntry.button(LCApi.MODID,"stats.clear");

    interface Clearable extends StatHolder {
        default void clearStats() { this.clearStats(false); }
        default void clearStats(boolean fullClear) {
            for(StatKey<?,?> key : this.getStatKeys())
                this.resetStat(key,fullClear);
        }
        default void resetStat(StatKey<?,?> key) { this.resetStat(key,false); }
        void resetStat(StatKey<?,?> key,boolean fullClear);

        interface Slave extends Clearable,StatViewer.Slave,StatListener.Slave {
            @Override
            Clearable getStatParent();
            @Override
            default void clearStats() { this.getStatParent().clearStats(); }
            @Override
            default void clearStats(boolean fullClear) { this.getStatParent().clearStats(fullClear); }
            @Override
            default void resetStat(StatKey<?,?> key) { this.getStatParent().resetStat(key); }
            @Override
            default void resetStat(StatKey<?,?> key,boolean fullClear) { this.getStatParent().resetStat(key); }
        }
    }

    interface Slave extends StatHolder, StatViewer.Slave, StatListener.Slave {
        @Override
        StatHolder getStatParent();
    }
}