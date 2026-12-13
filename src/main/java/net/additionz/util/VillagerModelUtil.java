package net.additionz.util;

import java.io.BufferedReader;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import net.additionz.AdditionMain;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

@Environment(EnvType.CLIENT)
public class VillagerModelUtil {

    private static final List<Identifier> VILLAGER_MODELS = List.of(Identifier.withDefaultNamespace("emf/cem/villager.jem"), Identifier.withDefaultNamespace("optifine/cem/villager.jem"));
    private static final String FRESH_ANIMATIONS_CREDIT = "Fresh Animations";

    private static boolean customModel = false;
    private static boolean freshAnimationsModel = false;

    public static void init() {
        if (!FabricLoader.getInstance().isModLoaded("entity_model_features")) {
            return;
        }
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(AdditionMain.identifierOf("villager_model_loader"), new ResourceManagerReloadListener() {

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
        });
    }

    public static boolean hasCustomModel() {
        return customModel;
    }

    public static boolean hasFreshAnimationsModel() {
        return freshAnimationsModel;
    }
}
