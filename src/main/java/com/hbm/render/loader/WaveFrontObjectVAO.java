package com.hbm.render.loader;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

public class WaveFrontObjectVAO implements IModelCustomNamed {

    public static boolean uploaded = true;

    private final HFRWavefrontObject source;
    private final Object delegate;

    public WaveFrontObjectVAO(HFRWavefrontObject source) {
        this(source, null);
    }

    public WaveFrontObjectVAO(HFRWavefrontObject source, boolean colored) {
        this(source, null);
    }

    WaveFrontObjectVAO(HFRWavefrontObject source, Object delegate) {
        this.source = source;
        this.delegate = delegate;
    }

    public void load(HFRWavefrontObject source) {
    }

    public void uploadModels() {
    }

    public void destroy() {
    }

    @Override
    public String getType() {
        Object type = invokeObject("getType");
        return type instanceof String ? (String) type : "vbo";
    }

    @Override
    public void renderAll() {
        if(!invokeVoid("renderAll")) {
            source.renderAll();
        }
    }

    @Override
    public void renderOnly(String... groupNames) {
        if(!invokeVoid("renderOnly", new Class<?>[]{String[].class}, new Object[]{groupNames})) {
            source.renderOnly(groupNames);
        }
    }

    @Override
    public void renderPart(String partName) {
        if(!invokeVoid("renderPart", new Class<?>[]{String.class}, new Object[]{partName})) {
            source.renderPart(partName);
        }
    }

    @Override
    public void renderAllExcept(String... excludedGroupNames) {
        if(!invokeVoid("renderAllExcept", new Class<?>[]{String[].class}, new Object[]{excludedGroupNames})) {
            source.renderAllExcept(excludedGroupNames);
        }
    }

    @Override
    public List<String> getPartNames() {
        Object names = invokeObject("getPartNames");
        return names instanceof List ? (List<String>) names : Collections.emptyList();
    }

    private Object invokeObject(String method) {
        return invokeObject(method, new Class<?>[0], new Object[0]);
    }

    private Object invokeObject(String method, Class<?>[] signature, Object[] args) {
        if(delegate == null) {
            return null;
        }
        try {
            Method m = delegate.getClass().getMethod(method, signature);
            return m.invoke(delegate, args);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private boolean invokeVoid(String method) {
        return invokeVoid(method, new Class<?>[0], new Object[0]);
    }

    private boolean invokeVoid(String method, Class<?>[] signature, Object[] args) {
        if(delegate == null) {
            return false;
        }
        try {
            Method m = delegate.getClass().getMethod(method, signature);
            m.invoke(delegate, args);
            return true;
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }
}
