package org.pattern.observerPattern;

import java.util.ArrayList;
import java.util.List;

public class Product implements Subject{
    private String productName;
    private int stockCount;
    private final List<Observer> observerList = new ArrayList<>();

    public Product(String productName, int stock) {
        this.productName = productName;
        this.stockCount = stock;
    }

    public int getStockCount() {
        return stockCount;
    }

    public void setStockCount(int stock) {
        boolean wasOutOfStock = this.stockCount == 0;
        this.stockCount = stock;

        if(wasOutOfStock && stock>0){
            notifyObservers();
        }
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    @Override
    public void registerObserver(Observer o) {
        observerList.add(o);
    }

    @Override
    public void removeObserver(Observer o) {
        observerList.remove(o);
    }

    @Override
    public void notifyObservers() {
        for(Observer o : observerList){
            o.update(productName);
        }
        observerList.clear();
    }
}
