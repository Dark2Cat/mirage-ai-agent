package com.mirage.aiagent.agent;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MirageManusTest {

    @Resource
    private MirageManus mirageManus;

    @Test
    void testAgent() {
        String messages = """
                我的另一半居住在北京大兴区，请帮我找到5公里内合适的约会地点，
                并结合一些网络图片，指定一份详细的约会计划，
                并以PDF格式输出。
                """;

        String result = mirageManus.run(messages);
        assertNotNull( result);
    }
}