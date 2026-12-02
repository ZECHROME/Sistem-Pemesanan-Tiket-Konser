package model;

public class DiskonMember implements Diskon {

    @Override
    public int hitungDiskon(int total) {
        return total * 5 / 100;   // diskon 5%
    }
}
