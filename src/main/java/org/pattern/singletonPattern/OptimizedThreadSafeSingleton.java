package org.pattern.singletonPattern;

public class OptimizedThreadSafeSingleton {

    private static volatile OptimizedThreadSafeSingleton instance;

    private OptimizedThreadSafeSingleton() {
    }

    private static OptimizedThreadSafeSingleton getInstance() {
        if (instance == null) {
            synchronized (OptimizedThreadSafeSingleton.class) {
                instance = new OptimizedThreadSafeSingleton();
            }
        }
        return instance;
    }

    protected Object readResolve() {
        return getInstance();
    }

}
