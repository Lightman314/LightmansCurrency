package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.item.trade;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.core.util.ArgumentHelpers;
import io.github.lightman314.lightmanscurrency.features.tickets.TicketHelper;
import io.github.lightman314.lightmanscurrency.features.trader.item.trade.ItemTradeData;
import io.github.lightman314.lightmanscurrency.features.trader.item.trade.ticket.TicketTradeData;
import io.github.lightman314.lightmanscurrency.features.trader.item.trade.ticket.TicketTradeItem;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCArgumentHelper;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.trade.ComputerTradeSource;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.Set;

public class TicketTradeWrapper extends AbstractItemTradeWrapper<TicketTradeItem,TicketTradeData> {

    public TicketTradeWrapper(ComputerTradeSource<TicketTradeData> trade) {
        super(trade,TicketTradeData.TYPE);
    }

    @Override
    public String getType() { return typeKey(TicketTradeData.TYPE); }
    @Override
    public Set<String> getAdditionalTypes() { return Set.of(typeKey(ItemTradeData.TYPE),BASE_TYPE); }

    @Override
    protected ItemStack getDirectItem(TicketTradeItem item) {
        //If the item is in recipe mode, return the crafting result
        if(item.isRecipeMode())
            return item.getCraftingResult();
        return super.getDirectItem(item);
    }

    @Override
    protected void addTradeData(IComputerAccess computer,TicketTradeItem item, LCLuaTable table, int slot) {
        super.addTradeData(computer,item, table, slot);
        table.remove("filter");
        if(item.getRecipeID().isPresent())
            table.put("recipe",item.getRecipeID().get().toString());
        //Only display the code if the computer has edit access, as otherwise this data is on a need-to-know basis
        if(this.canEditTrades(computer) && (item.requestingCodeInput() || !item.getCode().isBlank()))
            table.put("code",item.getCode());
        if(item.requestingDurabilityInput())
            table.put("durability",item.getDurability());
    }

    //Ticket Trade Methods
    public String getTicketRecipe(IArguments args) throws LuaException {
        int slot = args.getInt(0);
        ArgumentHelpers.assertBetween(slot,1,2,"Slot not in range (%s)");
        TicketTradeData trade = this.getTrade();
        TicketTradeItem item = trade.getItem(slot - 1);
        return item.getRecipeID().map(Identifier::toString).orElse("");
    }

    public boolean setTicketRecipe(IComputerAccess computer,IArguments args) throws LuaException {
        int slot = args.getInt(0);
        ArgumentHelpers.assertBetween(slot,1,2,"Slot not in range (%s)");
        Identifier recipe = null;
        if(args.count() > 1)
            recipe = LCArgumentHelper.parseID(args,1);
        TicketTradeData trade = this.getTrade();
        TicketTradeItem item = trade.getItem(slot - 1);
        if(this.canEditTrades(computer) && !item.getRecipeID().equals(Optional.ofNullable(recipe))) {
            item.setRecipe(recipe);
            return true;
        }
        return false;
    }

    @Nullable
    public String getTicketCode(IComputerAccess computer,IArguments args) throws LuaException {
        int slot = args.getInt(0);
        ArgumentHelpers.assertBetween(slot,1,2,"Slot not in range (%s)");
        TicketTradeData trade = this.getTrade();
        TicketTradeItem item = trade.getItem(slot - 1);
        if(this.canEditTrades(computer))
            return item.getCode();
        return null;
    }

    public boolean setTicketCode(IComputerAccess computer,IArguments args) throws LuaException {
        int slot = args.getInt(0);
        ArgumentHelpers.assertBetween(slot,1,2,"Slot not in range (%s)");
        String code = args.getString(1);
        if(!TicketHelper.isValidCouponCode(code) && !code.isEmpty())
            return false;
        TicketTradeData trade = this.getTrade();
        TicketTradeItem item = trade.getItem(slot - 1);
        if(this.canEditTrades(computer) && !code.equals(item.getCode())) {
            item.setCode(code);
            return true;
        }
        return false;
    }

    public int getTicketDurability(IArguments args) throws LuaException {
        int slot = args.getInt(0);
        ArgumentHelpers.assertBetween(slot,1,2,"Slot not in range (%s)");
        TicketTradeData trade = this.getTrade();
        TicketTradeItem item = trade.getItem(slot - 1);
        return item.getDurability();
    }

    public boolean setTicketDurability(IComputerAccess computer,IArguments args) throws LuaException {
        int slot = args.getInt(0);
        ArgumentHelpers.assertBetween(slot,1,2,"Slot not in range (%s)");
        int durability = args.getInt(1);
        ArgumentHelpers.assertBetween(durability,0,Integer.MAX_VALUE,"Durability not in range (%s)");
        TicketTradeData trade = this.getTrade();
        TicketTradeItem item = trade.getItem(slot - 1);
        if(this.canEditTrades(computer) && durability != item.getDurability()) {
            item.setDurability(durability);
            return true;
        }
        return false;
    }

    @Override
    protected void registerMethods(LCPeripheralMethod.Registration registration) {
        super.registerMethods(registration);
        registration.register(LCPeripheralMethod.builder("getTicketRecipe").withArgs(this::getTicketRecipe));
        registration.register(LCPeripheralMethod.builder("setTicketRecipe").withContext(this::setTicketRecipe));
        registration.register(LCPeripheralMethod.builder("getTicketCode").withContext(this::getTicketCode));
        registration.register(LCPeripheralMethod.builder("setTicketCode").withContext(this::setTicketCode));
        registration.register(LCPeripheralMethod.builder("getTicketDurability").withArgs(this::getTicketDurability));
        registration.register(LCPeripheralMethod.builder("setTicketDurability").withContext(this::setTicketDurability));
    }
}
