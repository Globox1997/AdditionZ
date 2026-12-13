package net.additionz.network;

import net.additionz.AdditionMain;
import net.additionz.block.entity.ChunkLoaderEntity;
import net.additionz.block.screen.ChunkLoaderScreenHandler;
import net.additionz.network.packet.*;
import net.additionz.util.ChestHelper;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ChunkPos;
import java.util.*;

public class AdditionServerPacket {

    private static final int STAMPEDE_COOLDOWN = 100;
    private static final Map<UUID, Long> STAMPEDE_TIMES = new HashMap<>();
    private static final int EMPTY_TO_CHESTS_COOLDOWN = 10;
    private static final Map<UUID, Long> EMPTY_TO_CHESTS_TIMES = new HashMap<>();

    public static void init() {
        PayloadTypeRegistry.serverboundPlay().register(StampedePacket.PACKET_ID, StampedePacket.PACKET_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ExperiencePacket.PACKET_ID, ExperiencePacket.PACKET_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ChunkLoaderPacket.PACKET_ID, ChunkLoaderPacket.PACKET_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(EmptyToChestsPacket.PACKET_ID, EmptyToChestsPacket.PACKET_CODEC);

        PayloadTypeRegistry.clientboundPlay().register(TotemPacket.PACKET_ID, TotemPacket.PACKET_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ElytraPacket.PACKET_ID, ElytraPacket.PACKET_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ChunkLoaderBlockPacket.PACKET_ID, ChunkLoaderBlockPacket.PACKET_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(StampedePacket.PACKET_ID, (payload, context) -> {
            int entityId = payload.entityId();
            boolean offhand = payload.offhand();
            context.server().execute(() -> {
                ServerPlayer player = context.player();
                if (!AdditionMain.CONFIG.stampede_enchantment) {
                    return;
                }
                ItemStack shieldStack = offhand ? player.getOffhandItem() : player.getMainHandItem();
                int enchantmentLevel = getEnchantmentLevel(shieldStack, AdditionMain.STAMPEDE);
                if (enchantmentLevel <= 0) {
                    return;
                }
                if (!(player.level().getEntity(entityId) instanceof LivingEntity livingEntity) || livingEntity == player || !livingEntity.isAlive()
                        || !player.isWithinEntityInteractionRange(livingEntity, 2.0D)) {
                    return;
                }
                long time = player.level().getGameTime();
                Long lastStampedeTime = STAMPEDE_TIMES.get(player.getUUID());
                if (lastStampedeTime != null && lastStampedeTime != time && time - lastStampedeTime < STAMPEDE_COOLDOWN) {
                    return;
                }
                STAMPEDE_TIMES.put(player.getUUID(), time);

                DamageSource damageSource = player.damageSources().playerAttack(player);
                float damage = (float) enchantmentLevel * 2.0F;
                if (livingEntity.hurtServer(player.level(), damageSource, damage)) {
                    livingEntity.knockback((float) enchantmentLevel * 0.5f, Mth.sin(player.getYRot() * ((float) Math.PI / 180)),
                            -Mth.cos(player.getYRot() * ((float) Math.PI / 180)), damageSource, damage);
                    if (!player.isCreative()) {
                        shieldStack.hurtAndBreak(1, player, offhand ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND);
                    }
                }
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(ExperiencePacket.PACKET_ID, (payload, context) -> {
            int amount = payload.amount();
            context.server().execute(() -> {
                ServerPlayer player = context.player();
                if (amount <= 0 || !AdditionMain.CONFIG.eagle_eyed_enchantment || !player.isScoping() || getEnchantmentLevel(player.getUseItem(), AdditionMain.EAGLE_EYED) <= 0) {
                    return;
                }
                if (!player.isCreative() && player.experienceLevel > 0) {
                    player.giveExperiencePoints(-Math.min(amount, 1));
                }
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(ChunkLoaderPacket.PACKET_ID, (payload, context) -> {
            BlockPos pos = payload.pos();
            int chunkId = payload.chunkId();
            boolean enableChunkLoading = payload.enableChunkLoading();
            context.server().execute(() -> {
                ServerPlayer player = context.player();
                if (chunkId < 0 || chunkId > 8) {
                    return;
                }
                if (!(player.containerMenu instanceof ChunkLoaderScreenHandler chunkLoaderScreenHandler) || !chunkLoaderScreenHandler.stillValid(player)) {
                    return;
                }
                ChunkLoaderEntity chunkLoaderEntity = chunkLoaderScreenHandler.getChunkLoaderEntity();
                if (chunkLoaderEntity == null || chunkLoaderEntity.isRemoved() || !chunkLoaderEntity.getBlockPos().equals(pos) || !chunkLoaderEntity.canAccess(player)) {
                    return;
                }
                ServerLevel serverWorld = player.level();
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
            STAMPEDE_TIMES.remove(handler.getPlayer().getUUID());
            EMPTY_TO_CHESTS_TIMES.remove(handler.getPlayer().getUUID());
        });
        ServerPlayNetworking.registerGlobalReceiver(EmptyToChestsPacket.PACKET_ID, (payload, context) -> {
            context.server().execute(() -> {
                ServerPlayer player = context.player();
                if (!AdditionMain.CONFIG.emptyToChestsButton || player.isSpectator() || !player.isAlive()) {
                    return;
                }
                int ticks = context.server().getTickCount();
                Long lastEmptyToChestsTicks = EMPTY_TO_CHESTS_TIMES.get(player.getUUID());
                if (lastEmptyToChestsTicks != null && ticks - lastEmptyToChestsTicks < EMPTY_TO_CHESTS_COOLDOWN) {
                    return;
                }
                EMPTY_TO_CHESTS_TIMES.put(player.getUUID(), (long) ticks);

                List<Container> inventoryList = ChestHelper.getEmptyToChestsInventories(player);
                if (inventoryList.isEmpty()) {
                    return;
                }
                Inventory playerInventory = player.getInventory();
                for (int i = 9; i < 36; i++) {
                    ItemStack stack = playerInventory.getItem(i);
                    if (stack.isEmpty()) {
                        continue;
                    }
                    for (Container inventory : inventoryList) {
                        if (inventory.hasAnyMatching(otherStack -> otherStack.is(stack.getItem()))) {
                            ChestHelper.insertStack(inventory, stack);
                            if (stack.isEmpty()) {
                                break;
                            }
                        }
                    }
                    if (stack.isEmpty()) {
                        playerInventory.setItem(i, ItemStack.EMPTY);
                    }
                }
                playerInventory.setChanged();
            });
        });
    }

    private static int getEnchantmentLevel(ItemStack stack, Identifier enchantmentId) {
        Optional<Holder<Enchantment>> optional = stack.getEnchantments().keySet().stream().filter(entry -> entry.is(enchantmentId)).findFirst();
        return optional.map(entry -> EnchantmentHelper.getItemEnchantmentLevel(entry, stack)).orElse(0);
    }
}
