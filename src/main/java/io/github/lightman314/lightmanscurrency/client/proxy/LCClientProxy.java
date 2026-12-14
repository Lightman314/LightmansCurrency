package io.github.lightman314.lightmanscurrency.client.proxy;

import com.mojang.authlib.GameProfile;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.proxy.LCProxy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public final class LCClientProxy extends LCProxy {

    public static void initialize() { setProxy(new LCClientProxy()); }

    private long timeDesync = 0;

    private LCClientProxy() {}

    @Nullable
    @Override
    public Level getDummyLevel(ISidedContext context) {
        if(context.isClient())
            return Minecraft.getInstance().level;
        return super.getDummyLevel(context);
    }

    @Override
    public boolean isSelf(Player player) { return player == Minecraft.getInstance().player; }

    @Override
    public List<GameProfile> getPlayerList(ISidedContext context) {
        if(context.isClient())
        {
            ClientPacketListener connection = Minecraft.getInstance().getConnection();
            if(connection != null)
                return connection.getListedOnlinePlayers().stream().map(PlayerInfo::getProfile).toList();
        }
        return super.getPlayerList(context);
    }

    @Nullable
    @Override
    public Player getLocalPlayer() { return Minecraft.getInstance().player; }

    @Override
    public void setTimeDesync(long offset) { this.timeDesync = offset; }
    @Override
    public long getTimeDesync() { return this.timeDesync; }

}