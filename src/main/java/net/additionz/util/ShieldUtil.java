package net.additionz.util;

import net.additionz.AdditionMain;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ProjectileDeflection;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

public class ShieldUtil {

    public static final ProjectileDeflection PARRY = (projectile, deflector, random) -> {
        Entity owner = projectile.getOwner();
        double speed = projectile.getVelocity().length();
        Vec3d direction;
        if (owner != null && owner.isAlive() && owner.getWorld() == projectile.getWorld()) {
            direction = owner.getEyePos().subtract(projectile.getPos()).normalize();
        } else {
            direction = projectile.getVelocity().multiply(-1.0D).normalize();
        }
        projectile.setVelocity(direction.multiply(speed));
        projectile.velocityModified = true;
        if (deflector instanceof LivingEntity livingEntity) {
            playParrySound(livingEntity);
        }
    };

    public static boolean isParrying(LivingEntity entity, Vec3d sourcePos) {
        if (!AdditionMain.CONFIG.shield_parry || !entity.isBlocking() || entity.getItemUseTime() - 5 >= AdditionMain.CONFIG.shield_parry_ticks) {
            return false;
        }
        Vec3d facing = Vec3d.fromPolar(0.0F, entity.getHeadYaw());
        Vec3d direction = sourcePos.relativize(entity.getPos());
        direction = new Vec3d(direction.x, 0.0D, direction.z).normalize();
        return direction.dotProduct(facing) < 0.0D;
    }

    public static boolean canParry(LivingEntity entity, ProjectileEntity projectile) {
        if (projectile instanceof PersistentProjectileEntity persistentProjectileEntity && persistentProjectileEntity.getPierceLevel() > 0) {
            return false;
        }
        return isParrying(entity, projectile.getPos());
    }

    public static void parryAttacker(LivingEntity entity, LivingEntity attacker) {
        attacker.takeKnockback(AdditionMain.CONFIG.shield_parry_knockback, entity.getX() - attacker.getX(), entity.getZ() - attacker.getZ());
        attacker.velocityModified = true;
        playParrySound(entity);
    }

    private static void playParrySound(LivingEntity entity) {
        entity.getWorld().playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.BLOCK_ANVIL_PLACE, entity.getSoundCategory(), 0.4F,
                1.8F + entity.getRandom().nextFloat() * 0.2F);
    }
}
