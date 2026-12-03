package com.jakartaderoll.entity;

import java.util.Random;

public class Roll_100 implements Roll {
    private static final Random d100 = new Random();

    public int roll(){
        return d100.nextInt(100) + 1;
    }
}
