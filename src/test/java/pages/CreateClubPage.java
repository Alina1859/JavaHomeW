package pages;

import api.Routes;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import models.clubs.CreateClubBodyModel;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;

public class CreateClubPage extends BasePage {

    private final SelenideElement
            createClubLink = $("[data-testid=create-club-link]"),
            bookTitleInput = $("#bookTitle"),
            bookAuthorsInput = $("#bookAuthors"),
            publicationYearInput = $("#publicationYear"),
            descriptionInput = $("#description"),
            telegramChatLinkInput = $("#telegramChatLink"),
            createClubButton = $(".club-form .submit-btn"),
            searchInput = $(".search-input");
    private final ElementsCollection clubCards = $$(".club-card");
    private final By openClubButton = By.cssSelector(".open-btn");

    @Step("[UI] Открываем форму создания клуба с главной страницы")
    public CreateClubPage openFromHome() {
        open(Routes.Ui.HOME);
        createClubLink.click();
        return this;
    }

    @Step("[UI] Заполняем форму и создаём клуб")
    public void submit(CreateClubBodyModel book) {
        bookTitleInput.setValue(book.bookTitle());
        bookAuthorsInput.setValue(book.bookAuthors());
        publicationYearInput.setValue(book.publicationYear().toString());
        descriptionInput.setValue(book.description());
        telegramChatLinkInput.setValue(book.telegramChatLink());
        createClubButton.click();
        searchInput.shouldBe(visible);
    }

    @Step("[UI] Находим созданный клуб в списке и открываем его")
    public void openCreatedClub(String title) {
        searchInput.setValue(title).pressEnter();
        clubCards.findBy(text(title)).$(openClubButton).click();
    }
}
