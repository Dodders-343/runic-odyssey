package com.dodsleystudio.runicodyssey.datagen;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.item.ModItems;
import com.dodsleystudio.runicodyssey.recipe.data.PowerCurve;
import com.dodsleystudio.runicodyssey.recipe.data.RunicEngravingRecipe;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Generates the Runic Engraver's recipes.
 * A plain DataProvider rather than a RecipeProvider: RecipeProvider.getName() is final,
 * and the data generator rejects two providers with the same name.
 */
public class RunicEngravingRecipeProvider implements DataProvider {
    private final PackOutput.PathProvider recipePathProvider;
    private final CompletableFuture<HolderLookup.Provider> registries;

    public RunicEngravingRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        this.recipePathProvider = output.createRegistryElementsPathProvider(Registries.RECIPE);
        this.registries = registries;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return registries.thenCompose(lookup -> {
            Map<ResourceLocation, RunicEngravingRecipe> recipes = new LinkedHashMap<>();
            buildRecipes(recipes);
            checkEverySpellRuneIsEngravable(recipes.values());

            return CompletableFuture.allOf(recipes.entrySet().stream()
                    .map(entry -> DataProvider.saveStable(cachedOutput, lookup, Recipe.CODEC,
                            entry.getValue(), recipePathProvider.json(entry.getKey())))
                    .toArray(CompletableFuture[]::new));
        });
    }

    @Override
    public String getName() {
        return "Runic Engraving Recipes";
    }

    // Base costs by catalyst rarity and spell strength. Runes are used up when cast, so even rare ones stay modest
    private static final float COMMON = 1.5F;
    private static final float UNCOMMON = 2.0F;
    private static final float RARE = 2.5F;

    private void buildRecipes(Map<ResourceLocation, RunicEngravingRecipe> output) {
        // === SAGE ===
        runicEngraving(output, "meditation_rune", SpellDomain.SAGE, Items.EMERALD, ModItems.MEDITATION_RUNE, fixed(COMMON, 1));
        runicEngraving(output, "plant_growth_rune", SpellDomain.SAGE, Items.BONE_MEAL, ModItems.PLANT_GROWTH_RUNE, scaling(COMMON, 1.0F, 1));
        runicEngraving(output, "minimorph_rune", SpellDomain.SAGE, Items.RED_MUSHROOM, ModItems.MINIMORPH_RUNE, scaling(UNCOMMON, 1.0F, 1, 9));
        runicEngraving(output, "megamorph_rune", SpellDomain.SAGE, Items.RED_MUSHROOM_BLOCK, ModItems.MEGAMORPH_RUNE, scaling(UNCOMMON, 1.0F, 1, 9));

        // === STONE ===
        runicEngraving(output, "raise_wall_rune", SpellDomain.STONE, Items.COBBLESTONE, ModItems.RAISE_WALL_RUNE, 4, scaling(COMMON, 1.0F, 1));
        runicEngraving(output, "tunnel_bore_rune", SpellDomain.STONE, Items.DIAMOND, ModItems.TUNNEL_BORE_RUNE, scaling(UNCOMMON, 1.0F, 1));
        runicEngraving(output, "oregury_rune", SpellDomain.STONE, Items.GLOWSTONE_DUST, ModItems.OREGURY_RUNE, scaling(RARE, 1.0F, 4));
        runicEngraving(output, "fangs_rune", SpellDomain.STONE, Items.POINTED_DRIPSTONE, ModItems.FANGS_RUNE, scaling(COMMON, 1.0F, 1));

        // === FROST ===
        runicEngraving(output, "flash_freeze_rune", SpellDomain.FROST, Items.PACKED_ICE, ModItems.FLASH_FREEZE_RUNE, scaling(COMMON, 1.0F, 1));
        runicEngraving(output, "freezing_sphere_rune", SpellDomain.FROST, Items.PRISMARINE_CRYSTALS, ModItems.FREEZING_SPHERE_RUNE, scaling(UNCOMMON, 1.0F, 1));
        runicEngraving(output, "summon_snow_golems_rune", SpellDomain.FROST, Items.CARVED_PUMPKIN, ModItems.SUMMON_SNOW_GOLEMS_RUNE, scaling(UNCOMMON, 1.0F, 1));
        runicEngraving(output, "ice_bridge_rune", SpellDomain.FROST, Items.ICE, ModItems.ICE_BRIDGE_RUNE, 4, scaling(COMMON, 1.0F, 1));

        // === STORM ===
        runicEngraving(output, "call_lightning_rune", SpellDomain.STORM, Items.COPPER_INGOT, ModItems.CALL_LIGHTNING_RUNE, scaling(RARE, 1.15F, 8));
        runicEngraving(output, "windwalk_rune", SpellDomain.STORM, Items.WIND_CHARGE, ModItems.WINDWALK_RUNE, scaling(UNCOMMON, 1.0F, 1));
        runicEngraving(output, "control_weather_rune", SpellDomain.STORM, Items.PHANTOM_MEMBRANE, ModItems.CONTROL_WEATHER_RUNE, scaling(RARE, 1.00F, 1));
        runicEngraving(output, "summon_breeze_rune", SpellDomain.STORM, Items.BREEZE_ROD, ModItems.SUMMON_BREEZE_RUNE, scaling(UNCOMMON, 1.00F, 1));

        // === TIDE ===
        runicEngraving(output, "aquamorph_rune_nautilus", SpellDomain.TIDE, Items.NAUTILUS_SHELL, ModItems.AQUAMORPH_RUNE, scaling(UNCOMMON, 1.0F, 1));
        runicEngraving(output, "aquamorph_rune_sea_heart", SpellDomain.TIDE, Items.HEART_OF_THE_SEA, ModItems.AQUAMORPH_RUNE, fixed(RARE, 9));
        runicEngraving(output, "water_bubble_rune", SpellDomain.TIDE, Items.BUBBLE_CORAL_FAN, ModItems.WATER_BUBBLE_RUNE, scaling(COMMON, 1.0F, 1));
        runicEngraving(output, "tidal_wave_rune", SpellDomain.TIDE, Items.PRISMARINE_SHARD, ModItems.TIDAL_WAVE_RUNE, scaling(UNCOMMON, 1.0F, 1));
        runicEngraving(output, "summon_guardians_rune", SpellDomain.TIDE, Items.PRISMARINE_CRYSTALS, ModItems.SUMMON_GUARDIANS_RUNE, scaling(UNCOMMON, 1.0F, 1));

        // === FLAME ===
        runicEngraving(output, "flash_ignite_rune", SpellDomain.FLAME, Items.BLAZE_POWDER, ModItems.FLASH_IGNITE_RUNE, scaling(COMMON, 1.0F, 1));
        runicEngraving(output, "fireball_rune", SpellDomain.FLAME, Items.FIRE_CHARGE, ModItems.FIREBALL_RUNE, scaling(RARE, 1.25F, 4));
        runicEngraving(output, "lava_bubble_rune", SpellDomain.FLAME, Items.BUBBLE_CORAL_FAN, ModItems.LAVA_BUBBLE_RUNE, scaling(UNCOMMON, 1.0F, 1));
        runicEngraving(output, "trailblaze_rune", SpellDomain.FLAME, Items.MAGMA_CREAM, ModItems.TRAILBLAZE_RUNE, scaling(UNCOMMON, 1.0F, 1));

        // === VOID ===
        runicEngraving(output, "nether_shift_rune", SpellDomain.VOID, Items.CRYING_OBSIDIAN, ModItems.NETHER_SHIFT_RUNE, scaling(RARE, 1.15F, 2));
        runicEngraving(output, "ender_pocket_rune", SpellDomain.VOID, Items.ENDER_EYE, ModItems.ENDER_POCKET_RUNE, 4, fixed(RARE, 1));
        runicEngraving(output, "dragons_breath_rune", SpellDomain.VOID, Items.DRAGON_BREATH, ModItems.DRAGONS_BREATH_RUNE, scaling(RARE, 1.0F, 1));
        runicEngraving(output, "dragons_breath_rune_imperfect", SpellDomain.VOID, ModItems.IMPERFECT_DRAGONS_BREATH, ModItems.DRAGONS_BREATH_RUNE, scaling(UNCOMMON, 1.0F, 2, 4));
        runicEngraving(output, "dimension_door_rune", SpellDomain.VOID, Items.END_CRYSTAL, ModItems.DIMENSION_DOOR_RUNE, 2, scaling(RARE, 1.25F, 1));

        // === SCULK ===
        runicEngraving(output, "siphon_essence_rune", SpellDomain.SCULK, Items.SOUL_SAND, ModItems.SIPHON_ESSENCE_RUNE, scaling(UNCOMMON, 1.15F, 4));
        runicEngraving(output, "blindness_rune", SpellDomain.SCULK, Items.INK_SAC, ModItems.BLINDNESS_RUNE, scaling(COMMON, 1.0F, 1));
        runicEngraving(output, "sonic_boom_rune", SpellDomain.SCULK, Items.ECHO_SHARD, ModItems.SONIC_BOOM_RUNE, scaling(RARE, 1.15F, 1));
    }

    /** Fails datagen if a spell rune has no engraving recipe, so a new rune can't ship uncraftable */
    private static void checkEverySpellRuneIsEngravable(Collection<RunicEngravingRecipe> recipes) {
        Set<Item> engravable = recipes.stream()
                .map(recipe -> recipe.result().getItem())
                .collect(Collectors.toSet());

        List<ResourceLocation> missing = ModItems.getSpellRunes().stream()
                .filter(rune -> !engravable.contains(rune.get()))
                .map(DeferredItem::getId)
                .toList();

        if (!missing.isEmpty()) {
            throw new IllegalStateException("Spell runes with no Runic Engraving recipe: " + missing);
        }
    }

    private static void runicEngraving(Map<ResourceLocation, RunicEngravingRecipe> output, String name, SpellDomain domain,
                                       ItemLike catalyst, ItemLike result, PowerCurve powerCurve) {
        runicEngraving(output, name, domain, catalyst, result, 1, powerCurve);
    }

    // count: runes made per craft for the same catalyst and XP, each still using its own blank rune
    private static void runicEngraving(Map<ResourceLocation, RunicEngravingRecipe> output, String name, SpellDomain domain,
                                       ItemLike catalyst, ItemLike result, int count, PowerCurve powerCurve) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, name);
        RunicEngravingRecipe recipe = new RunicEngravingRecipe(domain, catalyst.asItem(), new ItemStack(result, count), powerCurve);

        if (output.putIfAbsent(id, recipe) != null) {
            throw new IllegalStateException("Duplicate recipe " + id);
        }
    }

    /** Power 1-8 chosen by the player; the cost in levels is baseCost * power ^ powerScaling */
    private static PowerCurve scaling(float baseCost, float powerScaling, int catalystPerPower) {
        return scaling(baseCost, powerScaling, catalystPerPower, 8);
    }

    private static PowerCurve scaling(float baseCost, float powerScaling, int catalystPerPower, int maxPower) {
        return new PowerCurve(baseCost, maxPower, powerScaling, catalystPerPower, Optional.empty());
    }

    /** Always engraves at the given power, consuming one catalyst per rune */
    private static PowerCurve fixed(float baseCost, int power) {
        return new PowerCurve(baseCost, power, 1.0F, 1, Optional.of(power));
    }
}
