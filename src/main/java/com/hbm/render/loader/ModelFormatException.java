package com.hbm.render.loader;

public class ModelFormatException extends RuntimeException {
    public ModelFormatException() {
    }

    public ModelFormatException(String message) {
        super(message);
    }

    public ModelFormatException(String message, Throwable cause) {
        super(message, cause);
    }

    public ModelFormatException(Throwable cause) {
        super(cause);
    }
}
