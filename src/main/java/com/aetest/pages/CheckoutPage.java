package com.aetest.pages;

import org.openqa.selenium.WebDriver;

public class CheckoutPage extends BasePage {

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public void enterPaymentDetails(String cardName, String cardNumber,
                                    String cvc, String expiryMonth, String expiryYear) {
        type("card_name",         cardName);
        type("card_number",       cardNumber);
        type("card_cvc",          cvc);
        type("card_expiry_month", expiryMonth);
        type("card_expiry_year",  expiryYear);
    }

    public void placeOrder() {
        click("place_order");
    }

    public void confirmPayment() {
        click("pay_confirm");
    }

    public boolean isOrderPlaced() {
        return isDisplayed("order_placed");
    }

    public void completeCheckout(String cardName, String cardNumber,
                                  String cvc, String month, String year) {
        placeOrder();
        enterPaymentDetails(cardName, cardNumber, cvc, month, year);
        confirmPayment();
    }
}
