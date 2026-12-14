package net.additionz.access;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

public interface WorldAccess {

    public void setLastSpawnEntityType(@Nullable EntityType<?> type);

    public void setLastSpawnBlockPos(@Nullable BlockPos pos);

    @Nullable
    public EntityType<?> getLastSpawnEntityType();

    @Nullable
    public BlockPos getLastSpawnBlockPos();

}
