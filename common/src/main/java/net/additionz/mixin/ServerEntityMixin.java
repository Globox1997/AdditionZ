package net.additionz.mixin;

import net.additionz.access.PassiveAgeAccess;
import net.additionz.access.VillagerAccess;
import net.additionz.network.packet.EntityFlagPacket;
import net.additionz.platform.Services;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerEntity.class)
public class ServerEntityMixin {

    @Shadow
    @Final
    private Entity entity;

    @Inject(method = "addPairing", at = @At("TAIL"))
    private void addPairingMixin(ServerPlayer player, CallbackInfo info) {
        if (this.entity instanceof PassiveAgeAccess passiveAgeAccess && passiveAgeAccess.isImmature()) {
            Services.network().sendToPlayer(player, new EntityFlagPacket(this.entity.getId(), EntityFlagPacket.IMMATURE, true));
        }
        if (this.entity instanceof Villager && !((VillagerAccess) this.entity).isMaleVillager()) {
            Services.network().sendToPlayer(player, new EntityFlagPacket(this.entity.getId(), EntityFlagPacket.MALE, false));
        }
    }

}
