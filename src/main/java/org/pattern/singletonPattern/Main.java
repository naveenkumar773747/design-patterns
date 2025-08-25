package org.pattern.singletonPattern;

public class Main {
    public static void main(String[] args) {
        EnumSingleton singleton = EnumSingleton.INSTANCE;
        System.out.println("Singleton Address = " + singleton.hashCode());

        
    }


}
