package com.p1nero.create_bbq.interaction_points;

import com.mao.barbequesdelight.content.block.BasinBlockEntity;
import com.mao.barbequesdelight.content.recipe.SkeweringInput;
import com.mao.barbequesdelight.content.recipe.SkeweringRecipe;
import com.mao.barbequesdelight.init.registrate.BBQDRecipes;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Optional;

public class BasinlArmInteractionPoint extends ArmInteractionPoint {
    public BasinlArmInteractionPoint(ArmInteractionPointType type, Level level, BlockPos pos, BlockState state) {
        super(type, level, pos, state);
    }

    @Override
    protected Vec3 getInteractionPositionVector() {
        return Vec3.upFromBottomCenterOf(pos, .125);
    }

    @Override
    public int getSlotCount(ArmBlockEntity arm) {
        return 1;
    }

    /**
     * 如果能合成则返回串好的串串，两个槽都试试
     * 如果有空槽位则会添加食物，并且两边不会是相同物品
     */
    @Override
    public ItemStack insert(ArmBlockEntity arm, ItemStack stack, boolean simulate) {
        if (level.getBlockEntity(pos) instanceof BasinBlockEntity be) {
            ItemStack input = stack.copy();
            if (input.is(Items.STICK)) {
                ItemStack stack0 = be.getStack(0);
                ItemStack stack1 = be.getStack(1);
                for (SkeweringInput cont : Arrays.asList(
                        new SkeweringInput(input, stack0, stack1),
                        new SkeweringInput(input, stack1, stack0))) {
                    Optional<RecipeHolder<SkeweringRecipe<?>>> optional =
                            level.getRecipeManager().getRecipeFor(BBQDRecipes.RT_SKR.get(), cont, level);
                    if (optional.isPresent()) {
                        if (simulate) {
                            input.shrink(1);
                            return input;
                        }
                        ItemStack result = optional.get().value().assemble(cont, level.registryAccess());
                        be.notifyTile();
                        return result;
                    }
                }
                return stack;
            } else {
                if (be.getStack(0).isEmpty()
                        || ItemStack.isSameItemSameComponents(be.getStack(0), input)
                        && !ItemStack.isSameItemSameComponents(be.getStack(1), input)) {
                    if (!simulate) {
                        addToSlot(be, 0, input);
                        be.notifyTile();
                    } else {
                        input.shrink(1);
                    }
                    return input;
                }

                if (be.getStack(1).isEmpty()
                        || ItemStack.isSameItemSameComponents(be.getStack(1), input)
                        && !ItemStack.isSameItemSameComponents(be.getStack(0), input)) {
                    if (!simulate) {
                        addToSlot(be, 1, input);
                        be.notifyTile();
                    } else {
                        input.shrink(1);
                    }
                    return input;
                }
            }
        }
        return stack;
    }

    /**
     * 往指定槽位放入一个物品，已有同类则数量加一，同时把 input 缩 1
     */
    private static void addToSlot(BasinBlockEntity be, int slot, ItemStack input) {
        ItemStack existing = be.getStack(slot);
        if (existing.isEmpty()) {
            be.setStack(slot, input.copyWithCount(1));
        } else {
            existing.grow(1);
            be.setStack(slot, existing);
        }
        input.shrink(1);
    }

    @Override
    public ItemStack extract(ArmBlockEntity arm, int slot, int amount, boolean simulate) {
        return ItemStack.EMPTY;
    }

    public static class Type extends ArmInteractionPointType {
        @Override
        public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
            return level.getBlockEntity(pos) instanceof BasinBlockEntity;
        }

        @Nullable
        @Override
        public ArmInteractionPoint createPoint(Level level, BlockPos pos, BlockState state) {
            return new BasinlArmInteractionPoint(this, level, pos, state);
        }
    }
}
