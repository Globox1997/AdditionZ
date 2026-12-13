package net.additionz.item;

import java.util.Optional;
import java.util.Set;

import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class TeleportPotion extends Item {

    public TeleportPotion(Properties settings) {
        super(settings);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
        if (!world.isClientSide() && user instanceof ServerPlayer serverPlayerEntity) {
            Optional<GlobalPos> optional = serverPlayerEntity.getLastDeathLocation();
            if (optional.isPresent()) {
                ServerLevel deathWorld = serverPlayerEntity.level().getServer().getLevel(optional.get().dimension());
                if (deathWorld != null) {
                    serverPlayerEntity.teleportTo(deathWorld, optional.get().pos().getX() + 0.5D, optional.get().pos().getY(), optional.get().pos().getZ() + 0.5D, Set.of(), user.getYRot(),
                            user.getXRot(), true);
                }
            }
        }
        return super.finishUsingItem(stack, world, user);
    }

}
