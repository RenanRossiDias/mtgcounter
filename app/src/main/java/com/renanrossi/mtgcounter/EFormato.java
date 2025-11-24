package com.renanrossi.mtgcounter;


public enum EFormato {
    Modern (R.string.Modern ,0),
    Standard (R.string.Standard, 1),
    Legacy (R.string.Legacy, 2),
    Vintage (R.string.Vintage, 3),
    Frontier (R.string.Frontier, 4),
    Commander (R.string.Commander, 5),
    Pauper (R.string.Pauper, 6),
    Block (R.string.Block, 7);

    private int stringFormatoId;
    private int enumId;


    private EFormato(int stringFormatoId, int enumId){
        this.stringFormatoId = stringFormatoId;
        this.enumId = enumId;
    }


    public static EFormato valueOf(int eFormato){
        return converterIdEmEFormato(eFormato);
    }

    public int getStringFormatoId(){
        return this.stringFormatoId;
    }

    public int getEnumId() {
        return enumId;
    }

    private static EFormato converterIdEmEFormato(int id){
        for(EFormato eFormato : EFormato.values()){
            if(eFormato.getEnumId() == id){
                return eFormato;
            }
        }
        return Modern;
    }

}

