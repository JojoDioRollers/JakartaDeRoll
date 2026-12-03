package com.jakartaderoll.entity;

import java.util.Random;

public class Roll_Dice implements Roll {
    private static final Random dice = new Random();
    private int faces;

    public Roll_Dice(int faces){
        this.faces = faces;
    }

    public int roll(){
        return dice.nextInt(faces)+1;
    }
}
