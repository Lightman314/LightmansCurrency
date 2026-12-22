package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.misc;

import dan200.computercraft.api.detail.VanillaDetailRegistries;
import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.core.util.ArgumentHelpers;
import dan200.computercraft.shared.peripheral.generic.GenericPeripheral;
import dan200.computercraft.shared.platform.ForgeContainerTransfer;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.AccessTrackingPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.EmptyResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class ItemResourcePeripheral extends AccessTrackingPeripheral {

    private final BooleanSupplier hasAccess;
    private final Supplier<ResourceHandler<ItemResource>> handler;
    public ItemResourcePeripheral(BooleanSupplier hasAccess,Supplier<ResourceHandler<ItemResource>> handler) {
        this.hasAccess = hasAccess;
        this.handler = handler;
    }

    @Override
    public String getType() { return "items"; }

    private boolean hasHandler() { return this.handler.get() != null; }
    private ResourceHandler<ItemResource> getHandler() {
        ResourceHandler<ItemResource> handler = this.handler.get();
        return handler == null ? EmptyResourceHandler.instance() : handler;
    }

    //Peripheral Methods
    public int size() { return this.getHandler().size(); }

    public Map<Integer,Map<String,?>> list() {
        Map<Integer,Map<String,?>> result = new HashMap<>();
        ResourceHandler<ItemResource> inventory = this.getHandler();
        int size = inventory.size();
        for(int i = 0; i < inventory.size(); ++i) {
            ItemStack stack = inventory.getResource(i).toStack(inventory.getAmountAsInt(i));
            if(!stack.isEmpty())
                result.put(i + 1, VanillaDetailRegistries.ITEM_STACK.getBasicDetails(this.registryAccess(),stack));
        }
        return result;
    }

    @Nullable
    public Map<String,?> getItemDetaul(IArguments args) throws LuaException {
        ResourceHandler<ItemResource> inventory = this.getHandler();
        int slot = args.getInt(0);
        ArgumentHelpers.assertBetween(slot,1,inventory.size(),"Slot out of range (%s)");
        ItemStack stack = inventory.getResource(slot - 1).toStack(inventory.getAmountAsInt(slot - 1));
        return stack.isEmpty() ? null : VanillaDetailRegistries.ITEM_STACK.getDetails(this.registryAccess(),stack);
    }

    public long getItemLimit(IArguments args) throws LuaException {
        ResourceHandler<ItemResource> inventory = this.getHandler();
        int slot = args.getInt(0);
        ArgumentHelpers.assertBetween(slot,1,inventory.size(),"Slot out of range (%s)");
        ItemResource item = inventory.getResource(slot - 1);
        return inventory.getCapacityAsLong(slot - 1,item.isEmpty() ? ItemResource.of(Items.DIRT) : item);
    }

    public int pushItems(IComputerAccess computer,IArguments args) throws LuaException {
        if(!this.hasAccess.getAsBoolean())
            return 0;
        //Parse arguments
        int fromSlot = args.getInt(1);
        Optional<Integer> limit = args.optInt(2);
        Optional<Integer> toSlot = args.optInt(3);
        //Run code
        ResourceHandler<ItemResource> from = this.getHandler();
        ResourceHandler<ItemResource> to = extractHandler(computer,args,0);
        int actualLimit = limit.orElse(Integer.MAX_VALUE);
        ArgumentHelpers.assertBetween(fromSlot,1,from.size(),"From slot out of range (%s)");
        if(toSlot.isPresent())
            ArgumentHelpers.assertBetween(toSlot.get(),1,to.size(),"To slot out of range (%s)");
        return actualLimit <= 0 ? 0 : moveItem(from,fromSlot - 1,to,toSlot.orElse(0) - 1,actualLimit);
    }

    public int pullItems(IComputerAccess computer,IArguments args) throws LuaException {
        if(!this.hasAccess.getAsBoolean())
            return 0;
        //Parse arguments
        int fromSlot = args.getInt(1);
        Optional<Integer> limit = args.optInt(2);
        Optional<Integer> toSlot = args.optInt(3);
        //Run code
        ResourceHandler<ItemResource> to = this.getHandler();
        ResourceHandler<ItemResource> from = extractHandler(computer,args,0);
        int actualLimit = limit.orElse(Integer.MAX_VALUE);
        ArgumentHelpers.assertBetween(fromSlot,1,from.size(),"From slot out of range (%s)");
        if(toSlot.isPresent())
            ArgumentHelpers.assertBetween(toSlot.get(),1,to.size(),"To slot out of range (%s)");
        return actualLimit <= 0 ? 0 : moveItem(from,fromSlot - 1,to,toSlot.orElse(0) - 1,actualLimit);
    }

    private ResourceHandler<ItemResource> extractHandler(IComputerAccess computer,IArguments args,int slot) throws LuaException{
        if(args.get(slot) instanceof ItemResourcePeripheral other) {
            if(other == this)
                throw new LuaException("Cannot transfer to yourself!");
            return other.getHandler();
        }

        String targetName = args.getString(0);
        IPeripheral location = computer.getAvailablePeripheral(targetName);
        if(location == null)
            throw new LuaException("Target '" + targetName + "' does not exist");
        Object object = location.getTarget();
        Direction side;
        if(location instanceof GenericPeripheral sided)
            side = sided.side();
        else
            side = null;
        if(object instanceof BlockEntity be) {
            if(be.isRemoved())
                throw new LuaException("Source '" + targetName + "' is not an inventory");
            if(!(be.getLevel() instanceof ServerLevel level))
                throw new LuaException("Source '" + targetName + "' is not an inventory");
            ResourceHandler<ItemResource> result = level.getCapability(Capabilities.Item.BLOCK,be.getBlockPos(),be.getBlockState(),be,side);
            if(result != null)
                return result;
        }
        if(object instanceof Container container)
            return VanillaContainerWrapper.of(container);
        throw new LuaException("Source '" + targetName + "' is not an inventory");
    }

    private int moveItem(ResourceHandler<ItemResource> from,int fromSlot,ResourceHandler<ItemResource> to,int toSlot,int limit) {
        ForgeContainerTransfer fromWrapper = new ForgeContainerTransfer(from).singleSlot(fromSlot);
        ForgeContainerTransfer toWrapper = new ForgeContainerTransfer(to);
        if(toSlot >= 0)
            toWrapper = toWrapper.singleSlot(toSlot);
        return Math.max(0,fromWrapper.moveTo(toWrapper,limit));
    }

    @Override
    protected void registerMethods(LCPeripheralMethod.Registration registration) {

    }

}
