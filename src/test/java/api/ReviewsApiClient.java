package api;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import models.reviews.CreateReviewBodyModel;
import models.reviews.ReviewModel;
import models.reviews.UpdateReviewAssessmentBodyModel;

import static io.restassured.RestAssured.given;
import static specs.BaseSpec.authorizedRequest;
import static specs.BaseSpec.baseRequestSpec;
import static specs.reviews.ReviewsSpec.deletedReviewSpec;
import static specs.reviews.ReviewsSpec.forbiddenDeleteSpec;
import static specs.reviews.ReviewsSpec.reviewNotFoundSpec;
import static specs.reviews.ReviewsSpec.successfulCreateReviewResponseSpec;
import static specs.reviews.ReviewsSpec.successfulReviewResponseSpec;
import static specs.reviews.ReviewsSpec.unauthorizedDeleteSpec;

public class ReviewsApiClient {

    @Step("[API] Создать отзыв POST " + Routes.REVIEWS)
    public ReviewModel createReview(String accessToken, CreateReviewBodyModel body) {
        return authorizedRequest(accessToken)
                .body(body)
                .when()
                .post(Routes.REVIEWS)
                .then()
                .spec(successfulCreateReviewResponseSpec)
                .extract()
                .as(ReviewModel.class);
    }

    @Step("[API] Получить отзыв по ID {id}")
    public ReviewModel getReview(int id) {
        return given(baseRequestSpec)
                .when()
                .get(Routes.REVIEW_BY_ID, id)
                .then()
                .spec(successfulReviewResponseSpec)
                .extract()
                .as(ReviewModel.class);
    }

    @Step("[API] Изменить оценку отзыва по ID {id}")
    public ReviewModel updateReviewAssessment(
            String accessToken,
            int id,
            UpdateReviewAssessmentBodyModel body
    ) {
        return authorizedRequest(accessToken)
                .body(body)
                .when()
                .patch(Routes.REVIEW_BY_ID, id)
                .then()
                .spec(successfulReviewResponseSpec)
                .extract()
                .as(ReviewModel.class);
    }

    @Step("[API] Удалить свой отзыв {id} и проверить пустой ответ 204")
    public void deleteReview(String accessToken, int id) {
        deleteById(accessToken, id).spec(deletedReviewSpec);
    }

    @Step("[API] Проверить запрет удаления чужого отзыва {id} (403)")
    public void checkDeleteForbidden(String accessToken, int id) {
        deleteById(accessToken, id).spec(forbiddenDeleteSpec);
    }

    private ValidatableResponse deleteById(String accessToken, int id) {
        return authorizedRequest(accessToken)
                .when()
                .delete(Routes.REVIEW_BY_ID, id)
                .then();
    }

    @Step("[API] Проверить отказ в удалении отзыва {id} без авторизации (401)")
    public void checkDeleteUnauthorized(int id) {
        given(baseRequestSpec)
                .when()
                .delete(Routes.REVIEW_BY_ID, id)
                .then()
                .spec(unauthorizedDeleteSpec);
    }

    @Step("[API] Проверить, что удалённый отзыв {id} недоступен по ID (404)")
    public void checkReviewNotFound(int id) {
        given(baseRequestSpec)
                .when()
                .get(Routes.REVIEW_BY_ID, id)
                .then()
                .spec(reviewNotFoundSpec);
    }
}
