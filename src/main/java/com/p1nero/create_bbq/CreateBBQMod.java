package com.p1nero.create_bbq;

import com.mao.barbequesdelight.content.block.GrillBlockItem;
import com.mao.barbequesdelight.init.registrate.BBQDBlocks;
import com.mojang.logging.LogUtils;
import com.p1nero.create_bbq.interaction_points.CBInteractionPoints;
import com.p1nero.create_bbq.ponder.scene.CBScenes;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;
import net.createmod.ponder.api.registration.MultiTagBuilder;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(CreateBBQMod.MODID)
public class CreateBBQMod {

    // Define mod id in a common place for everything to reference
    public static final String MODID = "create_arm_made_bbq";
    // Directly reference a slf4j logger
    private static final Logger LOGGER = LogUtils.getLogger();

    public CreateBBQMod(IEventBus modEventBus) {
        CBInteractionPoints.ARM_POINT_TYPES.register(modEventBus);
    }

    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientEvents {

        @SubscribeEvent
        public static void registerClient(FMLClientSetupEvent event) {
            event.enqueueWork(() -> PonderIndex.addPlugin(new PonderPlugin() {
                @Override
                public @NotNull String getModId() {
                    return CreateBBQMod.MODID;
                }

                @Override
                public void registerScenes(@NotNull PonderSceneRegistrationHelper<ResourceLocation> helper) {
                    PonderSceneRegistrationHelper<Item> entryHelper =
                            helper.withKeyFunction(BuiltInRegistries.ITEM::getKey);
                    BuiltInRegistries.ITEM.stream()
                            .filter(item -> item instanceof GrillBlockItem)
                            .forEach(item -> entryHelper.forComponents(item)
                                    .addStoryBoard("grill_ponder", CBScenes::grill, AllCreatePonderTags.ARM_TARGETS));
                    entryHelper.forComponents(BBQDBlocks.BASIN.asItem())
                            .addStoryBoard("basin_ponder", CBScenes::basin, AllCreatePonderTags.ARM_TARGETS);
                }

                @Override
                public void registerTags(@NotNull PonderTagRegistrationHelper<ResourceLocation> helper) {
                    MultiTagBuilder.Tag<Item> builder = helper
                            .withKeyFunction((Item s) -> BuiltInRegistries.ITEM.getKey(s))
                            .addToTag(AllCreatePonderTags.ARM_TARGETS);
                    BuiltInRegistries.ITEM.stream()
                            .filter(item -> item instanceof GrillBlockItem || BBQDBlocks.BASIN.is(item))
                            .forEach(builder::add);
                }
            }));
        }
    }
}
