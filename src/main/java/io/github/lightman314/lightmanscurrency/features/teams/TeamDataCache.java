package io.github.lightman314.lightmanscurrency.features.teams;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.api.data.FancyData;
import io.github.lightman314.lightmanscurrency.api.data.FancyDataType;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCFancyPacketTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.*;

public class TeamDataCache extends FancyData {

    private static final Codec<TeamDataCache> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Codec.LONG.fieldOf("nextID").forGetter(d -> d.nextID),
            LCTeamImpl.CODEC.listOf().fieldOf("teams").forGetter(TeamDataCache::getAllTeams)
    ).apply(builder,TeamDataCache::new));

    public static final FancyDataType<TeamDataCache> TYPE = new FancyDataType<>("team_data",TeamDataCache::new,CODEC);

    @Override
    public FancyDataType<?> getType() { return TYPE; }

    private long nextID = 0;
    private final Map<Long, LCTeamImpl> teamData = new HashMap<>();
    private Set<Long> changedTeams = new HashSet<>();
    private TeamDataCache() {}
    private TeamDataCache(long nextID,List<LCTeamImpl> data) {
        this.nextID = nextID;
        data.forEach((team) -> this.teamData.put(team.getID(),this.attachTeam(team)));
    }

    private void setTeamChanged(@Nullable LCTeamImpl team,boolean sendPacket) {
        if(team == null || this.isClient())
            return;
        this.setChanged();
        if(sendPacket)
            this.changedTeams.add(team.getID());
    }

    @Nullable
    public LCTeamImpl getTeam(long teamID) { return this.teamData.get(teamID); }
    public List<LCTeamImpl> getAllTeams() { return List.copyOf(this.teamData.values()); }

    @Nullable
    public LCTeamImpl createTeam(Player owner, String name) {
        if(this.isClient())
            return null;
        LCTeamImpl newTeam = new LCTeamImpl(PlayerReference.of(owner),name,this.nextID++);
        this.attachTeam(newTeam);
        this.teamData.put(newTeam.getID(),newTeam);
        this.sendPacketToAll(this.getCreationPacket(newTeam));
        this.setChanged();
        return newTeam;
    }

    private LCTeamImpl attachTeam(LCTeamImpl team) {
        return team.setSidedContext(this).withListener(this::setTeamChanged);
    }

    public void disbandTeam(LCTeamImpl team) {
        if(this.isClient())
            return;
        this.setTeamChanged(this.teamData.remove(team.getID()),true);
    }

    @Override
    public void onPlayerJoin(ServerPlayer player) {
        for(LCTeamImpl team : this.getAllTeams())
            this.sendPacket(player,this.getCreationPacket(team));
    }

    private FancyPacketMap getCreationPacket(LCTeamImpl team) { return this.getUpdatePacket(team.getID(),team.getInitialPacket()); }
    private FancyPacketMap getUpdatePacket(long teamID,FancyPacketMap data) {
        return FancyPacketMap.map()
                .setMap("update",FancyPacketMap.map()
                        .setLong("id",teamID)
                        .setMap("data",data));
    }

    @Override
    public void syncTick() {
        if(this.changedTeams.isEmpty())
            return;
        Set<Long> changed = this.changedTeams;
        this.changedTeams = new HashSet<>();
        List<Long> deleted = new ArrayList<>();
        for(long id : changed) {
            LCTeamImpl team = this.teamData.get(id);
            if(team == null)
                deleted.add(id);
            else
                this.sendPacketToAll(this.getUpdatePacket(id,team.getAndClearChanges()));
        }
        if(!deleted.isEmpty())
            this.sendPacketToAll(FancyPacketMap.map().setList("deleted",LCFancyPacketTypes.LONG,deleted));
    }

    @Override
    protected void handleSyncPacket(FancyPacketMap data) {
        for(long deleted : data.getList("deleted",LCFancyPacketTypes.LONG))
            this.teamData.remove(deleted);
        if(data.contains("update")) {
            FancyPacketMap entry = data.getMap("update");
            long id = entry.getLong("id",-1);
            if(id < 0)
                return;
            FancyPacketMap update = entry.getMap("data");
            LCTeamImpl team = this.teamData.get(id);
            if(team == null) {
                LightmansCurrency.LogDebug("Creating new team with id " + id + " on the client!");
                team = this.attachTeam(new LCTeamImpl(id));
                this.teamData.put(id,team);
            }
            team.handlePacket(update);
        }
    }

}