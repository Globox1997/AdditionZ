package net.additionz.mixin.accessor;

import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Mob.class)
public interface MobEntityAccess {

    @Accessor("xpReward")
    public int getExperiencePoints();

    @Accessor("xpReward")
    public void setExperiencePoints(int experiencePoints);
}
