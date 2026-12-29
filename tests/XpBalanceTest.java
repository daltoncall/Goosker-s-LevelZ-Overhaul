package com.goosker.levelzoverhaul;

public class XpBalanceTest {
    public static void main(String[] args) {
        int checks = 0;
        for (int amount = 0; amount <= 1000; amount++) {
            int mining = 0, combat = 0;
            for (int roll = 0; roll < 4; roll++) {
                mining += XpBalance.scale(amount, 1, roll);
                combat += XpBalance.scale(amount, 5, roll);
            }
            if (mining != amount || combat != amount * 5) throw new AssertionError("XP rounding bias: " + amount);
            checks += 2;
        }
        if (XpBalance.scale(Integer.MAX_VALUE, 5, 0) != Integer.MAX_VALUE) throw new AssertionError("overflow");
        if (XpBalance.mining(20) != 5 || XpBalance.combat(20) != 25) throw new AssertionError("exact award");
        System.out.println((checks+3) + " XP arithmetic checks passed");
    }
}
