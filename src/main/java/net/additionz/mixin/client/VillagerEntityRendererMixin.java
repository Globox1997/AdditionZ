package net.additionz.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.additionz.AdditionMain;
import net.additionz.access.VillagerAccess;
import net.additionz.util.RenderStateUtil;
import net.additionz.util.VillagerModelUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.npc.villager.Villager;

@Environment(EnvType.CLIENT)
@Mixin(VillagerRenderer.class)
public abstract class VillagerEntityRendererMixin {

    @Unique
    private static final Identifier FEMALE_TEXTURE = Identifier.parse("textures/entity/villager/female_villager.png");
    @Unique
    private static final Identifier FRESH_ANIMATIONS_FEMALE_TEXTURE = AdditionMain.identifierOf("textures/entity/villager/female_villager_fresh_animations.png");

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/npc/villager/Villager;Lnet/minecraft/client/renderer/entity/state/VillagerRenderState;F)V", at = @At("TAIL"))
    private void extractRenderStateMixin(Villager villagerEntity, VillagerRenderState state, float partialTicks, CallbackInfo info) {
        RenderStateUtil.set(state, RenderStateUtil.FEMALE_VILLAGER, AdditionMain.CONFIG.villager_gender && !((VillagerAccess) villagerEntity).isMaleVillager());
    }

    @Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/VillagerRenderState;)Lnet/minecraft/resources/Identifier;", at = @At("RETURN"), cancellable = true)
    private void getTextureMixin(VillagerRenderState state, CallbackInfoReturnable<Identifier> info) {
        if (!state.isBaby && RenderStateUtil.is(state, RenderStateUtil.FEMALE_VILLAGER)) {
            info.setReturnValue(VillagerModelUtil.hasFreshAnimationsModel() ? FRESH_ANIMATIONS_FEMALE_TEXTURE : FEMALE_TEXTURE);
        }
    }

}
