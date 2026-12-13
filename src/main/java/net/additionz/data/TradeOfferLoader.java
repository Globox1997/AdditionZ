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
import net.minecraft.component.ComponentChanges;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.predicate.ComponentPredicate;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.random.Random;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradedItem;
import net.minecraft.village.VillagerProfession;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;

public class TradeOfferLoader implements SimpleSynchronousResourceReloadListener {

    private static final String WANDERING_TRADER = "wandering_trader";

    @Override
    public Identifier getFabricId() {
        return AdditionMain.identifierOf("trade_offer_loader");
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        AdditionMain.TRADE_MAP.clear();
        AdditionMain.WANDERING_TRADER_TRADE_MAP.clear();

        resourceManager.findResources("villager_trades", id -> id.getPath().endsWith(".json")).forEach((id, resourceRef) -> {
            try (InputStream stream = resourceRef.getInputStream()) {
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

            Identifier itemIdentifier = Identifier.tryParse(itemId);
            Item item = itemIdentifier != null ? Registries.ITEM.get(itemIdentifier) : Items.AIR;
            if (item == Items.AIR) {
                AdditionMain.LOGGER.warn("{} – unknown item '{}' for {}/{}, skipping.", fileId, itemId, professionKey, level);
                return;
            }

            levelTrades.trades.add(new TradeOfferData(type, item, count, price, maxUses, priceMultiplier, experience, playerExperience, components));

        } catch (IllegalArgumentException | IllegalStateException e) {
            AdditionMain.LOGGER.warn("{} – malformed trade entry for {}/{}: {}", fileId, professionKey, level, e.getMessage());
        }
    }

    public static List<TradeOffer> getTradesForProfession(VillagerProfession profession, int level, RegistryWrapper.WrapperLookup registries, Random random) {
        Map<Integer, LevelTrades> levelMap = AdditionMain.TRADE_MAP.get(profession);
        if (levelMap == null) {
            return Collections.emptyList();
        }
        return getTrades(levelMap.get(level), registries, random);
    }

    public static List<TradeOffer> getWanderingTraderTrades(RegistryWrapper.WrapperLookup registries, Random random) {
        List<TradeOffer> offers = new ArrayList<>();
        for (LevelTrades levelTrades : new TreeMap<>(AdditionMain.WANDERING_TRADER_TRADE_MAP).values()) {
            offers.addAll(getTrades(levelTrades, registries, random));
        }
        return offers;
    }

    private static List<TradeOffer> getTrades(@Nullable LevelTrades levelTrades, RegistryWrapper.WrapperLookup registries, Random random) {
        if (levelTrades == null || levelTrades.trades.isEmpty()) {
            return Collections.emptyList();
        }
        List<TradeOfferData> dataList = levelTrades.trades;
        if (levelTrades.count >= 0 && levelTrades.count < dataList.size()) {
            dataList = Util.copyShuffled(dataList.stream(), random).subList(0, levelTrades.count);
        }
        List<TradeOffer> offers = new ArrayList<>();
        for (TradeOfferData tradeOfferData : dataList) {
            TradeOffer tradeOffer = tradeOfferData.toTradeOffer(registries);
            if (tradeOffer != null) {
                offers.add(tradeOffer);
            }
        }
        return offers;
    }

    private static Optional<VillagerProfession> resolveProfession(String name) {
        Identifier identifier = Identifier.tryParse(name);
        if (identifier == null) {
            return Optional.empty();
        }
        return Registries.VILLAGER_PROFESSION.getOrEmpty(identifier);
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
        public TradeOffer toTradeOffer(RegistryWrapper.WrapperLookup registries) {
            ComponentChanges componentChanges = ComponentChanges.EMPTY;
            if (this.components != null) {
                DataResult<ComponentChanges> result = ComponentChanges.CODEC.parse(registries.getOps(JsonOps.INSTANCE), this.components);
                if (result.error().isPresent()) {
                    AdditionMain.LOGGER.warn("Invalid components for villager trade item {}: {}", Registries.ITEM.getId(this.item), result.error().get().message());
                    return null;
                }
                componentChanges = result.getOrThrow();
            }

            TradeOffer tradeOffer;
            if (type.equals("buy")) {
                TradedItem playerInput = componentChanges.isEmpty() ? new TradedItem(item, count)
                        : new TradedItem(item.getRegistryEntry(), count, ComponentPredicate.of(componentChanges.toAddedRemovedPair().added()));
                ItemStack emeraldOut = new ItemStack(Items.EMERALD, price);
                tradeOffer = new TradeOffer(playerInput, emeraldOut, maxUses, experience, priceMultiplier);
            } else {
                TradedItem emeraldInput = new TradedItem(Items.EMERALD, price);
                ItemStack itemOut = new ItemStack(item, count);
                itemOut.applyChanges(componentChanges);
                tradeOffer = new TradeOffer(emeraldInput, itemOut, maxUses, experience, priceMultiplier);
            }
            ((TradeOfferAccess) tradeOffer).setPlayerExperience(playerExperience);
            return tradeOffer;
        }
    }

}
