package net.additionz.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.additionz.AdditionMain;
import net.additionz.access.TradeOfferAccess;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;

public class TradeOfferLoader implements SimpleSynchronousResourceReloadListener {

    private static final String WANDERING_TRADER = "wandering_trader";

    @Override
    public ResourceLocation getFabricId() {
        return AdditionMain.identifierOf("trade_offer_loader");
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        AdditionMain.TRADE_MAP.clear();
        AdditionMain.WANDERING_TRADER_TRADE_MAP.clear();

        resourceManager.listResources("villager_trades", id -> id.getPath().endsWith(".json")).forEach((id, resourceRef) -> {
            try (InputStream stream = resourceRef.open()) {
                JsonObject root = JsonParser.parseReader(new InputStreamReader(stream)).getAsJsonObject();
                parseFile(id.toString(), root);
            } catch (Exception e) {
                AdditionMain.LOGGER.error("Error loading villager trade file {}: {}", id, e.toString());
            }
        });
    }

    private void parseFile(String fileId, JsonObject root) {
        for (Map.Entry<String, JsonElement> professionEntry : root.entrySet()) {
            String professionKey = professionEntry.getKey();

            if (!professionEntry.getValue().isJsonObject()) {
                AdditionMain.LOGGER.warn("{} – value for profession '{}' must be a JSON object.", fileId, professionKey);
                continue;
            }

            Map<Integer, LevelTrades> levelTradesMap;
            if (professionKey.equals(WANDERING_TRADER)) {
                levelTradesMap = AdditionMain.WANDERING_TRADER_TRADE_MAP;
            } else {
                Optional<VillagerProfession> professionOpt = resolveProfession(professionKey);
                if (professionOpt.isEmpty()) {
                    AdditionMain.LOGGER.warn("{} – unknown profession '{}', skipping.", fileId, professionKey);
                    continue;
                }
                levelTradesMap = AdditionMain.TRADE_MAP.computeIfAbsent(professionOpt.get(), p -> new HashMap<>());
            }

            JsonObject levelMap = professionEntry.getValue().getAsJsonObject();
            for (Map.Entry<String, JsonElement> levelEntry : levelMap.entrySet()) {
                int level;
                try {
                    level = Integer.parseInt(levelEntry.getKey());
                } catch (NumberFormatException e) {
                    AdditionMain.LOGGER.warn("{} – invalid level key '{}' for profession '{}'.", fileId, levelEntry.getKey(), professionKey);
                    continue;
                }

                JsonArray tradesArray;
                int count = -1;
                if (levelEntry.getValue().isJsonArray()) {
                    tradesArray = levelEntry.getValue().getAsJsonArray();
                } else if (levelEntry.getValue().isJsonObject() && levelEntry.getValue().getAsJsonObject().has("trades")
                        && levelEntry.getValue().getAsJsonObject().get("trades").isJsonArray()) {
                    JsonObject levelObject = levelEntry.getValue().getAsJsonObject();
                    tradesArray = levelObject.getAsJsonArray("trades");
                    if (levelObject.has("count")) {
                        count = levelObject.get("count").getAsInt();
                    }
                } else {
                    AdditionMain.LOGGER.warn("{} – trades for {}/{} must be a JSON array or an object with a \"trades\" array.", fileId, professionKey, level);
                    continue;
                }

                LevelTrades levelTrades = levelTradesMap.computeIfAbsent(level, l -> new LevelTrades());
                if (count >= 0) {
                    levelTrades.count = count;
                }
                for (JsonElement tradeElement : tradesArray) {
                    if (!tradeElement.isJsonObject()) continue;
                    parseTrade(fileId, professionKey, levelTrades, level, tradeElement.getAsJsonObject());
                }
            }
        }
    }

    private void parseTrade(String fileId, String professionKey, LevelTrades levelTrades, int level, JsonObject obj) {
        try {
            String type = requireString(obj, "type");
            String itemId = requireString(obj, "item");
            int price = requireInt(obj, "price");
            int count = obj.has("count") ? obj.get("count").getAsInt() : 1;
            int maxUses = obj.has("maxUses") ? obj.get("maxUses").getAsInt() : 12;
            float priceMultiplier = obj.has("priceMultiplier") ? obj.get("priceMultiplier").getAsFloat() : 0.05f;
            int experience = obj.has("experience") ? obj.get("experience").getAsInt() : 1;
            int playerExperience = obj.has("playerExperience") ? obj.get("playerExperience").getAsInt() : 0;
            JsonObject components = null;
            if (obj.has("components")) {
                if (!obj.get("components").isJsonObject()) {
                    AdditionMain.LOGGER.warn("{} – components for {}/{} must be a JSON object, skipping.", fileId, professionKey, level);
                    return;
                }
                components = obj.getAsJsonObject("components");
            }

            if (!type.equals("buy") && !type.equals("sell")) {
                AdditionMain.LOGGER.warn("{} – unknown trade type '{}' for {}/{}, skipping.", fileId, type, professionKey, level);
                return;
            }

            ResourceLocation itemIdentifier = ResourceLocation.tryParse(itemId);
            Item item = itemIdentifier != null ? BuiltInRegistries.ITEM.get(itemIdentifier) : Items.AIR;
            if (item == Items.AIR) {
                AdditionMain.LOGGER.warn("{} – unknown item '{}' for {}/{}, skipping.", fileId, itemId, professionKey, level);
                return;
            }

            levelTrades.trades.add(new TradeOfferData(type, item, count, price, maxUses, priceMultiplier, experience, playerExperience, components));

        } catch (IllegalArgumentException | IllegalStateException e) {
            AdditionMain.LOGGER.warn("{} – malformed trade entry for {}/{}: {}", fileId, professionKey, level, e.getMessage());
        }
    }

