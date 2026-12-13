package net.additionz.item;

import java.util.List;
import java.util.Optional;

import net.additionz.AdditionMain;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LodestoneTrackerComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.TeleportTarget;
import net.minecraft.world.World;

public class TeleportScrollItem extends Item {

    public TeleportScrollItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack itemStack = user.getStackInHand(hand);
        user.setCurrentHand(hand);
        return TypedActionResult.consume(itemStack);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos blockPos = context.getBlockPos();
        PlayerEntity playerEntity = context.getPlayer();
        if (!AdditionMain.CONFIG.teleport_scroll_lodestone || playerEntity == null || !world.getBlockState(blockPos).isOf(Blocks.LODESTONE)) {
            return super.useOnBlock(context);
        }
        world.playSound(null, blockPos, SoundEvents.ITEM_LODESTONE_COMPASS_LOCK, SoundCategory.PLAYERS, 1.0f, 1.0f);
        if (!world.isClient()) {
            ItemStack itemStack = context.getStack();
            LodestoneTrackerComponent lodestoneTrackerComponent = new LodestoneTrackerComponent(Optional.of(GlobalPos.create(world.getRegistryKey(), blockPos)), true);
            if (!playerEntity.isInCreativeMode() && itemStack.getCount() == 1) {
                itemStack.set(DataComponentTypes.LODESTONE_TRACKER, lodestoneTrackerComponent);
            } else {
                ItemStack attunedStack = itemStack.copyWithCount(1);
                itemStack.decrementUnlessCreative(1, playerEntity);
                attunedStack.set(DataComponentTypes.LODESTONE_TRACKER, lodestoneTrackerComponent);
                if (!playerEntity.getInventory().insertStack(attunedStack)) {
                    playerEntity.dropItem(attunedStack, false);
                }
            }
        }
        return ActionResult.success(world.isClient());
    }

    @Override
    public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks) {
        if (world.isClient()) {
            MinecraftClient.getInstance().getSoundManager().stopSounds(Identifier.of("minecraft:block.beacon.ambient"), null);
        }
    }

    @Override
    public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        if (!world.isClient() && user.hurtTime > 0) {
            user.stopUsingItem();
        }
        if (remainingUseTicks == 199 || remainingUseTicks == 125 || remainingUseTicks == 50) {
            world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_BEACON_AMBIENT, SoundCategory.PLAYERS, 1.0f, 1.0f);
        }
        if (remainingUseTicks <= 1) {
            if (!world.isClient() && user instanceof ServerPlayerEntity serverPlayerEntity) {
                Optional<GlobalPos> lodestonePos = getLodestonePos(stack);
                if (lodestonePos.isPresent()) {
                    ServerWorld lodestoneWorld = serverPlayerEntity.getServer().getWorld(lodestonePos.get().dimension());
                    BlockPos blockPos = lodestonePos.get().pos();
                    if (lodestoneWorld == null || !lodestoneWorld.getBlockState(blockPos).isOf(Blocks.LODESTONE)) {
                        serverPlayerEntity.sendMessage(Text.translatable("item.additionz.teleport_scroll.lodestone_missing"), true);
                        user.stopUsingItem();
                        return;
                    }
                    serverPlayerEntity.teleport(lodestoneWorld, blockPos.getX() + 0.5D, blockPos.getY() + 1.0D, blockPos.getZ() + 0.5D, user.getYaw(), user.getPitch());
                } else {
                    TeleportTarget teleportTarget = serverPlayerEntity.getRespawnTarget(true, TeleportTarget.NO_OP);
                    serverPlayerEntity.teleport(teleportTarget.world(), teleportTarget.pos().getX(), teleportTarget.pos().getY(), teleportTarget.pos().getZ(), user.getYaw(), user.getPitch());
                }
                serverPlayerEntity.getWorld().playSound(null, serverPlayerEntity.getBlockPos(), SoundEvents.ITEM_CHORUS_FRUIT_TELEPORT, SoundCategory.PLAYERS);
            }
        }
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (user instanceof ServerPlayerEntity serverPlayerEntity) {
            Criteria.CONSUME_ITEM.trigger(serverPlayerEntity, stack);
            serverPlayerEntity.incrementStat(Stats.USED.getOrCreateStat(this));
        }
        if (user instanceof PlayerEntity && !((PlayerEntity) user).isCreative()) {
            stack.decrement(1);
        }
        if (stack.isEmpty()) {
            return new ItemStack(Items.AIR);
        }
        return stack;
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return 200;
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return getLodestonePos(stack).isPresent() || super.hasGlint(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        tooltip.add(Text.translatable("item.additionz.teleport_scroll.tooltip"));
        getLodestonePos(stack).ifPresent(globalPos -> tooltip.add(Text.translatable("item.additionz.teleport_scroll.lodestone", globalPos.pos().getX(), globalPos.pos().getY(),
                globalPos.pos().getZ(), globalPos.dimension().getValue().toString()).formatted(Formatting.GRAY)));
    }

    private static Optional<GlobalPos> getLodestonePos(ItemStack stack) {
        LodestoneTrackerComponent lodestoneTrackerComponent = stack.get(DataComponentTypes.LODESTONE_TRACKER);
        if (!AdditionMain.CONFIG.teleport_scroll_lodestone || lodestoneTrackerComponent == null) {
            return Optional.empty();
        }
        return lodestoneTrackerComponent.target();
    }

}
