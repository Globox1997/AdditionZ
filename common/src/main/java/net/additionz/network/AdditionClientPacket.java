package net.additionz.network;

import net.additionz.AdditionMain;
import net.additionz.access.ElytraAccess;
import net.additionz.access.PassiveAgeAccess;
import net.additionz.access.VillagerAccess;
import net.additionz.network.packet.ElytraPacket;
import net.additionz.network.packet.EntityFlagPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AdditionClientPacket {

    public static void handleTotem() {
        Minecraft client = Minecraft.getInstance();
        client.particleEngine.createTrackingEmitter(client.player, ParticleTypes.TOTEM_OF_UNDYING, 30);
        client.level.playLocalSound(client.player.getX(), client.player.getY(), client.player.getZ(), SoundEvents.TOTEM_USE, client.player.getSoundSource(), 1.0f, 1.0f, false);
        client.player.displayItemActivation(new ItemStack(AdditionMain.TOTEM_OF_NON_BREAKING));
    }

    public static void handleElytra(ElytraPacket payload) {
        Minecraft client = Minecraft.getInstance();
        int disableElytraTime = payload.disableElytraTime();
        client.player.getCooldowns().addCooldown(new ItemStack(Items.ELYTRA), disableElytraTime);
        ((ElytraAccess) client.player).setElytraDisablingTime(disableElytraTime);
    }

    public static void handleEntityFlag(EntityFlagPacket payload) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) {
            return;
        }
        Entity entity = client.level.getEntity(payload.entityId());
        if (payload.flag() == EntityFlagPacket.IMMATURE && entity instanceof PassiveAgeAccess passiveAgeAccess) {
            passiveAgeAccess.setImmature(payload.value());
        } else if (payload.flag() == EntityFlagPacket.MALE && entity instanceof Villager) {
            ((VillagerAccess) entity).setMaleVillager(payload.value());
        }
    }

}
