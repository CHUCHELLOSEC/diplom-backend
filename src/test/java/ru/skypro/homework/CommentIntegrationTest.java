package ru.skypro.homework;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Комментарии к объявлениям: создание, список, обновление, удаление, права доступа.
 */
class CommentIntegrationTest extends IntegrationTestBase {

    @Test
    @DisplayName("POST /ads/{id}/comments добавляет комментарий")
    void addCommentReturnsComment() throws Exception {
        String email = uniqueEmail("comment");
        registerUser(email);
        int adId = createAd(email, "Bike");

        mockMvc.perform(post("/ads/" + adId + "/comments")
                        .contentType("application/json")
                        .content("{\"text\": \"Nice bike, I like it\"}")
                        .with(basicAuth(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pk").isNumber())
                .andExpect(jsonPath("$.author").isNumber())
                .andExpect(jsonPath("$.authorFirstName").value("Ivan"))
                .andExpect(jsonPath("$.text").value("Nice bike, I like it"))
                .andExpect(jsonPath("$.createdAt").isNumber())
                .andExpect(jsonPath("$.authorImage").doesNotExist());
    }

    @Test
    @DisplayName("Комментарий к несуществующему объявлению возвращает 404")
    void addCommentToMissingAdReturnsNotFound() throws Exception {
        String email = uniqueEmail("nocomment");
        registerUser(email);

        mockMvc.perform(post("/ads/999999/comments")
                        .contentType("application/json")
                        .content("{\"text\": \"Nice bike, I like it\"}")
                        .with(basicAuth(email)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Слишком короткий текст комментария возвращает 400")
    void addCommentWithInvalidTextReturnsBadRequest() throws Exception {
        String email = uniqueEmail("shortcomment");
        registerUser(email);
        int adId = createAd(email, "Bike");

        mockMvc.perform(post("/ads/" + adId + "/comments")
                        .contentType("application/json")
                        .content("{\"text\": \"Bad\"}")
                        .with(basicAuth(email)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /ads/{id}/comments возвращает список комментариев")
    void getCommentsReturnsList() throws Exception {
        String email = uniqueEmail("listcomments");
        registerUser(email);
        int adId = createAd(email, "Bike");
        createComment(adId, email, DEFAULT_PASSWORD, "First comment here");
        createComment(adId, email, DEFAULT_PASSWORD, "Second comment here");

        mockMvc.perform(get("/ads/" + adId + "/comments").with(basicAuth(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(2))
                .andExpect(jsonPath("$.results", org.hamcrest.Matchers.hasSize(2)));
    }

    @Test
    @DisplayName("Комментарии без авторизации недоступны")
    void getCommentsWithoutAuthReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/ads/1/comments"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Автор может обновить свой комментарий")
    void updateOwnComment() throws Exception {
        String email = uniqueEmail("updcomment");
        registerUser(email);
        int adId = createAd(email, "Bike");
        int commentId = createComment(adId, email, DEFAULT_PASSWORD, "First comment here");

        mockMvc.perform(patch("/ads/" + adId + "/comments/" + commentId)
                        .contentType("application/json")
                        .content("{\"text\": \"Updated comment text\"}")
                        .with(basicAuth(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Updated comment text"));
    }

    @Test
    @DisplayName("Обновление чужого комментария обычным пользователем возвращает 403")
    void updateForeignCommentReturnsForbidden() throws Exception {
        String owner = uniqueEmail("cmowner");
        String stranger = uniqueEmail("cmstranger");
        registerUser(owner);
        registerUser(stranger);
        int adId = createAd(owner, "Bike");
        int commentId = createComment(adId, owner, DEFAULT_PASSWORD, "Owner comment text");

        mockMvc.perform(patch("/ads/" + adId + "/comments/" + commentId)
                        .contentType("application/json")
                        .content("{\"text\": \"Hacked comment text\"}")
                        .with(basicAuth(stranger)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Администратор может обновить чужой комментарий")
    void adminCanUpdateForeignComment() throws Exception {
        String owner = uniqueEmail("cmadminowner");
        String admin = uniqueEmail("cmadmin");
        registerUser(owner);
        registerAdmin(admin);
        int adId = createAd(owner, "Bike");
        int commentId = createComment(adId, owner, DEFAULT_PASSWORD, "Owner comment text");

        mockMvc.perform(patch("/ads/" + adId + "/comments/" + commentId)
                        .contentType("application/json")
                        .content("{\"text\": \"Admin comment text\"}")
                        .with(basicAuth(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Admin comment text"));
    }

    @Test
    @DisplayName("Автор может удалить свой комментарий")
    void deleteOwnComment() throws Exception {
        String email = uniqueEmail("delcomment");
        registerUser(email);
        int adId = createAd(email, "Bike");
        int commentId = createComment(adId, email, DEFAULT_PASSWORD, "Comment to delete");

        mockMvc.perform(delete("/ads/" + adId + "/comments/" + commentId).with(basicAuth(email)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/ads/" + adId + "/comments").with(basicAuth(email)))
                .andExpect(jsonPath("$.count").value(0));
    }

    @Test
    @DisplayName("Удаление чужого комментария обычным пользователем возвращает 403")
    void deleteForeignCommentReturnsForbidden() throws Exception {
        String owner = uniqueEmail("delcmowner");
        String stranger = uniqueEmail("delcmstranger");
        registerUser(owner);
        registerUser(stranger);
        int adId = createAd(owner, "Bike");
        int commentId = createComment(adId, owner, DEFAULT_PASSWORD, "Owner comment text");

        mockMvc.perform(delete("/ads/" + adId + "/comments/" + commentId).with(basicAuth(stranger)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Удаление комментария через URL другого объявления возвращает 404")
    void deleteCommentWithWrongAdIdReturnsNotFound() throws Exception {
        String email = uniqueEmail("wrongad");
        registerUser(email);
        int firstAd = createAd(email, "Bike");
        int secondAd = createAd(email, "Scooter");
        int commentId = createComment(firstAd, email, DEFAULT_PASSWORD, "Comment on first ad");

        mockMvc.perform(delete("/ads/" + secondAd + "/comments/" + commentId).with(basicAuth(email)))
                .andExpect(status().isNotFound());
    }
}
