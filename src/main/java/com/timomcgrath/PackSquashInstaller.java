package com.timomcgrath;

import org.apache.maven.plugin.logging.Log;
import org.apache.maven.project.MavenProject;
import org.eclipse.aether.RepositorySystemSession;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Set;
import java.util.stream.Stream;

import static com.timomcgrath.Constants.*;

public class PackSquashInstaller {

    private static final String OS_NOT_SUPPORTED = "This operating system is not supported by PackSquash.";
    private static final String FAILED_TO_INSTALL = "Failed to install PackSquash";
    private static final String ARCHIVE_CONTAINS_NO_FILES = "The archive does not contain any files:";
    private static final String FAILED_TO_DOWNLOAD = "Failed to download PackSquash from the specified URL:";

    private final Log log;
    private final MavenProject mavenProject;
    private final RepositoryCacheResolver repositoryCacheResolver;
    private final String packSquashDownloadRoot;
    private final String packSquashVersion;
    private final PackSquashArchitecture architecture;

    public PackSquashInstaller(final MavenProject mavenProject,
                               final Log log,
                               final String packSquashDownloadRoot,
                               final String packSquashVersion,
                               final RepositorySystemSession repositorySystemSession) {
        this.mavenProject = mavenProject;
        this.log = log;
        this.packSquashDownloadRoot = packSquashDownloadRoot;
        this.packSquashVersion = packSquashVersion;
        this.repositoryCacheResolver = new RepositoryCacheResolver(repositorySystemSession);
        this.architecture = determineArchitecture();
    }

    public void install() {
        try {
            Path packSquashArchive = resolveArchive();
            mkInstallDir();
            if (!Files.exists(packSquashArchive)) {
                packSquashArchive = download();
                saveArchive(packSquashArchive);
            }

            extract(packSquashArchive);
        } catch (Exception e) {
            Thread.currentThread().interrupt();
            log.error(e);
            throw new PackSquashPluginException(FAILED_TO_INSTALL, e);
        }
    }

    private void mkInstallDir() throws IOException {
        Path installDir = buildInstallationPath();
        if (!Files.isDirectory(installDir)) {
            Files.createDirectories(installDir);
        }
    }

    private void extract(Path zipFilePath) throws IOException {
        Path installDir = buildInstallationPath();
        if (!Files.isDirectory(installDir)) {
            Files.createDirectories(installDir);
        }

        Path targetBinary = installDir.resolve(PACKSQUASH);
        try (FileSystem zipFs = FileSystems.newFileSystem(zipFilePath)) {
            Path root = zipFs.getPath("/");
            try (Stream<Path> walk = Files.walk(root)) {
                Path firstEntry = walk
                        .filter(path -> !Files.isDirectory(path))
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException(ARCHIVE_CONTAINS_NO_FILES + zipFilePath));

                Files.copy(firstEntry, targetBinary, StandardCopyOption.REPLACE_EXISTING);
                Set<PosixFilePermission> currentPermissions = Files.getPosixFilePermissions(targetBinary);
                Files.setPosixFilePermissions(targetBinary, createBinaryPermissions(currentPermissions));
            }
        }
    }

    private Set<PosixFilePermission> createBinaryPermissions(final Set<PosixFilePermission> permissions) {
        permissions.add(PosixFilePermission.OWNER_EXECUTE);
        return permissions;
    }

    private void saveArchive(final Path file) {
        CacheDescriptor cacheDescriptor = createCacheDescriptor();
        repositoryCacheResolver.save(cacheDescriptor, file);
    }

    private Path resolveArchive() {
        CacheDescriptor cacheDescriptor = createCacheDescriptor();
        return repositoryCacheResolver.resolve(cacheDescriptor);
    }

    private CacheDescriptor createCacheDescriptor() {
        return new CacheDescriptor(
                PACKSQUASH,
                packSquashVersion,
                ZIP,
                architecture.getValue()
        );
    }

    private Path download() throws IOException, InterruptedException {
        Path downloadPath = determineDownloadPath();
        HttpClient httpClient = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        String downloadUrl = String.format("%s/%s/%s-%s.%s",
                packSquashDownloadRoot,
                packSquashVersion,
                PACKSQUASH,
                architecture.getValue(),
                ZIP);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(downloadUrl))
                .build();

        HttpResponse<Path> response = httpClient.send(request, HttpResponse.BodyHandlers.ofFile(downloadPath));
        if (response.statusCode() != 200) {
            throw new IOException(FAILED_TO_DOWNLOAD + response);
        }

        httpClient.close();
        return response.body();
    }

    private Path buildInstallationPath() {
        return Path.of(mavenProject.getBuild().getDirectory(), PACKSQUASH);
    }

    private Path determineDownloadPath() {
        String fileName = String.format("%s-%s.%s",
                PACKSQUASH,
                architecture.getValue(),
                ZIP);
        return buildInstallationPath().resolve(fileName);
    }

    private PackSquashArchitecture determineArchitecture() {
        if (OS_NAME.contains(WINDOWS)) {
            return determineWindowsArchitecture();
        } else if (OS_NAME.contains(LINUX)) {
            return determineLinuxArchitecture();
        } else if (OS_NAME.contains(MAC)) {
            return determineMacArchitecture();
        }

        throw new UnsupportedOperationException(OS_NOT_SUPPORTED);
    }

    private PackSquashArchitecture determineWindowsArchitecture() {
        if (OS_ARCH.matches(X86_64)) {
            return PackSquashArchitecture.X86_64_PC_WINDOWS_GNU;
        }

        throw new UnsupportedOperationException(OS_NOT_SUPPORTED);
    }

    private PackSquashArchitecture determineLinuxArchitecture() {
        if (OS_ARCH.matches(AARCH64)) {
            if (JAVA_LIBRARY_PATH.contains(MUSL)) {
                return PackSquashArchitecture.AARCH64_UNKNOWN_LINUX_MUSL;
            } else {
                return PackSquashArchitecture.AARCH64_UNKNOWN_LINUX_GNU;
            }
        } else if (OS_ARCH.matches(X86_64)) {
            if (JAVA_LIBRARY_PATH.contains(MUSL)) {
                return PackSquashArchitecture.X86_64_UNKNOWN_LINUX_MUSL;
            } else {
                return PackSquashArchitecture.X86_64_UNKNOWN_LINUX_GNU;
            }
        }

        throw new UnsupportedOperationException(OS_NOT_SUPPORTED);
    }

    private PackSquashArchitecture determineMacArchitecture() {
        return PackSquashArchitecture.UNIVERSAL2_APPLE_DARWIN;
    }
}
