package net.additionz.platform;

import net.additionz.platform.services.IMenuHelper;
import net.additionz.platform.services.INetworkHelper;
import net.additionz.platform.services.IPlatformHelper;

import java.util.ServiceLoader;

public class Services {

    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

    public static INetworkHelper network() {
        return NetworkHolder.NETWORK;
    }

    public static IMenuHelper menu() {
        return MenuHolder.MENU;
    }

    public static <T> T load(Class<T> clazz) {
        return ServiceLoader.load(clazz, Services.class.getClassLoader()).findFirst()
                .orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
    }

    private static final class NetworkHolder {
        private static final INetworkHelper NETWORK = load(INetworkHelper.class);
    }

    private static final class MenuHolder {
        private static final IMenuHelper MENU = load(IMenuHelper.class);
    }
}
