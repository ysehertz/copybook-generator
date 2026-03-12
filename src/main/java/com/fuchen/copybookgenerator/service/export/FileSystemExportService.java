package com.fuchen.copybookgenerator.service.export;

import com.fuchen.copybookgenerator.model.ExportResult;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.OutputFormat;
import com.fuchen.copybookgenerator.model.RenderResult;
import com.fuchen.copybookgenerator.service.storage.TaskStorageService;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.imageio.ImageIO;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Service;

@Service
public class FileSystemExportService implements ExportService {

    static final PDRectangle PDF_PAGE_SIZE = PDRectangle.A4;

    private final TaskStorageService taskStorageService;

    public FileSystemExportService(TaskStorageService taskStorageService) {
        this.taskStorageService = taskStorageService;
    }

    @Override
    public ExportResult export(GenerateRequest request, RenderResult renderResult, String taskId) {
        List<Path> previewPaths = renderResult.getPreviewPaths();
        if (previewPaths == null || previewPaths.isEmpty()) {
            throw new IllegalStateException("没有可导出的预览图");
        }

        String downloadFileName = resolveDownloadFileName(request.getOutputFormat(), previewPaths.size());
        Path downloadPath = taskStorageService.resolveDownloadPath(taskId, downloadFileName);

        switch (request.getOutputFormat()) {
            case PNG -> exportPng(previewPaths, downloadPath);
            case PDF -> exportPdf(previewPaths, downloadPath);
            default -> throw new IllegalStateException("不支持的输出格式: " + request.getOutputFormat());
        }

        ExportResult result = new ExportResult();
        result.setTaskId(taskId);
        result.setDownloadFileName(downloadFileName);
        result.setDownloadPath(downloadPath);
        result.setDownloadUrl(taskStorageService.buildDownloadUrl(taskId, downloadFileName));
        return result;
    }

    private String resolveDownloadFileName(OutputFormat outputFormat, int pageCount) {
        if (outputFormat == OutputFormat.PDF) {
            return "copybook.pdf";
        }
        return pageCount == 1 ? "copybook.png" : "copybook.zip";
    }

    private void exportPng(List<Path> previewPaths, Path downloadPath) {
        try {
            if (previewPaths.size() == 1) {
                Files.copy(previewPaths.get(0), downloadPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                return;
            }

            try (OutputStream outputStream = Files.newOutputStream(downloadPath);
                 ZipOutputStream zipOutputStream = new ZipOutputStream(outputStream)) {
                for (int index = 0; index < previewPaths.size(); index++) {
                    Path previewPath = previewPaths.get(index);
                    zipOutputStream.putNextEntry(new ZipEntry("page-" + (index + 1) + ".png"));
                    try (InputStream inputStream = Files.newInputStream(previewPath)) {
                        inputStream.transferTo(zipOutputStream);
                    }
                    zipOutputStream.closeEntry();
                }
            }
        } catch (IOException ex) {
            throw new UncheckedIOException("导出 PNG 失败: " + downloadPath, ex);
        }
    }

    private void exportPdf(List<Path> previewPaths, Path downloadPath) {
        try (PDDocument document = new PDDocument()) {
            for (Path previewPath : previewPaths) {
                BufferedImage image = ImageIO.read(previewPath.toFile());
                if (image == null) {
                    throw new IllegalStateException("无法读取预览图用于 PDF 导出: " + previewPath);
                }
                PDPage page = new PDPage(PDF_PAGE_SIZE);
                document.addPage(page);
                PDImageXObject pdImage = LosslessFactory.createFromImage(document, image);
                float scale = Math.min(PDF_PAGE_SIZE.getWidth() / image.getWidth(),
                        PDF_PAGE_SIZE.getHeight() / image.getHeight());
                float drawWidth = image.getWidth() * scale;
                float drawHeight = image.getHeight() * scale;
                float offsetX = (PDF_PAGE_SIZE.getWidth() - drawWidth) / 2.0f;
                float offsetY = (PDF_PAGE_SIZE.getHeight() - drawHeight) / 2.0f;
                try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                    contentStream.drawImage(pdImage, offsetX, offsetY, drawWidth, drawHeight);
                }
            }
            document.save(downloadPath.toFile());
        } catch (IOException ex) {
            throw new UncheckedIOException("导出 PDF 失败: " + downloadPath, ex);
        }
    }
}
