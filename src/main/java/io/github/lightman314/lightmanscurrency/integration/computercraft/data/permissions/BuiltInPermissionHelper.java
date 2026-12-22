package io.github.lightman314.lightmanscurrency.integration.computercraft.data.permissions;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import io.github.lightman314.lightmanscurrency.api.trader.permissions.PermissionType;
import io.github.lightman314.lightmanscurrency.api.trader.permissions.builtin.BooleanPermissionType;
import io.github.lightman314.lightmanscurrency.api.trader.permissions.builtin.EnumPermissionType;
import io.github.lightman314.lightmanscurrency.api.trader.permissions.builtin.IntegerPermissionType;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.TriState;

import javax.annotation.Nullable;

public class BuiltInPermissionHelper implements PermissionValueHelper.ByType {

    public static final PermissionValueHelper INSTANCE = new BuiltInPermissionHelper();

    private BuiltInPermissionHelper() {}

    @Override
    @Nullable
    public Object tryParsePermission(PermissionType<?> type, Object value, HolderLookup.Provider registryAccess) {
        if(type == BooleanPermissionType.INSTANCE)
            return value;
        if(type == IntegerPermissionType.INSTANCE)
            return value;
        if(type == EnumPermissionType.TRI_STATE)
            return value.toString();
        return null;
    }

    @Override
    @Nullable
    public Object tryParsePermissionArgument(PermissionType<?> type, IArguments args, int index, HolderLookup.Provider registryAccess) throws LuaException {
        if(type == BooleanPermissionType.INSTANCE)
            return args.getBoolean(index);
        if(type == IntegerPermissionType.INSTANCE)
            return args.getInt(index);
        if(type == EnumPermissionType.TRI_STATE)
            return args.getEnum(index,TriState.class);
        return null;
    }

}