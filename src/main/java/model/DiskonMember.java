package model;

public class DiskonMember implements StrategiDiskon {
    @Override
    public int hitungDiskon(int totalBelanja) {
        return totalBelanja * 5 / 100;
    }
}
