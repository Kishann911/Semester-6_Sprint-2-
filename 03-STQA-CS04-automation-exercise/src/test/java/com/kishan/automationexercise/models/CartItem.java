package com.kishan.automationexercise.models;

/**
 * One row of the cart / order review table.
 *
 * @param price unit price in rupees
 * @param total row total in rupees as displayed by the site
 */
public record CartItem(String name, int price, int quantity, int total) {
}
