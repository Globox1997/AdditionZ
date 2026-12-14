package net.additionz.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.additionz.AdditionMain;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.level.Level;

@Mixin(ThrownTrident.class)
public abstract class TridentEntityMixin extends AbstractArrow {

    @Shadow
    @Final
    private static EntityDataAccessor<Byte> ID_LOYALTY;
    @Shadow
    private boolean dealtDamage;

    public TridentEntityMixin(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    protected void onBelowWorld() {
        if (AdditionMain.CONFIG.loyal_trident_void_return && this.entityData.get(ID_LOYALTY) > 0 && this.isAcceptibleReturnOwner()) {
            this.dealtDamage = true;
            return;
        }
        super.onBelowWorld();
    }

    @Shadow
    private boolean isAcceptibleReturnOwner() {
        return false;
    }
}
