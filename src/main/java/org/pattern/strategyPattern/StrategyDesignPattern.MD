# Strategy Design Pattern — Explained Simply

### 🔹 What is the Strategy Pattern?

The Strategy Pattern is a behavioral design pattern that enables selecting an algorithm’s behavior at runtime.

It defines a family of algorithms, encapsulates each one, and makes them interchangeable.
This pattern lets the algorithm vary independently of the clients that use it.

### 🔹 Real-World Analogy

Imagine you’re using a navigation app like Google Maps. You can choose between:

Driving

Walking

Cycling

Each one gives different directions (i.e., different algorithms), but the app (client) doesn’t need to know how each
algorithm works — it just uses whichever you selected.

### 🔹 Structure

Participants:

Strategy Interface – declares an operation (algorithm).

Concrete Strategies – implement different variations of the algorithm.

Context Class – uses a Strategy object to call the algorithm.

    public interface PaymentStrategy {
        void pay(int amount);
    }


    public class CreditCardPayment implements PaymentStrategy {
        public void pay(int amount) {
            System.out.println("Paid with credit card: " + amount);
        }
    }   

    public class PayPalPayment implements PaymentStrategy {
        public void pay(int amount) {
            System.out.println("Paid with PayPal: " + amount);
        }
    }


    public class ShoppingCart {
        private PaymentStrategy paymentStrategy;

        public void setPaymentStrategy(PaymentStrategy strategy) {
            this.paymentStrategy = strategy;
        }

        public void checkout(int amount) {
            paymentStrategy.pay(amount);
        }
    }

Usage:

    ShoppingCart cart = new ShoppingCart();
    cart.setPaymentStrategy(new CreditCardPayment());
    cart.checkout(500);

## 🔹 Why Do We Need Strategy Pattern?

### Without Strategy Pattern:

You might write big if-else or switch statements inside classes to switch between behaviors.
Makes your code hard to maintain, not open for extension, and not adhering to SOLID principles.

### With Strategy Pattern:

You follow Open/Closed Principle (open for extension, closed for modification).

You reduce code duplication by reusing strategies.

Your app becomes more scalable and testable.

### 🔹 When to Use Strategy Pattern?

Use it when:

You have multiple ways of doing something (like different sorting, payment, compression, or authentication strategies).

You want to avoid long if-else chains.

You want to make your code flexible and allow behavior to change at runtime.

🔹 Common Examples in Real Projects
Payment processing: CreditCard / UPI / PayPal

Authentication: JWT / OAuth2 / Basic Auth

Sorting algorithms in library APIs

Logging strategies (file vs. console vs. DB)

Serialization strategies (JSON / XML)

### 🔹 Summary

| Feature             | Strategy Pattern                     |
|---------------------|--------------------------------------|
| Type                | Behavioral Pattern                   |
| Goal                | Change algorithm behavior at runtime |
| Benefits            | Cleaner code, more flexibility       |
| Common Alternatives | if-else, switch statements           |

### 🔹Comparison

| Problem Area          | Without Strategy Pattern              | With Strategy Pattern                |
|-----------------------|---------------------------------------|--------------------------------------|
| Code Duplication      | Yes (duplicate `drive()` logic)       | No (shared `DriveStrategy` objects)  |
| Runtime Flexibility   | Not possible                          | Easily possible                      |
| Open/Closed Principle | Violated                              | Followed                             |
| Testability           | Poor (hard to test drive logic alone) | Easy (test strategies independently) |
| Reusability           | Low                                   | High                                 |
| Maintenance           | Hard as app scales                    | Clean and scalable                   |
