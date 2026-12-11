package io.github.lightman314.lightmanscurrency.features.tickets.trader;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.price.TradePriceReceipt;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.price.TradePriceReceiptType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class TicketPriceReceipt extends TradePriceReceipt {

    private static final MapCodec<TicketPriceReceipt> MAP_CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
            Codec.LONG.fieldOf("ticketID").forGetter(TicketPriceReceipt::getTicketID),
            Codec.INT.optionalFieldOf("count",1).forGetter(TicketPriceReceipt::getCount)
    ).apply(builder,TicketPriceReceipt::new));
    private static final StreamCodec<ByteBuf, TicketPriceReceipt> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG,TicketPriceReceipt::getTicketID,
            ByteBufCodecs.VAR_INT,TicketPriceReceipt::getCount,
            TicketPriceReceipt::new);

    public static final TradePriceReceiptType<TicketPriceReceipt> TYPE = new TradePriceReceiptType<>(MAP_CODEC,STREAM_CODEC);

    private final long ticketID;
    public long getTicketID() { return this.ticketID; }
    private final int count;
    public int getCount() { return this.count; }
    public TicketPriceReceipt(long ticketID,int count) {
        this.ticketID = ticketID;
        this.count = count;
    }
    private TicketPriceReceipt(long ticketID) { this(ticketID,1); }

    @Override
    public TradePriceReceiptType<?> getType() { return TYPE; }

    @Override
    public Component getText() {
        if(this.count <= 1)
            return TicketPrice.RECEIPT_SINGLE.get(this.ticketID);
        else
            return TicketPrice.RECEIPT_MULTI.get(this.ticketID,this.count);
    }

    @Override
    protected boolean equals(TradePriceReceipt other) {
        return other instanceof TicketPriceReceipt tpr && tpr.ticketID == this.ticketID;
    }

    @Override
    protected int hash() { return Long.hashCode(this.ticketID); }
}