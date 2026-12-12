package com.kishan.automationexercise.models;

/**
 * A customer account, used by both the UI sign-up form and the createAccount API.
 *
 * @param title      "Mr" or "Mrs"
 * @param birthMonth month name as shown in the sign-up form, e.g. "May"
 */
public record User(
        String name,
        String email,
        String password,
        String title,
        String birthDay,
        String birthMonth,
        String birthYear,
        String firstName,
        String lastName,
        String company,
        String address1,
        String address2,
        String country,
        String state,
        String city,
        String zipcode,
        String mobileNumber) {

    public String fullName() {
        return firstName + " " + lastName;
    }

    /** Returns a copy with a different name and city - handy for update-account checks. */
    public User withNameAndCity(String newName, String newCity) {
        return new User(newName, email, password, title, birthDay, birthMonth, birthYear, firstName,
                lastName, company, address1, address2, country, state, newCity, zipcode, mobileNumber);
    }
}
