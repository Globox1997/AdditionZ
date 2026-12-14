package net.additionz.platform.services;

import java.nio.file.Path;

public interface IPlatformHelper {

    boolean isModLoaded(String modId);

    Path getConfigDir();

}
