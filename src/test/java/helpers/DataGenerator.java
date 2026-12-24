package helpers;

import models.clubs.CreateClubBodyModel;
import models.reviews.CreateReviewBodyModel;
import net.datafaker.Faker;

import java.time.Year;
import java.util.UUID;

public class DataGenerator {

    private final Faker faker = new Faker();

    public String username() {
        return "qa_" + UUID.randomUUID();
    }

    public String firstName() {
        return faker.name().firstName();
    }

    public String invalidEmail() {
        return "wrong-" + faker.internet().emailAddress().replace("@", "");
    }

    public CreateClubBodyModel randomClub() {
        return randomClub(uniqueTitle(faker.book().title()));
    }

    public CreateClubBodyModel randomClub(String title) {
        return new CreateClubBodyModel(
                title,
                faker.book().author(),
                faker.number().numberBetween(1950, Year.now().getValue() + 1),
                faker.lorem().sentence(),
                "https://t.me/qa_guru"
        );
    }

    public CreateClubBodyModel updatedClub() {
        return new CreateClubBodyModel(
                uniqueTitle("Я и бал"),
                "Анастасия Волочкова",
                2009,
                "Обсуждаем жизнь за кулисами балета",
                "https://t.me/qa_guru_chat"
        );
    }

    public CreateReviewBodyModel reviewForClub(int clubId) {
        return new CreateReviewBodyModel(
                clubId,
                "Особенно понравилась первая глава.",
                5,
                42
        );
    }

    private String uniqueTitle(String title) {
        return title + " " + UUID.randomUUID();
    }
}
