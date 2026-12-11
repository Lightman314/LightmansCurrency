package io.github.lightman314.lightmanscurrency.api.bank_account.salary;

import com.mojang.serialization.Codec;
import io.github.lightman314.lightmanscurrency.api.helpers.EnumHelper;

public enum SalaryAccess {
    NONE,VIEW_RELATED,VIEW_ALL,EDIT;

    public static final Codec<SalaryAccess> CODEC = EnumHelper.buildCodec(SalaryAccess.class,"Salary Access");

    public boolean canEdit() { return this == EDIT; }
    public boolean canViewAll() { return this == VIEW_ALL || this.canEdit(); }
    public boolean canViewRelated() { return this == VIEW_RELATED || this.canViewAll(); }

}
