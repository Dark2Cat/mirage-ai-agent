package com.mirage.aiagent.app;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Slf4j
class LittleNineAppTest {

    @Resource
    private LittleNineApp littleNineApp;

    @Test
    void doChat() {
        String result = littleNineApp.doChat("初次见面，你好, 我是蜃楼", "1");
        assertNotNull(result);

        result = littleNineApp.doChat("你还记得我是谁吗？", "1");
        assertNotNull( result);

        result = littleNineApp.doChat("厨房需要打扫了，油污好重，你有什么小妙招吗？", "1");
        assertNotNull( result);
    }
}