package net.additionz.util;

import net.additionz.AdditionMain;
import net.minecraft.core.Holder;
import net.minecraft.world.item.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;

public class ChainmailUtil {

    public static final List<List<Item>> LINING_EXAMPLES = List.of(List.of(Items.IRON_HELMET, Items.CHAINMAIL_HELMET), List.of(Items.IRON_CHESTPLATE, Items.CHAINMAIL_CHESTPLATE),
            List.of(Items.IRON_LEGGINGS, Items.CHAINMAIL_LEGGINGS), List.of(Items.IRON_BOOTS, Items.CHAINMAIL_BOOTS));

    private static final Map<EquipmentSlot, Identifier> LINING_MODIFIER_IDS = new EnumMap<>(EquipmentSlot.class);

    static {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            LINING_MODIFIER_IDS.put(slot, AdditionMain.identifierOf("chainmail_lining_" + slot.getName()));
        }
    }

    public static boolean isChainmail(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.assetId().equals(Optional.of(ArmorMaterials.CHAINMAIL.assetId()));
    }

    @Nullable
    public static EquipmentSlot getArmorSlot(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable != null && LINING_MODIFIER_IDS.containsKey(equippable.slot())) {
            return equippable.slot();
        }
        return null;
    }

    public static boolean canLine(ItemStack armor, ItemStack chainmail) {
        if (!AdditionMain.CONFIG.chainmail_lining || armor.has(AdditionMain.CHAINMAIL_LINING) || isChainmail(armor) || !isChainmail(chainmail)) {
            return false;
        }
        EquipmentSlot slot = getArmorSlot(armor);
        return slot != null && slot == getArmorSlot(chainmail);
    }

    public static ItemStack createLinedArmor(ItemStack armor, ItemStack chainmail) {
        ItemStack linedArmor = armor.copyWithCount(1);
        linedArmor.set(AdditionMain.CHAINMAIL_LINING, chainmail.copyWithCount(1));
        return linedArmor;
    }

    public static void applyLiningModifier(ItemStack armor, EquipmentSlot slot, BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        if (!AdditionMain.CONFIG.chainmail_lining || slot != getArmorSlot(armor)) {
            return;
        }
        ItemStack lining = armor.get(AdditionMain.CHAINMAIL_LINING);
        if (lining != null && getArmorSlot(lining) == slot) {
            double liningArmor = lining.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).compute(Attributes.ARMOR, 0.0D, slot)
                    * AdditionMain.CONFIG.chainmail_lining_armor_share;
            if (liningArmor > 0.0D) {
                consumer.accept(Attributes.ARMOR, new AttributeModifier(LINING_MODIFIER_IDS.get(slot), liningArmor, AttributeModifier.Operation.ADD_VALUE));
            }
        }
    }

    public static void damageArmorLining(LivingEntity entity, ItemStack armor, int amount) {
        if (!(entity instanceof Player player && player.hasInfiniteMaterials())) {
            damageLining(entity, armor, amount);
        }
    }

    public static void damageLining(LivingEntity entity, ItemStack armor, int amount) {
        ItemStack lining = armor.get(AdditionMain.CHAINMAIL_LINING);
        if (lining == null || !AdditionMain.CONFIG.chainmail_lining || !(entity.level() instanceof ServerLevel)) {
            return;
        }
        int liningDamage = 0;
        for (int i = 0; i < amount; i++) {
            if (entity.getRandom().nextFloat() < AdditionMain.CONFIG.chainmail_lining_durability_share) {
                liningDamage++;
            }
        }
        applyLiningDamage(entity, armor, liningDamage);
    }

    public static void applyLiningDamage(LivingEntity entity, ItemStack armor, int liningDamage) {
        ItemStack lining = armor.get(AdditionMain.CHAINMAIL_LINING);
        if (lining == null || liningDamage <= 0 || !(entity.level() instanceof ServerLevel serverWorld)) {
            return;
        }
        ItemStack damagedLining = lining.copy();
        damagedLining.hurtAndBreak(liningDamage, serverWorld, null, item -> {
        });
        if (damagedLining.isEmpty()) {
            armor.remove(AdditionMain.CHAINMAIL_LINING);
            entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.ITEM_BREAK, entity.getSoundSource(), 0.8F,
                    0.8F + entity.getRandom().nextFloat() * 0.4F);
        } else {
            armor.set(AdditionMain.CHAINMAIL_LINING, damagedLining);
        }
    }

    public static List<ItemStack> getLinedArmor(LivingEntity entity) {
        List<ItemStack> linedArmor = new ArrayList<>();
        if (AdditionMain.CONFIG.chainmail_lining) {
            for (EquipmentSlot slot : LINING_MODIFIER_IDS.keySet()) {
                ItemStack stack = entity.getItemBySlot(slot);
                if (stack.has(AdditionMain.CHAINMAIL_LINING) && getArmorSlot(stack) == slot) {
                    linedArmor.add(stack);
                }
            }
        }
        return linedArmor;
    }

    public static float getProjectileDamageMultiplier(LivingEntity entity) {
        return Math.max(0.0F, 1.0F - getLinedArmor(entity).size() * AdditionMain.CONFIG.chainmail_lining_projectile_reduction);
    }

    public static boolean tryBlockProjectile(LivingEntity entity) {
        List<ItemStack> linedArmor = getLinedArmor(entity);
        if (linedArmor.isEmpty() || entity.getRandom().nextFloat() >= linedArmor.size() * AdditionMain.CONFIG.chainmail_lining_projectile_block_chance) {
            return false;
        }
        applyLiningDamage(entity, linedArmor.get(entity.getRandom().nextInt(linedArmor.size())), 1);
        entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), AdditionMain.CHAINMAIL_LINING_HIT_EVENT, entity.getSoundSource(), 1.0F, 0.8F + entity.getRandom().nextFloat() * 0.4F);
        return true;
    }

    public static int repairLinings(ServerPlayer player, int amount) {
        if (!AdditionMain.CONFIG.chainmail_lining) {
            return amount;
        }
        while (amount > 0) {
            List<ItemStack> repairableArmor = new ArrayList<>();
            for (ItemStack armor : getLinedArmor(player)) {
                if (armor.get(AdditionMain.CHAINMAIL_LINING).isDamaged() && EnchantmentHelper.has(armor, EnchantmentEffectComponents.REPAIR_WITH_XP)) {
                    repairableArmor.add(armor);
                }
            }
            if (repairableArmor.isEmpty()) {
                return amount;
            }
            ItemStack armor = repairableArmor.get(player.getRandom().nextInt(repairableArmor.size()));
            ItemStack lining = armor.get(AdditionMain.CHAINMAIL_LINING).copy();
            int repairPoints = EnchantmentHelper.modifyDurabilityToRepairFromXp(player.level(), armor, amount);
            int repaired = Math.min(repairPoints, lining.getDamageValue());
            if (repaired <= 0) {
                return amount;
            }
            lining.setDamageValue(lining.getDamageValue() - repaired);
            armor.set(AdditionMain.CHAINMAIL_LINING, lining);
            amount -= repaired * amount / repairPoints;
        }
        return 0;
    }

    public static void addMobLinings(Mob mobEntity, RandomSource random) {
        if (!AdditionMain.CONFIG.chainmail_lining || AdditionMain.CONFIG.chainmail_lining_mob_chance <= 0.0F || mobEntity.level().getDifficulty() != Difficulty.HARD) {
            return;
        }
        for (List<Item> example : LINING_EXAMPLES) {
            ItemStack chainmail = new ItemStack(example.get(1));
            EquipmentSlot slot = getArmorSlot(chainmail);
            ItemStack armor = mobEntity.getItemBySlot(slot);
            if (random.nextFloat() < AdditionMain.CONFIG.chainmail_lining_mob_chance && canLine(armor, chainmail)) {
                chainmail.setDamageValue(random.nextInt(Math.max(1, chainmail.getMaxDamage() / 2)));
                armor.set(AdditionMain.CHAINMAIL_LINING, chainmail);
            }
        }
    }

    public static boolean wearsChainmail(LivingEntity entity) {
        for (EquipmentSlot slot : LINING_MODIFIER_IDS.keySet()) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (isChainmail(stack) || (AdditionMain.CONFIG.chainmail_lining_spike_protection && stack.has(AdditionMain.CHAINMAIL_LINING))) {
                return true;
            }
        }
        return false;
    }
}
