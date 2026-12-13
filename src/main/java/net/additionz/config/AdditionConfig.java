package net.additionz.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;
import net.additionz.AdditionMain;
import net.libz.api.ConfigSync;

import java.util.ArrayList;
import java.util.List;

@Config(name = "additionz")
@Config.Gui.Background("minecraft:textures/block/stone.png")
public class AdditionConfig implements ConfigData, ConfigSync {

    public boolean feather_falling_trample = true;
    public boolean enderman_particles = true;
    @ConfigEntry.Gui.RequiresRestart
    public boolean block_pierce_enchantment = true;
    @ConfigEntry.Gui.RequiresRestart
    public boolean stampede_enchantment = true;
    @ConfigEntry.Gui.RequiresRestart
    public boolean eagle_eyed_enchantment = true;
    @Comment("Disable when LevelZ mod installed")
    @ConfigEntry.Gui.RequiresRestart
    public boolean inaccuracy_curse_enchantment = !AdditionMain.isLevelzLoaded;
    @ConfigSync.ClientOnly
    public boolean polar_star = true;
    @Comment("Only visible through spy glass")
    @ConfigSync.ClientOnly
    public boolean other_stars = true;
    public boolean custom_item_name_non_despawn = true;
    @Comment("Honeycomb locks item frames, axes unlock them")
    public boolean item_frame_honeycomb_lock = true;
    @Comment("Opening a door also opens the door next to it, sneak to open only one")
    public boolean double_doors = true;
    @Comment("Use a ladder on a ladder to extend it downwards")
    public boolean ladder_placing = true;
    @ConfigEntry.Gui.RequiresRestart
    public boolean totem_of_non_breaking = true;
    @Comment("0.1 = 10% chance")
    public float evoker_use_totem_chance = 0.1F;
    public boolean not_look_at_invisible = true;
    public boolean chainmail_spike_protection = true;
    @Comment("Wear chainmail armor below regular armor")
    public boolean chainmail_lining = true;
    @Comment("0.5 = half of the chainmail armor")
    public double chainmail_lining_armor_share = 0.5D;
    @Comment("0.25 = 25% chance per durability point that the lining takes damage too")
    public float chainmail_lining_durability_share = 0.25F;
    @Comment("Lined armor protects against spikes like chainmail")
    public boolean chainmail_lining_spike_protection = true;
    @Comment("0.05 = 5% less projectile damage per lined armor piece")
    public float chainmail_lining_projectile_reduction = 0.05F;
    @Comment("0.025 = 2.5% chance per lined armor piece to block a projectile completely")
    public float chainmail_lining_projectile_block_chance = 0.025F;
    @Comment("0.15 = 15% chance per armor piece of mobs on hard difficulty")
    public float chainmail_lining_mob_chance = 0.15F;
    public float charged_creeper_spawn_chance = 0.005F;
    public boolean creeper_on_fire = true;
    public boolean fast_oxidization = true;
    public boolean spectral_arrow_light = true;
    public boolean iron_golem_repair_friendly = true;
    public boolean skeleton_bow_damaged = true;
    public float break_skeleton_bow_chance = 0.005F;
    public double path_block_speed_boost = 0.03D;
    @Comment("Ticks: 20 = 1 second")
    public int disable_elytra_on_damage_time = 40;
    public boolean disable_elytra_underwater = false;
    @ConfigEntry.Gui.RequiresRestart
    public boolean husk_drops_sand = true;
    @ConfigEntry.Gui.RequiresRestart
    public boolean trident_buried_treasure = true;
    @ConfigSync.ClientOnly
    public boolean villager_sleeping_eyes = true;
    public boolean villager_gender = false;
    @Comment("No trading when villager has no space")
    public boolean villager_needs_space = true;
    @Comment("0 = disabled")
    public int max_iron_golem_villager_spawn = 0;
    @Comment("Iron golems summoned by villagers drop iron")
    public boolean villager_golem_drops_iron = false;
    public boolean path_block_under_gates = true;
    public boolean shovel_undo_farmland = true;
    @Comment("If top is banner, player has to wear shield with same pattern")
    public boolean beacon_shield_pattern = true;
    @Comment("0 = disabled")
    public int max_spawner_count = 0;
    @Comment("0 = disabled")
    public int spawner_tick_deactivation = 0;
    @Comment("90 = 3 bubbles")
    public int botte_air_amount = 90;
    public boolean flame_arrow_burn = true;
    @Comment("0.5 = 50% chance that an arrow stays stuck in a mob and drops on death")
    public float arrow_retrieval_chance = 0.5F;
    @Comment("Set entity on fire")
    public int magma_cube_fire_ticks = 20;
    @Comment("20 ticks = 1 second")
    public int shield_blocking_cooldown = 60;
    @Comment("Blocking right after raising the shield parries the attack")
    public boolean shield_parry = true;
    @Comment("Ticks after the shield is raised in which blocking is a parry")
    public int shield_parry_ticks = 5;
    public float shield_parry_knockback = 1.0F;
    @Comment("Heal passive entity 2hp every ticks")
    public int heal_passive_entity_over_time_ticks = 1200;
    @Comment("Change slot highlight to texture")
    @ConfigSync.ClientOnly
    public boolean change_slot_highlight = false;
    public boolean fletching_table_use = true;
    @ConfigSync.ClientOnly
    public boolean show_component_tooltip = false;
    @Comment("Repair trident with prismarine shards")
    public boolean repair_trident = true;
    @Comment("Loyalty tridents return from the void")
    public boolean loyal_trident_void_return = true;
    @ConfigSync.ClientOnly
    public boolean show_jukebox_disc = true;
    public boolean snow_under_trees = true;
    public boolean spawn_not_on_leaves = true;
    @Comment("Minimum time in ticks during rain + nextInt(this)")
    public int campfire_rain_extinguish = 20;
    @Comment("Only in cold biomes")
    public boolean strays_affected_by_daylight = false;
    public boolean start_riding_fall_damage = true;
    public boolean boat_fall_damage_nerf = true;
    public boolean teleport_potion = true;
    public boolean teleport_scroll = true;
    @Comment("Use a teleport scroll on a lodestone to teleport there")
    public boolean teleport_scroll_lodestone = true;
    public boolean chunk_loader = true;
    @Comment("Value per item, 20 ticks = 1 second")
    public int chunk_loader_fuel_time = 144000;
    public boolean sneak_through_berries = true;
    public int phantom_tick_time = 72000;
    public boolean ladder_climb_speeding = true;
    @ConfigEntry.Gui.Excluded
    @ConfigSync.ClientOnly
    public boolean trinket_slot_arrangement = false;
    public boolean remove_vanilla_villager_trades = false;
    @Comment("Vanilla = 5 trades")
    public int wandering_trader_trade_count = 5;
    @Comment("Hero Of The Villager Discount 0.2 = 20%")
    public double baseVillagerOfTheHeroDiscount = 0.2D;
    public double extraVillagerOfTheHeroDiscount = 0.05D;

    public double maxReputationDiscount = 0.2D;
    public int maxReputation = 25;

    public boolean emptyToChestsButton = true;
    @ConfigSync.ClientOnly
    public int emptyToChestsButtonX = 162;
    @ConfigSync.ClientOnly
    public int emptyToChestsButtonY = 70;
    @Comment("Max 32")
    public int emptyToChestsRange = 12;

    @Comment("Mobs like animals get spawned with a higher chance in a group")
    public boolean passive_entity_group_spawn = true;
    @Comment("Exclude entities e.g.: minecraft:villager")
    public List<String> passive_entity_group_spawn_exclude = new ArrayList<>(List.of("adventurez:ender_whale"));

    @Comment("Time in ticks: baby animal grows")
    public int baby_grow_time = 12000;

    @Override
    public void updateConfig(ConfigData data) {
        AdditionMain.CONFIG = (AdditionConfig) data;
    }

}
