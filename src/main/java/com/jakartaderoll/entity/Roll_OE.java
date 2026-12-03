package com.jakartaderoll.entity;

public class Roll_OE implements Roll {
    public int roll(){
        int res = new Roll_100().roll();
        if (res <= 5) return res-(new Roll_Sup().roll());
        if (res >= 96) return res+(new Roll_Sup().roll());
        return res;
    }
}