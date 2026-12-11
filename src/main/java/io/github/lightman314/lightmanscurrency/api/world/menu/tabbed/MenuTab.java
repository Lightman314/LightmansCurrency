package io.github.lightman314.lightmanscurrency.api.world.menu.tabbed;

import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.IRegistryAccess;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.world.menu.slots.ISlotBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public abstract class MenuTab<T extends TabbedMenu<?,?>> implements ISidedContext, IRegistryAccess {

    private final T menu;
    public final T getMenu() { return this.menu; }
    public final Player getPlayer() { return this.menu.getPlayer(); }
    public final PlayerReference getPlayerReference() { return this.menu.getPlayerReference(); }

    @Override
    public final HolderLookup.Provider registryAccess() { return this.menu.registryAccess(); }

    @Override
    public final boolean isClient() { return this.menu.isClient(); }

    protected int slot = Integer.MIN_VALUE;
    public MenuTab(T menu) { this.menu = menu; }

    public abstract Identifier getClientTabKey();

    public void addMenuSlots(ISlotBuilder builder) {}

    public void onTabOpened(FancyPacketMap additional) {}
    public void onTabClosed() {}
    public void onMenuClosed() {}

    public boolean canOpen() { return true; }

    public Optional<ItemStack> quickMoveStack(Player player, int slotIndex) { return Optional.empty(); }

    public final void send(FancyPacketMap message) { this.menu.send(message); }
    public final void sendToClient(FancyPacketMap message) { this.menu.sendToClient(message); }
    public final void sendToServer(FancyPacketMap message) { this.menu.sendToServer(message); }
    public final void sendToSelf(FancyPacketMap message) { this.menu.sendToSelf(message); }
    public void handleMessage(FancyPacketMap message) {}

}