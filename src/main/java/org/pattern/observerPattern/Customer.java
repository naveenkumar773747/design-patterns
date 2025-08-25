package org.pattern.observerPattern;

public class Customer implements Observer {

    private String name;
    private String email;

    public Customer(String name, String email) {
        this.email = email;
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public void update(String message) {
        System.out.println(STR."Hi \{name}");
        System.out.println(STR."\{message} stock is available now!!!");
        System.out.println(STR."Email sent successfully to \{email}");
    }
}
