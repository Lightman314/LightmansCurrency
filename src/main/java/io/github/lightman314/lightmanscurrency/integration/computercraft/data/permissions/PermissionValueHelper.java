package io.github.lightman314.lightmanscurrency.integration.computercraft.data.permissions;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import io.github.lightman314.lightmanscurrency.api.trader.permissions.Permission;
import io.github.lightman314.lightmanscurrency.api.trader.permissions.PermissionType;
import net.minecraft.core.HolderLookup;

import javax.annotation.Nullable;

public interface PermissionValueHelper {

    @Nullable
    Object tryParsePermission(Permission<?> permission, Object value, HolderLookup.Provider registryAccess) throws LuaException;
    @Nullable
    Object tryParsePermissionArgument(Permission<?> permission, IArguments args,int index,HolderLookup.Provider registryAccess) throws LuaException;

    interface ByType extends PermissionValueHelper {
        @Nullable
        default Object tryParsePermission(Permission<?> permission, Object value, HolderLookup.Provider registryAccess) throws LuaException { return this.tryParsePermission(permission.getType(),value,registryAccess); }
        @Nullable
        Object tryParsePermission(PermissionType<?> type, Object value, HolderLookup.Provider registryAccess) throws LuaException;

        @Override
        @Nullable
        default Object tryParsePermissionArgument(Permission<?> permission,IArguments args,int index,HolderLookup.Provider registryAccess) throws LuaException { return this.tryParsePermissionArgument(permission.getType(),args,index,registryAccess); }
        @Nullable
        Object tryParsePermissionArgument(PermissionType<?> type,IArguments args,int index,HolderLookup.Provider registryAccess) throws LuaException;
    }

}