package com.hbmspace.compat;

import java.lang.reflect.Field;
import java.util.Collection;

public final class HbmDynamicModelsCompat {

    private HbmDynamicModelsCompat() {
    }

    public static void add(Object model) {
        mutate(model, true);
    }

    public static void remove(Object model) {
        mutate(model, false);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void mutate(Object model, boolean add) {
        try {
            Class<?> dynamicModels = Class.forName("com.hbm.items.IDynamicModels", false, HbmDynamicModelsCompat.class.getClassLoader());
            Field instancesField = dynamicModels.getField("INSTANCES");
            Object instances = instancesField.get(null);
            if (instances instanceof Collection) {
                Collection collection = (Collection) instances;
                if (add) {
                    collection.add(model);
                } else {
                    collection.remove(model);
                }
            }
        } catch (ReflectiveOperationException | LinkageError ignored) {
        }
    }
}
