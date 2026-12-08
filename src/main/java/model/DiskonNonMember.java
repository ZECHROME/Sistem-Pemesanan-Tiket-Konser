package model;

public class DiskonNonMember implements StrategiDiskon {
    @Override
    public int hitungDiskon(int totalBelanja) {
        return 0;
    }
}
