package com.mirage.aiagent.rag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @description: 小九app知识库加载器
 * @author: JOtiancheng
 * @date: 2026-06-05 22:26
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class NineAppDocumentLoader {

    private final ResourcePatternResolver resourcePatternResolver;

    public List<Document> loadMarkDown() {
        log.info("开始加载知识库文档。。。");
        List<Document> documentList = new ArrayList<>();

        try {
            // 加载 classpath:/document/ 目录下所有 .md 文件作为知识库资源
            Resource[] resources = resourcePatternResolver.getResources("classpath:/document/*.md");
            for (Resource resource : resources) {
                // 获取当前 Markdown 文件的文件名
                String fileName = resource.getFilename();
                // 构建 Markdown 文档读取配置
                MarkdownDocumentReaderConfig documentReaderConfig = MarkdownDocumentReaderConfig.builder()
                        // 将水平分隔符（---）作为新文档的分隔标志，即每个 --- 分隔的段落独立成一篇文档
                        .withHorizontalRuleCreateDocument(true)
                        // 解析并保留代码块内容
                        .withIncludeCodeBlock(true)
                        // 解析并保留引用块内容
                        .withIncludeBlockquote(true)
                        // 添加额外的元数据 "fileName"，记录当前文档来源的文件名，便于后续追溯
                        .withAdditionalMetadata("fileName", fileName)
                        .build();
                MarkdownDocumentReader documentReader = new MarkdownDocumentReader(resource, documentReaderConfig);
                documentList.addAll(documentReader.get());
            }

        } catch (Exception e) {
            log.error("加载知识库文档失败", e);
            throw new RuntimeException("加载知识库文档失败", e);
        }

        log.info("加载知识库文档完成，共{}条", documentList.size());
        return documentList;
    }
}
