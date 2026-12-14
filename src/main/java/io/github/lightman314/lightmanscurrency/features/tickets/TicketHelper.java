package io.github.lightman314.lightmanscurrency.features.tickets;

import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.features.tickets.data.TicketID;
import io.github.lightman314.lightmanscurrency.features.tickets.data.TicketUses;
import io.github.lightman314.lightmanscurrency.core.LCDataComponents;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.ItemLike;

import javax.annotation.Nullable;

public final class TicketHelper {

    private TicketHelper() {}

    public static final int MAX_CODE_LENGTH = 16;
    public static final String VALID_CODE_CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_ ";

    public static boolean isValidCouponCode(String code) {
        if(code.isBlank())
            return false;
        if(code.length() > MAX_CODE_LENGTH)
            return false;
        for(int i = 0; i < code.length(); ++i) {
            if(!validCouponCodeChar(code.charAt(i)))
                return false;
        }
        return true;
    }
    public static boolean validCouponCodeChar(char codeChar) { return VALID_CODE_CHARS.indexOf(codeChar) != -1; }

    public static boolean isMasterTicket(DataComponentGetter masterTicket) {
        //Items are considered a valid ticket if they:
        //1- Have a ticket id data component
        //2- Have master ticket set data
        return masterTicket.has(LCDataComponents.TICKET_ID) && masterTicket.has(LCDataComponents.MASTER_TICKET_DISPLAY);
    }

    public static boolean isConsumableTicket(DataComponentGetter ticket) {
        //Items are considered a valid ticket if they:
        //1- They have a ticket id data component
        //2- Do NOT have master ticket set data
        //3- Have a ticket stub
        return ticket.has(LCDataComponents.TICKET_ID) && getDisplayTicketFromMaster(ticket) == null && getTicketStub(ticket) != null;
    }
    public static boolean isConsumableTicket(DataComponentGetter ticket,long ticketID) {
        return isConsumableTicket(ticket) && ticket.get(LCDataComponents.TICKET_ID).ticketID() == ticketID;
    }

    public static String getCodeKey(ISidedContext context) {
        TicketDataCache data = TicketDataCache.TYPE.get(context);
        if(data != null)
            return data.getCodeKey();
        //Use the unrandomized string as a fallback
        LightmansCurrency.LogWarning("Unabled to get the coupon code key!",new Throwable());
        return VALID_CODE_CHARS;
    }

    public static boolean isCoupon(DataComponentGetter coupon) {
        //Items are considered a coupon if they:
        //1- Have a coupon code component
        //2- Have a ticket stub
        return coupon.has(LCDataComponents.COUPON_CODE) && coupon.has(LCDataComponents.TICKET_STUB);
    }

    public static boolean isCoupon(DataComponentGetter coupon,String code,ISidedContext context) { return isCoupon(coupon,code,getCodeKey(context)); }
    public static boolean isCoupon(DataComponentGetter coupon,String code,String key) {
        if(isCoupon(coupon))
            return coupon.get(LCDataComponents.COUPON_CODE).is(code,key);
        return false;
    }

    @Nullable
    public static Holder<Item> getDisplayTicketFromMaster(DataComponentGetter masterTicket) { return masterTicket.get(LCDataComponents.MASTER_TICKET_DISPLAY); }

    @Nullable
    public static Holder<Item> getTicketStub(DataComponentGetter destroyedTicket) { return destroyedTicket.get(LCDataComponents.TICKET_STUB); }

    public static ItemStack createTicket(ItemLike ticket,long ticketID,int color) { return createTicket(ticket,new TicketID(ticketID),color); }
    public static ItemStack createTicket(ItemLike ticket,long ticketID,int color,TicketUses uses) { return createTicket(ticket,new TicketID(ticketID),color,uses); }
    public static ItemStack createTicket(ItemLike ticket,TicketID id,int color) { return createTicket(ticket,id,color,TicketUses.DEFAULT); }
    public static ItemStack createTicket(ItemLike ticket,TicketID id, int color,TicketUses uses) {
        ItemStack stack = new ItemStack(ticket);
        stack.set(LCDataComponents.TICKET_ID,id);
        stack.set(LCDataComponents.TICKET_USES,uses);
        stack.set(DataComponents.DYED_COLOR,new DyedItemColor(color));
        return stack;
    }

}