package io.github.lightman314.lightmanscurrency.features.ejection;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.ejection.EjectionContainer;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ITickerServer;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.helpers.resource.NormalItemStorage;
import io.github.lightman314.lightmanscurrency.api.helpers.resource.ScrollableResourceHandler;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.api.world.menu.MessageMenu;
import io.github.lightman314.lightmanscurrency.api.world.menu.slots.EasyResourceSlot;
import io.github.lightman314.lightmanscurrency.core.LCMenuTypes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.IndexModifier;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

import javax.annotation.Nullable;

public class EjectionManagerMenu extends MessageMenu implements ITickerServer {

    public static final TextEntry NAME = TextEntry.gui(LCApi.MODID,"ejection_manager.title");
    public static final TextEntry TOOLTIP_OPEN = TextEntry.tooltip(LCApi.MODID,"ejection_manager.open");

    private final ScrollableResourceHandler<ItemResource> storage;

    //Client Data
    private int scroll = 0;
    private int maxScroll = 0;

    public int getScroll() { return this.storage == null ? this.scroll : this.storage.getScroll(); }
    public void setScroll(int scroll) {
        if(this.storage == null) {
            //Set the scroll locally
            this.scroll = scroll;
            this.sendToServer(FancyPacketMap.map().setInt("scroll",this.storage.getScroll()));
        }
        else
            this.storage.setScroll(scroll);
    }
    public int getMaxScroll() { return this.storage == null ? this.maxScroll : this.storage.getMaxScroll(); }

    public EjectionManagerMenu(int containerId, Player player) { this(LCMenuTypes.EJECTION_MANAGER.get(),containerId,player); }
    protected EjectionManagerMenu(@Nullable MenuType<?> menuType,int containerId, Player player) {
        super(menuType, containerId, player);
        ResourceHandler<ItemResource> handler;
        IndexModifier<ItemResource> modifier;
        if(this.isClient()) {
            //On the client, just use a dummy storage
            this.storage = null;
            NormalItemStorage clientStorage = new NormalItemStorage(27);
            handler = clientStorage;
            modifier = clientStorage;
        }
        else  {
            //Only on the server do we control this information
            EjectionContainer container = new EjectionContainer(player);
            this.storage = new ScrollableResourceHandler<>(container,9,27);
            handler = this.storage;
            modifier = this.storage;
        }

        //Add Ejection Slots
        for(int y = 0; y < 3; ++y) {
            for(int x = 0; x < 9; ++x)
                this.addSlot(new EasyResourceSlot(handler,modifier,y * 9 + x,8 + x * 18,18 + y * 18));
        }
        Inventory inventory = player.getInventory();
        //Add Inventory Slots
        for(int y = 0; y < 3;++y) {
            for(int x = 0; x < 9; ++x)
                this.addSlot(new Slot(inventory,y * 9 + x + 9,8 + x * 18,86 + y * 18));
        }
        //Add Hotbar Slots
        for(int x = 0; x < 9; ++x)
            this.addSlot(new Slot(inventory,x,8 + x * 18,144));
    }

    @Override
    protected void handleMessage(FancyPacketMap message) {
        if(message.contains("scroll"))
            this.setScroll(message.getInt("scroll"));
        if(message.contains("maxScroll"))
            this.maxScroll = message.getInt("maxScroll");
    }

    @Override
    public ItemStack quickMoveStack(Player player,int slotIndex) {
        ItemStack clicked = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if(slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            clicked = stack.copy();
            if(slotIndex < 27) {
                //If the slot is within the ejection data range, quick move to the players inventory
                if(!this.moveItemStackTo(stack,27,this.slots.size(),true))
                    return ItemStack.EMPTY;
            }
            else //Otherwise do nothing, as we cannot quick-move into the ejection slots
                return ItemStack.EMPTY;
            if(stack.isEmpty())
                slot.setByPlayer(ItemStack.EMPTY);
            else
                slot.setChanged();
        }
        return clicked;
    }

    @Override
    public boolean stillValid(Player player) { return true; }

    @Override
    public void serverTick() {
        if(this.storage != null) {
            int max = this.storage.getMaxScroll();
            if(max != this.maxScroll) {
                this.maxScroll = max;
                this.sendToClient(FancyPacketMap.map().setInt("maxScroll",this.maxScroll));
            }
        }
    }
}
