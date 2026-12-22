package io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.EnumHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.api.text.TextEntryBundle;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.TraderNodeType;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.IPermissionUser;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.ISettingsMessageListener;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.ISettingsStorageIONode;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.templates.SimpleSyncedNode;
import io.github.lightman314.lightmanscurrency.api.trader.notifications.settings.ChangeMachineAccessNotification;
import io.github.lightman314.lightmanscurrency.api.trader.permissions.Permission;
import io.github.lightman314.lightmanscurrency.api.trader.permissions.TriStatePermission;
import io.github.lightman314.lightmanscurrency.api.trader.settings_storage.SettingsDisplayOutput;
import io.github.lightman314.lightmanscurrency.api.trader.settings_storage.SettingsLoadContext;
import io.github.lightman314.lightmanscurrency.api.trader.tracking.ISyncingContext;
import io.github.lightman314.lightmanscurrency.api.trader.tracking.TrackingLevel;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCPermissions;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Consumer;

public class MachineAccessNode extends SimpleSyncedNode implements IPermissionUser, ISettingsMessageListener, ISettingsStorageIONode {

    private static final Codec<Map<String,AccessLevel>> DATA_CODEC = Codec.unboundedMap(Codec.STRING,AccessLevel.CODEC);
    private static final MapCodec<MachineAccessNode> MAP_CODEC = DATA_CODEC.fieldOf("access_rules")
            .xmap(MachineAccessNode::new,MachineAccessNode::getAccessLevels);

    public static final TraderNodeType<MachineAccessNode> TYPE = TraderNodeType.simple(MachineAccessNode::new,MAP_CODEC);

    public static final TextEntry NAME = TextEntry.traderNode(TYPE);
    public static final TextEntry VALUE_ACCESS_SETTINGS = TextEntry.traderNodeValue(TYPE,"access_settings");

    public static final TextEntry BUTTON_MACHINE_STATUS = TextEntry.gui(LCApi.MODID,"trader.settings.machine_access.status");
    public static final TextEntry TOOLTIP_SELECT_MACHINE = TextEntry.tooltip(LCApi.MODID,"trader.settings.machine_access.select");

    public enum AccessLevel {
        NONE,ALLY,ADMIN;
        public static final TextEntryBundle<AccessLevel> TEXT = TextEntryBundle.of(AccessLevel.values(),"gui.lightmanscurrency.trader.machine_access.level");
        public static final Codec<AccessLevel> CODEC = EnumHelper.buildCodec(AccessLevel.class,"AccessLevel");
        public static final StreamCodec<ByteBuf,AccessLevel> STREAM_CODEC = EnumHelper.buildStreamCodec(AccessLevel.class,"AccessLevel");
        public Component getText() { return TEXT.getComponent(this); }
    }

    private final Map<String,AccessLevel> accessLevels = new HashMap<>();
    public Map<String,AccessLevel> getAccessLevels() { return Collections.unmodifiableMap(this.accessLevels); }
    private Map<String,AccessLevel> getNonEmptyAccessLevels() {
        Map<String,AccessLevel> temp = new HashMap<>();
        this.accessLevels.forEach((key,level) -> {
            if(level != AccessLevel.NONE)
                temp.put(key,level);
        });
        return temp;
    }

    private MachineAccessNode() {}
    private MachineAccessNode(Map<String,AccessLevel> data) {
        this.accessLevels.putAll(data);
    }

    private void setChanged(String key) {
        this.setChanged(builder -> builder.setEnum(key,this.accessLevels.getOrDefault(key,AccessLevel.NONE)));
    }

    @Override
    public TraderNodeType<?> getType() { return TYPE; }

    @Override
    public TrackingLevel requiredTrackingLevel() { return TrackingLevel.STORAGE; }

    @Override
    public void createSyncPacket(FancyPacketMap.Mutable builder, ISyncingContext context) {
        this.accessLevels.forEach(builder::setEnum);
    }

    @Override
    public void onDataSync(FancyPacketMap data) {
        for(String key : data.keySet())
            this.accessLevels.put(key,data.getEnum(key,AccessLevel.class,AccessLevel.NONE));
    }

    public void flagAttemptedAccess(String id) {
        if(this.accessLevels.containsKey(id))
            return;
        this.accessLevels.put(id,AccessLevel.NONE);
        this.setChanged(id);
    }

    public List<String> getAttemptedAccessors() { return List.copyOf(this.accessLevels.keySet()); }

    public AccessLevel getAccessLevel(@Nullable String id) {
        if(id == null)
            return AccessLevel.NONE;
        return this.accessLevels.getOrDefault(id,AccessLevel.NONE);
    }

    @Override
    public void addDefaultAllyPermission(Consumer<Permission<?>> handler) { handler.accept(LCPermissions.MACHINE_ACCESS_SETTINGS); }

    @Override
    public void handleSettingsChange(Player player, FancyPacketMap message) {
        TriStatePermission perm = this.getPermission(player,LCPermissions.MACHINE_ACCESS_SETTINGS);
        if(message.contains("setMachineAccess") && perm.hasLowerPermission()) {
            FancyPacketMap entry = message.getMap("setMachineAccess");
            String key = entry.getString("machine");
            AccessLevel newLevel = entry.getEnum("level",AccessLevel.class);
            //Require higher level permissions to set to admin level
            if(newLevel == AccessLevel.ADMIN && !perm.hasHigherPermission())
                return;
            if(newLevel != null && newLevel != this.getAccessLevel(key)) {
                this.accessLevels.put(key,newLevel);
                this.postInternalNotification(new ChangeMachineAccessNotification(PlayerReference.of(player),key,newLevel));
                this.setChanged(key);
            }
        }
    }

    @Override
    public void encodeSettings(ValueOutput output) {
        output.store("access_rules",DATA_CODEC,this.getNonEmptyAccessLevels());
    }

    @Override
    public void decodeSettings(ValueInput data, SettingsLoadContext context) {
        TriStatePermission perm = context.getPermission(LCPermissions.MACHINE_ACCESS_SETTINGS);
        if(perm.hasLowerPermission()) {
            data.read("access_rules",DATA_CODEC).orElse(Map.of()).forEach((key,level) -> {
                AccessLevel currentLevel = this.getAccessLevel(key);
                //Nothing to change
                if(level == currentLevel)
                    return;
                if(level == AccessLevel.ADMIN && !perm.hasHigherPermission()) {
                    //Allow it to remain at admin level even if the current player doesn't have the required permissions
                    //Otherwise cap it out at ally level access since that's all this player has permission to define it as
                    level = AccessLevel.ALLY;
                }
                //Change the access level
                this.accessLevels.put(key,level);
                this.setChanged(key);
            });
        }
    }

    @Override
    public void appendDisplay(ValueInput data, SettingsDisplayOutput output) {
        output.acceptTitle(NAME);
        output.acceptEntry(VALUE_ACCESS_SETTINGS,data.read("access_rules",DATA_CODEC).orElse(Map.of()).size());
    }

}