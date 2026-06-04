package com.p1nero.create_bbq.interaction_points;

import com.p1nero.create_bbq.CreateBBQMod;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class CBInteractionPoints {

    @SuppressWarnings("unchecked")
    public static final DeferredRegister<ArmInteractionPointType> ARM_POINT_TYPES =
            DeferredRegister.create(
                    (ResourceKey<? extends Registry<ArmInteractionPointType>>)
                            CreateBuiltInRegistries.ARM_INTERACTION_POINT_TYPE.key(),
                    CreateBBQMod.MODID);

    public static final Supplier<GrillArmInteractionPoint.Type> GRILL =
            ARM_POINT_TYPES.register("grill", GrillArmInteractionPoint.Type::new);
    public static final Supplier<BasinlArmInteractionPoint.Type> BASIN =
            ARM_POINT_TYPES.register("basin", BasinlArmInteractionPoint.Type::new);
}
