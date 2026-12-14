package net.additionz.util;

import net.additionz.platform.Services;
import java.io.BufferedReader;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import net.additionz.AdditionMain;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

public class VillagerModelUtil {

    private static final List<Identifier> VILLAGER_MODELS = List.of(Identifier.withDefaultNamespace("emf/cem/villager.jem"), Identifier.withDefaultNamespace("optifine/cem/villager.jem"));
    private static final String FRESH_ANIMATIONS_CREDIT = "Fresh Animations";

    private static boolean customModel = false;
    private static boolean freshAnimationsModel = false;

    public static final Identifier RELOAD_LISTENER_ID = AdditionMain.identifierOf("villager_model_loader");

    public static boolean shouldRegisterReloadListener() {
        return Services.PLATFORM.isModLoaded("entity_model_features");
    }

    public static final ResourceManagerReloadListener RELOAD_LISTENER = new ResourceManagerReloadListener() {

        @Override
        public void onResourceManagerReload(ResourceManager manager) {
            customModel = false;
            freshAnimationsModel = false;
            for (Identifier identifier : VILLAGER_MODELS) {
                Optional<Resource> resource = manager.getResource(identifier);
                if (resource.isPresent()) {
                    customModel = true;
                    try (BufferedReader reader = resource.get().openAsReader()) {
                        freshAnimationsModel = reader.lines().collect(Collectors.joining()).contains(FRESH_ANIMATIONS_CREDIT);
                    } catch (Exception e) {
                        AdditionMain.LOGGER.error("Error occurred while loading resource {}. {}", identifier.toString(), e.toString());
                    }
                    break;
                }
            }
        }
    };

    public static boolean hasCustomModel() {
        return customModel;
    }

    public static boolean hasFreshAnimationsModel() {
        return freshAnimationsModel;
    }
}
