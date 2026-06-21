package com.timomcgrath;

public enum PackSquashArchitecture {
    AARCH64_UNKNOWN_LINUX_GNU("aarch64-unknown-linux-gnu"),
    AARCH64_UNKNOWN_LINUX_MUSL("aarch64-unknown-linux-musl"),
    X86_64_UNKNOWN_LINUX_GNU("x86_64-unknown-linux-gnu"),
    X86_64_UNKNOWN_LINUX_MUSL("x86_64-unknown-linux-musl"),
    UNIVERSAL2_APPLE_DARWIN("universal2-apple-darwin"),
    X86_64_PC_WINDOWS_GNU("x86_64-pc-windows-gnu");

    private final String value;

    PackSquashArchitecture(final String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
