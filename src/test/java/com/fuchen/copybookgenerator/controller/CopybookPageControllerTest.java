package com.fuchen.copybookgenerator.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.GenerateRequest;
import com.fuchen.copybookgenerator.model.GenerateResult;
import com.fuchen.copybookgenerator.model.OutputFormat;
import com.fuchen.copybookgenerator.model.PracticeMode;
import com.fuchen.copybookgenerator.service.CopybookGenerationService;
import java.util.HexFormat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class CopybookPageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CopybookGenerationService copybookGenerationService;

    @Test
    void shouldRenderHomePage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("字帖生成器")))
                .andExpect(content().string(containsString("输入与配置")))
                .andExpect(content().string(containsString("结果展示")))
                .andExpect(content().string(containsString("STANDARD")))
                .andExpect(content().string(containsString("COMPACT")))
                .andExpect(content().string(containsString("临摹")))
                .andExpect(content().string(containsString("描红")));
    }

    @Test
    void shouldRenderRealResultAfterFormSubmit() throws Exception {
                mockMvc.perform(post("/generate")
                        .param("text", "你好")
                        .param("style", "STANDARD")
                        .param("practiceMode", "COPY")
                        .param("outputFormat", "PNG"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("generateResult"))
                .andExpect(content().string(containsString("下载生成结果")))
                .andExpect(content().string(containsString("<img")))
                .andExpect(content().string(containsString("/generated/preview/")))
                .andExpect(content().string(containsString("/generated/download/")))
                .andExpect(content().string(containsString("练习方式")))
                .andExpect(content().string(containsString("COPY")));
    }

    @Test
    void shouldServePreviewImage() throws Exception {
        GenerateResult result = copybookGenerationService.generate(request("你好", CopybookStyle.STANDARD, OutputFormat.PNG));

        MvcResult mvcResult = mockMvc.perform(get(result.getPreviewUrls().get(0)))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("image/png")))
                .andReturn();

        byte[] content = mvcResult.getResponse().getContentAsByteArray();
        String signature = HexFormat.of().formatHex(content, 0, Math.min(content.length, 8));
        org.junit.jupiter.api.Assertions.assertTrue(content.length > 8);
        org.junit.jupiter.api.Assertions.assertEquals("89504e470d0a1a0a", signature);
    }

    @Test
    void shouldServeDownloadFile() throws Exception {
        GenerateResult result = copybookGenerationService.generate(request("你好", CopybookStyle.STANDARD, OutputFormat.PDF));

        mockMvc.perform(get(result.getDownloadUrl()))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("attachment")))
                .andExpect(header().string("Content-Type", containsString("application/pdf")));
    }

    @Test
    void shouldServeZipDownloadForMultiPagePng() throws Exception {
        GenerateResult result = copybookGenerationService.generate(request("你".repeat(60), CopybookStyle.STANDARD, OutputFormat.PNG));

        MvcResult mvcResult = mockMvc.perform(get(result.getDownloadUrl()))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("attachment")))
                .andExpect(header().string("Content-Type", containsString("application/zip")))
                .andReturn();

        byte[] content = mvcResult.getResponse().getContentAsByteArray();
        String signature = HexFormat.of().formatHex(content, 0, Math.min(content.length, 4));
        org.junit.jupiter.api.Assertions.assertTrue(content.length > 4);
        org.junit.jupiter.api.Assertions.assertEquals("504b0304", signature);
    }

    @Test
    void shouldShowValidationErrorWhenTextMissing() throws Exception {
        mockMvc.perform(post("/generate")
                        .param("text", "")
                        .param("style", "STANDARD")
                        .param("outputFormat", "PNG"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("请输入要生成的文本")));
    }

    @Test
    void shouldShowValidationErrorWhenTextContainsOnlyWhitespace() throws Exception {
        mockMvc.perform(post("/generate")
                        .param("text", " \n\t ")
                        .param("style", "STANDARD")
                        .param("outputFormat", "PNG"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("请输入要生成的文本")))
                .andExpect(content().string(containsString("结果展示")))
                .andExpect(content().string(not(containsString("生成成功"))));
    }

    @Test
    void shouldRenderPageWhenEnumBindingFails() throws Exception {
        mockMvc.perform(post("/generate")
                        .param("text", "你好")
                        .param("style", "")
                        .param("outputFormat", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("请选择字帖样式")))
                .andExpect(content().string(containsString("请选择输出格式")))
                .andExpect(content().string(containsString("输入与配置")))
                .andExpect(content().string(containsString("结果展示")));
    }

    @Test
    void shouldReturnNotFoundForMissingPreviewImage() throws Exception {
        mockMvc.perform(get("/generated/preview/missing-task/preview-1.png"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnNotFoundForMissingDownloadFile() throws Exception {
        mockMvc.perform(get("/generated/download/missing-task/copybook.pdf"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnNotFoundForIllegalPathSegments() throws Exception {
        mockMvc.perform(get("/generated/preview/../preview-1.png"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/generated/download/valid-task/../../copybook.pdf"))
                .andExpect(status().isNotFound());
    }

    private GenerateRequest request(String text, CopybookStyle style, OutputFormat outputFormat) {
        GenerateRequest request = new GenerateRequest();
        request.setText(text);
        request.setStyle(style);
        request.setOutputFormat(outputFormat);
        request.setPracticeMode(PracticeMode.TRACE);
        return request;
    }
}
