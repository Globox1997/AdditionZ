package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.additionz.AdditionMain;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;
import net.minecraft.world.level.Level;

@Mixin(Evoker.class)
public abstract class EvokerEntityMixin extends SpellcasterIllager {

    @Unique
    private boolean usedTotem = false;

    public EvokerEntityMixin(EntityType<? extends SpellcasterIllager> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput nbt) {
        super.readAdditionalSaveData(nbt);
        this.usedTotem = nbt.getBooleanOr("UsedTotem", false);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putBoolean("UsedTotem", this.usedTotem);
    }

    @Override
    public void die(DamageSource damageSource) {
        if (!this.checkTotemDeathProtection(damageSource)) {
            super.die(damageSource);
        }
    }

    private boolean checkTotemDeathProtection(DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        if (!this.usedTotem && AdditionMain.CONFIG.evoker_use_totem_chance > 0.001F && this.level().getRandom().nextFloat() <= AdditionMain.CONFIG.evoker_use_totem_chance) {
            this.usedTotem = true;
            this.setHealth(this.getMaxHealth() * 0.5F);
            this.removeAllEffects();
            this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
            this.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
            this.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
            this.level().broadcastEntityEvent(this, EntityEvent.PROTECTED_FROM_DEATH);
            return true;
        } else
            return false;
    }
}
