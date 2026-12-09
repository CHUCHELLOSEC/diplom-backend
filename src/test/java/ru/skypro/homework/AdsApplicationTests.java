package ru.skypro.homework;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Проверяет, что контекст Spring поднимается (бин-конфигурация корректна).
 */
@SpringBootTest
@ActiveProfiles("test")
class AdsApplicationTests {

    @Test
    void contextLoads() {
    }
}
