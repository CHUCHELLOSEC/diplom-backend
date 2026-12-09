package ru.skypro.homework;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Профиль пользователя: просмотр, обновление, смена пароля, аватар.
 */
class UserIntegrationTest extends IntegrationTestBase {

    @Test
    @DisplayName("GET /users/me возвращает профиль авторизованного пользователя")
    void getCurrentUserReturnsProfile() throws Exception {
        String email = uniqueEmail("me");
        registerUser(email);

        mockMvc.perform(get("/users/me").with(basicAuth(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.firstName").value("Ivan"))
                .andExpect(jsonPath("$.lastName").value("Petrov"))
                .andExpect(jsonPath("$.phone").value(DEFAULT_PHONE))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.image").doesNotExist());
    }

    @Test
    @DisplayName("PATCH /users/me обновляет только переданные поля")
    void updateCurrentUser() throws Exception {
        String email = uniqueEmail("upd");
        registerUser(email);

        mockMvc.perform(patch("/users/me")
                        .contentType("application/json")
                        .content("""
                                {"firstName": "Petr", "lastName": "Sidorov", "phone": "+7 900 111-22-33"}
                                """)
                        .with(basicAuth(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Petr"))
                .andExpect(jsonPath("$.lastName").value("Sidorov"))
                .andExpect(jsonPath("$.phone").value("+7 900 111-22-33"));

        mockMvc.perform(get("/users/me").with(basicAuth(email)))
                .andExpect(jsonPath("$.firstName").value("Petr"))
                .andExpect(jsonPath("$.lastName").value("Sidorov"));
    }

    @Test
    @DisplayName("PATCH /users/me с некорректным именем возвращает 400")
    void updateCurrentUserWithInvalidNameReturnsBadRequest() throws Exception {
        String email = uniqueEmail("bad");
        registerUser(email);

        mockMvc.perform(patch("/users/me")
                        .contentType("application/json")
                        .content("{\"firstName\": \"A\"}")
                        .with(basicAuth(email)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /users/set_password меняет пароль и старые данные перестают работать")
    void setPasswordChangesCredentials() throws Exception {
        String email = uniqueEmail("pass");
        registerUser(email);

        mockMvc.perform(post("/users/set_password")
                        .contentType("application/json")
                        .content("{\"currentPassword\":\"" + DEFAULT_PASSWORD
                                + "\",\"newPassword\":\"newPassword123\"}")
                        .with(basicAuth(email)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/users/me").with(basicAuth(email, DEFAULT_PASSWORD)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/users/me").with(basicAuth(email, "newPassword123")))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PATCH /users/set_password — вариант метода, который использует фронтенд")
    void setPasswordViaPatch() throws Exception {
        String email = uniqueEmail("passpatch");
        registerUser(email);

        mockMvc.perform(patch("/users/set_password")
                        .contentType("application/json")
                        .content("{\"currentPassword\":\"" + DEFAULT_PASSWORD
                                + "\",\"newPassword\":\"anotherPass1\"}")
                        .with(basicAuth(email)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/login")
                        .contentType("application/json")
                        .content("{\"username\":\"" + email + "\",\"password\":\"anotherPass1\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /users/set_password с неверным текущим паролем возвращает 401")
    void setPasswordWithWrongCurrentPasswordReturnsUnauthorized() throws Exception {
        String email = uniqueEmail("passwrong");
        registerUser(email);

        mockMvc.perform(post("/users/set_password")
                        .contentType("application/json")
                        .content("{\"currentPassword\":\"wrongPassword1\",\"newPassword\":\"newPassword123\"}")
                        .with(basicAuth(email)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Аватар: загрузка, ссылка в профиле и получение байтов")
    void updateAndGetUserAvatar() throws Exception {
        String email = uniqueEmail("avatar");
        registerUser(email);
        int userId = currentUserId(email);

        mockMvc.perform(multipart("/users/me/image")
                        .file(imagePart())
                        .with(patchMethod())
                        .with(basicAuth(email)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/users/me").with(basicAuth(email)))
                .andExpect(jsonPath("$.image").value("/users/image/" + userId));

        mockMvc.perform(get("/users/image/" + userId))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(content().bytes(IMAGE_BYTES));
    }

    @Test
    @DisplayName("Если аватар не загружен, GET /users/image/{id} возвращает 404")
    void getAvatarWhenNotUploadedReturnsNotFound() throws Exception {
        String email = uniqueEmail("noavatar");
        registerUser(email);
        int userId = currentUserId(email);

        mockMvc.perform(get("/users/image/" + userId))
                .andExpect(status().isNotFound());
    }

    private int currentUserId(String email) throws Exception {
        MvcResult result = mockMvc.perform(get("/users/me").with(basicAuth(email)))
                .andExpect(status().isOk())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }
}
