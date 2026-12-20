package appeng.crafting.pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.criterion.ImpossibleTrigger;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.conditions.ICondition;

import appeng.api.config.Actionable;
import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.AEItemKey;
import appeng.core.AppEng;
import appeng.core.definitions.AEItems;
import appeng.crafting.execution.CraftingCpuHelper;
import appeng.crafting.execution.InputTemplate;
import appeng.crafting.inv.ListCraftingInventory;
import appeng.util.BootstrapMinecraft;
import appeng.util.LoadTranslations;
import appeng.util.RecursiveTagReplace;
import appeng.util.StackUtil;

@BootstrapMinecraft
@LoadTranslations
@MockitoSettings(strictness = Strictness.LENIENT)
class AECraftingPatternTest {
    private final RegistryAccess registries = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);

    private static final ResourceKey<Recipe<?>> TEST_RECIPE_ID = ResourceKey.create(Registries.RECIPE,
            AppEng.makeId("test_recipe"));

    @Mock
    MockedStatic<AppEng> appEngMock;

    @BeforeEach
    void setUp() {
        var appEngInstance = mock(AppEng.class);
        var clientLevel = mock(Level.class);
        when(appEngInstance.getClientLevel()).thenReturn(clientLevel);
        appEngMock.when(AppEng::instance).thenReturn(appEngInstance);
    }

    private final RecipeHolder<CraftingRecipe> TEST_RECIPE = buildRecipe(
            ShapedRecipeBuilder.shaped(BuiltInRegistries.ITEM, RecipeCategory.MISC, Items.STICK)
                    .pattern("xy")
                    .define('x', Items.TORCH)
                    .define('y', Items.DIAMOND));

    private RecipeHolder<CraftingRecipe> buildRecipe(ShapedRecipeBuilder builder) {
        var result = new AtomicReference<ShapedRecipe>();
        builder.unlockedBy("xxx", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()));
        builder.save(new RecipeOutput() {
            @Override
            public Advancement.Builder advancement() {
                return Advancement.Builder.recipeAdvancement();
            }

            @Override
            public void accept(ResourceKey<Recipe<?>> id, Recipe<?> recipe, @Nullable AdvancementHolder advancement,
                    ICondition... conditions) {
                result.set((ShapedRecipe) recipe);
            }

            @Override
            public void includeRootAdvancement() {
            }
        }, TEST_RECIPE_ID);
        return new RecipeHolder<>(TEST_RECIPE_ID, Objects.requireNonNull(result.get()));
    }

    @Test
    void testDecodeWithoutComponent() {
        var item = AEItems.CRAFTING_PATTERN.stack();
        var tag = StackUtil.toTag(registries, item);
        assertNull(decode((CompoundTag) tag));
    }

    /**
     * Sanity check that an encoded pattern that contains item-ids that are now invalid (i.e. mod removed, item removed
     * from mod, etc.) do not crash when being decoded.
     */
    @Test
    void testDecodeWithRemovedIngredientItemIds() {
        var encoded = createTestPattern();
        var encodedTag = StackUtil.toTag(registries, encoded);

        // Replace the diamond ID string with an unknown ID string
        assertEquals(1, RecursiveTagReplace.replace(encodedTag, "minecraft:torch", "minecraft:does_not_exist"));
        var brokenPatternStack = StackUtil.fromTag(registries, encodedTag);

        assertNull(decode(encodedTag));
        assertThat(getExtraTooltip(brokenPatternStack)).containsExactly(
                "Invalid Pattern",
                "Crafts: 1 x Stick",
                "with: 1 x minecraft:does_not_exist",
                " and 1 x Diamond",
                "Substitutes alternate items",
                "Uses fluids directly",
                "Recipe: ae2:test_recipe");
    }

    private List<String> getExtraTooltip(ItemStack stack) {
        var lines = new ArrayList<Component>();
        stack.getItem().appendHoverText(stack, Item.TooltipContext.EMPTY, TooltipDisplay.DEFAULT, lines::add,
                TooltipFlag.ADVANCED);
        return lines.stream().map(Component::getString).toList();
    }

    private ItemStack createTestPattern() {
        return PatternDetailsHelper.encodeCraftingPattern(
                TEST_RECIPE,
                new ItemStack[] {
                        new ItemStack(Items.TORCH),
                        new ItemStack(Items.DIAMOND),
                        ItemStack.EMPTY,
                        ItemStack.EMPTY,
                        ItemStack.EMPTY,
                        ItemStack.EMPTY,
                        ItemStack.EMPTY,
                        ItemStack.EMPTY,
                        ItemStack.EMPTY,
                },
                new ItemStack(Items.STICK),
                true,
                true);
    }

    /**
     * Remainders only depend on the item in a slot for recipes that don't override how remainders are computed, which
     * allows caching them.
     */
    @Test
    void testRemaindersAreCachedForDefaultRemainderLogic() {
        var recipe = Mockito.spy(createMilkRecipe());
        var pattern = decodeMilkPattern(recipe);
        Mockito.clearInvocations(recipe);

        var milkInput = getInput(pattern, Items.MILK_BUCKET);
        var wheatInput = getInput(pattern, Items.WHEAT);
        for (int i = 0; i < 3; i++) {
            assertEquals(AEItemKey.of(Items.BUCKET), milkInput.getRemainingKey(AEItemKey.of(Items.MILK_BUCKET)));
            assertNull(wheatInput.getRemainingKey(AEItemKey.of(Items.WHEAT)));
        }

        // Once for each input
        Mockito.verify(recipe, Mockito.times(2)).getRemainingItems(Mockito.any());
    }

    /**
     * The remainder of items with components can depend on the components.
     */
    @Test
    void testRemaindersOfItemsWithComponentsAreNotCached() {
        var recipe = Mockito.spy(createMilkRecipe());
        var pattern = decodeMilkPattern(recipe);
        Mockito.clearInvocations(recipe);

        var namedMilk = new ItemStack(Items.MILK_BUCKET);
        namedMilk.set(DataComponents.CUSTOM_NAME, Component.literal("Named milk"));
        var milkInput = getInput(pattern, Items.MILK_BUCKET);
        for (int i = 0; i < 3; i++) {
            assertEquals(AEItemKey.of(Items.BUCKET), milkInput.getRemainingKey(AEItemKey.of(namedMilk)));
        }

        Mockito.verify(recipe, Mockito.times(3)).getRemainingItems(Mockito.any());
    }

    /**
     * Recipes that compute remainders themselves may return different remainders every time.
     */
    @Test
    void testRemaindersAreNotCachedForCustomRemainderLogic() {
        var remainders = new ArrayDeque<>(List.of(Items.BOWL, Items.STICK, Items.GLASS_BOTTLE));
        var recipe = new ShapedRecipe(new Recipe.CommonInfo(true),
                new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""), createMilkRecipePattern(),
                new ItemStackTemplate(Items.CAKE)) {
            @Override
            public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
                var result = NonNullList.withSize(input.size(), ItemStack.EMPTY);
                result.set(0, new ItemStack(remainders.removeFirst()));
                return result;
            }
        };
        var pattern = decodeMilkPattern(recipe);
        remainders.clear();
        remainders.addAll(List.of(Items.BOWL, Items.STICK, Items.GLASS_BOTTLE));

        var milkInput = getInput(pattern, Items.MILK_BUCKET);
        var milk = AEItemKey.of(Items.MILK_BUCKET);
        assertEquals(AEItemKey.of(Items.BOWL), milkInput.getRemainingKey(milk));
        assertEquals(AEItemKey.of(Items.STICK), milkInput.getRemainingKey(milk));
        assertEquals(AEItemKey.of(Items.GLASS_BOTTLE), milkInput.getRemainingKey(milk));
    }

    private static ShapedRecipePattern createMilkRecipePattern() {
        return ShapedRecipePattern.of(
                Map.of('x', Ingredient.of(Items.MILK_BUCKET), 'y', Ingredient.of(Items.WHEAT)),
                "xy");
    }

    private static ShapedRecipe createMilkRecipe() {
        return new ShapedRecipe(new Recipe.CommonInfo(true),
                new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""), createMilkRecipePattern(),
                new ItemStackTemplate(Items.CAKE));
    }

    /**
     * Without substitutions, an input only accepts exactly the item it was encoded with.
     */
    @Test
    void testValidTemplatesWithoutSubstitutions() {
        var pattern = decodeMilkPattern(createMilkRecipe(), false);
        var milkInput = getInput(pattern, Items.MILK_BUCKET);
        var level = mock(ServerLevel.class);
        var milk = AEItemKey.of(Items.MILK_BUCKET);

        var inventory = new ListCraftingInventory(what -> {
        });
        inventory.insert(createNamedMilk(), 5, Actionable.MODULATE);
        inventory.insert(AEItemKey.of(Items.WHEAT), 5, Actionable.MODULATE);
        assertThat(CraftingCpuHelper.getValidItemTemplates(inventory, milkInput, level)).isEmpty();

        inventory.insert(milk, 3, Actionable.MODULATE);
        assertThat(CraftingCpuHelper.getValidItemTemplates(inventory, milkInput, level))
                .containsExactly(new InputTemplate(milk, 1));
    }

    /**
     * With substitutions, an input accepts other items that the recipe accepts as well.
     */
    @Test
    void testValidTemplatesWithSubstitutions() {
        var pattern = decodeMilkPattern(createMilkRecipe(), true);
        var milkInput = getInput(pattern, Items.MILK_BUCKET);
        var level = mock(ServerLevel.class);
        var milk = AEItemKey.of(Items.MILK_BUCKET);
        var namedMilk = createNamedMilk();

        var inventory = new ListCraftingInventory(what -> {
        });
        inventory.insert(namedMilk, 5, Actionable.MODULATE);
        inventory.insert(AEItemKey.of(Items.WHEAT), 5, Actionable.MODULATE);
        // The encoded item is also one of the items the recipe accepts, so the same template can be returned twice
        assertThat(CraftingCpuHelper.getValidItemTemplates(inventory, milkInput, level))
                .containsOnly(new InputTemplate(namedMilk, 1));

        inventory.insert(milk, 3, Actionable.MODULATE);
        assertThat(CraftingCpuHelper.getValidItemTemplates(inventory, milkInput, level))
                .containsOnly(new InputTemplate(milk, 1), new InputTemplate(namedMilk, 1));
    }

    private static AEItemKey createNamedMilk() {
        var namedMilk = new ItemStack(Items.MILK_BUCKET);
        namedMilk.set(DataComponents.CUSTOM_NAME, Component.literal("Named milk"));
        return AEItemKey.of(namedMilk);
    }

    private AECraftingPattern decodeMilkPattern(CraftingRecipe recipe) {
        return decodeMilkPattern(recipe, false);
    }

    private AECraftingPattern decodeMilkPattern(CraftingRecipe recipe, boolean substitutions) {
        var holder = new RecipeHolder<>(TEST_RECIPE_ID, recipe);
        var recipeMap = RecipeMap.create(List.<RecipeHolder<?>>of(holder));
        when(AppEng.instance().getRecipeMapForType(Mockito.any(), Mockito.eq(RecipeType.CRAFTING)))
                .thenReturn(recipeMap);

        var encoded = PatternDetailsHelper.encodeCraftingPattern(
                holder,
                new ItemStack[] {
                        new ItemStack(Items.MILK_BUCKET),
                        new ItemStack(Items.WHEAT),
                        ItemStack.EMPTY,
                        ItemStack.EMPTY,
                        ItemStack.EMPTY,
                        ItemStack.EMPTY,
                        ItemStack.EMPTY,
                        ItemStack.EMPTY,
                        ItemStack.EMPTY,
                },
                new ItemStack(Items.CAKE),
                substitutions,
                false);
        var details = PatternDetailsHelper.decodePattern(AEItemKey.of(encoded), mock(ServerLevel.class));
        return assertInstanceOf(AECraftingPattern.class, details);
    }

    private static IPatternDetails.IInput getInput(AECraftingPattern pattern, Item item) {
        for (var input : pattern.getInputs()) {
            if (input.getPossibleInputs()[0].what().equals(AEItemKey.of(item))) {
                return input;
            }
        }
        throw new AssertionError("Pattern has no input for " + item);
    }

    private AECraftingPattern decode(CompoundTag tag) {
        var level = mock(ServerLevel.class, Mockito.RETURNS_DEEP_STUBS);
        var recipeManager = mock(RecipeManager.class, Mockito.RETURNS_DEEP_STUBS);
        when(level.recipeAccess()).thenReturn(recipeManager);
        when(recipeManager.recipeMap().byType(RecipeType.CRAFTING)).thenReturn(List.of(TEST_RECIPE));

        var pattern = StackUtil.fromTag(registries, tag);
        var details = PatternDetailsHelper.decodePattern(AEItemKey.of(pattern), level);
        if (details == null) {
            return null;
        }
        return assertInstanceOf(AECraftingPattern.class, details);
    }
}
