package net.additionz.network;

import net.additionz.AdditionMain;
import net.additionz.block.entity.ChunkLoaderEntity;
import net.additionz.block.screen.ChunkLoaderScreenHandler;
import net.additionz.network.packet.*;
import net.additionz.util.ChestHelper;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;

import java.util.*;

public class AdditionServerPacket {

    private static final int STAMPEDE_COOLDOWN = 100;
    private static final Map<UUID, Long> STAMPEDE_TIMES = new HashMap<>();
    private static final int EMPTY_TO_CHESTS_COOLDOWN = 10;
    private static final Map<UUID, Long> EMPTY_TO_CHESTS_TIMES = new HashMap<>();

    public static void init() {
        PayloadTypeRegistry.playC2S().register(StampedePacket.PACKET_ID, StampedePacket.PACKET_CODEC);
        PayloadTypeRegistry.playC2S().register(ExperiencePacket.PACKET_ID, ExperiencePacket.PACKET_CODEC);
        PayloadTypeRegistry.playC2S().register(ChunkLoaderPacket.PACKET_ID, ChunkLoaderPacket.PACKET_CODEC);
        PayloadTypeRegistry.playC2S().register(EmptyToChestsPacket.PACKET_ID, EmptyToChestsPacket.PACKET_CODEC);

        PayloadTypeRegistry.playS2C().register(TotemPacket.PACKET_ID, TotemPacket.PACKET_CODEC);
        PayloadTypeRegistry.playS2C().register(ElytraPacket.PACKET_ID, ElytraPacket.PACKET_CODEC);
        PayloadTypeRegistry.playS2C().register(ChunkLoaderBlockPacket.PACKET_ID, ChunkLoaderBlockPacket.PACKET_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(StampedePacket.PACKET_ID, (payload, context) -> {
            int entityId = payload.entityId();
            boolean offhand = payload.offhand();
            context.server().execute(() -> {
                ServerPlayerEntity player = context.player();
                if (!AdditionMain.CONFIG.stampede_enchantment) {
                    return;
                }
                ItemStack shieldStack = offhand ? player.getOffHandStack() : player.getMainHandStack();
                int enchantmentLevel = getEnchantmentLevel(shieldStack, AdditionMain.STAMPEDE);
                if (enchantmentLevel <= 0) {
                    return;
                }
                if (!(player.getWorld().getEntityById(entityId) instanceof LivingEntity livingEntity) || livingEntity == player || !livingEntity.isAlive()
                        || !player.canInteractWithEntity(livingEntity, 2.0D)) {
                    return;
                }
                long time = player.getWorld().getTime();
                Long lastStampedeTime = STAMPEDE_TIMES.get(player.getUuid());
                if (lastStampedeTime != null && lastStampedeTime != time && time - lastStampedeTime < STAMPEDE_COOLDOWN) {
                    return;
                }
                STAMPEDE_TIMES.put(player.getUuid(), time);

                if (livingEntity.damage(player.getDamageSources().playerAttack(player), (float) enchantmentLevel * 2.0F)) {
                    livingEntity.takeKnockback((float) enchantmentLevel * 0.5f, MathHelper.sin(player.getYaw() * ((float) Math.PI / 180)),
                            -MathHelper.cos(player.getYaw() * ((float) Math.PI / 180)));
                    if (!player.isCreative()) {
                        shieldStack.damage(1, player, offhand ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND);
                    }
                }
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(ExperiencePacket.PACKET_ID, (payload, context) -> {
            int amount = payload.amount();
            context.server().execute(() -> {
                ServerPlayerEntity player = context.player();
                if (amount <= 0 || !AdditionMain.CONFIG.eagle_eyed_enchantment || !player.isUsingSpyglass() || getEnchantmentLevel(player.getActiveItem(), AdditionMain.EAGLE_EYED) <= 0) {
                    return;
                }
                if (!player.isCreative() && player.experienceLevel > 0) {
                    player.addExperience(-Math.min(amount, 1));
                }
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(ChunkLoaderPacket.PACKET_ID, (payload, context) -> {
            BlockPos pos = payload.pos();
            int chunkId = payload.chunkId();
            boolean enableChunkLoading = payload.enableChunkLoading();
            context.server().execute(() -> {
                ServerPlayerEntity player = context.player();
                if (chunkId < 0 || chunkId > 8) {
                    return;
                }
                if (!(player.currentScreenHandler instanceof ChunkLoaderScreenHandler chunkLoaderScreenHandler) || !chunkLoaderScreenHandler.canUse(player)) {
                    return;
                }
                ChunkLoaderEntity chunkLoaderEntity = chunkLoaderScreenHandler.getChunkLoaderEntity();
                if (chunkLoaderEntity == null || chunkLoaderEntity.isRemoved() || !chunkLoaderEntity.getPos().equals(pos) || !chunkLoaderEntity.canAccess(player)) {
                    return;
                }
                ServerWorld serverWorld = player.getServerWorld();
                ChunkPos chunkPos = ChunkLoaderEntity.getChunkLoaderChunkPos(pos, chunkId);

                if (enableChunkLoading) {
                    if (chunkLoaderEntity.getBurnTime() > 0 && chunkLoaderEntity.getMaxChunksLoaded() > chunkLoaderEntity.getChunkList().size()
                            && !chunkLoaderEntity.getChunkList().contains(chunkId) && !ChunkLoaderEntity.isChunkForceLoaded(serverWorld, chunkPos)) {
                        chunkLoaderEntity.addChunk(chunkId);
                        if (chunkLoaderEntity.isActive()) {
                            ChunkLoaderEntity.updateChunkLoaderChunk(serverWorld, pos, chunkId, true);
                        }
                    }
                } else if (chunkId != 4 && chunkLoaderEntity.getChunkList().contains(chunkId)) {
                    chunkLoaderEntity.removeChunk(chunkId);
                    if (chunkLoaderEntity.isActive()) {
                        ChunkLoaderEntity.updateChunkLoaderChunk(serverWorld, pos, chunkId, false);
                    }
                }
            });
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            STAMPEDE_TIMES.remove(handler.getPlayer().getUuid());
            EMPTY_TO_CHESTS_TIMES.remove(handler.getPlayer().getUuid());
        });
        ServerPlayNetworking.registerGlobalReceiver(EmptyToChestsPacket.PACKET_ID, (payload, context) -> {
            context.server().execute(() -> {
                ServerPlayerEntity player = context.player();
                if (!AdditionMain.CONFIG.emptyToChestsButton || player.isSpectator() || !player.isAlive()) {
                    return;
                }
                int ticks = context.server().getTicks();
                Long lastEmptyToChestsTicks = EMPTY_TO_CHESTS_TIMES.get(player.getUuid());
                if (lastEmptyToChestsTicks != null && ticks - lastEmptyToChestsTicks < EMPTY_TO_CHESTS_COOLDOWN) {
                    return;
                }
                EMPTY_TO_CHESTS_TIMES.put(player.getUuid(), (long) ticks);

                List<Inventory> inventoryList = ChestHelper.getEmptyToChestsInventories(player);
                if (inventoryList.isEmpty()) {
                    return;
                }
                PlayerInventory playerInventory = player.getInventory();
                for (int i = 9; i < 36; i++) {
                    ItemStack stack = playerInventory.getStack(i);
                    if (stack.isEmpty()) {
                        continue;
                    }
                    for (Inventory inventory : inventoryList) {
                        if (inventory.containsAny(otherStack -> otherStack.isOf(stack.getItem()))) {
                            ChestHelper.insertStack(inventory, stack);
                            if (stack.isEmpty()) {
                                break;
                            }
                        }
                    }
                    if (stack.isEmpty()) {
                        playerInventory.setStack(i, ItemStack.EMPTY);
                    }
                }
                playerInventory.markDirty();
            });
        });
    }

    private static int getEnchantmentLevel(ItemStack stack, Identifier enchantmentId) {
        Optional<RegistryEntry<Enchantment>> optional = stack.getEnchantments().getEnchantments().stream().filter(entry -> entry.matchesId(enchantmentId)).findFirst();
        return optional.map(entry -> EnchantmentHelper.getLevel(entry, stack)).orElse(0);
    }
}
