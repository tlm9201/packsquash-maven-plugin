package com.timomcgrath;

import org.apache.maven.plugin.logging.Log;
import org.apache.maven.project.MavenProject;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static com.timomcgrath.Constants.*;

public class PackSquashRunner {

    private static final String CONFIG_KEY_PACK_DIRECTORY = "pack_directory";
    private static final String CONFIG_KEY_OUTPUT_FILE_PATH = "output_file_path";
    private static final String FAILED_TO_RUN = "Failed to run PackSquash";
    private static final String FAILED_TO_WRITE_CONFIG = "Failed to write configuration to PackSquash process";
    private static final String EXITED_WITH_ERRORS = "PackSquash process exited with code: ";
    private static final String FAILED_TO_READ_OUTPUT = "Failed to read PackSquash process output";
    private static final char PACKSQUASH_ERROR_CHAR = '!';

    private final MavenProject mavenProject;
    private final Log log;
    private final Optional<String> packSquashConfigPath;
    private final String packSquashInputDirectoryPath;
    private final String packSquashOutputArchiveFileName;

    public PackSquashRunner(final MavenProject mavenProject,
                            final Log log,
                            final Optional<String> packSquashConfigPath,
                            final String packSquashInputDirectoryPath,
                            final String outputArchiveFileName) {
        this.mavenProject = mavenProject;
        this.log = log;
        this.packSquashConfigPath = packSquashConfigPath;
        this.packSquashInputDirectoryPath = packSquashInputDirectoryPath;
        this.packSquashOutputArchiveFileName = outputArchiveFileName;
    }

    public void run() {
        List<String> command = buildCommand();
        ProcessBuilder processBuilder = new ProcessBuilder(command);

        try {
            Process process = processBuilder.start();
            try (OutputStream outputStream = process.getOutputStream();
                 InputStream inputStream = process.getInputStream();
                 InputStream errorStream = process.getErrorStream()) {
                writeConfigurationToOutputStream(outputStream);
                redirectProcessToLog(inputStream);
                redirectProcessToLog(errorStream);
            }
            int exitCode = process.waitFor();
            if (exitCode != EXIT_CODE_SUCCESS) {
                throw new PackSquashPluginException(EXITED_WITH_ERRORS + exitCode);
            }
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error(e);
            throw new PackSquashPluginException(FAILED_TO_RUN, e);
        }
    }

    private void redirectProcessToLog(final InputStream inputStream) {
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                if (line.isEmpty()) {
                    log.info(line);
                } else if (line.charAt(0) == PACKSQUASH_ERROR_CHAR) {
                    log.error(line);
                } else {
                    log.info(line);
                }
            }
        } catch (IOException e) {
            throw new PackSquashPluginException(FAILED_TO_READ_OUTPUT, e);
        }
    }

    private void writeConfigurationToOutputStream(final OutputStream outputStream) throws IOException {
        try (BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(outputStream))) {
            if (packSquashConfigPath.isPresent()) {
                Path configurationPath = Path.of(packSquashConfigPath.get());
                if (Files.exists(configurationPath)) {
                    writeConfigurationFileToBuffer(configurationPath, bufferedWriter);
                }
            }

            writeAdditionalLinesToBuffer(bufferedWriter);
            bufferedWriter.flush();
            outputStream.flush();
        }
    }

    private void writeAdditionalLinesToBuffer(final BufferedWriter bufferedWriter) throws IOException {
        bufferedWriter.write(buildInputDirectoryConfigLine());
        bufferedWriter.newLine();
        bufferedWriter.write(buildOutputFilePathConfigLine());
        bufferedWriter.newLine();
    }

    private void writeConfigurationFileToBuffer(final Path configurationPath,
                                                final BufferedWriter bufferedWriter) throws IOException {
        try (Stream<String> lines = Files.lines(configurationPath)) {
            lines.forEach(line -> {
                try {
                    readLineToBuffer(line, bufferedWriter);
                } catch (IOException e) {
                    log.error(e);
                    throw new PackSquashPluginException(FAILED_TO_WRITE_CONFIG, e);
                }
            });
        }
    }

    private void readLineToBuffer(final String line,
                                  final BufferedWriter bufferedWriter) throws IOException {
        if (!isIgnoredLine(line)) {
            bufferedWriter.write(line);
            bufferedWriter.newLine();
        }
    }

    private boolean isIgnoredLine(final String line) {
        return line.startsWith(CONFIG_KEY_PACK_DIRECTORY) || line.startsWith(CONFIG_KEY_OUTPUT_FILE_PATH);
    }

    private String buildOutputFilePathConfigLine() {
        return buildConfigLine(CONFIG_KEY_OUTPUT_FILE_PATH, buildPackSquashOutputArchiveFilePath());
    }

    private String buildInputDirectoryConfigLine() {
        return buildConfigLine(CONFIG_KEY_PACK_DIRECTORY, packSquashInputDirectoryPath);
    }

    private String buildPackSquashOutputArchiveFilePath() {
        return mavenProject.getBuild().getDirectory() + FILE_SEPARATOR + packSquashOutputArchiveFileName;
    }

    private String buildConfigLine(final String key, final String value) {
        return key + " = \"" + value + "\"";
    }

    private List<String> buildCommand() {
        return List.of(getPackSquashExecutablePath());
    }

    private String getPackSquashExecutablePath() {
        return mavenProject.getBuild().getDirectory() + FILE_SEPARATOR + PACKSQUASH + FILE_SEPARATOR + PACKSQUASH;
    }
}
