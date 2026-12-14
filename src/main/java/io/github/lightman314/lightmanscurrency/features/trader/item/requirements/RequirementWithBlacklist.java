package io.github.lightman314.lightmanscurrency.features.trader.item.requirements;

import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.List;

public class RequirementWithBlacklist extends ItemRequirement.MultiResult {

    private final ItemRequirement.MultiResult requirement;
    private final ItemRequirement blacklist;

    public RequirementWithBlacklist(ItemRequirement.MultiResult requirement,ItemRequirement blacklist) { this(requirement,blacklist,requirement.getCount()); }
    public RequirementWithBlacklist(ItemRequirement.MultiResult requirement,ItemRequirement blacklist,int count) {
        super(count);
        this.requirement = requirement;
        this.blacklist = blacklist;
    }

    @Override
    public ItemRequirement copy() { return new RequirementWithBlacklist(this.requirement,this.blacklist,this.getCount()); }

    @Override
    protected List<Holder<Item>> getPossibleResults() {
        return this.requirement.getPossibleResults().stream()
                .filter(holder -> !this.blacklist.test(ItemResource.of(holder)))
                .toList();
    }

    @Override
    public boolean canMerge(ItemRequirement other) {
        return other instanceof RequirementWithBlacklist rwb && rwb.requirement.canMerge(this.requirement) && rwb.blacklist.canMerge(this.blacklist);
    }

    @Override
    public boolean test(ItemResource resource) { return this.requirement.test(resource) && !this.blacklist.test(resource); }

}
