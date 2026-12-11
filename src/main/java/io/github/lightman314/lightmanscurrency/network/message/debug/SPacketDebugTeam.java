package io.github.lightman314.lightmanscurrency.network.message.debug;

import com.google.gson.JsonElement;
import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.JsonHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.data.CodecInteractionHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.features.teams.LCTeamImpl;
import io.github.lightman314.lightmanscurrency.network.packet.ServerToClientPacket;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class SPacketDebugTeam extends ServerToClientPacket {

    public static final Type<SPacketDebugTeam> TYPE = sType("debug_team");
    public static final StreamCodec<ByteBuf,SPacketDebugTeam> STREAM_CODEC = ByteBufCodecs.VAR_LONG.map(SPacketDebugTeam::new,p -> p.teamID);

    private final long teamID;
    public SPacketDebugTeam(long teamID) { super(TYPE); this.teamID = teamID; }

    @Override
    protected void handle(IPayloadContext context, Player player) {
        if(LCApi.getTeamAPI().getTeam(ISidedContext.LOGICAL_CLIENT,this.teamID) instanceof LCTeamImpl team) {
            CodecInteractionHelper<JsonElement> encoder = CodecInteractionHelper.createJson(player.registryAccess());
            LightmansCurrency.LogInfo("Client Copy of " + team.getName() + ":\n" + JsonHelper.PRETTY_GSON.toJson(encoder.write(team,LCTeamImpl.CODEC)));
        }
        else
            LightmansCurrency.LogInfo("Team does not exist on the client!");
    }

}