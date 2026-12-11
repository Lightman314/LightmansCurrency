package io.github.lightman314.lightmanscurrency.api.helpers.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.UUID;

import com.mojang.authlib.GameProfile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.client.ClientPlayerNameCache;
import io.github.lightman314.lightmanscurrency.api.codecs.CodecHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.ItemHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStackTemplate;
import net.neoforged.neoforge.common.UsernameCache;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import javax.annotation.Nullable;

public class PlayerReference {

    public static final Codec<PlayerReference> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                    UUIDUtil.LENIENT_CODEC.fieldOf("id").forGetter(pr -> pr.id),
                    Codec.STRING.optionalFieldOf("name","").forGetter(pr -> pr.getName(ISidedContext.LOGICAL_SERVER)),
                    Codec.BOOL.optionalFieldOf("forcedname",false).forGetter(pr -> pr.forceName)
            ).apply(builder,PlayerReference::new));
    public static final Codec<PlayerReference> READABLE_CODEC = RecordCodecBuilder.create(builder -> builder.group(
            CodecHelper.LENIENT_UUID_STRING.fieldOf("id").forGetter(pr -> pr.id),
            Codec.STRING.optionalFieldOf("name","").forGetter(pr -> pr.getName(ISidedContext.LOGICAL_SERVER)),
            Codec.BOOL.optionalFieldOf("forcedname",false).forGetter(pr -> pr.forceName)
    ).apply(builder,PlayerReference::new));

    public static final Codec<List<PlayerReference>> LIST_CODEC = CODEC.listOf().validate(list -> {
        list = new ArrayList<>(list);
        //Remove Duplicate Values
        for(int i = 0; i < list.size(); ++i)
        {
            PlayerReference pr = list.get(i);
            for(int a = i + 1; a < list.size(); ++a)
            {
                if(pr.equals(list.get(a)))
                {
                    list.remove(a);
                    a--;
                }
            }
        }
        return DataResult.success(list);
    });

    public static final StreamCodec<FriendlyByteBuf,PlayerReference> STREAM_CODEC = StreamCodec.of((buf,pr) -> { buf.writeUUID(pr.id); buf.writeUtf(pr.name); buf.writeBoolean(pr.forceName); },buf -> new PlayerReference(buf.readUUID(),buf.readUtf(),buf.readBoolean()));
    public static final StreamCodec<FriendlyByteBuf,List<PlayerReference>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());

    public static final PlayerReference NULL = new PlayerReference(new UUID(0,0),"NULL",true);

    public static final TextEntry TOOLTIP_ADD_PLAYER = TextEntry.tooltip(LCApi.MODID,"player.add");
    public static final TextEntry TOOLTIP_REMOVE_PLAYER = TextEntry.tooltip(LCApi.MODID,"player.remove");

    public final UUID id;
    private final boolean forceName;
    private String name;
    public String getName(ISidedContext context)
    {
        if(this.forceName)
            return this.name;
        if(context.isClient())
            return this.updateName(ClientPlayerNameCache.lookupName(this.id));
        else
            return this.updateName(UsernameCache.getLastKnownUsername(this.id));
    }
    private String updateName(@Nullable String name) {
        if(name != null && !name.isBlank())
            this.name = name;
        return this.name;
    }
    public Component getNameComponent(ISidedContext context) { return Component.literal(this.getName(context)); }
    public ItemStackTemplate getSkull() { return ItemHelper.skullForPlayer(this.id); }

    private PlayerReference(UUID playerID,String name,boolean forceName) {
        this.id = Objects.requireNonNull(playerID);
        this.name = Objects.requireNonNull(name);
        this.forceName = forceName;
    }
    private PlayerReference(UUID playerID,String name) { this(playerID,name,false); }

    /**
     * Used to run an action/interaction under a team's name.
     */
    public PlayerReference copyWithName(String name) { return new PlayerReference(this.id, name,true); }


    public boolean is(PlayerReference player) { return is(player.id); }

    public boolean isExact(PlayerReference player) { return this.equals(player); }

    public boolean is(GameProfile profile) { return is(profile.id()); }

    public boolean is(UUID entityID) { return entityID.equals(this.id); }

    public boolean is(Entity entity)
    {
        if(entity instanceof Player p)
            return this.is(p.getGameProfile());
        return entity.getUUID().equals(this.id);
    }

    public boolean isOnline() { return this.getPlayer() != null; }

    @Nullable
    public Player getPlayer() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if(server != null)
            return server.getPlayerList().getPlayer(this.id);
        return null;
    }

    public static PlayerReference of(UUID playerID,String name) { return new PlayerReference(playerID,name); }
    public static PlayerReference ofForcedName(UUID playerID,String name) { return new PlayerReference(playerID,name,true); }

    public static PlayerReference of(GameProfile playerProfile) { return of(playerProfile.id(),playerProfile.name()); }

    public static PlayerReference of(Entity entity)
    {
        if(entity instanceof Player player)
            return of(player.getGameProfile());
        return of(entity.getUUID(),entity.getDisplayName().getString());
    }

    @Nullable
    public static PlayerReference of(ISidedContext context,String playerName)
    {
        if(playerName.isBlank())
            return null;
        if(context.isClient())
        {
            UUID id = ClientPlayerNameCache.lookupID(playerName);
            if(id != null)
                return PlayerReference.of(id,playerName);
            //LightmansCurrency.LogWarning("Attempted to assemble a player reference from name alone on a client. Should not be doing that.");
            return null;
        }
        else {
            UUID playerID = null;
            for(Entry<UUID,String> entry : UsernameCache.getMap().entrySet())
            {
                if(entry.getValue().equalsIgnoreCase(playerName))
                    return of(entry.getKey(),playerName);
            }
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if(server != null)
            {
                GameProfile profile = server.services().profileResolver().fetchByName(playerName).orElse(null);
                if(profile != null)
                    return of(profile.id(),profile.name());
            }
        }
        return null;
    }

    public static PlayerReference dummy(String dummyName) { return new PlayerReference(new UUID(0,0),dummyName,true); }

    public static boolean isInList(List<PlayerReference> list,Entity entity) {
        return list.stream().anyMatch(p -> p.is(entity));
    }

    public static boolean isInList(List<PlayerReference> list,PlayerReference entry) {
        return list.stream().anyMatch(p -> p.is(entry));
    }

    public static boolean isInList(List<PlayerReference> list, UUID id) {
        return list.stream().anyMatch(p -> p.is(id));
    }

    public static boolean addToList(List<PlayerReference> list,PlayerReference entry) { return addToList(list,entry,false); }
    public static boolean addToList(List<PlayerReference> list,PlayerReference entry,boolean placeAtTop)
    {
        if(!isInList(list,entry))
        {
            if(placeAtTop)
                list.addFirst(entry);
            else
                list.add(entry);
            return true;
        }
        return false;
    }

    public static boolean removeFromList(List<PlayerReference> list,PlayerReference entry) { return removeFromList(list,entry.id); }

    public static boolean removeFromList(List<PlayerReference> list,UUID id)
    {
        for(int i = 0; i < list.size(); ++i)
        {
            PlayerReference pr = list.get(i);
            if(pr != null && pr.is(id))
            {
                list.remove(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean equals(Object obj) {
        if(obj == this)
            return true;
        return obj instanceof PlayerReference pr && pr.forceName == this.forceName && pr.id.equals(this.id) && (!this.forceName || this.name.equals(pr.name));
    }

    @Override
    public int hashCode() {
        if(this.forceName)
            return Objects.hash(this.id,this.name);
        return this.id.hashCode();
    }

    @Override
    public String toString() { return "PlayerReference[" + this.id + ";" + this.name + "]"; }

}