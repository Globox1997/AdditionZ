package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.additionz.AdditionMain;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpyglassItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

@Mixin(SpyglassItem.class)
public abstract class SpyglassItemMixin extends Item {

    public SpyglassItemMixin(Properties settings) {
        super(settings);
    }

    @Override
    public void onUseTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        super.onUseTick(world, user, stack, remainingUseTicks);

        if (world.isClientSide() && user instanceof Player player && AdditionMain.CONFIG.eagle_eyed_enchantment && (player.experienceLevel > 0 || player.isCreative()) && stack.isEnchanted()
                && stack.getEnchantments().keySet().stream().anyMatch(entry -> entry.is(AdditionMain.EAGLE_EYED))) {
            HitResult hit = user.pick(128, 0, false);
            BlockPos pos = ((BlockHitResult) hit).getBlockPos();

            if (hit.getType() == HitResult.Type.BLOCK) {
                for (int k = -1; k < 2; k++) {
                    for (int i = -1; i < 2; i++) {
                        for (int u = -1; u < 2; u++) {
                            BlockPos otherPos = pos.above(k).north(i).east(u);
                            if (world.getBlockState(otherPos).is(AdditionMain.EAGLE_EYED_ORES) && world.getRandom().nextFloat() < 0.1F) {
                                for (Direction direction : Direction.values()) {
                                    ParticleUtils.spawnParticlesOnBlockFace(world, otherPos, ParticleTypes.END_ROD, UniformInt.of(0, 2), direction, () -> getRandomVelocity(world.getRandom()), 0.55D);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static Vec3 getRandomVelocity(RandomSource random) {
        return new Vec3(Mth.nextDouble(random, -0.025D, 0.025D), Mth.nextDouble(random, -0.025D, 0.025D), Mth.nextDouble(random, -0.025D, 0.025D));
    }
}
