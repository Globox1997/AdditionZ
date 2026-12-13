package net.additionz.util;

import net.additionz.AdditionMain;
import net.minecraft.component.EnchantmentEffectComponentTypes;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.*;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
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
        return stack.getItem() instanceof ArmorItem armorItem && ArmorMaterials.CHAIN.equals(armorItem.getMaterial());
    }

    @Nullable
    public static EquipmentSlot getArmorSlot(ItemStack stack) {
        if (stack.getItem() instanceof ArmorItem armorItem && LINING_MODIFIER_IDS.containsKey(armorItem.getSlotType())) {
            return armorItem.getSlotType();
        }
        return null;
    }

    public static boolean canLine(ItemStack armor, ItemStack chainmail) {
        if (!AdditionMain.CONFIG.chainmail_lining || armor.contains(AdditionMain.CHAINMAIL_LINING) || isChainmail(armor) || !isChainmail(chainmail)) {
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

    public static void applyLiningModifier(ItemStack armor, EquipmentSlot slot, BiConsumer<RegistryEntry<EntityAttribute>, EntityAttributeModifier> consumer) {
        if (!AdditionMain.CONFIG.chainmail_lining || slot != getArmorSlot(armor)) {
            return;
        }
        ItemStack lining = armor.get(AdditionMain.CHAINMAIL_LINING);
        if (lining != null && lining.getItem() instanceof ArmorItem liningItem) {
            double liningArmor = liningItem.getProtection() * AdditionMain.CONFIG.chainmail_lining_armor_share;
            if (liningArmor > 0.0D) {
                consumer.accept(EntityAttributes.GENERIC_ARMOR, new EntityAttributeModifier(LINING_MODIFIER_IDS.get(slot), liningArmor, EntityAttributeModifier.Operation.ADD_VALUE));
            }
        }
    }

    public static void damageLining(LivingEntity entity, ItemStack armor, int amount) {
        ItemStack lining = armor.get(AdditionMain.CHAINMAIL_LINING);
        if (lining == null || !AdditionMain.CONFIG.chainmail_lining || !(entity.getWorld() instanceof ServerWorld)) {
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
        if (lining == null || liningDamage <= 0 || !(entity.getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }
        ItemStack damagedLining = lining.copy();
        damagedLining.damage(liningDamage, serverWorld, null, item -> {
        });
        if (damagedLining.isEmpty()) {
            armor.remove(AdditionMain.CHAINMAIL_LINING);
            entity.getWorld().playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.ENTITY_ITEM_BREAK, entity.getSoundCategory(), 0.8F,
                    0.8F + entity.getRandom().nextFloat() * 0.4F);
        } else {
            armor.set(AdditionMain.CHAINMAIL_LINING, damagedLining);
        }
    }

    public static List<ItemStack> getLinedArmor(LivingEntity entity) {
        List<ItemStack> linedArmor = new ArrayList<>();
        if (AdditionMain.CONFIG.chainmail_lining) {
            for (EquipmentSlot slot : LINING_MODIFIER_IDS.keySet()) {
                ItemStack stack = entity.getEquippedStack(slot);
                if (stack.contains(AdditionMain.CHAINMAIL_LINING) && getArmorSlot(stack) == slot) {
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
        entity.getWorld().playSound(null, entity.getX(), entity.getY(), entity.getZ(), AdditionMain.CHAINMAIL_LINING_HIT_EVENT, entity.getSoundCategory(), 1.0F, 0.8F + entity.getRandom().nextFloat() * 0.4F);
        return true;
    }

    public static int repairLinings(ServerPlayerEntity player, int amount) {
        if (!AdditionMain.CONFIG.chainmail_lining) {
            return amount;
        }
        while (amount > 0) {
            List<ItemStack> repairableArmor = new ArrayList<>();
            for (ItemStack armor : getLinedArmor(player)) {
                if (armor.get(AdditionMain.CHAINMAIL_LINING).isDamaged() && EnchantmentHelper.hasAnyEnchantmentsWith(armor, EnchantmentEffectComponentTypes.REPAIR_WITH_XP)) {
                    repairableArmor.add(armor);
                }
            }
            if (repairableArmor.isEmpty()) {
                return amount;
            }
            ItemStack armor = repairableArmor.get(player.getRandom().nextInt(repairableArmor.size()));
            ItemStack lining = armor.get(AdditionMain.CHAINMAIL_LINING).copy();
            int repairPoints = EnchantmentHelper.getRepairWithXp(player.getServerWorld(), armor, amount);
            int repaired = Math.min(repairPoints, lining.getDamage());
            if (repaired <= 0) {
                return amount;
            }
            lining.setDamage(lining.getDamage() - repaired);
            armor.set(AdditionMain.CHAINMAIL_LINING, lining);
            amount -= repaired * amount / repairPoints;
        }
        return 0;
    }

    public static void addMobLinings(MobEntity mobEntity, Random random) {
        if (!AdditionMain.CONFIG.chainmail_lining || AdditionMain.CONFIG.chainmail_lining_mob_chance <= 0.0F || mobEntity.getWorld().getDifficulty() != Difficulty.HARD) {
            return;
        }
        for (List<Item> example : LINING_EXAMPLES) {
            ItemStack chainmail = new ItemStack(example.get(1));
            EquipmentSlot slot = getArmorSlot(chainmail);
            ItemStack armor = mobEntity.getEquippedStack(slot);
            if (random.nextFloat() < AdditionMain.CONFIG.chainmail_lining_mob_chance && canLine(armor, chainmail)) {
                chainmail.setDamage(random.nextInt(Math.max(1, chainmail.getMaxDamage() / 2)));
                armor.set(AdditionMain.CHAINMAIL_LINING, chainmail);
            }
        }
    }

    public static boolean wearsChainmail(LivingEntity entity) {
        for (EquipmentSlot slot : LINING_MODIFIER_IDS.keySet()) {
            ItemStack stack = entity.getEquippedStack(slot);
            if (isChainmail(stack) || (AdditionMain.CONFIG.chainmail_lining_spike_protection && stack.contains(AdditionMain.CHAINMAIL_LINING))) {
                return true;
            }
        }
        return false;
    }
}
