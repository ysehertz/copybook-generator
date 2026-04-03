package com.fuchen.copybookgenerator.controller;

import com.fuchen.copybookgenerator.model.FontSizeLevel;
import com.fuchen.copybookgenerator.model.FontSizePresetConfigForm;
import com.fuchen.copybookgenerator.model.PracticeMode;
import com.fuchen.copybookgenerator.service.layout.FontSizePresetAdminService;
import com.fuchen.copybookgenerator.service.layout.FontSizePresetPreviewService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class FontSizePresetPageController {

    private final FontSizePresetAdminService fontSizePresetAdminService;
    private final FontSizePresetPreviewService fontSizePresetPreviewService;

    public FontSizePresetPageController(FontSizePresetAdminService fontSizePresetAdminService,
                                        FontSizePresetPreviewService fontSizePresetPreviewService) {
        this.fontSizePresetAdminService = fontSizePresetAdminService;
        this.fontSizePresetPreviewService = fontSizePresetPreviewService;
    }

    @GetMapping("/font-size-config")
    public String index(Model model) {
        if (!model.containsAttribute("fontSizePresetConfigForm")) {
            model.addAttribute("fontSizePresetConfigForm", fontSizePresetAdminService.loadForm());
        }
        populateModel(model);
        return "font-size-config";
    }

    @PostMapping("/font-size-config")
    public String save(@Valid @ModelAttribute("fontSizePresetConfigForm") FontSizePresetConfigForm form,
                       BindingResult bindingResult,
                       Model model) {
        populateModel(model);
        if (bindingResult.hasErrors()) {
            return "font-size-config";
        }

        fontSizePresetAdminService.save(form);
        model.addAttribute("fontSizePresetConfigForm", fontSizePresetAdminService.loadForm());
        model.addAttribute("saveSuccess", true);
        return "font-size-config";
    }

    @PostMapping("/font-size-config/preview")
    public String preview(@Valid @ModelAttribute("fontSizePresetConfigForm") FontSizePresetConfigForm form,
                          BindingResult bindingResult,
                          Model model) {
        populateModel(model);
        if (bindingResult.hasErrors()) {
            return "font-size-config";
        }
        if (form.getPreviewText() == null || form.getPreviewText().isBlank()) {
            model.addAttribute("previewError", "请输入用于真实预览的示例文本。");
            return "font-size-config";
        }

        model.addAttribute("previewResult", fontSizePresetPreviewService.preview(form));
        return "font-size-config";
    }

    private void populateModel(Model model) {
        model.addAttribute("fontSizeLevels", FontSizeLevel.values());
        model.addAttribute("practiceModes", PracticeMode.values());
    }
}
