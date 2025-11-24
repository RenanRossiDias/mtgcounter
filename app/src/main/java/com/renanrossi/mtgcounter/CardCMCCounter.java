package com.renanrossi.mtgcounter;


import java.util.ArrayList;

public class CardCMCCounter {

    private int quantidade;
    private double valorCMC;
    private int [] typesQtd;

    public CardCMCCounter (double valorCMC){
        typesQtd = new int[ECardTypes.values().length];
        this.valorCMC = valorCMC;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade, ECardTypes cardType) {
        this.quantidade += quantidade;
        this.typesQtd[cardType.getPosition()] += quantidade;
    }

    public int[] getTypesQtd(){
        return this.typesQtd;
    }

    public double getValorCMC() {
        return valorCMC;
    }

    public void setValorCMC(double valorCMC) {
        this.valorCMC = valorCMC;
    }

    public static boolean cmcExisteEmLista(double cmc, ArrayList <CardCMCCounter> cmcLista){
        for(CardCMCCounter cmcItem : cmcLista){
            if(cmcItem.getValorCMC() == cmc){
                return true;
            }
        }
        return false;
    }

    public static CardCMCCounter getCmcDeLista(double cmc, ArrayList <CardCMCCounter> cmcLista){

        for(CardCMCCounter cmcCounter : cmcLista){
            if(cmcCounter.getValorCMC() == cmc){
                return cmcCounter;
            }
        }

        return null;
    }
}
