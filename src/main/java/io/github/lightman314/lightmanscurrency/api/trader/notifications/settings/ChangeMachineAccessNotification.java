package io.github.lightman314.lightmanscurrency.api.trader.notifications.settings;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.notifications.Notification;
import io.github.lightman314.lightmanscurrency.api.notifications.NotificationType;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.MachineAccessNode.AccessLevel;
import io.github.lightman314.lightmanscurrency.api.trader.notifications.TraderSettingNotification;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Objects;

public class ChangeMachineAccessNotification extends TraderSettingNotification.SingleLine {

    private static final MapCodec<ChangeMachineAccessNotification> MAP_CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
            PlayerReference.CODEC.fieldOf("admin").forGetter(n -> n.player),
            Codec.STRING.fieldOf("machine").forGetter(n -> n.machine),
            AccessLevel.CODEC.fieldOf("level").forGetter(n -> n.level)
    ).apply(builder,ChangeMachineAccessNotification::new));

    private static final StreamCodec<RegistryFriendlyByteBuf,ChangeMachineAccessNotification> STREAM_CODEC = StreamCodec.composite(
            PlayerReference.STREAM_CODEC,n -> n.player,
            ByteBufCodecs.STRING_UTF8,n -> n.machine,
            AccessLevel.STREAM_CODEC,n -> n.level,
            ChangeMachineAccessNotification::new);

    public static final NotificationType<ChangeMachineAccessNotification> TYPE = new NotificationType<>(MAP_CODEC,STREAM_CODEC);

    public static final TextEntry TEXT = TextEntry.notification(TYPE);

    private final PlayerReference player;
    private final String machine;
    private final AccessLevel level;
    public ChangeMachineAccessNotification(PlayerReference player,String machine,AccessLevel level) {
        this.player = player;
        this.machine = machine;
        this.level = level;
    }

    @Override
    protected Component getMessage() { return TEXT.get(this.player.getName(this),this.machine,this.level.getText()); }

    @Override
    public NotificationType<?> getType() { return TYPE; }

    @Override
    protected boolean equals(Notification other) {
        return other instanceof ChangeMachineAccessNotification cman && cman.player.equals(this.player) && cman.machine.equals(this.machine) && cman.level == this.level;
    }

    @Override
    protected int hash() { return Objects.hash(this.player,this.machine,this.level); }

}