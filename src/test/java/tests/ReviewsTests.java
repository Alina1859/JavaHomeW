package tests;

import helpers.BaseApiTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import models.reviews.CreateReviewBodyModel;
import models.reviews.UpdateReviewAssessmentBodyModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

@Feature("Отзывы")
public class ReviewsTests extends BaseApiTest {

    @Test
    @Tag(CREATE_CLUB)
    @DisplayName("[API] Создание отзыва о книге в клубе")
    @Description("POST /clubs/reviews/ возвращает 201. При повторном запросе клуба виден созданный отзыв.")
    @Severity(SeverityLevel.CRITICAL)
    public void createReviewTest() {
        var request = new CreateReviewBodyModel(
                createdClub.id(),
                "Особенно понравилась первая глава.",
                5,
                42
        );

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
        var request = new CreateReviewBodyModel(
                createdClub.id(),
                "Особенно понравилась первая глава.",
                5,
                42
        );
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
        var request = new CreateReviewBodyModel(
                createdClub.id(),
                "Особенно понравилась первая глава.",
                5,
                42
        );
        var original = api.reviews.createReview(accessToken, request);
        var patch = new UpdateReviewAssessmentBodyModel(4);

        var updated = api.reviews.updateReviewAssessment(accessToken, original.id(), patch);

        step("Проверяем изменение оценки и неизменность остальных данных отзыва", () -> {
            assertThat(original.assessment()).isEqualTo(request.assessment());
            assertThat(updated.assessment()).isEqualTo(patch.assessment());
            assertThat(updated).usingRecursiveComparison()
                    .ignoringFields("assessment", "modified")
                    .isEqualTo(original);
        });

        var saved = api.reviews.getReview(original.id());

        step("Проверяем, что GET возвращает обновлённый отзыв", () -> {
            assertThat(saved).isEqualTo(updated);
        });
    }
}
