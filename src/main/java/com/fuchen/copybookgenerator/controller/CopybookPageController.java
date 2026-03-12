package com.fuchen.copybookgenerator.controller;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.FontSizeLevel;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.GenerateResult;
import com.fuchen.copybookgenerator.model.OutputFormat;
import com.fuchen.copybookgenerator.model.PracticeMode;
import com.fuchen.copybookgenerator.service.CopybookGenerationService;
import com.fuchen.copybookgenerator.service.storage.TaskStorageService;
import java.io.IOException;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class CopybookPageController {

    private final CopybookGenerationService copybookGenerationService;
    private final TaskStorageService taskStorageService;

    public CopybookPageController(CopybookGenerationService copybookGenerationService,
                                  TaskStorageService taskStorageService) {
        this.copybookGenerationService = copybookGenerationService;
        this.taskStorageService = taskStorageService;
    }

    @GetMapping("/")
    public String index(Model model) {
        if (!model.containsAttribute("generateRequest")) {
            model.addAttribute("generateRequest", defaultRequest());
        }
        populateCommonModel(model);
        return "index";
    }

    @PostMapping("/generate")
    public String generate(@Valid @ModelAttribute("generateRequest") GenerateRequest generateRequest,
                           BindingResult bindingResult,
                           Model model) {
        populateCommonModel(model);
        if (bindingResult.hasErrors()) {
            return "index";
        }

        GenerateResult generateResult = copybookGenerationService.generate(generateRequest);
        model.addAttribute("generateResult", generateResult);
        return "index";
    }

    @GetMapping(value = "/generated/preview/{taskId}/{fileName:.+}")
    @ResponseBody
    public ResponseEntity<Resource> preview(@PathVariable("taskId") String taskId,
                                            @PathVariable("fileName") String fileName) {
        try {
            Resource resource = taskStorageService.loadTaskResource(taskId, fileName);
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .body(resource);
        } catch (IOException | IllegalArgumentException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping(value = "/generated/download/{taskId}/{fileName:.+}")
    @ResponseBody
    public ResponseEntity<Resource> download(@PathVariable("taskId") String taskId,
                                             @PathVariable("fileName") String fileName) {
        try {
            Resource resource = taskStorageService.loadTaskResource(taskId, fileName);
            MediaType mediaType = MediaTypeFactory.getMediaType(fileName).orElse(MediaType.APPLICATION_OCTET_STREAM);
            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(fileName).build().toString())
                    .body(resource);
        } catch (IOException | IllegalArgumentException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    private void populateCommonModel(Model model) {
        model.addAttribute("styles", CopybookStyle.values());
        model.addAttribute("outputFormats", OutputFormat.values());
        model.addAttribute("styleOptions", List.of(
                new StyleOption(CopybookStyle.STANDARD, "经典田字格", "适合常规练字展示，结构清晰，便于逐字临摹。"),
                new StyleOption(CopybookStyle.COMPACT, "紧凑横线格", "更适合连续书写练习，同页可容纳更多内容。")
        ));
        model.addAttribute("formatOptions", List.of(
                new FormatOption(OutputFormat.PNG, "图片下载", "适合逐页查看与分享；单页下载 PNG，多页自动打包为 ZIP。"),
                new FormatOption(OutputFormat.PDF, "文档下载", "适合打印与归档；会导出为一个多页 PDF 文档。")
        ));
        model.addAttribute("practiceModeOptions", List.of(
                new PracticeModeOption(PracticeMode.TRACE, "临摹", "保持深色字形，适合看字临写。"),
                new PracticeModeOption(PracticeMode.COPY, "描红", "将底字变浅，适合直接覆盖描写。")
        ));
        model.addAttribute("fontSizeLevelOptions", List.of(
                new FontSizeLevelOption(FontSizeLevel.SMALL, "更小", "适合更高内容密度"),
                new FontSizeLevelOption(FontSizeLevel.MEDIUM, "默认推荐", "采用更紧凑的默认大小"),
                new FontSizeLevelOption(FontSizeLevel.LARGE, "更醒目", "在缩小后的基础上更舒展")
        ));
    }

    private GenerateRequest defaultRequest() {
        GenerateRequest request = new GenerateRequest();
        request.setStyle(CopybookStyle.STANDARD);
        request.setOutputFormat(OutputFormat.PNG);
        request.setPracticeMode(PracticeMode.TRACE);
        request.setFontSizeLevel(FontSizeLevel.MEDIUM);
        return request;
    }

    public record StyleOption(CopybookStyle value, String title, String description) {
    }

    public record FormatOption(OutputFormat value, String title, String description) {
    }

    public record PracticeModeOption(PracticeMode value, String title, String description) {
    }

    public record FontSizeLevelOption(FontSizeLevel value, String title, String description) {
    }
}
