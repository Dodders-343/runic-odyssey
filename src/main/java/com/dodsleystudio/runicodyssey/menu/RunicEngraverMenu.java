package com.dodsleystudio.runicodyssey.menu;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.block.ModBlocks;
import com.dodsleystudio.runicodyssey.item.items.BlankRuneItem;
import com.dodsleystudio.runicodyssey.menu.data.RunicEngravingPlan;
import com.dodsleystudio.runicodyssey.recipe.RunicRecipeCache;
import com.dodsleystudio.runicodyssey.recipe.data.RunicEngravingRecipe;
import com.dodsleystudio.runicodyssey.registry.ModDataComponents;
import com.dodsleystudio.runicodyssey.spell.common.ExperienceCalcUtil;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellAttachments;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Optional;

public class RunicEngraverMenu extends AbstractContainerMenu {
    // 15 bits per slot keeps each value positive once it arrives as a signed short
    private static final int SLOT_BITS = 15;
    private static final int SLOT_MASK = (1 << SLOT_BITS) - 1;

    private final ContainerLevelAccess access;
    private final Player player;
    private final SimpleContainer inputs = new SimpleContainer(2); // 0 = rune, 1 = catalyst
    private final ResultContainer output = new ResultContainer();
    private final DataSlot desiredPowerSlot = DataSlot.standalone();
    // The XP cost in points can outgrow one data slot, which only syncs 16 bits, so it is split across two
    private final DataSlot xpCostLowSlot = DataSlot.standalone();
    private final DataSlot xpCostHighSlot = DataSlot.standalone();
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

        this.addDataSlot(xpCostLowSlot);
        this.addDataSlot(xpCostHighSlot);
        setSyncedXpCost(0);

        // This is so the menu can display the player's known domains (synced client with server)
        this.addDataSlot(knownDomainsMaskSlot);
        if (!player.level().isClientSide()) {
            int mask = 0;
            ServerPlayer serverPlayer = (ServerPlayer) player;

            for (SpellDomain domain : SpellDomain.values()) {
                if (ModSpellAttachments.hasKnownDomain(serverPlayer, domain)) {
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

            // Whole crafts only, e.g. right-clicking 4 Ender Pocket runes takes all 4 rather than 2 of a paid-for craft
            @Override
            public Optional<ItemStack> tryRemove(int count, int decrement, Player player) {
                return super.tryRemove(currentPlan.wholeCraftRunes(count), decrement, player);
            }

            @Override
            public void onTake(Player p, ItemStack stack) {
                RunicEngraverMenu.this.onCraftTaken(p, stack.getCount());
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

            // Only as many whole crafts as the inventory has room for, so no paid-for rune is left behind
            int runesPerCraft = currentPlan.runesPerCraft();
            int movable = Math.min(stack.getCount(), roomInInventory(stack) / runesPerCraft * runesPerCraft);
            if (movable <= 0) return ItemStack.EMPTY;

            // Item stack for runes is often 16, output is up to 64. This repeats until all stacks have been moved and separated.
            ItemStack moving = stack.split(movable);
            while (!moving.isEmpty()) {
                if (!this.moveItemStackTo(moving, 3, 39, true)) break;
            }

            // Should never happen, since the room was counted first, but nothing paid for is lost if it does
            if (!moving.isEmpty()) {
                stack.grow(moving.getCount());
            }

            int movedCount = original.getCount() - stack.getCount();
            if (movedCount <= 0) return ItemStack.EMPTY;

            onCraftTaken(player, movedCount);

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

        currentPlan = RunicEngravingPlan.compute(matchedRecipe, catalystStack.getCount(), runeStack.getCount(), desiredPower);
        if (currentPlan.isEmpty()) {
            clearOutput();
            return;
        }

        ItemStack result = matchedRecipe.result().copyWithCount(currentPlan.runesCraftable());
        result.set(ModDataComponents.POWER.get(), currentPlan.power());
        output.setItem(0, result);
        desiredPowerSlot.set(currentPlan.power());
        setSyncedXpCost(currentPlan.totalXpPoints());
    }

    private void clearOutput() {
        matchedRecipe = null;
        currentPlan = RunicEngravingPlan.empty();
        output.setItem(0, ItemStack.EMPTY);
        desiredPower = 1;
        desiredPowerSlot.set(desiredPower);
        setSyncedXpCost(0);
    }

    private void onCraftTaken(Player taker, int takenRunes) {
        if (matchedRecipe == null || currentPlan.isEmpty() || takenRunes <= 0) return;
        RunicEngravingPlan charged = currentPlan.portionTaken(takenRunes);

        if (!taker.getAbilities().instabuild && !ExperienceCalcUtil.spendExperience(taker, charged.totalXpPoints())) {
            RunicOdyssey.LOGGER.warn("Runic Engraver could not take {} XP from {}; the XP change was cancelled",
                    charged.totalXpPoints(), taker.getName().getString());
        }

        Level level = taker.level();
        float pitch = SoundShapeUtil.randomPitch((ServerLevel) level);
        level.playSound(null, taker.getX(), taker.getY(), taker.getZ(),
                matchedRecipe.domain().getCastSound(), SoundSource.PLAYERS, 0.75F, pitch);

        inputs.removeItem(0, Math.min(charged.runesCraftable(), inputs.getItem(0).getCount()));
        inputs.removeItem(1, Math.min(charged.catalystUsed(), inputs.getItem(1).getCount()));
    }

    // How many of this stack the player's inventory and hotbar could take
    private int roomInInventory(ItemStack stack) {
        int room = 0;
        for (int i = 3; i < 39; i++) {
            Slot slot = this.slots.get(i);
            ItemStack existing = slot.getItem();
            int limit = slot.getMaxStackSize(stack);

            if (existing.isEmpty()) {
                room += limit;
            } else if (ItemStack.isSameItemSameComponents(existing, stack)) {
                room += Math.max(0, limit - existing.getCount());
            }
        }
        return room;
    }

    // Read from the input slots, which are synced to the client, so the screen can explain the current state
    public ItemStack runeInput() {
        return inputs.getItem(0);
    }

    public ItemStack catalystInput() {
        return inputs.getItem(1);
    }

    public int getSyncedPower() {
        return desiredPowerSlot.get();
    }

    // In XP points
    public int getSyncedXpCost() {
        return (xpCostHighSlot.get() << SLOT_BITS) | xpCostLowSlot.get();
    }

    private void setSyncedXpCost(int points) {
        int clamped = Mth.clamp(points, 0, (1 << (SLOT_BITS * 2)) - 1);
        xpCostLowSlot.set(clamped & SLOT_MASK);
        xpCostHighSlot.set(clamped >>> SLOT_BITS);
    }

    private boolean isServerSide() {
        return !player.level().isClientSide();
    }

    public boolean canAfford(Player player) {
        int cost = getSyncedXpCost();
        if (cost <= 0) return false;
        if (player.getAbilities().instabuild) return true;
        return ExperienceCalcUtil.canSpend(player, cost);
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