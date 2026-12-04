package com.hbmspace.handler.jei;

import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.main.MainRegistry;
import com.hbmspace.Tags;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeCategory;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class JEIUniversalHandlerSpace implements IRecipeCategory<JEIUniversalHandlerSpace.JeiUniversalRecipe> {

    protected static final ResourceLocation GUI_TEXTURE = new ResourceLocation("hbm", "textures/gui/jei/gui_nei.png");

    protected final IDrawable background;
    protected final String titleKey;
    protected final String uid;
    protected final List<JeiUniversalRecipe> recipes = new ArrayList<>();

    public JEIUniversalHandlerSpace(IGuiHelper helper, String uid, String titleKey, ItemStack[] machines, HashMap<Object, Object> recipeMap) {
        this.uid = uid;
        this.titleKey = titleKey + ".name";
        this.background = helper.createDrawable(GUI_TEXTURE, 5, 11, 166, 65);
        buildRecipes(recipeMap, machines);
    }

    protected void buildRecipes(HashMap<Object, Object> recipeMap, ItemStack[] machines) {
        for (Map.Entry<Object, Object> entry : recipeMap.entrySet()) {
            List<List<ItemStack>> inputs = extractInputLists(entry.getKey());
            ItemStack[] outputs = extractOutput(entry.getValue());

            if (!inputs.isEmpty() && outputs.length > 0) {
                recipes.add(new JeiUniversalRecipe(inputs, outputs, machines));
            }
        }
    }

    public List<JeiUniversalRecipe> getRecipes() {
        return recipes;
    }

    protected List<List<ItemStack>> extractInputLists(Object input) {
        List<List<ItemStack>> inputs = new ArrayList<>();

        if (input instanceof Object[]) {
            Object[] array = (Object[]) input;
            for (Object object : array) {
                List<ItemStack> list = toItemList(object);
                if (!list.isEmpty()) {
                    inputs.add(list);
                }
            }
            if (!inputs.isEmpty()) {
                return inputs;
            }
        } else {
            List<ItemStack> list = toItemList(input);
            if (!list.isEmpty()) {
                inputs.add(list);
                return inputs;
            }
        }

        warn("extractInputLists", input);
        return Collections.emptyList();
    }

    private List<ItemStack> toItemList(Object object) {
        List<ItemStack> list = new ArrayList<>();

        if (object instanceof ItemStack) {
            addCopy(list, (ItemStack) object);
        } else if (object instanceof ItemStack[]) {
            for (ItemStack stack : (ItemStack[]) object) {
                addCopy(list, stack);
            }
        } else if (object instanceof AStack) {
            list.addAll(((AStack) object).getStackList());
        } else if (object instanceof AStack[]) {
            for (AStack stack : (AStack[]) object) {
                if (stack != null) {
                    list.addAll(stack.getStackList());
                }
            }
        } else if (object instanceof Collection) {
            for (Object element : (Collection<?>) object) {
                if (element instanceof ItemStack) {
                    addCopy(list, (ItemStack) element);
                } else if (element instanceof AStack) {
                    list.addAll(((AStack) element).getStackList());
                }
            }
        }

        return list;
    }

    protected ItemStack[] extractOutput(Object output) {
        return extract(output);
    }

    private ItemStack[] extract(Object object) {
        List<ItemStack> stacks = new ArrayList<>();

        if (object instanceof ItemStack) {
            addCopy(stacks, (ItemStack) object);
        } else if (object instanceof ItemStack[]) {
            for (ItemStack stack : (ItemStack[]) object) {
                addCopy(stacks, stack);
            }
        } else if (object instanceof AStack) {
            stacks.addAll(((AStack) object).getStackList());
        } else if (object instanceof AStack[]) {
            for (AStack stack : (AStack[]) object) {
                if (stack != null) {
                    stacks.addAll(stack.getStackList());
                }
            }
        } else if (object instanceof Object[]) {
            for (Object element : (Object[]) object) {
                if (element instanceof ItemStack) {
                    addCopy(stacks, (ItemStack) element);
                } else if (element instanceof AStack) {
                    stacks.addAll(((AStack) element).getStackList());
                }
            }
        } else {
            warn("extract", object);
        }

        return stacks.toArray(new ItemStack[0]);
    }

    private static void addCopy(List<ItemStack> stacks, ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            stacks.add(stack.copy());
        }
    }

    private static void warn(String action, Object object) {
        if (object != null) {
            MainRegistry.logger.warn("NTM Space JEI: " + action + " failed for type " + object.getClass());
        }
    }

    @Override
    public String getUid() {
        return uid;
    }

    @Override
    public String getTitle() {
        return I18n.format(titleKey);
    }

    @Override
    public String getModName() {
        return Tags.MODNAME;
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public void setRecipe(IRecipeLayout recipeLayout, JeiUniversalRecipe recipeWrapper, IIngredients ingredients) {
        IGuiItemStackGroup itemStacks = recipeLayout.getItemStacks();
        List<List<ItemStack>> inputs = ingredients.getInputs(VanillaTypes.ITEM);
        List<List<ItemStack>> outputs = ingredients.getOutputs(VanillaTypes.ITEM);

        for (int i = 0; i < inputs.size(); i++) {
            int[] coords = getInputCoords(inputs.size())[i];
            itemStacks.init(i, true, coords[0], coords[1]);
        }

        for (int i = 0; i < outputs.size(); i++) {
            int[] coords = getOutputCoords(outputs.size())[i];
            itemStacks.init(inputs.size() + i, false, coords[0], coords[1]);
        }

        itemStacks.set(ingredients);

        ItemStack[] machines = recipeWrapper.getMachines();
        if (machines != null && machines.length > 0) {
            int machineSlot = inputs.size() + outputs.size();
            itemStacks.init(machineSlot, false, 74, 31);
            itemStacks.set(machineSlot, Arrays.asList(machines));
        }
    }

    public static int[][] getInputCoords(int count) {
        return gridCoords(count, 48, 12, -18, 18);
    }

    public static int[][] getOutputCoords(int count) {
        return gridCoords(count, 102, 6, 18, 18);
    }

    private static int[][] gridCoords(int count, int startX, int topY, int stepX, int stepY) {
        if (count <= 0) {
            return new int[0][2];
        }

        int columns = count <= 3 ? count : Math.min(3, (int) Math.ceil(count / 3.0D));
        int rows = (int) Math.ceil(count / (double) columns);
        int[][] coords = new int[count][2];
        int index = 0;

        for (int row = 0; row < rows && index < count; row++) {
            int slotsInRow = Math.min(columns, count - index);
            int rowStartX = startX;
            if (count <= 3) {
                rowStartX = startX + stepX * (slotsInRow - 1);
            }
            for (int column = 0; column < slotsInRow && index < count; column++) {
                coords[index][0] = rowStartX + stepX * column;
                coords[index][1] = topY + stepY * row + (rows == 1 ? 18 : 0);
                index++;
            }
        }

        return coords;
    }

    protected static HashMap<Object, Object> wrapRecipes1(HashMap<Object[], Object[]> recipes) {
        return new HashMap<Object, Object>(recipes);
    }

    protected static HashMap<Object, Object> wrapRecipes2(HashMap<Object, Object[]> recipes) {
        return new HashMap<Object, Object>(recipes);
    }

    protected static HashMap<Object, Object> wrapRecipes3(HashMap<Object[], Object> recipes) {
        return new HashMap<Object, Object>(recipes);
    }

    protected static HashMap<Object, Object> wrapRecipes5(HashMap<Object, ItemStack> recipes) {
        return new HashMap<Object, Object>(recipes);
    }

    protected static HashMap<Object, Object> wrapRecipes6(HashMap<ItemStack, ItemStack[]> recipes) {
        return new HashMap<Object, Object>(recipes);
    }

    public static class JeiUniversalRecipe implements IRecipeWrapper {
        protected final List<List<ItemStack>> inputs;
        protected final ItemStack[] outputs;
        protected final ItemStack[] machines;

        public JeiUniversalRecipe(List<List<ItemStack>> inputs, ItemStack[] outputs, ItemStack[] machines) {
            this.inputs = inputs;
            this.outputs = copy(outputs);
            this.machines = copy(machines);
        }

        @Override
        public void getIngredients(IIngredients ingredients) {
            ingredients.setInputLists(VanillaTypes.ITEM, inputs);
            ingredients.setOutputs(VanillaTypes.ITEM, Arrays.asList(outputs));
        }

        public ItemStack[] getMachines() {
            return machines;
        }

        @Override
        public void drawInfo(Minecraft minecraft, int recipeWidth, int recipeHeight, int mouseX, int mouseY) {
            GlStateManager.color(1.0F, 1.0F, 1.0F);
            minecraft.getTextureManager().bindTexture(GUI_TEXTURE);
            Gui.drawModalRectWithCustomSizedTexture(74, 14, 59.0F, 87.0F, 18, 36, 256.0F, 256.0F);

            for (int[] coords : getInputCoords(inputs.size())) {
                Gui.drawModalRectWithCustomSizedTexture(coords[0], coords[1], 5.0F, 87.0F, 18, 18, 256.0F, 256.0F);
            }
            for (int[] coords : getOutputCoords(outputs.length)) {
                Gui.drawModalRectWithCustomSizedTexture(coords[0], coords[1], 5.0F, 87.0F, 18, 18, 256.0F, 256.0F);
            }
        }

        private static ItemStack[] copy(ItemStack[] stacks) {
            if (stacks == null) {
                return new ItemStack[0];
            }

            ItemStack[] copied = new ItemStack[stacks.length];
            for (int i = 0; i < stacks.length; i++) {
                copied[i] = stacks[i] == null ? ItemStack.EMPTY : stacks[i].copy();
            }
            return copied;
        }
    }
}
