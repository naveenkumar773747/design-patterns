package org.design.LRUcache;

public class Main {
    public static void main(String[] args) {
        LRUCacheMap<Integer, Integer> lruCacheMap = new LRUCacheMap<>();

        for (int i = 0; i < 100; i++) {
            lruCacheMap.put(i, i * i);
        }

        System.out.println(STR."Size = \{lruCacheMap.size()}");

        System.out.println(lruCacheMap.get(99));

        lruCacheMap.put(100, 100 * 100);

        System.out.println(STR."Zero square = \{lruCacheMap.get(0)}");

        lruCacheMap.get(1);
        lruCacheMap.get(2);

        lruCacheMap.put(101, 101 * 101);

        System.out.println(STR."Size = \{lruCacheMap.size()}");

        lruCacheMap.put(102, 102 * 102);

        System.out.println(STR."Size = \{lruCacheMap.size()}");

        System.out.println(STR."One square = \{lruCacheMap.get(1)}"); // recently accessed should not be removed
        System.out.println(STR."Two square = \{lruCacheMap.get(2)}");
        System.out.println(STR."Three square = \{lruCacheMap.get(3)}"); // least accessed

    }
}
