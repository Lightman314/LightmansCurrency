package io.github.lightman314.lightmanscurrency.integration.computercraft.data.stats;

import dan200.computercraft.api.lua.LuaException;
import io.github.lightman314.lightmanscurrency.api.stats.StatKey;
import io.github.lightman314.lightmanscurrency.api.stats.StatType;
import net.minecraft.core.HolderLookup;

import javax.annotation.Nullable;

public interface StatValueReader {

    @Nullable
    Object tryParseStat(StatKey<?,?> key, Object value, HolderLookup.Provider registryAccess) throws LuaException;

    interface ByType extends StatValueReader {
        @Nullable
        @Override
        default Object tryParseStat(StatKey<?, ?> key, Object value, HolderLookup.Provider registryAccess) throws LuaException { return this.tryParseStat(key.type(),value,registryAccess); }
        @Nullable
        Object tryParseStat(StatType<?, ?> type, Object value, HolderLookup.Provider registryAccess) throws LuaException;
    }

}
