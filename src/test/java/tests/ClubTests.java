package tests;

import helpers.BaseUiTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import models.clubs.ClubModel;
import models.login.LoginBodyModel;
import models.registration.RegistrationBodyModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import pages.CreateClubPage;

import static helpers.TestData.TEST_PASSWORD;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

@Feature("Клубы")
public class ClubTests extends BaseUiTest {

    private final CreateClubPage createClubPage = new CreateClubPage();
    private ClubModel otherClub;
    private String ownerToken;
    private String submittedTitle;

    private void prepareOtherClub() {
        String ownerName = data.username();
        api.users.register(new RegistrationBodyModel(ownerName, TEST_PASSWORD));
        ownerToken = api.auth.login(new LoginBodyModel(ownerName, TEST_PASSWORD)).access();
        otherClub = api.clubs.createClub(ownerToken, data.randomClub());
    }

    @AfterEach
    void cleanUpClubs() {
        if (otherClub != null) {
            api.clubs.deleteClub(ownerToken, otherClub.id());
        }

        // Если тест упал до получения ID, ищем только свой клуб по уникальному названию.
        if (submittedTitle != null && createdClub == null) {
            api.clubs.searchClubs(username, 1, 2).results().stream()
                    .filter(item -> userId.equals(item.owner()))
                    .filter(item -> submittedTitle.equals(item.bookTitle()))
                    .forEach(item -> api.clubs.deleteClub(accessToken, item.id()));
        }
    }

    @Test
    @Tag(LOGIN)
    @DisplayName("[UI] Создание клуба через форму")
    @Description("Новый клуб доступен в списке. Проверяем сохранённые данные книги и владельца через API.")
    @Severity(SeverityLevel.CRITICAL)
    public void createClubViaUiTest() {
        var book = data.randomClub("Книга " + username);
        createClubPage.openFromHome();

        submittedTitle = book.bookTitle();
        createClubPage.submit(book);
        createClubPage.openCreatedClub(book.bookTitle());
        clubPage.checkClubTitle(book.bookTitle());

        var results = api.clubs.searchClubs(username, 1, 2);
        createdClub = step("Проверяем, что найден ровно один клуб текущего пользователя", () -> {
            assertThat(results.count()).isEqualTo(1);
            assertThat(results.results()).hasSize(1);
            var found = results.results().get(0);
            assertThat(found.owner()).isEqualTo(userId);
            assertThat(found.bookTitle()).isEqualTo(book.bookTitle());
            return found;
        });

        step("Сверяем сохранённые данные с заполненной формой", () -> {
            assertThat(createdClub.bookAuthors()).isEqualTo(book.bookAuthors());
            assertThat(createdClub.publicationYear()).isEqualTo(book.publicationYear());
            assertThat(createdClub.description()).isEqualTo(book.description());
            assertThat(createdClub.telegramChatLink()).isEqualTo(book.telegramChatLink());
        });
    }

    @Test
    @Tag(LOGIN)
    @DisplayName("[UI] Вступление в чужой клуб")
    @Description("Пользователь присоединяется к клубу другого владельца и появляется в списке участников.")
    @Severity(SeverityLevel.CRITICAL)
    public void joinClubTest() {
        prepareOtherClub();

        clubPage.openPageById(otherClub.id())
                .checkClubTitle(otherClub.bookTitle())
                .joinClub();

        var saved = api.clubs.getClub(otherClub.id());
        step("Проверяем, что пользователь вступил в клуб, а владелец не изменился", () -> {
            assertThat(saved.members()).contains(userId);
            assertThat(saved.owner()).isEqualTo(otherClub.owner());
        });
    }

    @Test
    @Tag(LOGIN)
    @DisplayName("[UI] Выход обычного участника из клуба")
    @Description("После выхода пользователь видит список клубов. Его ID исчезает из списка участников.")
    @Severity(SeverityLevel.NORMAL)
    public void leaveClubAsMemberTest() {
        prepareOtherClub();
        api.clubs.joinClub(accessToken, otherClub.id());

        clubPage.openPageById(otherClub.id())
                .checkClubTitle(otherClub.bookTitle())
                .pressLeaveClubButton()
                .checkReturnToList();

        var saved = api.clubs.getClub(otherClub.id());
        step("Проверяем, что участник вышел, а владелец остался в клубе", () -> {
            assertThat(saved.members()).doesNotContain(userId).contains(otherClub.owner());
            assertThat(saved.owner()).isEqualTo(otherClub.owner());
        });
    }

    @Test
    @Tag(CREATE_CLUB)
    @Description("При попытке выхода владелец видит ошибку и остаётся участником клуба.")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("[UI] Владелец не может покинуть свой клуб")
    public void cantLeaveClubAsAdminTest() {
        clubPage.openPageById(createdClub.id())
                .checkClubTitle(createdClub.bookTitle())
                .pressLeaveClubButton()
                .assertOwnerCannotLeaveClub();

        var saved = api.clubs.getClub(createdClub.id());

        step("Проверяем, что владелец остался участником клуба", () -> {
            assertThat(saved.owner()).isEqualTo(userId);
            assertThat(saved.members()).contains(userId);
        });
    }
}
