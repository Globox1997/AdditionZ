package net.additionz.util;

import java.io.BufferedReader;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import net.additionz.AdditionMain;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

@Environment(EnvType.CLIENT)
public class VillagerModelUtil {

    private static final List<ResourceLocation> VILLAGER_MODELS = List.of(ResourceLocation.withDefaultNamespace("emf/cem/villager.jem"), ResourceLocation.withDefaultNamespace("optifine/cem/villager.jem"));
    private static final String FRESH_ANIMATIONS_CREDIT = "Fresh Animations";

    private static boolean customModel = false;
    private static boolean freshAnimationsModel = false;

    public static void init() {
        if (!FabricLoader.getInstance().isModLoaded("entity_model_features")) {
            return;
        }
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {

            @Override
            public ResourceLocation getFabricId() {
                return AdditionMain.identifierOf("villager_model_loader");
            }

            @Override
            public void onResourceManagerReload(ResourceManager manager) {
                customModel = false;
                freshAnimationsModel = false;
                for (ResourceLocation identifier : VILLAGER_MODELS) {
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
