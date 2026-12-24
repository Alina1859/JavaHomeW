package tests.ui;

import helpers.BaseUiTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import pages.ReviewsSection;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

@Feature("Отзывы")
public class ReviewsUiTests extends BaseUiTest {

    private final ReviewsSection reviews = new ReviewsSection();

    @Test
    @Tag(CREATE_CLUB)
    @DisplayName("[UI] Публикация отзыва о книге")
    @Description("Заполняем форму и сверяем опубликованный отзыв с данными клуба через API.")
    @Severity(SeverityLevel.CRITICAL)
    public void publishReviewTest() {
        String text = "Понравилось описание города.";
        int assessment = 4;
        int readPages = 86;
        clubPage.openPageById(createdClub.id());

        reviews.publish(text, assessment, readPages)
                .checkReview(username, text, assessment, readPages);

        var club = api.clubs.getClub(createdClub.id());
        step("Проверяем, что в клубе сохранился один отзыв с данными из формы", () -> {
            assertThat(club.reviews()).singleElement().satisfies(saved -> {
                assertThat(saved.user().id()).isEqualTo(userId);
                assertThat(saved.review()).isEqualTo(text);
                assertThat(saved.assessment()).isEqualTo(assessment);
                assertThat(saved.readPages()).isEqualTo(readPages);
            });
        });
    }

    @Test
    @Tag(CREATE_CLUB)
    @DisplayName("[UI] Изменение текста своего отзыва")
    @Description("Автор меняет текст. Оценка, число страниц и авторство сохраняются.")
    @Severity(SeverityLevel.NORMAL)
    public void editReviewTest() {
        var original = api.reviews.createReview(accessToken, data.reviewForClub(createdClub.id()));
        String newText = "Дочитала до конца. Финал оказался неожиданным.";
        clubPage.openPageById(createdClub.id());

        reviews.editText(newText)
                .checkReview(username, newText, original.assessment(), original.readPages());

        var saved = api.reviews.getReview(original.id());
        step("Проверяем новый текст и неизменность остальных данных отзыва", () -> {
            assertThat(saved.review()).isEqualTo(newText);
            assertThat(saved).usingRecursiveComparison()
                    .ignoringFields("review", "modified")
                    .isEqualTo(original);
        });
    }

    @Test
    @Tag(CREATE_CLUB)
    @DisplayName("[UI] Удаление своего отзыва")
    @Description("После подтверждения удаления список пуст, а API возвращает 404 по ID отзыва.")
    @Severity(SeverityLevel.CRITICAL)
    public void deleteReviewTest() {
        var original = api.reviews.createReview(accessToken, data.reviewForClub(createdClub.id()));
        clubPage.openPageById(createdClub.id());

        reviews.delete().checkEmpty();

        api.reviews.checkReviewNotFound(original.id());
    }
}
