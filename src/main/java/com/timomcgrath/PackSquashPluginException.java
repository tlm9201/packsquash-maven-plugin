package com.timomcgrath;

public class PackSquashPluginException extends RuntimeException {

    public PackSquashPluginException(final String message) {
        super(message);
    }

    public PackSquashPluginException(final String message,
                                     final Throwable cause) {
        super(message, cause);
    }
}
