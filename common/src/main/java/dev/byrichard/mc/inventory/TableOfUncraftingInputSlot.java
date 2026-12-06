package dev.byrichard.mc.inventory;

import net.minecraft.world.Container;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TableOfUncraftingInputSlot extends Slot {
    private final TableOfUncraftingInventory output;
    private final Level level;

    public TableOfUncraftingInputSlot(Container inventory, TableOfUncraftingInventory outputInventory, int index, int x, int y, Level world) {
        super(inventory, index, x, y);
        this.output = outputInventory;
        this.level = world;
    }

    @Override
    public ItemStack remove(int amount) {
        ItemStack stack = this.container.removeItem(0, amount);
        updateResult(this.container, this.output, this.level);

        return stack;
    }

    @Override
    public void setByPlayer(ItemStack stack, ItemStack previousStack){
        this.set(stack);
        updateResult(this.container, this.output, this.level);
    }

    public static void updateResult(Container input, TableOfUncraftingInventory output, Level world){
        if(!(world instanceof ServerLevel) || output.hasPendingOutput)
            return;

        ItemStack source = input.getItem(0);

        // Get Recipe
        ArrayList<ItemStack> recipeOutput = GetUncraftRecipe(source, world);
        CraftingRecipe recipe = getRecipe(source, world);
        output.inputCount = isEdgeCase(source.getItem()) ? 1 : recipe == null ? 0 : recipe.assemble(CraftingInput.EMPTY).getCount();

        for(int i = 0; i < 9; i++){
            output.setItem(i, recipeOutput.get(i));
        }
    }

    protected static ArrayList<ItemStack> GetUncraftRecipe(ItemStack source, Level world){
        ArrayList<ItemStack> recipeOut = getEmptyOutputField();

        if(source.isEmpty() || source.isDamaged())
            return recipeOut;

        // Edge Case
        if(isNetherite(source.getItem()))
            return getNetheriteRecipe(source.getItem());

        // Get Recipe
        CraftingRecipe recipe = getRecipe(source, world);

        // Not craftable
        if(recipe == null){
            return recipeOut;
        }

        if (recipe instanceof ShapedRecipe shaped) {
            int width  = shaped.getWidth();
            int height = shaped.getHeight();

            if(width > 3 || height > 3)
                return recipeOut;

            List<Optional<Ingredient>> list = shaped.getIngredients();

            for (int row = 0; row < height; ++row) {
                for (int col = 0; col < width; ++col) {

                    int index = col + (row * width);
                    int slotIndex = col + (row * 3);

                    Optional<Ingredient> ingredient = list.get(index);

                    // No stack available (EMPTY ingredient)
                    if(ingredient.isEmpty())
                        continue;

                    ItemStack stack = ingredient.get().display().resolveForFirstStack(SlotDisplayContext.fromLevel(world));
                    if(stack.isEmpty())
                        return getEmptyOutputField();

                    // Create new Stack since taking the old Stack ref results in unwanted behaviour
                    recipeOut.set(slotIndex, stack.copy());
                }
            }
        } else if (recipe instanceof ShapelessRecipe shapeless) {
            List<Ingredient> list = shapeless.placementInfo().ingredients();
            if(list.size() > 9)
                return recipeOut;

            for(int i = 0; i < list.size(); i++){
                ItemStack stack = list.get(i).display().resolveForFirstStack(SlotDisplayContext.fromLevel(world));
                if(stack.isEmpty())
                    return getEmptyOutputField();

                // Create new Stack since taking the old Stack ref results in unwanted behaviour
                recipeOut.set(i, stack.copy());
            }
        }

        return recipeOut;
    }

    private static CraftingRecipe getRecipe(ItemStack source, Level world){
        if(!(world instanceof ServerLevel serverWorld) || source.isEmpty() || source.isDamaged())
            return null;

        return serverWorld.getServer().getRecipeManager().getRecipes().stream()
                .sorted(Comparator.comparing(r -> r.id().identifier().toString()))
                .map(RecipeHolder::value)
                .filter(r -> r instanceof ShapedRecipe || r instanceof ShapelessRecipe)
                .map(r -> (CraftingRecipe)r)
                .filter(r -> !r.placementInfo().isImpossibleToPlace())
                .filter(r -> r.placementInfo().ingredients().stream().noneMatch(ingredient -> ingredient.test(source)))
                .filter(r -> r.assemble(CraftingInput.EMPTY).is(source.getItem()))
                .filter(r -> r.assemble(CraftingInput.EMPTY).getCount() <= source.getCount())
                // Prefer block uncrafts when enough ingots are present, otherwise use nuggets.
                .max(Comparator.comparingInt(r -> r.assemble(CraftingInput.EMPTY).getCount()))
                .orElse(null);
    }

    private static ArrayList<ItemStack> getNetheriteRecipe(Item source){
        // The Map to map a Netherite Item to a Diamond Item
        Map<Item, ItemStack> NETHERITE_TO_DIAMOND_MAP = new HashMap<>() {{
            put(Items.NETHERITE_SWORD, Items.DIAMOND_SWORD.getDefaultInstance());
            put(Items.NETHERITE_PICKAXE, Items.DIAMOND_PICKAXE.getDefaultInstance());
            put(Items.NETHERITE_AXE, Items.DIAMOND_AXE.getDefaultInstance());
            put(Items.NETHERITE_SHOVEL, Items.DIAMOND_SHOVEL.getDefaultInstance());
            put(Items.NETHERITE_HOE, Items.DIAMOND_HOE.getDefaultInstance());
            put(Items.NETHERITE_HELMET, Items.DIAMOND_HELMET.getDefaultInstance());
            put(Items.NETHERITE_CHESTPLATE, Items.DIAMOND_CHESTPLATE.getDefaultInstance());
            put(Items.NETHERITE_LEGGINGS, Items.DIAMOND_LEGGINGS.getDefaultInstance());
            put(Items.NETHERITE_BOOTS, Items.DIAMOND_BOOTS.getDefaultInstance());
            put(Items.NETHERITE_SPEAR, Items.DIAMOND_SPEAR.getDefaultInstance());
            put(Items.NETHERITE_HORSE_ARMOR, Items.DIAMOND_HORSE_ARMOR.getDefaultInstance());
            put(Items.NETHERITE_NAUTILUS_ARMOR, Items.DIAMOND_NAUTILUS_ARMOR.getDefaultInstance());
        }};

        ArrayList<ItemStack> out = getEmptyOutputField();

        out.set(4, NETHERITE_TO_DIAMOND_MAP.get(source));
        out.set(1, Items.NETHERITE_INGOT.getDefaultInstance());

        return out;
    }

    private static boolean isNetherite(Item item) {
        return item == Items.NETHERITE_SWORD || item == Items.NETHERITE_PICKAXE || item == Items.NETHERITE_AXE
                || item == Items.NETHERITE_SHOVEL || item == Items.NETHERITE_HOE || item == Items.NETHERITE_HELMET
                || item == Items.NETHERITE_CHESTPLATE || item == Items.NETHERITE_LEGGINGS || item == Items.NETHERITE_BOOTS
                || item == Items.NETHERITE_SPEAR || item == Items.NETHERITE_HORSE_ARMOR || item == Items.NETHERITE_NAUTILUS_ARMOR;
    }

    public static boolean isEdgeCase(Item source){
        return isNetherite(source);
    }

    private static ArrayList<ItemStack> getEmptyOutputField(){
        ArrayList<ItemStack> list = new ArrayList<>();

        for(int i = 0; i < 9; i++) {
            list.add(Items.AIR.getDefaultInstance());
        }

        return list;
    }
}
