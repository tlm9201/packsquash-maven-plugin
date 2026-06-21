package com.timomcgrath;

import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.repository.LocalRepositoryManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class RepositoryCacheResolver {

    private static final String GROUP_ID = "aylas.org";
    private static final String FAILED_TO_SAVE = "Failed to save artifact to local repository cache";
    private final RepositorySystemSession repositorySystemSession;

    public RepositoryCacheResolver(final RepositorySystemSession repositorySystemSession) {
        this.repositorySystemSession = repositorySystemSession;
    }

    public Path resolve(CacheDescriptor cacheDescriptor) {
        LocalRepositoryManager manager = repositorySystemSession.getLocalRepositoryManager();
        return manager.getRepository().getBasedir().toPath()
                .resolve(manager.getPathForLocalArtifact(createArtifact(cacheDescriptor)));
    }

    public void save(CacheDescriptor descriptor, Path artifactPath) {
        LocalRepositoryManager manager = repositorySystemSession.getLocalRepositoryManager();
        Path targetPath = manager.getRepository().getBasedir().toPath()
                .resolve(manager.getPathForLocalArtifact(createArtifact(descriptor)));
        try {
            Files.createDirectories(targetPath.getParent());
            Files.copy(artifactPath, targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PackSquashPluginException(FAILED_TO_SAVE, e);
        }
    }

    private DefaultArtifact createArtifact(CacheDescriptor cacheDescriptor) {
        String version = cacheDescriptor.getVersion().replaceAll("^v", "");

        DefaultArtifact artifact;

        if (cacheDescriptor.getClassifier() == null) {
            artifact = new DefaultArtifact(
                    GROUP_ID,
                    cacheDescriptor.getName(),
                    cacheDescriptor.getExtension(),
                    version
            );
        } else {
            artifact = new DefaultArtifact(
                    GROUP_ID,
                    cacheDescriptor.getName(),
                    cacheDescriptor.getClassifier(),
                    cacheDescriptor.getExtension(),
                    version
            );
        }
        return artifact;
    }
}
