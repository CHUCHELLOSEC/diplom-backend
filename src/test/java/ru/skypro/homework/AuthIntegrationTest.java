package ru.skypro.homework;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Авторизация и регистрация.
 */
class AuthIntegrationTest extends IntegrationTestBase {

    @Test
    @DisplayName("Регистрация нового пользователя возвращает 201, вход — 200")
    void registerAndLogin() throws Exception {
        String email = uniqueEmail("auth");

        registerUser(email);

        mockMvc.perform(post("/login")
                        .contentType("application/json")
                        .content("{\"username\":\"" + email + "\",\"password\":\"" + DEFAULT_PASSWORD + "\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Повторная регистрация с тем же логином возвращает 400")
    void registerDuplicateUserReturnsBadRequest() throws Exception {
        String email = uniqueEmail("dup");
        registerUser(email);

        mockMvc.perform(post("/register")
                        .contentType("application/json")
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "%s",
                                  "firstName": "Ivan",
                                  "lastName": "Petrov",
                                  "phone": "%s",
                                  "role": "USER"
                                }
                                """.formatted(email, DEFAULT_PASSWORD, DEFAULT_PHONE)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Регистрация с коротким паролем возвращает 400")
    void registerWithInvalidPasswordReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/register")
                        .contentType("application/json")
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "123",
                                  "firstName": "Ivan",
                                  "lastName": "Petrov",
                                  "phone": "%s",
                                  "role": "USER"
                                }
                                """.formatted(uniqueEmail("short"), DEFAULT_PHONE)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Неверный пароль при входе возвращает 401")
    void loginWithWrongPasswordReturnsUnauthorized() throws Exception {
        String email = uniqueEmail("wrong");
        registerUser(email);

        mockMvc.perform(post("/login")
                        .contentType("application/json")
                        .content("{\"username\":\"" + email + "\",\"password\":\"wrongPassword1\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Вход несуществующего пользователя возвращает 401")
    void loginUnknownUserReturnsUnauthorized() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType("application/json")
                        .content("{\"username\":\"nobody@mail.ru\",\"password\":\"password123\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Профиль без авторизации возвращает 401")
    void getProfileWithoutAuthReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/users/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Список объявлений доступен без авторизации (главная страница фронтенда)")
    void getAllAdsWithoutAuthReturnsOk() throws Exception {
        mockMvc.perform(get("/ads"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(0))
                .andExpect(jsonPath("$.results").isArray());
    }
}
