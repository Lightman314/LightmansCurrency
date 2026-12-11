package io.github.lightman314.lightmanscurrency.network.message.menus;

import io.github.lightman314.lightmanscurrency.api.world.menu.provider.FancyMenuProvider;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerMenu;
import io.github.lightman314.lightmanscurrency.network.packet.ClientToServerPacket;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class CPacketOpenTeamManagement extends ClientToServerPacket {

    public static final Type<CPacketOpenTeamManagement> TYPE = cType("open_team_management");
    private static final CPacketOpenTeamManagement INSTANCE = new CPacketOpenTeamManagement();
    public static final StreamCodec<ByteBuf,CPacketOpenTeamManagement> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    private CPacketOpenTeamManagement() { super(TYPE); }

    public static void sendToServer() { INSTANCE.send(); }

    @Override
    protected void handle(IPayloadContext context,Player player) {
        if(player.containerMenu == player.inventoryMenu)
            player.openMenu(new FancyMenuProvider((id,inv,p) -> new TeamManagerMenu(id,player)));
    }

}