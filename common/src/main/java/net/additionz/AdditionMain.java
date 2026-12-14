package net.additionz;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import net.additionz.block.ChunkLoaderBlock;
import net.additionz.block.entity.ChunkLoaderEntity;
import net.additionz.block.screen.ChunkLoaderScreenHandler;
import net.additionz.config.AdditionConfig;
import net.additionz.data.TradeOfferLoader;
import net.additionz.item.TeleportPotion;
import net.additionz.item.TeleportScrollItem;
import net.additionz.misc.ChainmailLiningRecipe;
import net.additionz.misc.FletchingRecipe;
import net.additionz.misc.FletchingScreenHandler;
import net.additionz.network.packet.ChunkLoaderBlockPacket;
import net.additionz.network.packet.TotemPacket;
import net.additionz.platform.Services;
import net.levelz.access.LevelManagerAccess;
import net.levelz.level.LevelManager;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class AdditionMain {

    public static final String MOD_ID = "additionz";

    public static AdditionConfig CONFIG = new AdditionConfig();

    public static final Logger LOGGER = LogManager.getLogger("AdditionZ");

    public static final Map<EntityType<?>, Integer> ENTITY_EXPERIENCE_MAP = new HashMap<>();
    public static final Map<EntityType<?>, Integer> BREEDING_EXPERIENCE_MAP = new HashMap<>();
    public static final Map<Item, Integer> FISHING_EXPERIENCE_MAP = new HashMap<>();
    public static final Map<VillagerProfession, Map<Integer, TradeOfferLoader.LevelTrades>> TRADE_MAP = new HashMap<>();
    public static final Map<Integer, TradeOfferLoader.LevelTrades> WANDERING_TRADER_TRADE_MAP = new HashMap<>();

    public static final TagKey<Block> PATH_BLOCKS = TagKey.create(Registries.BLOCK, identifierOf("path_blocks"));
    public static final TagKey<Block> EAGLE_EYED_ORES = TagKey.create(Registries.BLOCK, identifierOf("eagle_eyed_ores"));
    public static final TagKey<Block> EMPTY_TO_CHESTS = TagKey.create(Registries.BLOCK, identifierOf("empty_to_chests"));
    public static final TagKey<Item> SPYGLASSES = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("minecraft", "spyglasses"));
    public static final TagKey<Item> SHIELD_TOOLS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "tools/shield"));
    public static final TagKey<Item> RANGED_WEAPON_TOOLS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "tools/ranged_weapon"));

    public static final Identifier BLOCK_PIERCE = identifierOf("block_pierce");
    public static final ResourceKey<Enchantment> BLOCK_PIERCE_ENCHANTMENT = ResourceKey.create(Registries.ENCHANTMENT, BLOCK_PIERCE);

    public static final Identifier STAMPEDE = identifierOf("stampede");
    public static final ResourceKey<Enchantment> STAMPEDE_ENCHANTMENT = ResourceKey.create(Registries.ENCHANTMENT, STAMPEDE);

    public static final Identifier EAGLE_EYED = identifierOf("eagle_eyed");
    public static final ResourceKey<Enchantment> EAGLE_EYED_ENCHANTMENT = ResourceKey.create(Registries.ENCHANTMENT, EAGLE_EYED);

    public static final Identifier INACCURACY_CURSE = identifierOf("inaccuracy_curse");
    public static final ResourceKey<Enchantment> INACCURACY_CURSE_ENCHANTMENT = ResourceKey.create(Registries.ENCHANTMENT, INACCURACY_CURSE);

    public static DataComponentType<ItemStack> CHAINMAIL_LINING;

    public static Item TOTEM_OF_NON_BREAKING;
    public static Item TELEPORT_SCROLL;
    public static Item TELEPORT_POTION;

    public static Block CHUNK_LOADER;
    public static BlockEntityType<ChunkLoaderEntity> CHUNK_LOADER_ENTITY;
    public static MenuType<ChunkLoaderScreenHandler> CHUNK_LOADER_SCREEN_HANDLER;

    public static final List<Direction> DIRECTIONS = Arrays.asList(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH);

    public static RecipeType<FletchingRecipe> FLETCHING_RECIPE;
    public static RecipeSerializer<FletchingRecipe> FLETCHING_SERIALIZER;
    public static RecipeSerializer<ChainmailLiningRecipe> CHAINMAIL_LINING_SERIALIZER;
    public static MenuType<FletchingScreenHandler> FLETCHING;

    public static Holder<Attribute> GENERIC_RANGE_ATTACK_DAMAGE;

    public static SoundEvent CHAINMAIL_LINING_HIT_EVENT;

    public static final Identifier AGE_INFO = identifierOf("age_info");

    public static final boolean isLevelzLoaded = Services.PLATFORM.isModLoaded("levelz");
    public static final boolean isBackSlotLoaded = Services.PLATFORM.isModLoaded("backslot");

    public static Identifier identifierOf(String name) {
        return Identifier.fromNamespaceAndPath(MOD_ID, name);
    }

    private static ResourceKey<Item> itemKey(String name) {
        return ResourceKey.create(Registries.ITEM, identifierOf(name));
    }

    public static void init() {
        migrateConfig();
        AutoConfig.register(AdditionConfig.class, JanksonConfigSerializer::new);
        CONFIG = AutoConfig.getConfigHolder(AdditionConfig.class).getConfig();
    }

    public static void registerDataComponents(BiConsumer<Identifier, DataComponentType<?>> registrar) {
        CHAINMAIL_LINING = DataComponentType.<ItemStack>builder().persistent(ItemStack.CODEC).networkSynchronized(ItemStack.STREAM_CODEC).build();
        registrar.accept(identifierOf("chainmail_lining"), CHAINMAIL_LINING);
    }

    public static void registerBlocks(BiConsumer<Identifier, Block> registrar) {
        CHUNK_LOADER = new ChunkLoaderBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LODESTONE).setId(ResourceKey.create(Registries.BLOCK, identifierOf("chunk_loader"))).noOcclusion()
                .pushReaction(PushReaction.IGNORE_ENTITY));
        registrar.accept(identifierOf("chunk_loader"), CHUNK_LOADER);
    }

    public static void registerItems(BiConsumer<Identifier, Item> registrar) {
        TOTEM_OF_NON_BREAKING = new Item(new Item.Properties().setId(itemKey("totem_of_non_breaking")).stacksTo(1).rarity(Rarity.UNCOMMON));
        registrar.accept(identifierOf("totem_of_non_breaking"), TOTEM_OF_NON_BREAKING);
        TELEPORT_SCROLL = new TeleportScrollItem(new Item.Properties().setId(itemKey("teleport_scroll")).stacksTo(16));
        registrar.accept(identifierOf("teleport_scroll"), TELEPORT_SCROLL);
        TELEPORT_POTION = new TeleportPotion(new Item.Properties().setId(itemKey("teleport_potion")).stacksTo(16)
                .component(DataComponents.CONSUMABLE, Consumables.defaultDrink().consumeSeconds(2.0F).build()).usingConvertsTo(Items.GLASS_BOTTLE));
        registrar.accept(identifierOf("teleport_potion"), TELEPORT_POTION);
        registrar.accept(identifierOf("chunk_loader"), new BlockItem(CHUNK_LOADER, new Item.Properties().setId(itemKey("chunk_loader")).useBlockDescriptionPrefix()));
    }

    public static void registerBlockEntities(BiConsumer<Identifier, BlockEntityType<?>> registrar) {
        CHUNK_LOADER_ENTITY = new BlockEntityType<>(ChunkLoaderEntity::new, Set.of(CHUNK_LOADER));
        registrar.accept(identifierOf("chunk_loader_entity"), CHUNK_LOADER_ENTITY);
    }

    public static void registerCreativeTabs(BiConsumer<Identifier, CreativeModeTab> registrar, CreativeModeTab.Builder builder) {
        registrar.accept(identifierOf("additionz"), builder.title(Component.translatable("itemGroup.additionz")).icon(() -> new ItemStack(TOTEM_OF_NON_BREAKING)).build());
    }

    public static void addCreativeTabItems(Consumer<ItemLike> output) {
        if (CONFIG.totem_of_non_breaking) {
            output.accept(TOTEM_OF_NON_BREAKING);
        }
        if (CONFIG.teleport_scroll) {
            output.accept(TELEPORT_SCROLL);
        }
        if (CONFIG.teleport_potion) {
            output.accept(TELEPORT_POTION);
        }
        if (CONFIG.chunk_loader) {
            output.accept(CHUNK_LOADER);
        }
    }

    public static void registerMenus(BiConsumer<Identifier, MenuType<?>> registrar) {
        FLETCHING = Services.menu().createSimpleMenuType(FletchingScreenHandler::new);
        registrar.accept(identifierOf("fletching"), FLETCHING);
        CHUNK_LOADER_SCREEN_HANDLER = Services.menu().createMenuType(ChunkLoaderScreenHandler::new, ChunkLoaderBlockPacket.PACKET_CODEC);
        registrar.accept(identifierOf("chunk_loader"), CHUNK_LOADER_SCREEN_HANDLER);
    }

    public static void registerRecipeTypes(BiConsumer<Identifier, RecipeType<?>> registrar) {
        FLETCHING_RECIPE = new RecipeType<>() {
            @Override
            public String toString() {
                return "fletching";
            }
        };
        registrar.accept(Identifier.withDefaultNamespace("fletching"), FLETCHING_RECIPE);
    }

    public static void registerRecipeSerializers(BiConsumer<Identifier, RecipeSerializer<?>> registrar) {
        FLETCHING_SERIALIZER = new RecipeSerializer<>(FletchingRecipe.CODEC, FletchingRecipe.STREAM_CODEC);
        registrar.accept(Identifier.withDefaultNamespace("fletching"), FLETCHING_SERIALIZER);
        CHAINMAIL_LINING_SERIALIZER = ChainmailLiningRecipe.SERIALIZER;
        registrar.accept(identifierOf("crafting_special_chainmail_lining"), CHAINMAIL_LINING_SERIALIZER);
    }

    public static void registerAttributes(BiConsumer<Identifier, Attribute> registrar) {
        Attribute rangeAttackDamage = new RangedAttribute("attribute.name.generic.range_attack_damage", 2.0, 0.0, 2048.0);
        registrar.accept(Identifier.withDefaultNamespace("generic.range_attack_damage"), rangeAttackDamage);
        GENERIC_RANGE_ATTACK_DAMAGE = BuiltInRegistries.ATTRIBUTE.wrapAsHolder(rangeAttackDamage);
    }

    public static void registerSoundEvents(BiConsumer<Identifier, SoundEvent> registrar) {
        CHAINMAIL_LINING_HIT_EVENT = SoundEvent.createVariableRangeEvent(identifierOf("chainmail_lining_hit"));
        registrar.accept(identifierOf("chainmail_lining_hit"), CHAINMAIL_LINING_HIT_EVENT);
    }

    public static void modifyLootTable(ResourceKey<LootTable> key, Consumer<LootPool> poolConsumer) {
        if (key.equals(BuiltInLootTables.END_CITY_TREASURE)) {
            if (CONFIG.totem_of_non_breaking) {
                poolConsumer.accept(LootPool.lootPool().add(LootItem.lootTableItem(TOTEM_OF_NON_BREAKING)).setRolls(ContextIntProviders.binomial(1, 0.8F)).build());
            }
            if (CONFIG.teleport_scroll) {
                poolConsumer.accept(LootPool.lootPool().add(LootItem.lootTableItem(TELEPORT_SCROLL)).setRolls(ContextIntProviders.binomial(1, 0.2F)).build());
            }
        }
        if (CONFIG.husk_drops_sand && "minecraft:entities/husk".equals(key.identifier().toString())) {
            poolConsumer.accept(LootPool.lootPool().add(LootItem.lootTableItem(Items.SAND)).setRolls(ContextIntProviders.binomial(2, 0.9F)).build());
        }
        if (CONFIG.trident_buried_treasure && "minecraft:chests/buried_treasure".equals(key.identifier().toString())) {
            poolConsumer.accept(LootPool.lootPool().add(LootItem.lootTableItem(Items.TRIDENT)).setRolls(ContextIntProviders.binomial(1, 0.3F)).build());
        }
    }

    public static boolean testConfigCondition(String option) {
        return switch (option) {
        case "teleport_scroll" -> CONFIG.teleport_scroll;
        case "teleport_potion" -> CONFIG.teleport_potion;
        default -> false;
        };
    }

    private static void migrateConfig() {
        Path gsonConfigPath = Services.PLATFORM.getConfigDir().resolve("additionz.json");
        Path janksonConfigPath = Services.PLATFORM.getConfigDir().resolve("additionz.json5");
        if (Files.exists(gsonConfigPath) && !Files.exists(janksonConfigPath)) {
            try {
                Files.copy(gsonConfigPath, janksonConfigPath);
            } catch (IOException e) {
                LOGGER.error("Failed to migrate config {} to {}: {}", gsonConfigPath, janksonConfigPath, e.toString());
            }
        }
    }

    public static boolean tryUseTotemOfNonBreaking(Player playerEntity, ItemStack itemStack) {
        if (AdditionMain.CONFIG.totem_of_non_breaking && !playerEntity.level().isClientSide()) {
            Inventory playerInventory = playerEntity.getInventory();

            for (int i = 0; i < playerInventory.getContainerSize(); i++) {
                if (playerInventory.getItem(i).getItem().equals(AdditionMain.TOTEM_OF_NON_BREAKING)) {
                    if (isLevelzLoaded) {
                        LevelManager levelManager = ((LevelManagerAccess) playerEntity).getLevelManager();
                        if (!levelManager.hasRequiredItemLevel(itemStack.getItem())) {
                            return false;
                        }
                    }

                    playerInventory.getItem(i).shrink(1);
                    itemStack.setDamageValue((int) (itemStack.getMaxDamage() * 0.95F));
                    Services.network().sendToPlayer((ServerPlayer) playerEntity, new TotemPacket());
                    return true;
                }
            }

        }
        return false;
    }

}
