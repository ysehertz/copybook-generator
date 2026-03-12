package com.fuchen.copybookgenerator.service.storage;

import java.io.IOException;
import java.nio.file.Path;
import org.springframework.core.io.Resource;

public interface TaskStorageService {

    String createTaskId();

    Path prepareTaskDirectory(String taskId);

    Path resolvePreviewPath(String taskId, int pageNumber);

    Path resolveDownloadPath(String taskId, String fileName);

    String buildPreviewUrl(String taskId, String fileName);

    String buildDownloadUrl(String taskId, String fileName);

    Resource loadTaskResource(String taskId, String fileName) throws IOException;
}
