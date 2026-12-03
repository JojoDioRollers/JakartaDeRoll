package com.jakartaderoll.entity;

public class Roll_Sup implements Roll {
    public int roll(){
        int res = new Roll_100().roll();
        return res > 95 ? res+(new Roll_Sup().roll()) : res;
    }
}
