package com.fuchen.copybookgenerator.service.storage;

import com.fuchen.copybookgenerator.config.CopybookProperties;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

@Service
public class FileSystemTaskStorageService implements TaskStorageService {

    private static final Pattern SAFE_SEGMENT = Pattern.compile("[A-Za-z0-9._-]+");

    private final Path generatedRoot;

    public FileSystemTaskStorageService(CopybookProperties copybookProperties) {
        this.generatedRoot = copybookProperties.getGeneratedRoot().toAbsolutePath().normalize();
    }

    @Override
    public String createTaskId() {
        return UUID.randomUUID().toString();
    }

    @Override
    public Path prepareTaskDirectory(String taskId) {
        validateSegment(taskId, "taskId");
        Path taskDirectory = generatedRoot.resolve(taskId).normalize();
        ensureWithinRoot(taskDirectory);
        try {
            Files.createDirectories(taskDirectory);
        } catch (IOException ex) {
            throw new UncheckedIOException("创建任务目录失败: " + taskDirectory, ex);
        }
        return taskDirectory;
    }

    @Override
    public Path resolvePreviewPath(String taskId, int pageNumber) {
        return prepareTaskDirectory(taskId).resolve("preview-" + pageNumber + ".png").normalize();
    }

    @Override
    public Path resolveDownloadPath(String taskId, String fileName) {
        validateSegment(fileName, "fileName");
        Path path = prepareTaskDirectory(taskId).resolve(fileName).normalize();
        ensureWithinRoot(path);
        return path;
    }

    @Override
    public String buildPreviewUrl(String taskId, String fileName) {
        validateSegment(taskId, "taskId");
        validateSegment(fileName, "fileName");
        return "/generated/preview/" + taskId + "/" + fileName;
    }

    @Override
    public String buildDownloadUrl(String taskId, String fileName) {
        validateSegment(taskId, "taskId");
        validateSegment(fileName, "fileName");
        return "/generated/download/" + taskId + "/" + fileName;
    }

    @Override
    public Resource loadTaskResource(String taskId, String fileName) throws IOException {
        Path path = resolveDownloadPath(taskId, fileName);
        if (!Files.isRegularFile(path)) {
            throw new IOException("任务文件不存在: " + path);
        }
        return new UrlResource(path.toUri());
    }

    private void validateSegment(String value, String fieldName) {
        if (value == null || !SAFE_SEGMENT.matcher(value).matches()) {
            throw new IllegalArgumentException("非法路径参数: " + fieldName);
        }
    }

    private void ensureWithinRoot(Path path) {
        if (!path.startsWith(generatedRoot)) {
            throw new IllegalArgumentException("任务路径越界: " + path);
        }
    }
}
