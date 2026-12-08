package tests;

import helpers.BaseTest;
import io.qameta.allure.Story;
import models.AccountData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static specs.AccountsSpec.accountsRequestSpec;
import static specs.AccountsSpec.accountResponseSpec;
import static specs.AccountsSpec.accountsListResponseSpec;

@Story("Счета")
@Tag("api")
public class ApiTests extends BaseTest {

    @Test
    @DisplayName("У каждого счёта в списке заполнен account_id")
    void accountsTest() {
        AccountData[] accounts = given(accountsRequestSpec)
                .when()
                .get()
                .then()
                .spec(accountsListResponseSpec)
                .extract().as(AccountData[].class);

        assertThat(accounts).isNotEmpty();
        for (AccountData account : accounts) {
            assertThat(account.accountId()).isNotBlank();

            AccountData details = given(accountsRequestSpec)
                    .when()
                    .get("/{id}", account.accountId())
                    .then()
                    .spec(accountResponseSpec)
                    .extract().as(AccountData.class);

            assertThat(details.accountId())
                    .isNotBlank()
                    .isEqualTo(account.accountId());
        }
    }
}
