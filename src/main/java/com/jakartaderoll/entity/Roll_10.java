package com.jakartaderoll.entity;

import java.util.Random;

public class Roll_10 implements Roll {
    private static final Random d10 = new Random();

    public int roll(){
        return d10.nextInt(10) + 1;
    }
}
