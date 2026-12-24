package pages;

import io.qameta.allure.Step;
import models.clubs.CreateClubBodyModel;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;

public class CreateClubPage extends BasePage {

    @Step("[UI] Открываем форму создания клуба с главной страницы")
    public CreateClubPage openFromHome() {
        open("/");
        $("[data-testid=create-club-link]").click();
        return this;
    }

    @Step("[UI] Заполняем форму и создаём клуб")
    public void submit(CreateClubBodyModel book) {
        $("#bookTitle").setValue(book.bookTitle());
        $("#bookAuthors").setValue(book.bookAuthors());
        $("#publicationYear").setValue(book.publicationYear().toString());
        $("#description").setValue(book.description());
        $("#telegramChatLink").setValue(book.telegramChatLink());
        $(".club-form .submit-btn").click();
        $(".search-input").shouldBe(visible);
    }

    @Step("[UI] Находим созданный клуб в списке и открываем его")
    public void openCreatedClub(String title) {
        $(".search-input").setValue(title).pressEnter();
        $$(".club-card").findBy(text(title)).$(".open-btn").click();
    }
}
