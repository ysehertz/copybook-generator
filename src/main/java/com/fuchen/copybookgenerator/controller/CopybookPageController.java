package com.fuchen.copybookgenerator.controller;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.GenerateResult;
import com.fuchen.copybookgenerator.model.OutputFormat;
import com.fuchen.copybookgenerator.service.CopybookGenerationService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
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

    public CopybookPageController(CopybookGenerationService copybookGenerationService) {
        this.copybookGenerationService = copybookGenerationService;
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

    @GetMapping(value = "/mock/preview/{page}", produces = MediaType.TEXT_PLAIN_VALUE)
    @ResponseBody
    public String mockPreview(@PathVariable int page) {
        return "Mock preview page " + page;
    }

    @GetMapping(value = "/mock/download/{taskId}", produces = MediaType.TEXT_PLAIN_VALUE)
    @ResponseBody
    public ResponseEntity<String> mockDownload(@PathVariable String taskId) {
        return ResponseEntity.ok("Mock download for task " + taskId);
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
