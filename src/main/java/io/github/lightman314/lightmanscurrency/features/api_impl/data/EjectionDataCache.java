package io.github.lightman314.lightmanscurrency.features.api_impl.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.api.data.FancyData;
import io.github.lightman314.lightmanscurrency.api.data.FancyDataType;
import io.github.lightman314.lightmanscurrency.api.ejection.EjectionEntry;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ITickerServer;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.network.message.menus.SPacketSetEjectionFlag;
import net.minecraft.server.level.ServerPlayer;

import javax.annotation.Nullable;
import java.util.*;

public class EjectionDataCache extends FancyData implements ITickerServer {

    private byte timer = 0;
    private long nextID = 0;
    private final Map<Long,EjectionEntry> data = new HashMap<>();

    private static final Codec<EjectionDataCache> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Codec.LONG.fieldOf("nextID").forGetter(c -> c.nextID),
            EjectionEntry.CODEC.listOf().fieldOf("data").forGetter(EjectionDataCache::getAllValidEntries)
    ).apply(builder,EjectionDataCache::new));

    public static final FancyDataType<EjectionDataCache> TYPE = new FancyDataType<>("ejection_data",EjectionDataCache::new,CODEC,true);

    private final Map<UUID,Boolean> hasDataState = new HashMap<>();

    private EjectionDataCache() { }
    private EjectionDataCache(long nextID,List<EjectionEntry> data) {
        this.nextID = nextID;
        for(EjectionEntry e : data)
            this.data.put(e.getID(),e);
    }

    @Override
    public FancyDataType<?> getType() { return TYPE; }

    //Clear any empty entries before saving to file
    private List<EjectionEntry> getAllValidEntries() {
        this.validateEntries();
        return this.getAllEntries();
    }

    private void validateEntries() {
        for(long key : List.copyOf(this.data.keySet())) {
            EjectionEntry entry = this.data.get(key);
            if(entry.validate()) {
                LightmansCurrency.LogDebug("Ejection entry " + entry.getID() + " failed validation!");
                this.setChanged(key);
            }
        }
    }

    public List<EjectionEntry> getAllEntries() { return new ArrayList<>(this.data.values()); }

    @Nullable
    public EjectionEntry getEntry(long id) { return this.data.get(id); }

    public void addEntry(EjectionEntry entry) {
        if(this.isClient())
            return;
        entry.setID(this.nextID++);
        this.data.put(entry.getID(),entry);
        this.setChanged(entry.getID());
        LightmansCurrency.LogDebug("Added ejection entry " + entry.getID() + " with " + entry.getContents().size() + " items!");
    }

    @Override
    public void onPlayerJoin(ServerPlayer player) {
        //Calculate the state for this player specifically
        boolean hasEntries = this.getAllEntries().stream().anyMatch(e -> e.isMember(player));
        this.hasDataState.put(player.getUUID(),hasEntries);
        new SPacketSetEjectionFlag(hasEntries).sendTo(player);
    }

    @Override
    public void onPlayerLeave(ServerPlayer player) {
        this.hasDataState.remove(player.getUUID());
    }

    public void setChanged(long id) {
        this.setChanged();
        if(this.isServer() && this.data.containsKey(id)) {
            EjectionEntry entry = this.data.get(id);
            //Remove the entry if it's empty now
            if(entry == null || entry.isEmpty()) {
                LightmansCurrency.LogDebug("Removing ejection entry " + entry.getID() + " as it's now empty!");
                this.data.remove(id);
            }
        }
    }

    @Override
    public void syncTick() { }

    private void syncEntryState() {
        Map<UUID,Boolean> changedEntries = new HashMap<>();
        List<EjectionEntry> entries = this.getAllEntries();
        for(ServerPlayer player : this.getOnlinePlayers()) {
            boolean newState = entries.stream().anyMatch(e -> e.isMember(player));
            UUID id = player.getUUID();
            if(newState != this.hasDataState.get(id)) {
                changedEntries.put(id,newState);
                this.hasDataState.put(id,newState);
            }
        }
        changedEntries.forEach((player,newState) -> {
            ServerPlayer target = this.getPlayer(player);
            if(target != null)
                new SPacketSetEjectionFlag(newState).sendTo(target);
            else
                this.hasDataState.remove(player);
        });
    }

    @Override
    protected void handleSyncPacket(FancyPacketMap data) {}

    @Override
    public void serverTick() {
        if(this.timer++ >= 50) {
            //Validate entries every five seconds
            this.timer = 0;
            this.validateEntries();
            //Sync the updated entry presence state as well
            this.syncEntryState();
        }
    }

}
