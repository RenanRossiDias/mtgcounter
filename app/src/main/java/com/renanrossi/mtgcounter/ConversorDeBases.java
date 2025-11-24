package com.renanrossi.mtgcounter;



public class ConversorDeBases {


    public static String base10paraBase36(long n){
        return Long.toString(n, 36);
    }

    public static Long base36paraBase10(String n){
        try{
            return Long.parseLong(n, 36);
        }catch(Exception e){
            e.printStackTrace();
            return 0L;
        }
    }

}
