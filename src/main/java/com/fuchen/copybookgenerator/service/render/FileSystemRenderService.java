package com.fuchen.copybookgenerator.service.render;

import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.LayoutPage;
import com.fuchen.copybookgenerator.model.LayoutPlan;
import com.fuchen.copybookgenerator.model.RenderResult;
import com.fuchen.copybookgenerator.service.storage.TaskStorageService;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import org.springframework.stereotype.Service;

@Service
public class FileSystemRenderService implements RenderService {

    private final CopybookPageImageRenderer pageImageRenderer;
    private final TaskStorageService taskStorageService;

    public FileSystemRenderService(CopybookPageImageRenderer pageImageRenderer,
                                   TaskStorageService taskStorageService) {
        this.pageImageRenderer = pageImageRenderer;
        this.taskStorageService = taskStorageService;
    }

    @Override
    public RenderResult render(GenerateRequest request, LayoutPlan layoutPlan, String taskId) {
        taskStorageService.prepareTaskDirectory(taskId);

        List<String> previewUrls = new ArrayList<>();
        List<Path> previewPaths = new ArrayList<>();
        for (LayoutPage page : layoutPlan.getPages()) {
            BufferedImage image = pageImageRenderer.renderPage(request, layoutPlan, page);
            Path previewPath = taskStorageService.resolvePreviewPath(taskId, page.getPageNumber());
            try {
                ImageIO.write(image, "png", previewPath.toFile());
            } catch (IOException ex) {
                throw new UncheckedIOException("写入预览图失败: " + previewPath, ex);
            }
            previewPaths.add(previewPath);
            previewUrls.add(taskStorageService.buildPreviewUrl(taskId, previewPath.getFileName().toString()));
        }

        RenderResult result = new RenderResult();
        result.setTaskId(taskId);
        result.setPreviewPaths(previewPaths);
        result.setPreviewUrls(previewUrls);
        return result;
    }
}
