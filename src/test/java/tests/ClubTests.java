package tests;

import helpers.BaseUiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.confirm;
import static com.codeborne.selenide.Selenide.open;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

public class ClubTests extends BaseUiTest {

    @Test
    @Tag(CREATE_CLUB)
    @DisplayName("[UI] Владелец не может покинуть свой клуб")
    public void cantLeaveClubAsAdminTest() {
        step("Открываем созданный клуб", () -> {
            open("/clubs/" + createdClub.id());
            $(".club-details .club-header").shouldHave(text(createdClub.bookTitle()));
        });

        step("Подтверждаем выход и проверяем сообщение об отказе", () -> {
            $(".club-actions .leave-btn").click();
            confirm("Вы уверены, что хотите покинуть клуб?");
            $(".club-details .error").shouldHave(text("Не удалось покинуть клуб"));
        });

        var saved = api.clubs.getClub(createdClub.id());
        step("Проверяем, что владелец остался участником клуба", () -> {
            assertThat(saved.owner()).isEqualTo(userId);
            assertThat(saved.members()).contains(userId);
        });
    }
}
