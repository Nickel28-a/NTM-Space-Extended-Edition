package com.hbm.render.loader;

import net.minecraft.util.ResourceLocation;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HFRWavefrontObject implements IModelCustomNamed {

    public final ArrayList vertices = new ArrayList();
    public final ArrayList vertexNormals = new ArrayList();
    public final ArrayList textureCoordinates = new ArrayList();
    public final ArrayList groupObjects = new ArrayList();
    public ResourceLocation resource;

    private final Object delegate;

    public HFRWavefrontObject(ResourceLocation resource) throws ModelFormatException {
        this.resource = resource;
        this.delegate = createDelegate(new Class<?>[]{ResourceLocation.class}, new Object[]{resource});
    }

    public HFRWavefrontObject(ResourceLocation resource, boolean mixed) throws ModelFormatException {
        this(resource);
    }

    public HFRWavefrontObject(String fileName, InputStream inputStream) throws ModelFormatException {
        this.delegate = createDelegate(new Class<?>[]{String.class, InputStream.class}, new Object[]{fileName, inputStream});
    }

    public void mixedMode() {
    }

    public void destroy() {
    }

    public void loadObjModel(InputStream inputStream) throws ModelFormatException {
    }

    public WaveFrontObjectVAO asVBO() {
        Object vbo = invokeObject("asVBO");
        return new WaveFrontObjectVAO(this, vbo);
    }

    public WaveFrontObjectVAO asColoredVAO() {
        return asVBO();
    }

    @Override
    public String getType() {
        Object type = invokeObject("getType");
        return type instanceof String ? (String) type : "obj";
    }

    @Override
    public void renderAll() {
        invokeVoid("renderAll");
    }

    @Override
    public void renderOnly(String... groupNames) {
        invokeVoid("renderOnly", new Class<?>[]{String[].class}, new Object[]{groupNames});
    }

    @Override
    public void renderPart(String partName) {
        invokeVoid("renderPart", new Class<?>[]{String.class}, new Object[]{partName});
    }

    @Override
    public void renderAllExcept(String... excludedGroupNames) {
        invokeVoid("renderAllExcept", new Class<?>[]{String[].class}, new Object[]{excludedGroupNames});
    }

    @Override
    public List<String> getPartNames() {
        Object names = invokeObject("getPartNames");
        return names instanceof List ? (List<String>) names : Collections.emptyList();
    }

    Object getDelegate() {
        return delegate;
    }

    private static Object createDelegate(Class<?>[] signature, Object[] args) throws ModelFormatException {
        try {
            Class<?> clazz = Class.forName("com.hbm.hfr.render.loader.HFRWavefrontObject");
            return clazz.getConstructor(signature).newInstance(args);
        } catch (ReflectiveOperationException ex) {
            throw new ModelFormatException("Unable to create HFR wavefront model", ex);
        }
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

    private void invokeVoid(String method) {
        invokeVoid(method, new Class<?>[0], new Object[0]);
    }

    private void invokeVoid(String method, Class<?>[] signature, Object[] args) {
        invokeObject(method, signature, args);
    }
}
