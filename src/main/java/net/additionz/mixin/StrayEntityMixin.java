package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.additionz.AdditionMain;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Stray;
import net.minecraft.world.level.Level;

@Mixin(Stray.class)
public abstract class StrayEntityMixin extends AbstractSkeleton {

    public StrayEntityMixin(EntityType<? extends AbstractSkeleton> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    protected boolean isSunBurnTick() {
        if (!AdditionMain.CONFIG.strays_affected_by_daylight && this.level().getBiome(this.blockPosition()).value().getBaseTemperature() <= 0.4f) {
            return false;
        }
        return super.isSunBurnTick();
    }

}
