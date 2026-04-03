package com.example.trainscheduleapp;

public class TrainInfo {
    private String col1;
    private String col2;
    private int type;

    public TrainInfo(String col1, String col2, int type) {
        this.col1 = col1;
        this.col2 = col2;
        this.type = type;
    }

    public String getCol1() { return col1; }
    public String getCol2() { return col2; }
    public int getType() { return type; }
}