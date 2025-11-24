package com.renanrossi.mtgcounter;


import android.content.Context;

public class CompactDeck {

    private String nome;
    private EFormato formato;
    private boolean favorito;
    private int deckId;

    private int qtdMain;
    private int altMain;
    private int qtdSide;
    private int altSide;
    private boolean selecionado;


    public CompactDeck(){}

    public CompactDeck(String nome, EFormato formato){
        this.nome = nome;
        this.formato = formato;
        this.qtdMain = 0;
        this.qtdSide = 0;
        this.altMain = 0;
        this.altSide =0;
    }


    public void setSelecionado(boolean selecionado) {
        this.selecionado = selecionado;
    }

    public boolean isSelecionado() {
        return selecionado;
    }

    public void setFavorito(boolean favorito) {
        this.favorito = favorito;
    }

    public boolean isFavorito() {
        return favorito;
    }

    public int getId() {
        return deckId;
    }

    public int getAltMain() {
        return altMain;
    }

    public int getAltSide() {
        return altSide;
    }

    public void setAltMain(int altMain) {
        this.altMain = altMain;
    }

    public void setAltSide(int altSide) {
        this.altSide = altSide;
    }

    public void setDeckId(int deckId) {
        this.deckId = deckId;
    }

    public int getQtdMain() {
        return qtdMain;
    }

    public int getQtdSide() {
        return qtdSide;
    }

    public void setQtdMain(int qtdMain) {
        this.qtdMain = qtdMain;
    }

    public void setQtdSide(int qtdSide) {
        this.qtdSide = qtdSide;
    }

    public EFormato getFormato() {
        return formato;
    }

    public String getNome() {
        return nome;
    }

    public void setFormato(EFormato formato) {
        this.formato = formato;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void addAltSide(){
        altSide ++;
    }

    public void rmvAltSide(){
        if(altSide > 0)
            altSide--;
    }

    public void addAltMain(){
        altMain++;
    }

    public void rmvAltMain(){
        if(altMain > 0)
            altMain--;
    }

    public String toString(Context context){
        return String.format(context.getResources().getString(R.string.NomeDeckFormatoDeck),this.nome, context.getResources().getString(this.formato.getStringFormatoId())) ;
    }
}

