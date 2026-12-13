package net.additionz.data;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.additionz.AdditionMain;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import java.io.InputStream;
import java.io.InputStreamReader;

public class ExperienceLoader implements SimpleSynchronousResourceReloadListener {

    @Override
    public ResourceLocation getFabricId() {
        return AdditionMain.identifierOf("experience_loader");
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        AdditionMain.ENTITY_EXPERIENCE_MAP.clear();
        resourceManager.listResources("entity_experience", id -> id.getPath().endsWith(".json")).forEach((id, resourceRef) -> {
            try (InputStream stream = resourceRef.open()) {
                JsonObject data = JsonParser.parseReader(new InputStreamReader(stream)).getAsJsonObject();

                for (String entityType : data.keySet()) {
                    if (!BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.parse(entityType))) {
                        AdditionMain.LOGGER.info("Resource {} was not loaded cause {} is not a valid entity identifier", id.toString(), entityType);
                        continue;
                    }
                    AdditionMain.ENTITY_EXPERIENCE_MAP.put(BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(entityType)), data.get(entityType).getAsInt());

                }
            } catch (Exception e) {
                AdditionMain.LOGGER.error("Error occurred while loading resource {}. {}", id.toString(), e.toString());
            }
        });
        AdditionMain.BREEDING_EXPERIENCE_MAP.clear();
        resourceManager.listResources("breeding_experience", id -> id.getPath().endsWith(".json")).forEach((id, resourceRef) -> {
            try (InputStream stream = resourceRef.open()) {
                JsonObject data = JsonParser.parseReader(new InputStreamReader(stream)).getAsJsonObject();

                for (String entityType : data.keySet()) {
                    if (!BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.parse(entityType))) {
                        AdditionMain.LOGGER.info("Resource {} was not loaded cause {} is not a valid entity identifier", id.toString(), entityType);
                        continue;
                    }
                    AdditionMain.BREEDING_EXPERIENCE_MAP.put(BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(entityType)), data.get(entityType).getAsInt());

                }
            } catch (Exception e) {
                AdditionMain.LOGGER.error("Error occurred while loading resource {}. {}", id.toString(), e.toString());
            }
        });
        AdditionMain.FISHING_EXPERIENCE_MAP.clear();
        resourceManager.listResources("fishing_experience", id -> id.getPath().endsWith(".json")).forEach((id, resourceRef) -> {
            try (InputStream stream = resourceRef.open()) {
                JsonObject data = JsonParser.parseReader(new InputStreamReader(stream)).getAsJsonObject();

                for (String itemId : data.keySet()) {
                    if (!BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(itemId))) {
                        AdditionMain.LOGGER.info("Resource {} was not loaded cause {} is not a valid item identifier", id.toString(), itemId);
                        continue;
                    }
                    AdditionMain.FISHING_EXPERIENCE_MAP.put(BuiltInRegistries.ITEM.get(ResourceLocation.parse(itemId)), data.get(itemId).getAsInt());

                }
            } catch (Exception e) {
                AdditionMain.LOGGER.error("Error occurred while loading resource {}. {}", id.toString(), e.toString());
            }
        });
    }

}
