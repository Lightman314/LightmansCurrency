package io.github.lightman314.lightmanscurrency.mixin_helpers;

import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;

import javax.annotation.Nullable;
import java.util.Optional;

public interface EditBoxAccessor {

    default void lightmanscurrency$setAlreadyRenderered(boolean alreadyRendered) {}
    default Optional<ScreenArea> lightmanscurrency$getScissorArea() { return Optional.empty(); }
    default void lightmanscurrency$setScissorArea(@Nullable ScreenArea scissorArea) {}

}