package com.fuchen.copybookgenerator.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.fuchen.copybookgenerator.model.GenerateResult;
import com.fuchen.copybookgenerator.service.CopybookGenerationService;
import com.fuchen.copybookgenerator.service.storage.TaskStorageService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import java.util.regex.Pattern;

@WebMvcTest(CopybookPageController.class)
class CopybookPageTemplateRenderingTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CopybookGenerationService copybookGenerationService;

    @MockitoBean
    private TaskStorageService taskStorageService;

    @Test
    void shouldRenderSinglePageProductStructure() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("Spring Boot + Thymeleaf 单页面")))
                .andExpect(content().string(containsString("输入与配置")))
                .andExpect(content().string(containsString("结果展示")))
                .andExpect(content().string(containsString("默认纸张：A4 竖版")))
                .andExpect(content().string(containsString("生成字帖")))
                .andExpect(content().string(containsString("字号")))
                .andExpect(content().string(containsString("临摹")))
                .andExpect(content().string(containsString("描红")))
                .andReturn();

        assertCheckedFontSize(mvcResult, "MEDIUM");
    }

    @Test
    void shouldRenderSuccessResultWithPreviewImagesAndMissingChars() throws Exception {
        when(copybookGenerationService.generate(any())).thenReturn(successResult());

        mockMvc.perform(post("/generate")
                        .param("text", "春眠不觉晓")
                        .param("style", "COMPACT")
                        .param("fontSizeLevel", "SMALL")
                        .param("practiceMode", "COPY")
                        .param("outputFormat", "PDF"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("生成成功")))
                .andExpect(content().string(containsString("下载生成结果")))
                .andExpect(content().string(containsString("这些字符当前词库不支持，已自动跳过")))
                .andExpect(content().string(containsString("<img")))
                .andExpect(content().string(containsString("查看原图")))
                .andExpect(content().string(containsString("春眠不觉晓")))
                .andExpect(content().string(containsString("COPY")))
                .andExpect(content().string(containsString("SMALL")));
    }

    @Test
    void shouldRenderFailureStateWithoutPreviewBlock() throws Exception {
        when(copybookGenerationService.generate(any())).thenReturn(failureResult());

        mockMvc.perform(post("/generate")
                        .param("text", "测试失败")
                        .param("style", "STANDARD")
                        .param("outputFormat", "PNG"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("生成失败")))
                .andExpect(content().string(containsString("本次生成未完成")))
                .andExpect(content().string(containsString("这些字符当前词库不支持，已自动跳过")))
                .andExpect(content().string(containsString("暂不支持的字符")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("<h3>多页预览</h3>"))))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("/generated/preview/"))))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("<img"))));
    }

    private GenerateResult successResult() {
        GenerateResult result = new GenerateResult();
        result.setSuccess(true);
        result.setMessage("已完成字帖生成。");
        result.setTaskId("task-success");
        result.setPageCount(2);
        result.setPreviewUrls(List.of("/generated/preview/task-success/preview-1.png",
                "/generated/preview/task-success/preview-2.png"));
        result.setDownloadUrl("/generated/download/task-success/copybook.pdf");
        result.setMissingChars(List.of("暃", "龘"));
        result.setSkippedCharCount(2);
        return result;
    }

    private GenerateResult failureResult() {
        GenerateResult result = new GenerateResult();
        result.setSuccess(false);
        result.setMessage("生成失败，请稍后重试。");
        result.setTaskId("task-failure");
        result.setPageCount(0);
        result.setPreviewUrls(List.of());
        result.setDownloadUrl(null);
        result.setMissingChars(List.of("暂不支持的字符"));
        result.setSkippedCharCount(1);
        return result;
    }

    private void assertCheckedFontSize(MvcResult mvcResult, String expectedValue) throws Exception {
        String html = mvcResult.getResponse().getContentAsString();
        Pattern pattern = Pattern.compile("<input[^>]*value=\"" + expectedValue + "\"[^>]*>");
        java.util.regex.Matcher matcher = pattern.matcher(html);
        org.junit.jupiter.api.Assertions.assertTrue(matcher.find(), () -> "expected font size input " + expectedValue);
        String inputTag = matcher.group();
        org.junit.jupiter.api.Assertions.assertTrue(inputTag.contains("name=\"fontSizeLevel\""), () -> "expected fontSizeLevel input " + expectedValue);
        org.junit.jupiter.api.Assertions.assertTrue(inputTag.contains("checked=\"checked\""), () -> "expected checked font size " + expectedValue);
    }
}
