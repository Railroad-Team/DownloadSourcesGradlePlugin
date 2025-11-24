package dev.railroadide.downloadsources;

import org.gradle.api.Plugin;
import org.gradle.api.Project;

/**
 * Gradle plugin that downloads sources and Javadoc artifacts for all resolvable dependency configurations.
 */
public class RailroadDownloadSourcesPlugin implements Plugin<Project> {
    static final String EXTENSION_NAME = "railroadDownload";
    static final String TASK_GROUP = "Documentation";

    @Override
    public void apply(Project project) {
        RailroadDownloadSourcesExtension extension = project.getExtensions().create(
                EXTENSION_NAME,
                RailroadDownloadSourcesExtension.class,
                project.getObjects()
        );

        var downloadSources = project.getTasks().register(
                "downloadDependencySources",
                DownloadArtifactsTask.class,
                task -> {
                    task.setDescription("Downloads sources for all resolvable dependency configurations.");
                    task.setGroup(TASK_GROUP);
                    task.getDownloadSources().set(extension.getDownloadSources());
                    task.getDownloadJavadoc().set(false);
                    task.getConfigurations().set(extension.getConfigurations());
                    task.getLogResolvedFiles().set(extension.getLogResolvedFiles());
                    task.onlyIf(t -> task.getDownloadSources().get());
                }
        );

        var downloadJavadoc = project.getTasks().register(
                "downloadDependencyJavadoc",
                DownloadArtifactsTask.class,
                task -> {
                    task.setDescription("Downloads Javadoc for all resolvable dependency configurations.");
                    task.setGroup(TASK_GROUP);
                    task.getDownloadSources().set(false);
                    task.getDownloadJavadoc().set(extension.getDownloadJavadoc());
                    task.getConfigurations().set(extension.getConfigurations());
                    task.getLogResolvedFiles().set(extension.getLogResolvedFiles());
                    task.onlyIf(t -> task.getDownloadJavadoc().get());
                }
        );

        project.getTasks().register(
                "downloadDependencyDocumentation",
                DownloadArtifactsTask.class,
                task -> {
                    task.setDescription("Downloads sources and Javadoc for all resolvable dependency configurations.");
                    task.setGroup(TASK_GROUP);
                    task.getDownloadSources().set(extension.getDownloadSources());
                    task.getDownloadJavadoc().set(extension.getDownloadJavadoc());
                    task.getConfigurations().set(extension.getConfigurations());
                    task.getLogResolvedFiles().set(extension.getLogResolvedFiles());
                    task.mustRunAfter(downloadSources, downloadJavadoc);
                    task.onlyIf(t -> task.getDownloadSources().get() || task.getDownloadJavadoc().get());
                }
        );
    }
}
