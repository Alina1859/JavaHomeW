package tests.api;

import helpers.BaseApiTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import models.login.LoginBodyModel;
import models.registration.RegistrationBodyModel;
import models.reviews.ReviewModel;
import models.reviews.UpdateReviewAssessmentBodyModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static helpers.TestData.TEST_PASSWORD;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

@Feature("Отзывы")
public class ReviewsApiTests extends BaseApiTest {

    @Test
    @Tag(CREATE_CLUB)
    @DisplayName("[API] Создание отзыва о книге в клубе")
    @Description("POST /clubs/reviews/ возвращает 201. При повторном запросе клуба виден созданный отзыв.")
    @Severity(SeverityLevel.CRITICAL)
    public void createReviewTest() {
        var request = data.reviewForClub(createdClub.id());

        var review = api.reviews.createReview(accessToken, request);

        step("Проверяем ID отзыва, дату создания, клуб и автора", () -> {
            assertThat(review.id()).isPositive();
            assertThat(review.created()).isNotBlank();
            assertThat(review.club()).isEqualTo(createdClub.id());
            assertThat(review.user().id()).isEqualTo(userId);
            assertThat(review.user().username()).isEqualTo(username);
        });

        step("Сверяем текст, оценку и количество прочитанных страниц", () -> {
            assertThat(review.review()).isEqualTo(request.review());
            assertThat(review.assessment()).isEqualTo(request.assessment());
            assertThat(review.readPages()).isEqualTo(request.readPages());
        });

        var club = api.clubs.getClub(createdClub.id());

        step("Проверяем, что в клубе сохранился ровно один отзыв", () -> {
            assertThat(club.reviews()).containsExactly(review);
        });
    }

    @Test
    @Tag(CREATE_CLUB)
    @DisplayName("[API] Получение отзыва по ID без авторизации")
    @Description("GET /api/v1/clubs/reviews/{id}/ возвращает 200 и все данные созданного отзыва.")
    @Severity(SeverityLevel.CRITICAL)
    public void getReviewByIdTest() {
        var request = data.reviewForClub(createdClub.id());
        var created = api.reviews.createReview(accessToken, request);

        var received = api.reviews.getReview(created.id());

        step("Проверяем ID отзыва, клуб и автора", () -> {
            assertThat(received.id()).isEqualTo(created.id());
            assertThat(received.club()).isEqualTo(createdClub.id());
            assertThat(received.user().id()).isEqualTo(userId);
            assertThat(received.user().username()).isEqualTo(username);
        });

        step("Сверяем текст, оценку и число прочитанных страниц с запросом на создание", () -> {
            assertThat(received.review()).isEqualTo(request.review());
            assertThat(received.assessment()).isEqualTo(request.assessment());
            assertThat(received.readPages()).isEqualTo(request.readPages());
        });

        step("Сверяем даты создания и изменения с ответом на POST", () -> {
            assertThat(received.created()).isNotBlank().isEqualTo(created.created());
            assertThat(received.modified()).isEqualTo(created.modified());
        });
    }

    @Test
    @Tag(CREATE_CLUB)
    @DisplayName("[API] Изменение оценки в отзыве")
    @Description("PATCH /clubs/reviews/{id}/ меняет только оценку. "
            + "Повторный GET подтверждает сохранение изменений.")
    @Severity(SeverityLevel.CRITICAL)
    public void updateReviewAssessmentTest() {
        var request = data.reviewForClub(createdClub.id());
        var original = api.reviews.createReview(accessToken, request);
        var patch = new UpdateReviewAssessmentBodyModel(4);

        var updated = api.reviews.updateReviewAssessment(accessToken, original.id(), patch);

        step("Проверяем изменение оценки и неизменность остальных данных отзыва", () -> {
            assertThat(original.assessment()).isEqualTo(request.assessment());
            assertThat(updated.assessment())
                    .isEqualTo(patch.assessment())
                    .isNotEqualTo(original.assessment());
            assertThat(updated).usingRecursiveComparison()
                    .ignoringFields("assessment", "modified")
                    .isEqualTo(original);
        });

        var saved = api.reviews.getReview(original.id());

        step("Проверяем, что GET возвращает обновлённый отзыв", () -> {
            assertThat(saved).isEqualTo(updated);
        });
    }

    @Test
    @Tag(CREATE_CLUB)
    @DisplayName("[API] Автор удаляет свой отзыв")
    @Description("После DELETE отзыв недоступен по ID и исчезает из списка отзывов клуба.")
    @Severity(SeverityLevel.CRITICAL)
    public void deleteReviewTest() {
        var review = createTestReview();

        api.reviews.deleteReview(accessToken, review.id());
        api.reviews.checkReviewNotFound(review.id());

        var club = api.clubs.getClub(createdClub.id());
        step("Проверяем, что в клубе больше нет отзывов", () -> {
            assertThat(club.reviews()).isEmpty();
        });
    }

    @Test
    @Tag(CREATE_CLUB)
    @DisplayName("[API] Другой участник клуба не может удалить чужой отзыв")
    @Description("Участник того же клуба получает отказ при удалении чужого отзыва. Данные отзыва сохраняются.")
    @Severity(SeverityLevel.CRITICAL)
    public void deleteAnotherUserReviewTest() {
        var review = createTestReview();
        String member = data.username();
        api.users.register(new RegistrationBodyModel(member, TEST_PASSWORD));
        String memberToken = api.auth.login(new LoginBodyModel(member, TEST_PASSWORD)).access();
        api.clubs.joinClub(memberToken, createdClub.id());

        api.reviews.checkDeleteForbidden(memberToken, review.id());

        checkReviewUnchanged(review);
    }

    @Test
    @Tag(CREATE_CLUB)
    @DisplayName("[API] Нельзя удалить отзыв без авторизации")
    @Description("DELETE без токена возвращает 401. Отзыв остаётся доступен без изменений.")
    @Severity(SeverityLevel.CRITICAL)
    public void deleteReviewWithoutAuthTest() {
        var review = createTestReview();

        api.reviews.checkDeleteUnauthorized(review.id());

        checkReviewUnchanged(review);
    }

    private ReviewModel createTestReview() {
        var request = data.reviewForClub(createdClub.id());
        return api.reviews.createReview(accessToken, request);
    }

    private void checkReviewUnchanged(ReviewModel original) {
        var saved = api.reviews.getReview(original.id());
        step("Проверяем, что после отказа отзыв сохранился без изменений", () -> {
            assertThat(saved).isEqualTo(original);
        });
    }
}