    public static List<MerchantOffer> getTradesForProfession(VillagerProfession profession, int level, HolderLookup.Provider registries, RandomSource random) {
        Map<Integer, LevelTrades> levelMap = AdditionMain.TRADE_MAP.get(profession);
        if (levelMap == null) {
            return Collections.emptyList();
        }
        return getTrades(levelMap.get(level), registries, random);
    }

    public static List<MerchantOffer> getWanderingTraderTrades(HolderLookup.Provider registries, RandomSource random) {
        List<MerchantOffer> offers = new ArrayList<>();
        for (LevelTrades levelTrades : new TreeMap<>(AdditionMain.WANDERING_TRADER_TRADE_MAP).values()) {
            offers.addAll(getTrades(levelTrades, registries, random));
        }
        return offers;
    }

    private static List<MerchantOffer> getTrades(@Nullable LevelTrades levelTrades, HolderLookup.Provider registries, RandomSource random) {
        if (levelTrades == null || levelTrades.trades.isEmpty()) {
            return Collections.emptyList();
        }
        List<TradeOfferData> dataList = levelTrades.trades;
        if (levelTrades.count >= 0 && levelTrades.count < dataList.size()) {
            dataList = Util.toShuffledList(dataList.stream(), random).subList(0, levelTrades.count);
        }
        List<MerchantOffer> offers = new ArrayList<>();
        for (TradeOfferData tradeOfferData : dataList) {
            MerchantOffer tradeOffer = tradeOfferData.toTradeOffer(registries);
            if (tradeOffer != null) {
                offers.add(tradeOffer);
            }
        }
        return offers;
    }

    private static Optional<VillagerProfession> resolveProfession(String name) {
        ResourceLocation identifier = ResourceLocation.tryParse(name);
        if (identifier == null) {
            return Optional.empty();
        }
        return BuiltInRegistries.VILLAGER_PROFESSION.getOptional(identifier);
    }

    private static String requireString(JsonObject obj, String key) {
        if (!obj.has(key)) {
            throw new IllegalArgumentException("Missing required field '" + key + "'");
        }
        return obj.get(key).getAsString();
    }

    private static int requireInt(JsonObject obj, String key) {
        if (!obj.has(key)) {
            throw new IllegalArgumentException("Missing required field '" + key + "'");
        }
        return obj.get(key).getAsInt();
    }

    public static class LevelTrades {

        public final List<TradeOfferData> trades = new ArrayList<>();
        public int count = -1;
    }

    public static class TradeOfferData {

        public final String type;
        public final Item item;
        public final int count;
        public final int price;
        public final int maxUses;
        public final float priceMultiplier;
        public final int experience;
        public final int playerExperience;
        @Nullable
        public final JsonObject components;

        public TradeOfferData(String type, Item item, int count, int price, int maxUses, float priceMultiplier, int experience, int playerExperience, @Nullable JsonObject components) {
            this.type = type;
            this.item = item;
            this.count = count;
            this.price = price;
            this.maxUses = maxUses;
            this.priceMultiplier = priceMultiplier;
            this.experience = experience;
            this.playerExperience = playerExperience;
            this.components = components;
        }

        @Nullable
        public MerchantOffer toTradeOffer(HolderLookup.Provider registries) {
            DataComponentPatch componentChanges = DataComponentPatch.EMPTY;
            if (this.components != null) {
                DataResult<DataComponentPatch> result = DataComponentPatch.CODEC.parse(registries.createSerializationContext(JsonOps.INSTANCE), this.components);
                if (result.error().isPresent()) {
                    AdditionMain.LOGGER.warn("Invalid components for villager trade item {}: {}", BuiltInRegistries.ITEM.getKey(this.item), result.error().get().message());
                    return null;
                }
                componentChanges = result.getOrThrow();
            }

            MerchantOffer tradeOffer;
            if (type.equals("buy")) {
                ItemCost playerInput = componentChanges.isEmpty() ? new ItemCost(item, count)
                        : new ItemCost(item.builtInRegistryHolder(), count, DataComponentPredicate.allOf(componentChanges.split().added()));
                ItemStack emeraldOut = new ItemStack(Items.EMERALD, price);
                tradeOffer = new MerchantOffer(playerInput, emeraldOut, maxUses, experience, priceMultiplier);
            } else {
                ItemCost emeraldInput = new ItemCost(Items.EMERALD, price);
                ItemStack itemOut = new ItemStack(item, count);
                itemOut.applyComponentsAndValidate(componentChanges);
                tradeOffer = new MerchantOffer(emeraldInput, itemOut, maxUses, experience, priceMultiplier);
            }
            ((TradeOfferAccess) tradeOffer).setPlayerExperience(playerExperience);
            return tradeOffer;
        }
    }

}
