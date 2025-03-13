package org.chris.common.utils;


public class HashUtil {

    public static void main(String[] args) {
        System.out.println(hash("abc"));
        System.out.println(hash("def"));
    }

    public static int hash(String str){
        char[] charArray = str.toCharArray();
        int res = 1;
        for (char c : charArray) {
            res = 31 * res + c;
        }
        return res;
    }

}
