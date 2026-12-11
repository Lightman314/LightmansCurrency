package io.github.lightman314.lightmanscurrency.network.message.bank;

import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.api.bank_account.BankAccount;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.network.packet.ServerToClientPacket;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class SPacketSyncAdvancedBankData extends ServerToClientPacket {

    public static final Type<SPacketSyncAdvancedBankData> TYPE = sType("sync_advanced_account_data");
    public static final StreamCodec<RegistryFriendlyByteBuf,SPacketSyncAdvancedBankData> STREAM_CODEC = StreamCodec.composite(
            BankReference.STREAM_CODEC,p -> p.account,
            FancyPacketMap.STREAM_CODEC,p -> p.packet,
            SPacketSyncAdvancedBankData::new);

    private final BankReference account;
    private final FancyPacketMap packet;
    public SPacketSyncAdvancedBankData(BankReference account,FancyPacketMap packet) {
        super(TYPE);
        this.account = account;
        this.packet = packet.immutable();
    }

    @Override
    protected void handle(IPayloadContext context,Player player) {
        BankAccount account = this.account.setSidedContext(ISidedContext.LOGICAL_CLIENT).get();
        if(account != null)
            account.handlePacket(this.packet);
        else
            LightmansCurrency.LogWarning("Missing bank account on the client. Unable to sync advanced data!");
    }

}