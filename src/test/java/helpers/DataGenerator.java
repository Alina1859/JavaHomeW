package helpers;

import models.clubs.CreateClubBodyModel;
import net.datafaker.Faker;

import java.time.Year;
import java.util.UUID;

public class DataGenerator {
    private final Faker faker = new Faker();

    public String username() {
        return "qa_" + UUID.randomUUID();
    }

    public String password() {
        return faker.credentials().password();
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
                uniqueTitle("Пикник на обочине"), "Аркадий и Борис Стругацкие", 1972,
                "Обсуждаем финал повести", "https://t.me/qa_guru_chat"
        );
    }

    private String uniqueTitle(String title) {
        return title + " " + UUID.randomUUID();
    }
}
