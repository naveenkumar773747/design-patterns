package org.pattern.observerPattern;

public class FlipkartNotifyMeSystem {
    public static void main(String[] args) {
        Product iphone15 = new Product("iPhone 15 Pro", 0); // Out of stock

        Customer c1 = new Customer("Naveen", "naveen@example.com");
        Customer c2 = new Customer("Aditi", "aditi@example.com");

        // Users click "Notify Me"
        iphone15.registerObserver(c1);
        iphone15.registerObserver(c2);

        // Product back in stock
        iphone15.setStockCount(1);
    }
}
