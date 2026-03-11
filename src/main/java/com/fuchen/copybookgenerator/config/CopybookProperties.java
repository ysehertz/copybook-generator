package com.fuchen.copybookgenerator.config;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "copybook")
public class CopybookProperties {

    private Path resourceRoot = Path.of("resource");
    private String standardDir = "transparent_chars";
    private String compactDir = "dynamic_width_chars_30";

    public Path getResourceRoot() {
        return resourceRoot;
    }

    public void setResourceRoot(Path resourceRoot) {
        this.resourceRoot = resourceRoot;
    }

    public String getStandardDir() {
        return standardDir;
    }

    public void setStandardDir(String standardDir) {
        this.standardDir = standardDir;
    }

    public String getCompactDir() {
        return compactDir;
    }

    public void setCompactDir(String compactDir) {
        this.compactDir = compactDir;
    }

    public Path resolveStyleDirectory(CopybookStyle style) {
        return switch (style) {
            case STANDARD -> resourceRoot.resolve(standardDir);
            case COMPACT -> resourceRoot.resolve(compactDir);
        };
    }
}
