package com.hbm.inventory.recipes.loader;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.api.recipe.IRecipeRegisterListener;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.FluidStack;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.main.MainRegistry;
import com.hbm.util.Tuple;
import com.hbmspace.inventory.recipes.AlkylationRecipes;
import com.hbmspace.inventory.recipes.AtmosphereRecipes;
import com.hbmspace.inventory.recipes.CryoRecipes;
import com.hbmspace.inventory.recipes.VacuumCircuitRecipes;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class SerializableRecipe {

    public static final Gson gson = new Gson();
    public static List<SerializableRecipe> recipeHandlers = new ArrayList<>();
    public static List<IRecipeRegisterListener> additionalListeners = new ArrayList<>();

    private static final Map<String, InputStream> recipeSyncHandlers = new HashMap<>();
    private static boolean handlersRegistered;

    public boolean modified;

    public static void registerAllHandlers() {
        if (handlersRegistered) {
            return;
        }

        handlersRegistered = true;
        recipeHandlers.add(new VacuumCircuitRecipes());
        recipeHandlers.add(new CryoRecipes());
        recipeHandlers.add(new AlkylationRecipes());
        recipeHandlers.add(new AtmosphereRecipes());
    }

    public static void initialize() {
        registerAllHandlers();

        File dir = recipeDirectory();
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("Could not create recipe directory " + dir.getAbsolutePath());
        }

        for (SerializableRecipe handler : recipeHandlers) {
            handler.deleteRecipes();

            File file = new File(dir, handler.getFileName());
            InputStream syncStream = recipeSyncHandlers.get(handler.getFileName());
            if (syncStream != null) {
                try {
                    syncStream.reset();
                    if (handler.readRecipeStream(new InputStreamReader(syncStream))) {
                        handler.modified = true;
                    } else {
                        handler.registerDefaults();
                        notifyRecipeLoad(handler);
                        handler.modified = false;
                    }
                } catch (IOException e) {
                    MainRegistry.logger.error("Failed to read synced Space recipe file {}", handler.getFileName(), e);
                    handler.registerDefaults();
                    notifyRecipeLoad(handler);
                    handler.modified = false;
                }
            } else if (file.isFile()) {
                if (handler.readRecipeFile(file)) {
                    handler.modified = true;
                } else {
                    handler.registerDefaults();
                    notifyRecipeLoad(handler);
                    handler.writeTemplateFile(file);
                    handler.modified = false;
                }
            } else {
                handler.registerDefaults();
                notifyRecipeLoad(handler);
                handler.writeTemplateFile(file);
                handler.modified = false;
            }

            handler.registerPost();
        }
    }

    public static void receiveRecipes(String name, byte[] bytes) {
        recipeSyncHandlers.put(name, new ByteArrayInputStream(bytes));
    }

    public static void clearReceivedRecipes() {
        boolean hadRecipes = !recipeSyncHandlers.isEmpty();
        recipeSyncHandlers.clear();
        if (hadRecipes) {
            initialize();
        }
    }

    private static File recipeDirectory() {
        File configDir = resolveHbmConfigDir();
        return new File(configDir, "hbmRecipes");
    }

    private static File resolveHbmConfigDir() {
        try {
            Object value = Class.forName("com.hbm.main.MainRegistry").getField("configDir").get(null);
            if (value instanceof File) {
                return (File) value;
            }
        } catch (Throwable ignored) {
        }

        return new File(new File("config"), "hbm");
    }

    private static void notifyRecipeLoad(SerializableRecipe handler) {
        for (IRecipeRegisterListener listener : additionalListeners) {
            listener.onRecipeLoad(handler.getClass().getSimpleName());
        }
    }

    public abstract String getFileName();

    public abstract Object getRecipeObject();

    public abstract void readRecipe(JsonElement recipe);

    public abstract void writeRecipe(Object recipe, JsonWriter writer) throws IOException;

    public abstract void registerDefaults();

    public abstract void deleteRecipes();

    public void registerPost() {
    }

    public String getComment() {
        return null;
    }

    public boolean allowEmptyRecipeList() {
        return false;
    }

    private boolean readRecipeFile(File file) {
        try {
            return readRecipeStream(new FileReader(file));
        } catch (FileNotFoundException ignored) {
            return false;
        }
    }

    private boolean readRecipeStream(Reader reader) {
        try (Reader closeable = reader) {
            JsonObject object = gson.fromJson(closeable, JsonObject.class);
            if (object == null || !object.has("recipes")) {
                return false;
            }

            JsonArray recipes = object.get("recipes").getAsJsonArray();
            for (JsonElement recipe : recipes) {
                readRecipe(recipe);
            }

            return allowEmptyRecipeList() || recipes.size() > 0;
        } catch (Exception e) {
            MainRegistry.logger.error("Failed to read Space recipe file for {}", getClass().getSimpleName(), e);
            return false;
        }
    }

    private void writeTemplateFile(File file) {
        Object recipeObject = getRecipeObject();
        List<Object> recipes = new ArrayList<>();

        if (recipeObject instanceof Collection) {
            recipes.addAll((Collection<?>) recipeObject);
        } else if (recipeObject instanceof Map) {
            recipes.addAll(((Map<?, ?>) recipeObject).entrySet());
        }

        if (recipes.isEmpty() && !allowEmptyRecipeList()) {
            throw new IllegalStateException("Cannot write empty recipe template for " + getClass().getSimpleName());
        }

        File tempFile = new File(file.getParentFile(), file.getName() + ".tmp");
        try {
            try (JsonWriter writer = new JsonWriter(new FileWriter(tempFile))) {
                writer.setIndent("");
                writer.beginObject();
                if (getComment() != null) {
                    writer.name("comment").value(getComment());
                }
                writer.name("recipes").beginArray();
                for (Object recipe : recipes) {
                    writer.beginObject();
                    writeRecipe(recipe, writer);
                    writer.endObject();
                }
                writer.endArray();
                writer.endObject();
            }

            Files.move(tempFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            MainRegistry.logger.error("Failed to write Space recipe template {}", file.getName(), e);
            if (tempFile.isFile() && !tempFile.delete()) {
                MainRegistry.logger.warn("Could not remove incomplete Space recipe template {}", tempFile.getAbsolutePath());
            }
        }
    }

    protected static RecipesCommon.AStack readAStack(JsonArray array) {
        try {
            String kind = array.get(0).getAsString();
            int count = array.size() > 2 ? array.get(2).getAsInt() : 1;

            if ("item".equals(kind)) {
                Item item = Item.REGISTRY.getObject(new ResourceLocation(array.get(1).getAsString()));
                int meta = array.size() > 3 ? array.get(3).getAsInt() : 0;
                return new RecipesCommon.ComparableStack(item, count, meta);
            }

            if ("dict".equals(kind)) {
                return new RecipesCommon.OreDictStack(array.get(1).getAsString(), count);
            }
        } catch (Exception e) {
            MainRegistry.logger.error("Error reading Space stack array {}", array.toString());
        }

        return new RecipesCommon.ComparableStack(Items.AIR);
    }

    protected static RecipesCommon.AStack[] readAStackArray(JsonArray array) {
        try {
            RecipesCommon.AStack[] stacks = new RecipesCommon.AStack[array.size()];
            for (int i = 0; i < stacks.length; i++) {
                stacks[i] = readAStack(array.get(i).getAsJsonArray());
            }
            return stacks;
        } catch (Exception e) {
            MainRegistry.logger.error("Error reading Space stack array {}", array.toString());
            return new RecipesCommon.AStack[0];
        }
    }

    protected static void writeAStack(RecipesCommon.AStack stack, JsonWriter writer) throws IOException {
        writer.beginArray();
        writer.setIndent("");

        if (stack instanceof RecipesCommon.ComparableStack) {
            RecipesCommon.ComparableStack comparable = (RecipesCommon.ComparableStack) stack;
            ItemStack itemStack = comparable.toStack();
            ResourceLocation name = Item.REGISTRY.getNameForObject(itemStack.getItem());
            writer.value("item");
            writer.value(name == null ? "minecraft:air" : name.toString());
            if (stack.count() != 1 || comparable.meta > 0) {
                writer.value(stack.count());
            }
            if (comparable.meta > 0) {
                writer.value(comparable.meta);
            }
        } else if (stack instanceof RecipesCommon.OreDictStack) {
            RecipesCommon.OreDictStack ore = (RecipesCommon.OreDictStack) stack;
            writer.value("dict");
            writer.value(ore.name);
            if (stack.count() != 1) {
                writer.value(stack.count());
            }
        }

        writer.endArray();
        writer.setIndent("");
    }

    protected static boolean matchesIngredients(ItemStack[] inputs, RecipesCommon.AStack[] ingredients) {
        if (inputs == null || ingredients == null || inputs.length != ingredients.length) {
            return false;
        }

        boolean[] used = new boolean[inputs.length];
        for (RecipesCommon.AStack ingredient : ingredients) {
            boolean matched = false;
            for (int i = 0; i < inputs.length; i++) {
                if (!used[i] && ingredient != null && ingredient.matchesRecipe(inputs[i], false)) {
                    used[i] = true;
                    matched = true;
                    break;
                }
            }

            if (!matched) {
                return false;
            }
        }

        return true;
    }

    public static ItemStack readItemStack(JsonArray array) {
        Item item = Item.REGISTRY.getObject(new ResourceLocation(array.get(0).getAsString()));
        int count = array.size() > 1 ? array.get(1).getAsInt() : 1;
        int meta = array.size() > 2 ? array.get(2).getAsInt() : 0;
        return item == null ? ItemStack.EMPTY : new ItemStack(item, count, meta);
    }

    protected static ItemStack[] readItemStackArray(JsonArray array) {
        try {
            ItemStack[] stacks = new ItemStack[array.size()];
            for (int i = 0; i < stacks.length; i++) {
                stacks[i] = readItemStack(array.get(i).getAsJsonArray());
            }
            return stacks;
        } catch (Exception e) {
            MainRegistry.logger.error("Error reading Space item stack array {}", array.toString());
            return new ItemStack[0];
        }
    }

    public static Tuple.Pair<ItemStack, Float>[] readItemStackArrayChance(JsonArray array) {
        @SuppressWarnings("unchecked")
        Tuple.Pair<ItemStack, Float>[] stacks = new Tuple.Pair[array.size()];
        for (int i = 0; i < stacks.length; i++) {
            JsonArray entry = array.get(i).getAsJsonArray();
            ItemStack stack = readItemStack(entry);
            float chance = entry.size() > 3 ? entry.get(3).getAsFloat() : 1.0F;
            stacks[i] = new Tuple.Pair<>(stack, chance);
        }
        return stacks;
    }

    public static void writeItemStack(ItemStack stack, JsonWriter writer) throws IOException {
        writer.beginArray();
        writer.setIndent("");
        ResourceLocation name = Item.REGISTRY.getNameForObject(stack.getItem());
        writer.value(name == null ? "minecraft:air" : name.toString());
        if (stack.getCount() != 1 || stack.getMetadata() > 0) {
            writer.value(stack.getCount());
        }
        if (stack.getMetadata() > 0) {
            writer.value(stack.getMetadata());
        }
        writer.endArray();
        writer.setIndent("");
    }

    public static void writeItemStackChance(Tuple.Pair<ItemStack, Float> stack, JsonWriter writer) throws IOException {
        writeItemStack(stack.getKey(), writer);
    }

    protected static FluidStack readFluidStack(JsonArray array) {
        try {
            String name = array.get(0).getAsString();
            int fill = array.size() > 1 ? array.get(1).getAsInt() : 0;
            int pressure = array.size() > 2 ? array.get(2).getAsInt() : 0;
            return new FluidStack(Fluids.fromName(name), fill, pressure);
        } catch (Exception e) {
            MainRegistry.logger.error("Error reading Space fluid stack array {}", array.toString());
            return new FluidStack(Fluids.NONE, 0);
        }
    }

    protected static FluidStack[] readFluidStackArray(JsonArray array) {
        FluidStack[] stacks = new FluidStack[array.size()];
        for (int i = 0; i < stacks.length; i++) {
            stacks[i] = readFluidStack(array.get(i).getAsJsonArray());
        }
        return stacks;
    }

    public static void writeFluidStack(FluidStack stack, JsonWriter writer) throws IOException {
        writer.beginArray();
        writer.setIndent("");
        if (stack == null || stack.type == null) {
            writer.value("NONE");
            writer.value(0);
        } else {
            writer.value(stack.type.getName());
            writer.value(stack.fill);
        }
        if (stack != null && stack.pressure != 0) {
            writer.value(stack.pressure);
        }
        writer.endArray();
        writer.setIndent("");
    }
}
