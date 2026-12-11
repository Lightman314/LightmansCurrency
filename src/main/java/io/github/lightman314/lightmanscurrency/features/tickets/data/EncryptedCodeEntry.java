package io.github.lightman314.lightmanscurrency.features.tickets.data;

import com.mojang.serialization.Codec;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.codecs.CodecHelper;
import io.github.lightman314.lightmanscurrency.api.codecs.StreamHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.TooltipHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.features.tickets.TicketHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

import java.math.BigInteger;
import java.util.function.Consumer;

public record EncryptedCodeEntry(BigInteger number) implements TooltipProvider {
    public EncryptedCodeEntry(String code,ISidedContext context) { this(encryptCode(code,TicketHelper.getCodeKey(context))); }
    public EncryptedCodeEntry(String code,String key) { this(encryptCode(code,key)); }

    public static final TextEntry TOOLTIP_ENCRYPTED = TextEntry.tooltip(LCApi.MODID,"coupon.admin.encrypted");
    public static final TextEntry TOOLTIP_CODE = TextEntry.tooltip(LCApi.MODID,"coupon.admin.code");

    public static final Codec<EncryptedCodeEntry> CODEC = CodecHelper.BIG_INTEGER.xmap(EncryptedCodeEntry::new,EncryptedCodeEntry::number);
    public static final StreamCodec<ByteBuf,EncryptedCodeEntry> STREAM_CODEC = StreamHelper.BIG_INTEGER.map(EncryptedCodeEntry::new,EncryptedCodeEntry::number);

    private static final BigInteger OPTION_COUNT = BigInteger.valueOf(TicketHelper.VALID_CODE_CHARS.length());

    public String decryptCode(ISidedContext context) { return this.decryptCode(TicketHelper.getCodeKey(context)); }
    public String decryptCode(String key) {
        StringBuilder result = new StringBuilder();
        StringBuilder blankSpace = new StringBuilder();
        for(int i = 0;i < TicketHelper.MAX_CODE_LENGTH;++i) {
            BigInteger entry = this.number.shiftRight(getShift(i)).remainder(OPTION_COUNT);
            int value = entry.intValueExact();
            char c = key.charAt(value);
            if(c == ' ')
                blankSpace.append(c);
            else {
                result.append(blankSpace).append(c);
                if(!blankSpace.isEmpty())
                    blankSpace = new StringBuilder();
            }
        }
        return result.toString();
    }

    public boolean is(String code,ISidedContext context) { return this.number.equals(encryptCode(code,TicketHelper.getCodeKey(context))); }
    public boolean is(String code,String key) { return this.number.equals(encryptCode(code,key)); }

    private static BigInteger encryptCode(String code,String key) {
        BigInteger number = BigInteger.ZERO;
        for(int i = 0; i < TicketHelper.MAX_CODE_LENGTH; ++i) {
            char c = i < code.length() ? code.charAt(i) : ' ';
            int val = key.indexOf(c);
            if(val == -1)
                val = key.indexOf(' ');
            number = number.add(BigInteger.valueOf(val).shiftLeft(getShift(i)));
        }
        return number;
    }

    private static int getShift(int index) { return 6 * index; }

    @Override
    public void addToTooltip(Item.TooltipContext context,Consumer<Component> builder,TooltipFlag flag,DataComponentGetter components) {
        if(LCApi.isInAdminMode(context.player())) {
            for(Component line : TooltipHelper.splitTooltips(TOOLTIP_ENCRYPTED.get(this.number),ChatFormatting.GRAY))
                builder.accept(line);
            builder.accept(TOOLTIP_CODE.get(this.decryptCode(ISidedContext.wrap(context.player()))).withStyle(ChatFormatting.GRAY));
        }
    }

}