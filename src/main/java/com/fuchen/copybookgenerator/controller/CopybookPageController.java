package com.fuchen.copybookgenerator.controller;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.GenerateResult;
import com.fuchen.copybookgenerator.model.OutputFormat;
import com.fuchen.copybookgenerator.service.CopybookGenerationService;
import com.fuchen.copybookgenerator.service.storage.TaskStorageService;
import java.io.IOException;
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
    public ResponseEntity<Resource> preview(@PathVariable String taskId,
                                            @PathVariable String fileName) {
        try {
            Resource resource = taskStorageService.loadTaskResource(taskId, fileName);
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .body(resource);
        } catch (IOException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping(value = "/generated/download/{taskId}/{fileName:.+}")
    @ResponseBody
    public ResponseEntity<Resource> download(@PathVariable String taskId,
                                             @PathVariable String fileName) {
        try {
            Resource resource = taskStorageService.loadTaskResource(taskId, fileName);
            MediaType mediaType = MediaTypeFactory.getMediaType(fileName).orElse(MediaType.APPLICATION_OCTET_STREAM);
            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(fileName).build().toString())
                    .body(resource);
        } catch (IOException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    private void populateCommonModel(Model model) {
        model.addAttribute("styles", CopybookStyle.values());
        model.addAttribute("outputFormats", OutputFormat.values());
    }

    private GenerateRequest defaultRequest() {
        GenerateRequest request = new GenerateRequest();
        request.setStyle(CopybookStyle.STANDARD);
        request.setOutputFormat(OutputFormat.PNG);
        return request;
    }
}
