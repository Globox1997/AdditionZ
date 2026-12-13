package net.additionz.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.additionz.AdditionMain;
import net.additionz.access.IronGolemAccess;
import net.additionz.util.ChainmailUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.storage.loot.LootTable;

@Mixin(Mob.class)
public class MobEntityMixin {

    @Unique
    private static final ResourceKey<LootTable> VILLAGER_IRON_GOLEM_LOOT_TABLE = ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath("additionz", "entities/villager_iron_golem"));

    @Shadow
    private Optional<ResourceKey<LootTable>> lootTable;

    @Inject(method = "populateDefaultEquipmentSlots", at = @At("TAIL"))
    private void initEquipmentMixin(RandomSource random, DifficultyInstance localDifficulty, CallbackInfo info) {
        ChainmailUtil.addMobLinings((Mob) (Object) this, random);
    }

    @Inject(method = "getLootTable", at = @At("HEAD"), cancellable = true)
    private void getLootTableMixin(CallbackInfoReturnable<Optional<ResourceKey<LootTable>>> info) {
        if (this.lootTable.isEmpty() && this instanceof IronGolemAccess ironGolemAccess && ironGolemAccess.isSummonedByVillager() && !AdditionMain.CONFIG.villager_golem_drops_iron) {
            info.setReturnValue(Optional.of(VILLAGER_IRON_GOLEM_LOOT_TABLE));
        }
    }
}
