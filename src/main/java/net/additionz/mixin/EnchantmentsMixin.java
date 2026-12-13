package net.additionz.mixin;

import net.additionz.AdditionMain;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Enchantments.class)
public class EnchantmentsMixin {

    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void bootstrapMixin(BootstrapContext<Enchantment> registry, CallbackInfo info) {
        register(registry, AdditionMain.BLOCK_PIERCE_ENCHANTMENT, Enchantment.enchantment(Enchantment.definition(registry.lookup(Registries.ITEM).getOrThrow(ItemTags.BOW_ENCHANTABLE), 5, 3,
                Enchantment.dynamicCost(25, 25), Enchantment.dynamicCost(75, 25), 8, EquipmentSlotGroup.MAINHAND)));

        register(registry, AdditionMain.EAGLE_EYED_ENCHANTMENT, Enchantment.enchantment(Enchantment.definition(registry.lookup(Registries.ITEM).getOrThrow(AdditionMain.SPYGLASSES), 5, 1,
                Enchantment.constantCost(1), Enchantment.constantCost(41), 8, EquipmentSlotGroup.MAINHAND)));

        register(registry, AdditionMain.STAMPEDE_ENCHANTMENT, Enchantment.enchantment(Enchantment.definition(registry.lookup(Registries.ITEM).getOrThrow(ConventionalItemTags.SHIELD_TOOLS),
                5, 3, Enchantment.dynamicCost(25, 25), Enchantment.dynamicCost(75, 25), 8, EquipmentSlotGroup.MAINHAND)));

        register(registry, AdditionMain.INACCURACY_CURSE_ENCHANTMENT,
                Enchantment.enchantment(Enchantment.definition(registry.lookup(Registries.ITEM).getOrThrow(ConventionalItemTags.RANGED_WEAPON_TOOLS), 5, 3, Enchantment.dynamicCost(25, 25),
                        Enchantment.dynamicCost(75, 25), 8, EquipmentSlotGroup.MAINHAND)));
    }

    @Shadow
    private static void register(BootstrapContext<Enchantment> registry, ResourceKey<Enchantment> key, Enchantment.Builder builder) {
    }

}
