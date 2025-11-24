package com.renanrossi.mtgcounter;


import android.content.Context;

public enum EMeses {


    JANEIRO(1, R.string.Janeiro),
    FEVEREIRO(2, R.string.Fevereiro),
    MARCO(3, R.string.Março),
    ABRIL(4, R.string.Abril),
    MAIO(5, R.string.Maio),
    JUNHO(6, R.string.Junho),
    JULHO(7, R.string.Julho),
    AGOSTO(8, R.string.Agosto),
    SETEMBRO(9, R.string.Setembro),
    OUTUBRO(10, R.string.Outubro),
    NOVEMBRO(11, R.string.Novembro),
    DEZEMBRO(12, R.string.Dezembro);



    int mesRef;
    int mesExtensoId;


    private EMeses(int mesRef, int mesExtenso){
        this.mesRef = mesRef;
        this.mesExtensoId = mesExtenso;
    }


    public static String getMesExtensoFromInt(int mesRef, Context context){
        for(EMeses mes : EMeses.values()){
            if(mes.getMesRef() == mesRef) {
                return context.getResources().getString(mes.getMesExtensoId());
            }
        }

        return context.getResources().getString(R.string.ValorNaoEncontrado);
    }
    public int getMesExtensoId() {
        return mesExtensoId;
    }

    public int getMesRef() {
        return mesRef;
    }



}




