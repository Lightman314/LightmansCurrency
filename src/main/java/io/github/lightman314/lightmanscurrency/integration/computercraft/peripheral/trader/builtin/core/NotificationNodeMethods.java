package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.core;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaValues;
import dan200.computercraft.api.peripheral.IComputerAccess;
import io.github.lightman314.lightmanscurrency.api.notifications.NotificationStack;
import io.github.lightman314.lightmanscurrency.api.notifications.holder.NotificationFilter;
import io.github.lightman314.lightmanscurrency.api.ownership.MemberLevel;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.NotificationNode;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCPermissions;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCArgumentHelper;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons.TraderNodeMethods;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractTraderPeripheral;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Tuple;

import java.util.ArrayList;
import java.util.List;

public class NotificationNodeMethods extends TraderNodeMethods<NotificationNode> {

    public NotificationNodeMethods(AbstractTraderPeripheral peripheral) { super(peripheral,NotificationNode.TYPE); }

    public LCLuaTable getLogs(IComputerAccess computer,IArguments args) throws LuaException {
        if(this.getPermission(computer,LCPermissions.VIEW_LOGS).isNone())
            return new LCLuaTable();
        NotificationFilter filter = NotificationFilter.NONE;
        int limit = 0;
        Tuple<Boolean,Boolean> argsLoaded = new Tuple<>(false,false);
        if(args.count() > 0) {
            if(args.count() > 2)
                throw new LuaException("Too many arguments, expected a max of 2");
            for(int i = 0; i < args.count(); ++i) {
                Object arg = args.get(i);
                if(arg instanceof Number num) {
                    if(argsLoaded.getA())
                        throw LuaValues.badArgument(i,"boolean","number");
                    limit = num.intValue();
                    argsLoaded.setA(true);
                }
                else if(arg instanceof Boolean boo) {
                    if(argsLoaded.getB())
                        throw LuaValues.badArgument(i,"number","boolean");
                    filter = boo ? NotificationNode.FILTER_SETTINGS : NotificationNode.FILTER_NORMAL;
                    argsLoaded.setB(true);
                }
                else
                    throw LuaValues.badArgument(i,"number or boolean",args.getType(i));
            }
        }
        List<NotificationStack> notifications = this.getNode().getNotifications(filter);
        if(limit <= 0)
            limit = notifications.size();
        else
            limit = Math.min(limit,notifications.size());
        List<LCLuaTable> result = new ArrayList<>();
        for(int i = 0; i < limit; ++i) {
            NotificationStack not = notifications.get(i);
            LCLuaTable entry = new LCLuaTable();
            entry.put("timestamp",not.getTimestamp());
            entry.put("count",not.getCount());
            List<String> lines = new ArrayList<>();
            for(Component line : not.getMessageLines())
                lines.add(line.getString());
            entry.put("text",LCLuaTable.fromList(lines));
            result.add(entry);
        }
        return LCLuaTable.fromList(result);
    }

    public boolean sendsToMembers() throws LuaException { return this.getNode().sendsNotificationsToMembers(); }
    public boolean setSendsToMembers(IComputerAccess computer,IArguments args) throws LuaException {
        boolean newState = args.getBoolean(0);
        if(this.getPermission(computer, LCPermissions.EDIT_SETTINGS))
            return this.getNode().setNotifyMembers(this.getFakePlayer(computer),newState);
        return false;
    }

    public boolean hasChatNotifications() throws LuaException { return this.getNode().sendsNotificationsToChat(); }
    public boolean setChatNotifications(IComputerAccess computer,IArguments args) throws LuaException {
        boolean newState = args.getBoolean(0);
        if(this.getPermission(computer,LCPermissions.EDIT_SETTINGS))
            return this.getNode().setPushToChat(this.getFakePlayer(computer),newState);
        return false;
    }

    public String getMemberNotificationLevel() throws LuaException { return this.getNode().getNotificationMemberLevel().toString(); }
    public boolean setMemberNotificationLevel(IComputerAccess computer,IArguments args) throws LuaException {
        MemberLevel newLevel = args.getEnum(0,MemberLevel.class);
        if(newLevel.isNone())
            throw LCArgumentHelper.badEnumError(args,0);
        if(this.getPermission(computer,LCPermissions.EDIT_SETTINGS))
            return this.getNode().setNotificationMemberLevel(this.getFakePlayer(computer),newLevel);
        return false;
    }

    @Override
    public void registerNodeMethods(LCPeripheralMethod.Registration registration) {
        registration.register(LCPeripheralMethod.builder("getLogs").withContext(this::getLogs));
        registration.register(LCPeripheralMethod.builder("notifiesMembers").simple(this::sendsToMembers));
        registration.register(LCPeripheralMethod.builder("setNotifiesMembers").withContext(this::setSendsToMembers));
        registration.register(LCPeripheralMethod.builder("pushesToChat").simple(this::hasChatNotifications));
        registration.register(LCPeripheralMethod.builder("setPushesToChat").withContext(this::setChatNotifications));
        registration.register(LCPeripheralMethod.builder("memberNotificationLevel").simple(this::getMemberNotificationLevel));
        registration.register(LCPeripheralMethod.builder("setMemberNotificationLevel").withContext(this::setMemberNotificationLevel));
    }

}
