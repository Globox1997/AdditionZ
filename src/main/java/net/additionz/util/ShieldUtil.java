package net.additionz.util;

import net.additionz.AdditionMain;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.phys.Vec3;

public class ShieldUtil {

    public static final ProjectileDeflection PARRY = (projectile, deflector, random, power) -> {
        Entity owner = projectile.getOwner();
        double speed = projectile.getDeltaMovement().length();
        Vec3 direction;
        if (owner != null && owner.isAlive() && owner.level() == projectile.level()) {
            direction = owner.getEyePosition().subtract(projectile.position()).normalize();
        } else {
            direction = projectile.getDeltaMovement().scale(-1.0D).normalize();
        }
        projectile.setDeltaMovement(direction.scale(speed));
        projectile.needsSync = true;
        if (deflector instanceof LivingEntity livingEntity) {
            playParrySound(livingEntity);
        }
    };

    public static boolean isParrying(LivingEntity entity, Vec3 sourcePos) {
        if (!AdditionMain.CONFIG.shield_parry || !entity.isBlocking() || entity.getTicksUsingItem() - 5 >= AdditionMain.CONFIG.shield_parry_ticks) {
            return false;
        }
        Vec3 facing = Vec3.directionFromRotation(0.0F, entity.getYHeadRot());
        Vec3 direction = sourcePos.vectorTo(entity.position());
        direction = new Vec3(direction.x, 0.0D, direction.z).normalize();
        return direction.dot(facing) < 0.0D;
    }

    public static boolean canParry(LivingEntity entity, Projectile projectile) {
        if (projectile instanceof AbstractArrow persistentProjectileEntity && persistentProjectileEntity.getPierceLevel() > 0) {
            return false;
        }
        return isParrying(entity, projectile.position());
    }

    public static void parryAttacker(LivingEntity entity, LivingEntity attacker) {
        attacker.knockback(AdditionMain.CONFIG.shield_parry_knockback, entity.getX() - attacker.getX(), entity.getZ() - attacker.getZ(), entity.damageSources().generic(), 0.0F);
        attacker.needsSync = true;
        playParrySound(entity);
    }

    private static void playParrySound(LivingEntity entity) {
        entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.ANVIL_PLACE, entity.getSoundSource(), 0.4F,
                1.8F + entity.getRandom().nextFloat() * 0.2F);
    }
}
