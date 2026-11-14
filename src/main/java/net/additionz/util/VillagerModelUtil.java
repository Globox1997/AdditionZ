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
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class VillagerModelUtil {

    private static final List<Identifier> VILLAGER_MODELS = List.of(Identifier.ofVanilla("emf/cem/villager.jem"), Identifier.ofVanilla("optifine/cem/villager.jem"));
    private static final String FRESH_ANIMATIONS_CREDIT = "Fresh Animations";

    private static boolean customModel = false;
    private static boolean freshAnimationsModel = false;

    public static void init() {
        if (!FabricLoader.getInstance().isModLoaded("entity_model_features")) {
            return;
        }
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {

            @Override
            public Identifier getFabricId() {
                return AdditionMain.identifierOf("villager_model_loader");
            }

            @Override
            public void reload(ResourceManager manager) {
                customModel = false;
                freshAnimationsModel = false;
                for (Identifier identifier : VILLAGER_MODELS) {
                    Optional<Resource> resource = manager.getResource(identifier);
                    if (resource.isPresent()) {
                        customModel = true;
                        try (BufferedReader reader = resource.get().getReader()) {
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
