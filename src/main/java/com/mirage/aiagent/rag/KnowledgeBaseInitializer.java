package com.mirage.aiagent.rag;

import com.mirage.aiagent.model.SysConfigEntity;
import com.mirage.aiagent.model.SysConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @description: 知识库初始化
 * @author: JOtiancheng
 * @date: 2026-06-05 19:33
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class KnowledgeBaseInitializer implements ApplicationRunner {

    private static final String KNOWLEDGE_BASE_INITIALIZED_KEY = "kb_initialized";

    private final VectorStore vectorStore;

    private final SysConfigService sysConfigService;

    private final NineAppDocumentLoader nineAppDocumentLoader;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (checkKnowledgeBaseInitialized()) {
            log.info("知识库初始化完成, 跳过执行");
            return;
        }

        try {

            // 1. 加载知识库文件，存入向量库
            loadKnowledgeBase();

            // 2. 标记知识库初始化完成
            markKnowledgeBaseInitialized();
        } catch (Exception e) {
            log.error("知识库初始化失败", e);
            throw new RuntimeException("知识库初始化失败", e);
        }

    }

    /**
     * 加载知识库文件，存入向量库
     */
    private void loadKnowledgeBase() {
        // 1. 加载知识库文件，存入向量库
        List<Document> documents = nineAppDocumentLoader.loadMarkDown();
        vectorStore.add(documents);
    }

    /**
     * 检查知识库是否已经初始化
     *
     * @return
     */
    private boolean checkKnowledgeBaseInitialized() {
        SysConfigEntity sysConfig = sysConfigService.getByKey(KNOWLEDGE_BASE_INITIALIZED_KEY);
        if (sysConfig != null && sysConfig.getValue().equals("true")) {
            return true;
        }
        return false;
    }

    /**
     * 标记知识库已经初始化
     */
    private void markKnowledgeBaseInitialized() {
        SysConfigEntity sysConfig = new SysConfigEntity();
        sysConfig.setKey(KNOWLEDGE_BASE_INITIALIZED_KEY);
        sysConfig.setValue("true");
        sysConfigService.saveOrUpdate(sysConfig);
    }
}
