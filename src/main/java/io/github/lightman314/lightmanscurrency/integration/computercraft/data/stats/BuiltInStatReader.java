package io.github.lightman314.lightmanscurrency.integration.computercraft.data.stats;

import dan200.computercraft.api.lua.LuaException;
import io.github.lightman314.lightmanscurrency.api.helpers.time.TimeHelper;
import io.github.lightman314.lightmanscurrency.api.money.MoneyView;
import io.github.lightman314.lightmanscurrency.api.stats.StatType;
import io.github.lightman314.lightmanscurrency.api.stats.builtin.IntegerStatType;
import io.github.lightman314.lightmanscurrency.api.stats.builtin.MoneyStatType;
import io.github.lightman314.lightmanscurrency.api.stats.builtin.TimestampStatType;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import net.minecraft.core.HolderLookup;

import javax.annotation.Nullable;

public class BuiltInStatReader implements StatValueReader.ByType {

    public static StatValueReader INSTANCE = new BuiltInStatReader();

    private BuiltInStatReader() {}

    @Nullable
    @Override
    public Object tryParseStat(StatType<?, ?> type, Object value, HolderLookup.Provider registryAccess) throws LuaException {
        //Normal ints are fine as-is
        if(type == IntegerStatType.TYPE)
            return value;
        //Money
        if(type == MoneyStatType.TYPE && value instanceof MoneyView moneyCollection)
            return LCLuaTable.fromMoney(moneyCollection,registryAccess);
        //Time
        if(type == TimestampStatType.TYPE && value instanceof Long timestamp) {
            LCLuaTable table = new LCLuaTable();
            table.put("raw",timestamp);
            table.put("text",TimeHelper.formatTime(timestamp));
            return table;
        }
        return null;
    }

}
