package net.additionz.util;

import net.additionz.access.RenderStateAccess;

public class RenderStateUtil {

    public static final int IMMATURE = 0;
    public static final int FEMALE_VILLAGER = 1;

    public static boolean is(Object state, int key) {
        return ((RenderStateAccess) state).additionz$getFlag(key);
    }

    public static void set(Object state, int key, boolean value) {
        ((RenderStateAccess) state).additionz$setFlag(key, value);
    }
}
