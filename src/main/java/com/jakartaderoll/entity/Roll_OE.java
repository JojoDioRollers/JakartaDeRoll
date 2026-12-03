package com.jakartaderoll.entity;

public class Roll_OE implements Roll {
    public int roll(){
        int res = new Roll_100().roll();
        return switch(Integer.valueOf(res)){
            case Integer d when d.compareTo(5) <= 0 -> d.intValue()-(new Roll_Sup().roll());
            case Integer d when d.compareTo(96) >= 0 -> d.intValue()+(new Roll_Sup().roll());
            default -> res;
        };
    }
}