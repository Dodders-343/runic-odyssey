package com.dodsleystudio.doddercraft.menu;

import com.dodsleystudio.doddercraft.ModDataComponents;
import com.dodsleystudio.doddercraft.block.ModBlocks;
import com.dodsleystudio.doddercraft.item.BlankRuneItem;
import com.dodsleystudio.doddercraft.menu.data.RunicEngravingPlan;
import com.dodsleystudio.doddercraft.recipe.data.RunicEngravingRecipe;
import com.dodsleystudio.doddercraft.recipe.RunicRecipeCache;
import com.dodsleystudio.doddercraft.spell.ModAttachments;
import com.dodsleystudio.doddercraft.spell.SpellDomain;
import com.dodsleystudio.doddercraft.util.SoundShapeUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class RunicEngraverMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    private final Player player;
    private final SimpleContainer inputs = new SimpleContainer(2); // 0 = rune, 1 = catalyst
    private final ResultContainer output = new ResultContainer();
    private final DataSlot desiredPowerSlot = DataSlot.standalone();
    private final DataSlot xpCostSlot = DataSlot.standalone();
    private final DataSlot knownDomainsMaskSlot = DataSlot.standalone();

    private RunicEngravingRecipe matchedRecipe;
    private int desiredPower = 1;
    private RunicEngravingPlan currentPlan = RunicEngravingPlan.empty();

    public RunicEngraverMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public RunicEngraverMenu(int id, Inventory playerInv, ContainerLevelAccess access) {
        super(ModMenus.RUNIC_ENGRAVER.get(), id);
        this.access = access;
        this.player = playerInv.player;

        this.addDataSlot(desiredPowerSlot);
        desiredPowerSlot.set(desiredPower);

        this.addDataSlot(xpCostSlot);
        xpCostSlot.set(0);

        // This is so the menu can display the player's known domains (synced client with server)
        this.addDataSlot(knownDomainsMaskSlot);
        if (!player.level().isClientSide()) {
            int mask = 0;
            ServerPlayer serverPlayer = (ServerPlayer) player;

            for (SpellDomain domain : SpellDomain.values()) {
                if (ModAttachments.hasKnownDomain(serverPlayer, domain)) {
                    mask |= (1 << domain.ordinal());
                }
            }

            knownDomainsMaskSlot.set(mask);
        }

        inputs.addListener(this::slotsChanged);

        // Rune Slot
        this.addSlot(new Slot(inputs, 0, 35, 40) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof BlankRuneItem;
            }
        });

        // Catalyst Slot
        this.addSlot(new Slot(inputs, 1, 71, 40) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return true;
            }
        });

        // Result Slot
        this.addSlot(new Slot(output, 2, 125, 40) {
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }

            @Override
            public boolean mayPickup(Player player) {
                return RunicEngraverMenu.this.canAfford(player);
            }

            @Override
            public void onTake(Player p, ItemStack stack) {
                RunicEngraverMenu.this.onCraftTaken(p);
                super.onTake(p, stack);
            }
        });

        // Inventory
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(
                        playerInv,
                        col + row * 9 + 9,
                        8 + col * 18,
                        84 + row * 18
                ));
            }
        }

        // Hotbar
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(
                    playerInv,
                    col,
                    8 + col * 18,
                    142
            ));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);

        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (index == 2) {
            // Result slot: only allow if affordable, and charge/consume exactly like onTake does
            if (matchedRecipe == null || currentPlan.isEmpty() || !canAfford(player)) return ItemStack.EMPTY;

            // Item stack for runes is often 16, output is up to 64. This repeats until all stacks have been moved and separated.
            boolean movedAny = false;
            while (!stack.isEmpty()) {
                boolean moved = this.moveItemStackTo(stack, 3, 39, true);
                if (!moved) break;
                movedAny = true;
            }
            if (!movedAny) return ItemStack.EMPTY;

            // stack here is the remaining amount in the slot after the partial move
            int movedCount = original.getCount() - stack.getCount();
            if (movedCount <= 0) return ItemStack.EMPTY;

            onCraftTaken(player, movedCount, original.getCount());

            // Whatever the player's inventory can't hold stays in the result slot.
            output.setItem(0, stack.isEmpty() ? ItemStack.EMPTY : stack);

            slot.onQuickCraft(stack, original);

        } else if (index < 2) {
            if (!this.moveItemStackTo(stack, 3, 39, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, original);

        } else {
            if (stack.getItem() instanceof BlankRuneItem) {
                if (!this.moveItemStackTo(stack, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 1, 2, false)) {
                return ItemStack.EMPTY;
            }

            // If there are leftovers, move between inventory/hotbar
            if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        return original;
    }

    @Override
    public void slotsChanged(Container container) {
        if (!isServerSide()) return;
        updateCraftState();
    }

    @Override
    public void broadcastChanges() {
        if (!isServerSide()) return;
        updateCraftState();
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!isServerSide()) return false;
        if (matchedRecipe == null) return false;

        int clamped = Mth.clamp(id, 1, matchedRecipe.powerCurve().maxPower());
        if (clamped == desiredPower) return false;

        this.desiredPower = clamped;
        updateCraftState();
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.RUNIC_ENGRAVER.get());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.access.execute((level, pos) -> this.clearContainer(player, this.inputs));
    }

    private void updateCraftState() {
        ItemStack runeStack = inputs.getItem(0);
        ItemStack catalystStack = inputs.getItem(1);

        if (!(runeStack.getItem() instanceof BlankRuneItem blank) || catalystStack.isEmpty()) {
            clearOutput();
            return;
        }

        SpellDomain domain = blank.getDomain();
        if (!knowsDomain(domain)) {
            clearOutput();
            return;
        }

        matchedRecipe = RunicRecipeCache.find(domain, catalystStack.getItem());
        if (matchedRecipe == null) {
            clearOutput();
            return;
        }

        int effectivePower = desiredPower;
        if (matchedRecipe.powerCurve().fixedPower().isEmpty()) {
            int achievableMax = Math.max(1, catalystStack.getCount() / matchedRecipe.powerCurve().catalystPerPower());
            int cappedMax = Math.min(matchedRecipe.powerCurve().maxPower(), achievableMax);
            effectivePower = Math.min(desiredPower, cappedMax);
        }

        currentPlan = RunicEngravingPlan.compute(matchedRecipe, catalystStack.getCount(), runeStack.getCount(), effectivePower);
        if (currentPlan.isEmpty()) {
            clearOutput();
            return;
        }

        ItemStack result = new ItemStack(matchedRecipe.result(), currentPlan.runesCraftable());
        result.set(ModDataComponents.POWER.get(), currentPlan.power());
        output.setItem(0, result);
        desiredPowerSlot.set(currentPlan.power());
        xpCostSlot.set(currentPlan.totalXpCost());
    }

    private void clearOutput() {
        matchedRecipe = null;
        currentPlan = RunicEngravingPlan.empty();
        output.setItem(0, ItemStack.EMPTY);
        desiredPower = 1;
        desiredPowerSlot.set(desiredPower);
        xpCostSlot.set(0);
    }

    private void onCraftTaken(Player taker) {
        if (matchedRecipe == null || currentPlan.isEmpty()) return;
        onCraftTaken(taker, currentPlan.runesCraftable(), currentPlan.runesCraftable());
    }

    private void onCraftTaken(Player taker, int takenCount, int fullCount) {
        if (matchedRecipe == null || currentPlan.isEmpty() || takenCount <= 0) return;
        RunicEngravingPlan plan = currentPlan;

        // Full count should never be less than 1 if the process gets here
        fullCount = Math.max(fullCount, 1);

        int catalystToConsume;
        int xpToCharge;

        if (takenCount >= fullCount) {
            // Common case: everything was taken.
            catalystToConsume = plan.catalystUsed();
            xpToCharge = plan.totalXpCost();
        } else {
            // Partial pickup (inventory couldn't hold it all)
            catalystToConsume = Mth.ceil(plan.catalystUsed() * (takenCount / (double) fullCount));
            catalystToConsume = Math.min(catalystToConsume, plan.catalystUsed());

            xpToCharge = Mth.ceil(plan.totalXpCost() * (takenCount / (double) fullCount));
            xpToCharge = Math.min(xpToCharge, plan.totalXpCost());
        }

        if (!taker.getAbilities().instabuild) {
            taker.giveExperienceLevels(-xpToCharge);
        }

        Level level = taker.level();
        float pitch = SoundShapeUtil.randomPitch((ServerLevel) level);
        level.playSound(null, taker.getX(), taker.getY(), taker.getZ(),
                matchedRecipe.domain().getCastSound(), SoundSource.PLAYERS, 0.75F, pitch);

        inputs.removeItem(0, Math.min(takenCount, inputs.getItem(0).getCount()));
        inputs.removeItem(1, Math.min(catalystToConsume, inputs.getItem(1).getCount()));
    }

    public int getSyncedPower() {
        return desiredPowerSlot.get();
    }

    public int getSyncedXpCost() {
        return xpCostSlot.get();
    }

    private boolean isServerSide() {
        return !player.level().isClientSide();
    }

    public boolean canAfford(Player player) {
        int cost = xpCostSlot.get();
        if (cost <= 0) return false;
        if (player.getAbilities().instabuild) return true;
        return player.experienceLevel >= cost;
    }

    public boolean isInputEmpty() {
        return inputs.getItem(0).isEmpty() || inputs.getItem(1).isEmpty();
    }

    public boolean hasResult() {
        // Derived from server synched result output for the recipe
        return !output.getItem(0).isEmpty();
    }

    public boolean knowsDomain(SpellDomain domain) {
        return (knownDomainsMaskSlot.get() & (1 << domain.ordinal())) != 0;
    }
}