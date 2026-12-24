package pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.confirm;

public class ReviewsSection {

    private final SelenideElement
            section = $(".reviews-section"),
            addReviewButton = section.$(".add-review-btn"),
            assessmentInput = section.$("#assessment"),
            readPagesInput = section.$("#readPages"),
            reviewInput = section.$("#review"),
            saveButton = section.$(".review-form .save-btn"),
            myReview = section.$(".review-card.user-review"),
            editReviewButton = myReview.$(".edit-review-btn"),
            deleteReviewButton = myReview.$(".delete-review-btn"),
            reviewerName = myReview.$(".reviewer-name"),
            reviewContent = myReview.$(".review-content"),
            ratingStars = myReview.$(".stars"),
            readPagesLabel = myReview.$(".read-pages"),
            emptyReviewsMessage = section.$(".no-reviews");

    @Step("[UI] Публикуем отзыв с оценкой {assessment}")
    public ReviewsSection publish(String review, int assessment, int readPages) {
        addReviewButton.click();
        assessmentInput.setValue(String.valueOf(assessment));
        readPagesInput.setValue(String.valueOf(readPages));
        reviewInput.setValue(review);
        saveButton.click();
        return this;
    }

    @Step("[UI] Меняем текст своего отзыва и сохраняем")
    public ReviewsSection editText(String newText) {
        editReviewButton.click();
        reviewInput.setValue(newText);
        saveButton.click();
        return this;
    }

    @Step("[UI] Удаляем свой отзыв и подтверждаем действие")
    public ReviewsSection delete() {
        deleteReviewButton.click();
        confirm("Вы уверены, что хотите удалить этот отзыв?");
        return this;
    }

    @Step("[UI] Проверяем автора, текст, оценку и число страниц в карточке отзыва")
    public ReviewsSection checkReview(String author, String review, int assessment, int readPages) {
        reviewerName.shouldHave(exactText(author));
        reviewContent.shouldHave(exactText(review));
        ratingStars.shouldHave(exactText("★".repeat(assessment) + "☆".repeat(5 - assessment)));
        readPagesLabel.shouldHave(exactText(readPages + " стр."));
        return this;
    }

    @Step("[UI] Проверяем пустой список и возможность снова написать отзыв")
    public void checkEmpty() {
        emptyReviewsMessage.shouldHave(text("Пока нет отзывов"));
        addReviewButton.shouldBe(visible);
    }
}
