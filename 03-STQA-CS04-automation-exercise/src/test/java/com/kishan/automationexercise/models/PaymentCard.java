package com.kishan.automationexercise.models;

/** Card details typed into the (dummy) payment form. */
public record PaymentCard(String nameOnCard, String number, String cvc, String expiryMonth, String expiryYear) {
}
