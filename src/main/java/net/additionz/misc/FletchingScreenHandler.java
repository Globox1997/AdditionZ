package net.additionz.misc;

import net.additionz.AdditionMain;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

public class FletchingScreenHandler extends AbstractContainerMenu {

    private final Level world;
    @Nullable
    private RecipeHolder<FletchingRecipe> currentRecipe;

    protected final ResultContainer output = new ResultContainer();
    protected final Container input = new SimpleContainer(4) {

        @Override
        public void setChanged() {
            super.setChanged();
            FletchingScreenHandler.this.slotsChanged(this);
        }
    };
    protected final ContainerLevelAccess context;
    protected final Player player;

    public FletchingScreenHandler(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, ContainerLevelAccess.NULL);
    }

    public FletchingScreenHandler(int syncId, Inventory playerInventory, ContainerLevelAccess context) {
        super(AdditionMain.FLETCHING, syncId);

        this.world = playerInventory.player.level();
        // this.recipes = this.world.getRecipeManager().listAllOfType(AdditionMain.FLETCHING_RECIPE);

        int i;
        this.context = context;
        this.player = playerInventory.player;
        this.addSlot(new Slot(this.input, 0, 30, 17));
        this.addSlot(new Slot(this.input, 1, 30, 35));
        this.addSlot(new Slot(this.input, 2, 30, 53));
        this.addSlot(new Slot(this.input, 3, 73, 35));
        this.addSlot(new Slot(this.output, 4, 128, 35) {

            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player playerEntity) {
                return FletchingScreenHandler.this.canTakeOutput(playerEntity, this.hasItem());
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                FletchingScreenHandler.this.onTakeOutput(player, stack);
            }
        });
        for (i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }
        for (i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }

    @Override
    public void slotsChanged(Container inventory) {
        super.slotsChanged(inventory);
        if (inventory == this.input) {
            this.updateResult();
        }
    }

    private boolean canTakeOutput(Player player, boolean present) {
        if (!(this.world instanceof ServerLevel)) {
            return present;
        }
        return this.currentRecipe != null
                && this.currentRecipe.value().matches(new FletchingRecipeInput(this.input.getItem(2), this.input.getItem(1), this.input.getItem(0), this.input.getItem(3)), this.world);
    }

    private void onTakeOutput(Player player, ItemStack stack) {
        stack.onCraftedBy(player, stack.getCount());

        this.output.awardUsedRecipes(player, List.of(this.input.getItem(0), this.input.getItem(1), this.input.getItem(2), this.input.getItem(3)));
        for (int i = 0; i < 4; i++) {
            this.decrementStack(i);
        }
        // this.context.run((world, pos) -> world.syncWorldEvent(WorldEvents.SMITHING_TABLE_USED, (BlockPos)pos, 0));
    }

    private void decrementStack(int slot) {
        ItemStack itemStack = this.input.getItem(slot);
        itemStack.shrink(1);
        this.input.setItem(slot, itemStack);
    }

    private void updateResult() {
        if (!(this.world instanceof ServerLevel serverLevel)) {
            return;
        }
        FletchingRecipeInput fletchingRecipeInput = new FletchingRecipeInput(this.input.getItem(2), this.input.getItem(1), this.input.getItem(0), this.input.getItem(3));
        List<RecipeHolder<FletchingRecipe>> list = new ArrayList<>();
        for (RecipeHolder<?> recipeHolder : serverLevel.recipeAccess().getRecipes()) {
            if (recipeHolder.value() instanceof FletchingRecipe fletchingRecipe && fletchingRecipe.matches(fletchingRecipeInput, serverLevel)) {
                list.add(new RecipeHolder<>(recipeHolder.id(), fletchingRecipe));
            }
        }

        if (list.isEmpty()) {
            this.output.setItem(0, ItemStack.EMPTY);
        } else {
            boolean hasAddition = false;
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).value().hasAddition()) {
                    this.currentRecipe = list.get(i);
                    hasAddition = true;
                    break;
                }
            }
            if (!hasAddition) {
                this.currentRecipe = list.get(0);
            }
            ItemStack itemStack = this.currentRecipe.value().assemble(new FletchingRecipeInput(this.input.getItem(2), this.input.getItem(1), this.input.getItem(0), this.input.getItem(3)));

            this.output.setRecipeUsed(this.currentRecipe);
            this.output.setItem(0, itemStack);
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.context.execute((world, pos) -> this.clearContainer(player, this.input));
    }

    @Override
    public boolean stillValid(Player player) {
        return this.context.evaluate((world, pos) -> {

            if (!(this.world.getBlockState(pos).is(Blocks.FLETCHING_TABLE))) {
                return false;
            }
            return player.distanceToSqr((double) pos.getX() + 0.5, (double) pos.getY() + 0.5, (double) pos.getZ() + 0.5) <= 64.0;
        }, true);
    }

    private boolean isUsableAsAddition(ItemStack stack) {
        if (stack.getItem() instanceof PotionItem)
            return true;
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = (Slot) this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack itemStack2 = slot.getItem();
            itemStack = itemStack2.copy();
            if (index == 4) {
                // output slot
                if (!this.moveItemStackTo(itemStack2, 5, 41, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(itemStack2, itemStack);
            } else if (index == 0 || index == 1 || index == 2 || index == 3) {
                // input slots
                if (!this.moveItemStackTo(itemStack2, 5, 41, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index >= 5 && index < 41) {
                // player inv slots
                int i = this.isUsableAsAddition(itemStack) ? 3 : 0;
                if (!this.moveItemStackTo(itemStack2, i, 4, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (itemStack2.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (itemStack2.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, itemStack2);
        }
        return itemStack;
    }
}
