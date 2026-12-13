package net.additionz.util;

import net.additionz.AdditionMain;
import net.additionz.network.packet.StampedePacket;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

@Environment(EnvType.CLIENT)
public class StampedeClientUtil {

    private static int stampedeCooldown = 0;

    public static void init() {
        ClientTickEvents.END_LEVEL_TICK.register(world -> {
            Player player = Minecraft.getInstance().player;
            if (player != null && player.level() == world) {
                tickShield(player.getMainHandItem(), world, player, false);
                tickShield(player.getOffhandItem(), world, player, true);
            }
        });
    }

    private static void tickShield(ItemStack stack, Level world, Entity entity, boolean offhand) {
        if (AdditionMain.CONFIG.stampede_enchantment && stack.getItem() instanceof ShieldItem && stack.isEnchanted()
                && stack.getEnchantments().keySet().stream().anyMatch(entry -> entry.is(AdditionMain.STAMPEDE))) {
            if (stampedeCooldown <= 0) {
                if (entity instanceof Player playerEntity) {
                    if (playerEntity.isBlocking() && playerEntity.onGround() && Minecraft.getInstance().options.keySprint.isDown()) {
                        Optional<Holder<Enchantment>> optional = stack.getEnchantments().keySet().stream()
                                .filter(entry -> entry.is(AdditionMain.STAMPEDE)).findFirst();
                        if (optional.isPresent() && !optional.isEmpty()) {
                            int enchantmentLevel = EnchantmentHelper.getItemEnchantmentLevel(optional.get(), stack);
                            Vec3 rotationVec3d = playerEntity.getLookAngle().multiply(1.0D, 0.1D, 1.0D).normalize();
                            rotationVec3d = rotationVec3d.multiply(1.0D + (double) enchantmentLevel * 0.5D, 1.0D, 1.0D + (double) enchantmentLevel * 0.5D);
                            playerEntity.push(rotationVec3d.x, Math.abs(rotationVec3d.y) + (double) enchantmentLevel * 0.1D, rotationVec3d.z);
                            playerEntity.getCooldowns().addCooldown(stack, 120);
                            stampedeCooldown = 120;
                        }
                    }
                }
            } else {
                if (stampedeCooldown >= 110) {
                    List<Entity> list = world.getEntities(entity, entity.getBoundingBox());
                    if (!list.isEmpty()) {
                        for (Entity value : list)
                            if (value instanceof LivingEntity) {
                                Optional<Holder<Enchantment>> optional = stack.getEnchantments().keySet().stream()
                                        .filter(entry -> entry.is(AdditionMain.STAMPEDE)).findFirst();
                                if (optional.isPresent() && !optional.isEmpty()) {
                                    int enchantmentLevel = EnchantmentHelper.getItemEnchantmentLevel(optional.get(), stack);
                                    ClientPlayNetworking.send(new StampedePacket(value.getId(), enchantmentLevel, offhand));
                                    entity.setDeltaMovement(0.0D, 0.0D, 0.0D);
                                    stampedeCooldown = 109;
                                }
                            }
                        world.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 1.0f, 1.0f, true);
                    }
                }
                stampedeCooldown--;
            }
        }
    }
}
