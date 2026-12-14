package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.additionz.AdditionMain;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.level.Level;

@Mixin(Skeleton.class)
public abstract class SkeletonEntityMixin extends AbstractSkeleton {

    public SkeletonEntityMixin(EntityType<? extends AbstractSkeleton> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float pullProgress) {
        if (this.getMainHandItem().getItem() instanceof BowItem bowItem) {
            if (AdditionMain.CONFIG.skeleton_bow_damaged)
                this.getMainHandItem().hurtAndBreak(1, this, (ProjectileUtil.getWeaponHoldingHand(this, bowItem)).asEquipmentSlot());
            if (AdditionMain.CONFIG.break_skeleton_bow_chance > 0.001F && this.level().getRandom().nextFloat() <= AdditionMain.CONFIG.break_skeleton_bow_chance) {
                this.getMainHandItem().hurtAndBreak(this.getMainHandItem().getMaxDamage(), this, (ProjectileUtil.getWeaponHoldingHand(this, bowItem)).asEquipmentSlot());
            }
            if (this.getMainHandItem().isEmpty()) {
                this.reassessWeaponGoal();
                return;
            }
        }
        super.performRangedAttack(target, pullProgress);
    }

}
