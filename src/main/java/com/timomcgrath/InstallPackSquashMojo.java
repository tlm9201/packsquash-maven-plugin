package com.timomcgrath;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;
import org.eclipse.aether.RepositorySystemSession;

@Mojo(name = "install-packsquash", defaultPhase = LifecyclePhase.GENERATE_RESOURCES, threadSafe = true)
public class InstallPackSquashMojo extends AbstractMojo {

    @Parameter(property = "packSquashDownloadRoot", defaultValue = Constants.DEFAULT_PACK_SQUASH_DOWNLOAD_URL)
    private String packSquashDownloadRoot;
    @Parameter(property = "packSquashVersion", required = true)
    private String packSquashVersion;
    @Parameter(defaultValue = "${repositorySystemSession}", readonly = true, required = true)
    private RepositorySystemSession repositorySystemSession;
    @Parameter(property = "mavenProject", defaultValue = "${project}", readonly = true, required = true)
    private MavenProject mavenProject;

    @Override
    public void execute() {
        PackSquashInstaller packSquashInstaller = new PackSquashInstaller(
                mavenProject,
                getLog(),
                packSquashDownloadRoot,
                packSquashVersion,
                repositorySystemSession);
        packSquashInstaller.install();
    }
}
