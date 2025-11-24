package com.renanrossi.mtgcounter;


public class AtaqueContador {

    private int rodada;
    private int ataqueTotal;
    private int ataqueVenenoTotal;


    public AtaqueContador(){
        ataqueTotal = 0;
        ataqueVenenoTotal = 0;
    }

    public int getRodada() {
        return rodada;
    }

    public void setRodada(int rodada) {
        this.rodada = rodada;
    }

    public void addAtaqueTotal(int ataqueTotal){
        this.ataqueTotal += ataqueTotal;
    }

    public void addAtaqueVenenoTotal (int ataqueVenenoTotal){
        this.ataqueVenenoTotal += ataqueVenenoTotal;
    }



    public int getAtaqueTotal() {
        return ataqueTotal;
    }

    public int getAtaqueVenenoTotal() {
        return ataqueVenenoTotal;
    }


    public void setAtaqueTotal(int ataqueTotal) {
        this.ataqueTotal = ataqueTotal;
    }

    public void setAtaqueVenenoTotal(int ataqueVenenoTotal) {
        this.ataqueVenenoTotal = ataqueVenenoTotal;
    }


}
