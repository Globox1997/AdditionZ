package net.additionz.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.additionz.AdditionMain;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.world.World;

@Mixin(TridentEntity.class)
public abstract class TridentEntityMixin extends PersistentProjectileEntity {

    @Shadow
    @Final
    private static TrackedData<Byte> LOYALTY;
    @Shadow
    private boolean dealtDamage;

    public TridentEntityMixin(EntityType<? extends PersistentProjectileEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void tickInVoid() {
        if (AdditionMain.CONFIG.loyal_trident_void_return && this.dataTracker.get(LOYALTY) > 0 && this.isOwnerAlive()) {
            this.dealtDamage = true;
            return;
        }
        super.tickInVoid();
    }

    @Shadow
    private boolean isOwnerAlive() {
        return false;
    }
}
