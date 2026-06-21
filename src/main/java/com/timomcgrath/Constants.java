package com.timomcgrath;

import java.nio.file.FileSystems;

public class Constants {

    public static final String FILE_SEPARATOR = FileSystems.getDefault().getSeparator();
    public static final String OS_ARCH = System.getProperty("os.arch");
    public static final String OS_NAME = System.getProperty("os.name").toLowerCase();
    public static final String JAVA_LIBRARY_PATH = System.getProperty("java.library.path").toLowerCase();
    public static final String AARCH64 = "aarch64";
    public static final String X86_64 = "amd64|x86_64";
    public static final String MUSL = "musl";
    public static final String LINUX = "linux";
    public static final String WINDOWS = "windows";
    public static final String MAC = "mac";
    public static final String DEFAULT_PACK_SQUASH_DOWNLOAD_URL = "https://github.com/ComunidadAylas/PackSquash/releases/download";
    public static final String DEFAULT_PACK_OUTPUT_FILE_NAME = "${project.build.finalName}.zip";
    public static final String DEFAULT_PACK_CONFIG_FILE_NAME = "packsquash.toml";
    public static final String DEFAULT_PACK_INPUT_DIRECTORY_PATH = "${basedir}";
    public static final String PACKSQUASH = "packsquash";
    public static final String ZIP = "zip";

    public static final int EXIT_CODE_SUCCESS = 0;
}
