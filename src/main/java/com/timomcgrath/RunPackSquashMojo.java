package com.timomcgrath;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;

import java.util.Optional;

import static com.timomcgrath.Constants.*;

@Mojo(name = "run-packsquash", defaultPhase = LifecyclePhase.COMPILE, threadSafe = true)
public class RunPackSquashMojo extends AbstractMojo {

    @Parameter(property = "packSquashConfigPath", defaultValue = DEFAULT_PACK_CONFIG_FILE_NAME)
    private String packSquashConfigPath;
    @Parameter(property = "packSquashOutputArchiveFileName", required = true,
            defaultValue = DEFAULT_PACK_OUTPUT_FILE_NAME)
    private String packSquashOutputArchiveFileName;
    @Parameter(property = "packSquashInputDirectoryPath", required = true, defaultValue = DEFAULT_PACK_INPUT_DIRECTORY_PATH)
    private String packSquashInputDirectoryPath;
    @Parameter(property = "mavenProject", defaultValue = "${project}", readonly = true, required = true)
    private MavenProject mavenProject;

    @Override
    public void execute() {
        PackSquashRunner runner = new PackSquashRunner(
                mavenProject,
                getLog(),
                Optional.ofNullable(packSquashConfigPath),
                packSquashInputDirectoryPath,
                packSquashOutputArchiveFileName
        );
        runner.run();
    }
}
