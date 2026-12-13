package net.additionz.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.additionz.AdditionMain;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.resources.RegistryOps;
import org.jetbrains.annotations.Nullable;

public record ConfigResourceCondition(String option) implements ResourceCondition {

    public static final MapCodec<ConfigResourceCondition> CODEC = Codec.STRING.fieldOf("option").xmap(ConfigResourceCondition::new, ConfigResourceCondition::option);
    public static final ResourceConditionType<ConfigResourceCondition> TYPE = ResourceConditionType.create(AdditionMain.identifierOf("config"), CODEC);

    @Override
    public ResourceConditionType<?> getType() {
        return TYPE;
    }

    @Override
    public boolean test(RegistryOps.@Nullable RegistryInfoLookup registryInfo) {
        return switch (this.option) {
        case "teleport_scroll" -> AdditionMain.CONFIG.teleport_scroll;
        case "teleport_potion" -> AdditionMain.CONFIG.teleport_potion;
        default -> false;
        };
    }
}
