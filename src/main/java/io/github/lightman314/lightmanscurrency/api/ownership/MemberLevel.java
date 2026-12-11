package io.github.lightman314.lightmanscurrency.api.ownership;

import com.mojang.serialization.Codec;
import io.github.lightman314.lightmanscurrency.api.helpers.EnumHelper;
import io.github.lightman314.lightmanscurrency.api.text.TextEntryBundle;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

public enum MemberLevel {
    NONE,MEMBERS,ADMINS,OWNER;

    public static final Codec<MemberLevel> CODEC = EnumHelper.buildCodec(MemberLevel.class,"Member Level");
    public static final StreamCodec<ByteBuf,MemberLevel> STREAM_CODEC = EnumHelper.buildStreamCodec(MemberLevel.class,"Member Level");

    public static final TextEntryBundle<MemberLevel> BLURB = TextEntryBundle.of(MemberLevel.values(),"blurb.lightmanscurrency.ownership");

    public static final List<MemberLevel> HIGH_TO_LOW = List.of(OWNER,ADMINS,MEMBERS,NONE);

    public MemberLevel nextAccessible() { return EnumHelper.enumFromOrdinal(this.ordinal() + 1,values(),MEMBERS); }

    public boolean allowsMembers() { return this == MEMBERS; }
    public boolean allowsAdmins() { return this == ADMINS || this.allowsMembers(); }

    public boolean isOwner() { return this == OWNER; }
    public boolean isAdmin() { return this == ADMINS || this.isOwner(); }
    public boolean isMember() { return this == MEMBERS || this.isAdmin(); }
    public boolean isNone() { return this == NONE; }

    public final MutableComponent getBlurb() { return BLURB.getComponent(this); }

    public boolean is(MemberLevel requiredLevel) { return this.ordinal() >= requiredLevel.ordinal(); }
    public boolean isGreaterThan(MemberLevel otherLevel) { return this.ordinal() > otherLevel.ordinal(); }

    public MemberLevel nextValid() { return EnumHelper.enumFromOrdinal(this.ordinal() + 1,values(),MemberLevel.MEMBERS); }

}
