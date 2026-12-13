package net.additionz.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

@Environment(EnvType.CLIENT)
public class RenderStateUtil {

    public static final RenderStateDataKey<Boolean> IMMATURE = RenderStateDataKey.create(() -> "additionz:immature");
    public static final RenderStateDataKey<Boolean> FEMALE_VILLAGER = RenderStateDataKey.create(() -> "additionz:female_villager");

    public static boolean is(Object state, RenderStateDataKey<Boolean> key) {
        return Boolean.TRUE.equals(((FabricRenderState) state).getData(key));
    }

    public static void set(Object state, RenderStateDataKey<Boolean> key, boolean value) {
        ((FabricRenderState) state).setData(key, value);
    }
}
