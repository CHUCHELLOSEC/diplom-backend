package ru.skypro.homework;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Объявления: создание, список, просмотр, обновление, удаление, картинка, права доступа.
 */
class AdIntegrationTest extends IntegrationTestBase {

    @Test
    @DisplayName("POST /ads создаёт объявление и возвращает его с ссылкой на картинку")
    void addAdReturnsCreatedAd() throws Exception {
        String email = uniqueEmail("ad");
        registerUser(email);

        MvcResult result = mockMvc.perform(multipart("/ads")
                        .file(propertiesPart("Bike"))
                        .file(imagePart())
                        .with(basicAuth(email)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pk").isNumber())
                .andExpect(jsonPath("$.title").value("Bike"))
                .andExpect(jsonPath("$.price").value(1000))
                .andExpect(jsonPath("$.author").isNumber())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        int adId = JsonPath.read(body, "$.pk");
        String imageUrl = JsonPath.read(body, "$.image");
        assertThat(imageUrl).isEqualTo("/ads/image/" + adId);

        mockMvc.perform(get(imageUrl))
                .andExpect(status().isOk())
                .andExpect(content().bytes(IMAGE_BYTES));
    }

    @Test
    @DisplayName("Создание объявления без авторизации возвращает 401")
    void addAdWithoutAuthReturnsUnauthorized() throws Exception {
        mockMvc.perform(multipart("/ads")
                        .file(propertiesPart("Bike"))
                        .file(imagePart()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Создание объявления с некорректными данными возвращает 400")
    void addAdWithInvalidPropertiesReturnsBadRequest() throws Exception {
        String email = uniqueEmail("badad");
        registerUser(email);

        mockMvc.perform(multipart("/ads")
                        .file(propertiesPart("Bi"))
                        .file(imagePart())
                        .with(basicAuth(email)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /ads возвращает все объявления без авторизации")
    void getAllAdsReturnsAllAds() throws Exception {
        String firstUser = uniqueEmail("first");
        String secondUser = uniqueEmail("second");
        registerUser(firstUser);
        registerUser(secondUser);

        createAd(firstUser, "Bike");
        createAd(secondUser, "Auto");

        mockMvc.perform(get("/ads"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(2))
                .andExpect(jsonPath("$.results", org.hamcrest.Matchers.hasSize(2)));
    }

    @Test
    @DisplayName("GET /ads/me возвращает только объявления текущего пользователя")
    void getMyAdsReturnsOnlyOwnAds() throws Exception {
        String firstUser = uniqueEmail("myads");
        String secondUser = uniqueEmail("other");
        registerUser(firstUser);
        registerUser(secondUser);

        createAd(firstUser, "Bike");
        createAd(firstUser, "Scooter");
        createAd(secondUser, "Auto");

        mockMvc.perform(get("/ads/me").with(basicAuth(firstUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(2))
                .andExpect(jsonPath("$.results", org.hamcrest.Matchers.hasSize(2)));
    }

    @Test
    @DisplayName("GET /ads/{id} возвращает подробную информацию об объявлении")
    void getAdByIdReturnsExtendedAd() throws Exception {
        String email = uniqueEmail("ext");
        registerUser(email);
        int adId = createAd(email, "Bike");

        mockMvc.perform(get("/ads/" + adId).with(basicAuth(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pk").value(adId))
                .andExpect(jsonPath("$.title").value("Bike"))
                .andExpect(jsonPath("$.price").value(1000))
                .andExpect(jsonPath("$.description").value("Almost new bike"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.phone").value(DEFAULT_PHONE))
                .andExpect(jsonPath("$.authorFirstName").value("Ivan"))
                .andExpect(jsonPath("$.authorLastName").value("Petrov"))
                .andExpect(jsonPath("$.image").value("/ads/image/" + adId));
    }

    @Test
    @DisplayName("GET /ads/{id} для несуществующего объявления возвращает 404")
    void getMissingAdReturnsNotFound() throws Exception {
        String email = uniqueEmail("missing");
        registerUser(email);

        mockMvc.perform(get("/ads/999999").with(basicAuth(email)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Автор может обновить своё объявление")
    void updateOwnAd() throws Exception {
        String email = uniqueEmail("updad");
        registerUser(email);
        int adId = createAd(email, "Bike");

        mockMvc.perform(patch("/ads/" + adId)
                        .contentType("application/json")
                        .content("""
                                {"title": "New title", "price": 2000, "description": "Updated description"}
                                """)
                        .with(basicAuth(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New title"))
                .andExpect(jsonPath("$.price").value(2000));

        mockMvc.perform(get("/ads/" + adId).with(basicAuth(email)))
                .andExpect(jsonPath("$.title").value("New title"))
                .andExpect(jsonPath("$.description").value("Updated description"));
    }

    @Test
    @DisplayName("Обновление чужого объявления обычным пользователем возвращает 403")
    void updateForeignAdReturnsForbidden() throws Exception {
        String owner = uniqueEmail("owner");
        String stranger = uniqueEmail("stranger");
        registerUser(owner);
        registerUser(stranger);
        int adId = createAd(owner, "Bike");

        mockMvc.perform(patch("/ads/" + adId)
                        .contentType("application/json")
                        .content("""
                                {"title": "Hacked", "price": 1, "description": "Hacked description"}
                                """)
                        .with(basicAuth(stranger)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Администратор может обновить чужое объявление")
    void adminCanUpdateForeignAd() throws Exception {
        String owner = uniqueEmail("adminown");
        String admin = uniqueEmail("admin");
        registerUser(owner);
        registerAdmin(admin);
        int adId = createAd(owner, "Bike");

        mockMvc.perform(patch("/ads/" + adId)
                        .contentType("application/json")
                        .content("""
                                {"title": "Admin edit", "price": 3000, "description": "Edited by administrator"}
                                """)
                        .with(basicAuth(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Admin edit"));
    }

    @Test
    @DisplayName("Автор может удалить своё объявление, после чего оно недоступно")
    void deleteOwnAd() throws Exception {
        String email = uniqueEmail("delad");
        registerUser(email);
        int adId = createAd(email, "Bike");

        mockMvc.perform(delete("/ads/" + adId).with(basicAuth(email)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/ads/" + adId).with(basicAuth(email)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Удаление чужого объявления обычным пользователем возвращает 403")
    void deleteForeignAdReturnsForbidden() throws Exception {
        String owner = uniqueEmail("delowner");
        String stranger = uniqueEmail("delstranger");
        registerUser(owner);
        registerUser(stranger);
        int adId = createAd(owner, "Bike");

        mockMvc.perform(delete("/ads/" + adId).with(basicAuth(stranger)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Администратор может удалить чужое объявление")
    void adminCanDeleteForeignAd() throws Exception {
        String owner = uniqueEmail("adminowner");
        String admin = uniqueEmail("superadmin");
        registerUser(owner);
        registerAdmin(admin);
        int adId = createAd(owner, "Bike");

        mockMvc.perform(delete("/ads/" + adId).with(basicAuth(admin)))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("При удалении объявления удаляются его комментарии")
    void deletingAdRemovesComments() throws Exception {
        String email = uniqueEmail("cascade");
        registerUser(email);
        int adId = createAd(email, "Bike");
        createComment(adId, email, DEFAULT_PASSWORD, "Nice bike, I like it");

        assertThat(commentRepository.count()).isEqualTo(1);

        mockMvc.perform(delete("/ads/" + adId).with(basicAuth(email)))
                .andExpect(status().isNoContent());

        assertThat(commentRepository.count()).isZero();
        mockMvc.perform(get("/ads/" + adId + "/comments").with(basicAuth(email)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PATCH /ads/{id}/image обновляет картинку объявления")
    void updateAdImage() throws Exception {
        String email = uniqueEmail("img");
        registerUser(email);
        int adId = createAd(email, "Bike");

        mockMvc.perform(multipart("/ads/" + adId + "/image")
                        .file(otherImagePart())
                        .with(patchMethod())
                        .with(basicAuth(email)))
                .andExpect(status().isOk())
                .andExpect(content().bytes(OTHER_IMAGE_BYTES));

        mockMvc.perform(get("/ads/image/" + adId))
                .andExpect(status().isOk())
                .andExpect(content().bytes(OTHER_IMAGE_BYTES));
    }

    @Test
    @DisplayName("Обновление картинки чужого объявления возвращает 403")
    void updateForeignAdImageReturnsForbidden() throws Exception {
        String owner = uniqueEmail("imgowner");
        String stranger = uniqueEmail("imgstranger");
        registerUser(owner);
        registerUser(stranger);
        int adId = createAd(owner, "Bike");

        mockMvc.perform(multipart("/ads/" + adId + "/image")
                        .file(otherImagePart())
                        .with(patchMethod())
                        .with(basicAuth(stranger)))
                .andExpect(status().isForbidden());
    }
}
