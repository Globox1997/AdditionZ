package net.additionz.network;

import net.additionz.AdditionMain;
import net.additionz.access.ElytraAccess;
import net.additionz.network.packet.ElytraPacket;
import net.additionz.network.packet.TotemPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AdditionClientPacket {

    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(TotemPacket.PACKET_ID, (payload, context) -> {
            context.client().execute(() -> {
                Minecraft client = context.client();
                client.particleEngine.createTrackingEmitter(client.player, ParticleTypes.TOTEM_OF_UNDYING, 30);
                client.level.playLocalSound(client.player.getX(), client.player.getY(), client.player.getZ(), SoundEvents.TOTEM_USE, client.player.getSoundSource(), 1.0f, 1.0f, false);
                client.player.displayItemActivation(new ItemStack(AdditionMain.TOTEM_OF_NON_BREAKING));
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(ElytraPacket.PACKET_ID, (payload, context) -> {
            int disableElytraTime = payload.disableElytraTime();
            context.client().execute(() -> {
                Minecraft client = context.client();
                client.player.getCooldowns().addCooldown(new ItemStack(Items.ELYTRA), disableElytraTime);
                ((ElytraAccess) client.player).setElytraDisablingTime(disableElytraTime);
            });
        });
    }

}
