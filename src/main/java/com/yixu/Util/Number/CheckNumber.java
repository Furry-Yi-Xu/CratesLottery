package com.yixu.Util.Number;

public class CheckNumber {

    public static boolean isIntNumber(String input) {
        try {
            Integer.parseInt(input);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }


}
