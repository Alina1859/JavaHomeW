package pages;

import api.Routes;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.confirm;
import static com.codeborne.selenide.Selenide.open;

public class ClubPage extends BasePage {

    private final SelenideElement
            header = $(".club-details .club-header"),
            joinButton = $(".club-actions .join-btn"),
            leaveButton = $(".club-actions .leave-btn"),
            error = $(".club-details .error"),
            searchInput = $(".search-input");

    @Step("[UI] Открываем клуб с ID {clubId}")
    public ClubPage openPageById(int clubId) {
        open(Routes.Ui.clubById(clubId));
        return this;
    }

    @Step("[UI] Проверяем название клуба «{title}»")
    public ClubPage checkClubTitle(String title) {
        header.shouldHave(text(title));
        return this;
    }

    @Step("[UI] Вступаем в клуб и проверяем, что появилась кнопка выхода")
    public ClubPage joinClub() {
        joinButton.click();
        leaveButton.shouldBe(visible);
        return this;
    }

    @Step("[UI] Проверяем возврат к списку клубов после выхода")
    public void checkReturnToList() {
        searchInput.shouldBe(visible);
    }

    @Step("[UI] Нажимаем «Покинуть клуб» и подтверждаем выход")
    public ClubPage pressLeaveClubButton() {
        leaveButton.click();
        confirm("Вы уверены, что хотите покинуть клуб?");
        return this;
    }

    @Step("[UI] Проверяем сообщение об отказе в выходе из клуба")
    public ClubPage assertOwnerCannotLeaveClub() {
        error.shouldHave(text("Не удалось покинуть клуб"));
        return this;
    }
}
