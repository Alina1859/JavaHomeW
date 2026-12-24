package models.localstorage;

import models.registration.SuccessfulRegistrationResponseModel;

public record UserData(
        Integer id,
        String username,
        String firstName,
        String lastName,
        String email,
        String remoteAddr
) {

    public static UserData from(SuccessfulRegistrationResponseModel user) {
        return new UserData(
                user.id(),
                user.username(),
                user.firstName(),
                user.lastName(),
                user.email(),
                user.remoteAddr()
        );
    }
}
