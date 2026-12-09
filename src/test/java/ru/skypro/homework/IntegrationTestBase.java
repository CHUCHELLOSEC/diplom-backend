package ru.skypro.homework;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import ru.skypro.homework.entity.Role;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.CommentRepository;
import ru.skypro.homework.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Базовый класс интеграционных тестов.
 * <p>
 * Поднимает всё Spring-приложение на H2, собирает MockMvc с цепочкой Spring Security,
 * перед каждым тестом очищает таблицы и даёт вспомогательные методы
 * (регистрация пользователя, HTTP Basic, создание объявлений и комментариев).
 */
@SpringBootTest
@ActiveProfiles("test")
public abstract class IntegrationTestBase {

    protected static final String DEFAULT_PASSWORD = "password123";
    protected static final String DEFAULT_PHONE = "+7 900 123-45-67";

    /** «Картинка» №1: содержимое не разбирается сервером, важны байты и MIME-тип. */
    protected static final byte[] IMAGE_BYTES = {0x01, 0x02, 0x03, 0x04};
    /** «Картинка» №2 — для проверки обновления. */
    protected static final byte[] OTHER_IMAGE_BYTES = {0x05, 0x06, 0x07, 0x08};

    @Autowired
    protected WebApplicationContext webApplicationContext;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected AdRepository adRepository;

    @Autowired
    protected CommentRepository commentRepository;

    protected MockMvc mockMvc;

    @BeforeEach
    void initMockMvcAndCleanDatabase() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

        commentRepository.deleteAll();
        adRepository.deleteAll();
        userRepository.deleteAll();
    }

    /** Уникальный логин длиной не более 32 символов (ограничение поля email в БД). */
    protected String uniqueEmail(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8) + "@mail.ru";
    }

    /** Регистрирует пользователя через API и проверяет, что получен 201. */
    protected void registerUser(String email, String password, Role role, String firstName) throws Exception {
        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "%s",
                                  "firstName": "%s",
                                  "lastName": "Petrov",
                                  "phone": "%s",
                                  "role": "%s"
                                }
                                """.formatted(email, password, firstName, DEFAULT_PHONE, role.name())))
                .andExpect(status().isCreated());
    }

    /** Регистрирует обычного пользователя с паролем по умолчанию. */
    protected void registerUser(String email) throws Exception {
        registerUser(email, DEFAULT_PASSWORD, Role.USER, "Ivan");
    }

    /** Регистрирует администратора. */
    protected void registerAdmin(String email) throws Exception {
        registerUser(email, DEFAULT_PASSWORD, Role.ADMIN, "Admin");
    }

    /** HTTP Basic с указанными учётными данными. */
    protected RequestPostProcessor basicAuth(String email, String password) {
        return SecurityMockMvcRequestPostProcessors.httpBasic(email, password);
    }

    /** HTTP Basic с паролем по умолчанию. */
    protected RequestPostProcessor basicAuth(String email) {
        return basicAuth(email, DEFAULT_PASSWORD);
    }

    /** Позволяет отправить multipart-запрос методом PATCH (по умолчанию multipart делает POST). */
    protected RequestPostProcessor patchMethod() {
        return request -> {
            request.setMethod("PATCH");
            return request;
        };
    }

    /** Создаёт объявление с картинкой через API и возвращает его id. */
    protected int createAd(String email, String password, String title) throws Exception {
        MvcResult result = mockMvc.perform(multipart("/ads")
                        .file(propertiesPart(title))
                        .file(imagePart())
                        .with(basicAuth(email, password)))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.pk");
    }

    /** Создаёт объявление с паролем по умолчанию и возвращает его id. */
    protected int createAd(String email, String title) throws Exception {
        return createAd(email, DEFAULT_PASSWORD, title);
    }

    /** Добавляет комментарий через API и возвращает его id. */
    protected int createComment(int adId, String email, String password, String text) throws Exception {
        MvcResult result = mockMvc.perform(post("/ads/" + adId + "/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"" + text + "\"}")
                        .with(basicAuth(email, password)))
                .andExpect(status().isOk())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.pk");
    }

    /** Часть multipart-запроса с JSON-описанием объявления. */
    protected MockMultipartFile propertiesPart(String title) {
        String json = """
                {"title": "%s", "price": 1000, "description": "Almost new bike"}
                """.formatted(title);
        return new MockMultipartFile("properties", "", MediaType.APPLICATION_JSON_VALUE,
                json.getBytes(StandardCharsets.UTF_8));
    }

    /** Часть multipart-запроса с картинкой. */
    protected MockMultipartFile imagePart() {
        return new MockMultipartFile("image", "photo.png", MediaType.IMAGE_PNG_VALUE, IMAGE_BYTES);
    }

    /** Другой PNG, чтобы проверить, что картинка действительно обновилась. */
    protected MockMultipartFile otherImagePart() {
        return new MockMultipartFile("image", "photo2.png", MediaType.IMAGE_PNG_VALUE, OTHER_IMAGE_BYTES);
    }
}
