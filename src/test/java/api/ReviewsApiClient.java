package api;

import io.qameta.allure.Step;
import models.reviews.CreateReviewBodyModel;
import models.reviews.ReviewModel;
import models.reviews.UpdateReviewAssessmentBodyModel;

import static io.restassured.RestAssured.given;
import static specs.BaseSpec.authorizedRequest;
import static specs.BaseSpec.baseRequestSpec;
import static specs.reviews.ReviewsSpec.successfulCreateReviewResponseSpec;
import static specs.reviews.ReviewsSpec.successfulReviewResponseSpec;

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
}
