package io.github.lightman314.lightmanscurrency.features.trader.item.requirements;

import io.github.lightman314.lightmanscurrency.features.tickets.TicketHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.ArrayList;
import java.util.List;

public class MasterTicketRequirement extends ItemRequirement.MultiResult {

    private static List<Holder<Item>> knownMasterTickets = null;

    public static final MasterTicketRequirement DEFAULT = new MasterTicketRequirement(0);

    public MasterTicketRequirement(int count) { super(count); }

    @Override
    protected List<Holder<Item>> getPossibleResults() {
        if(knownMasterTickets == null) {
            List<Holder<Item>> result = new ArrayList<>();
            for(Item item : BuiltInRegistries.ITEM) {
                if(TicketHelper.isMasterTicket(item.components()))
                    result.add(BuiltInRegistries.ITEM.wrapAsHolder(item));
            }
            knownMasterTickets = List.copyOf(result);
        }
        return knownMasterTickets;
    }

    @Override
    public ItemRequirement copy() { return new MasterTicketRequirement(this.getCount()); }

    @Override
    public boolean canMerge(ItemRequirement other) {
        return other instanceof MasterTicketRequirement;
    }

    @Override
    public boolean test(ItemResource resource) {
        return TicketHelper.isMasterTicket(resource);
    }

}