package net.additionz.item;

import java.util.List;
import java.util.Optional;

import net.additionz.AdditionMain;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.DimensionTransition;

public class TeleportScrollItem extends Item {

    public TeleportScrollItem(Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack itemStack = user.getItemInHand(hand);
        user.startUsingItem(hand);
        return InteractionResultHolder.consume(itemStack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        BlockPos blockPos = context.getClickedPos();
        Player playerEntity = context.getPlayer();
        if (!AdditionMain.CONFIG.teleport_scroll_lodestone || playerEntity == null || !world.getBlockState(blockPos).is(Blocks.LODESTONE)) {
            return super.useOn(context);
        }
        world.playSound(null, blockPos, SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.PLAYERS, 1.0f, 1.0f);
        if (!world.isClientSide()) {
            ItemStack itemStack = context.getItemInHand();
            LodestoneTracker lodestoneTrackerComponent = new LodestoneTracker(Optional.of(GlobalPos.of(world.dimension(), blockPos)), true);
            if (!playerEntity.hasInfiniteMaterials() && itemStack.getCount() == 1) {
                itemStack.set(DataComponents.LODESTONE_TRACKER, lodestoneTrackerComponent);
            } else {
                ItemStack attunedStack = itemStack.copyWithCount(1);
                itemStack.consume(1, playerEntity);
                attunedStack.set(DataComponents.LODESTONE_TRACKER, lodestoneTrackerComponent);
                if (!playerEntity.getInventory().add(attunedStack)) {
                    playerEntity.drop(attunedStack, false);
                }
            }
        }
        return InteractionResult.sidedSuccess(world.isClientSide());
    }

    @Override
    public void releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
        if (world.isClientSide()) {
            Minecraft.getInstance().getSoundManager().stop(ResourceLocation.parse("minecraft:block.beacon.ambient"), null);
        }
    }

    @Override
    public void onUseTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        if (!world.isClientSide() && user.hurtTime > 0) {
            user.releaseUsingItem();
        }
        if (remainingUseTicks == 199 || remainingUseTicks == 125 || remainingUseTicks == 50) {
            world.playSound(null, user.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 1.0f, 1.0f);
        }
        if (remainingUseTicks <= 1) {
            if (!world.isClientSide() && user instanceof ServerPlayer serverPlayerEntity) {
                Optional<GlobalPos> lodestonePos = getLodestonePos(stack);
                if (lodestonePos.isPresent()) {
                    ServerLevel lodestoneWorld = serverPlayerEntity.getServer().getLevel(lodestonePos.get().dimension());
                    BlockPos blockPos = lodestonePos.get().pos();
                    if (lodestoneWorld == null || !lodestoneWorld.getBlockState(blockPos).is(Blocks.LODESTONE)) {
                        serverPlayerEntity.displayClientMessage(Component.translatable("item.additionz.teleport_scroll.lodestone_missing"), true);
                        user.releaseUsingItem();
                        return;
                    }
                    serverPlayerEntity.teleportTo(lodestoneWorld, blockPos.getX() + 0.5D, blockPos.getY() + 1.0D, blockPos.getZ() + 0.5D, user.getYRot(), user.getXRot());
                } else {
                    DimensionTransition teleportTarget = serverPlayerEntity.findRespawnPositionAndUseSpawnBlock(true, DimensionTransition.DO_NOTHING);
                    serverPlayerEntity.teleportTo(teleportTarget.newLevel(), teleportTarget.pos().x(), teleportTarget.pos().y(), teleportTarget.pos().z(), user.getYRot(), user.getXRot());
                }
                serverPlayerEntity.level().playSound(null, serverPlayerEntity.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS);
            }
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
        if (user instanceof ServerPlayer serverPlayerEntity) {
            CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayerEntity, stack);
            serverPlayerEntity.awardStat(Stats.ITEM_USED.get(this));
        }
        if (user instanceof Player && !((Player) user).isCreative()) {
            stack.shrink(1);
        }
        if (stack.isEmpty()) {
            return new ItemStack(Items.AIR);
        }
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 200;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return getLodestonePos(stack).isPresent() || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
        super.appendHoverText(stack, context, tooltip, type);
        tooltip.add(Component.translatable("item.additionz.teleport_scroll.tooltip"));
        getLodestonePos(stack).ifPresent(globalPos -> tooltip.add(Component.translatable("item.additionz.teleport_scroll.lodestone", globalPos.pos().getX(), globalPos.pos().getY(),
                globalPos.pos().getZ(), globalPos.dimension().location().toString()).withStyle(ChatFormatting.GRAY)));
    }

    private static Optional<GlobalPos> getLodestonePos(ItemStack stack) {
        LodestoneTracker lodestoneTrackerComponent = stack.get(DataComponents.LODESTONE_TRACKER);
        if (!AdditionMain.CONFIG.teleport_scroll_lodestone || lodestoneTrackerComponent == null) {
            return Optional.empty();
        }
        return lodestoneTrackerComponent.target();
    }

}
