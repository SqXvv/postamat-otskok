package com.otskok.cellmanager;

public class Cell {
    private int id;
    private boolean isOpen;
    private boolean isOccupied;
    private String lastOpened;
    private String orderId;
    private String totalAmount;

    public Cell(int id, boolean isOpen) {
        this.id = id;
        this.isOpen = isOpen;
        this.isOccupied = !isOpen;
        this.lastOpened = "Неизвестно";
        this.orderId = "Нет данных";
        this.totalAmount = "Нет данных";
    }

    public int getId() {
        return id;
    }

    public boolean isOpen() {
        return isOpen;
    }

    public void setOpen(boolean open) {
        isOpen = open;
        this.isOccupied = !open;
    }

    public boolean isOccupied() {
        return isOccupied;
    }

    public String getLastOpened() {
        return lastOpened;
    }

    public void setLastOpened(String lastOpened) {
        this.lastOpened = lastOpened;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(String totalAmount) {
        this.totalAmount = totalAmount;
    }
}
