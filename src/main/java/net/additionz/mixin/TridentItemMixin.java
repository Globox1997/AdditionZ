package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.additionz.AdditionMain;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TridentItem;

@Mixin(TridentItem.class)
public abstract class TridentItemMixin extends Item {

    public TridentItemMixin(Properties settings) {
        super(settings);
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack ingredient) {
        if (AdditionMain.CONFIG.repair_trident)
            return ingredient.is(Items.PRISMARINE_SHARD) || super.isValidRepairItem(stack, ingredient);
        else
            return super.isValidRepairItem(stack, ingredient);
    }

}
