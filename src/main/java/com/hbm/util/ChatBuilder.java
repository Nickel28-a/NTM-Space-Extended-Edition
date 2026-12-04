package com.hbm.util;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;

public final class ChatBuilder {

    private final TextComponentString text;
    private ITextComponent last;

    private ChatBuilder(String value) {
        this.text = new TextComponentString(value);
        this.last = text;
    }

    public static ChatBuilder start(String value) {
        return new ChatBuilder(value);
    }

    public static ChatBuilder startTranslation(String key, Object... args) {
        ChatBuilder builder = new ChatBuilder("");
        builder.last = new TextComponentTranslation(key, args);
        builder.text.appendSibling(builder.last);
        return builder;
    }

    public ChatBuilder next(String value) {
        last = new TextComponentString(value);
        text.appendSibling(last);
        return this;
    }

    public ChatBuilder nextTranslation(String key, Object... args) {
        last = new TextComponentTranslation(key, args);
        text.appendSibling(last);
        return this;
    }

    public ChatBuilder color(TextFormatting color) {
        last.getStyle().setColor(color);
        return this;
    }

    public ChatBuilder colorAll(TextFormatting color) {
        text.getStyle().setColor(color);
        return this;
    }

    public TextComponentString flush() {
        return text;
    }
}
