package com.renanrossi.mtgcounter;


public class DanoContador {

    private int rodada;
    private boolean danoTipoVeneno;
    private int danoDigitado;
    private int vidaTotal;
    private int vidaGanhaTotal;
    private int venenoDigitado;
    private int jogadorCausador;

    public DanoContador (){
        danoDigitado = 0;
        vidaTotal = 0;
        venenoDigitado = 0;
    }

    public boolean isDanoTipoVeneno() {
        return danoTipoVeneno;
    }

    public void setDanoTipoVeneno(boolean danoTipoVeneno) {
        this.danoTipoVeneno = danoTipoVeneno;
    }

    public int getRodada() {
        return rodada;
    }

    public void setRodada(int rodada) {
        this.rodada = rodada;
    }

    public int getDanoDigitado() {
        return danoDigitado;
    }

    public void setDanoDigitado(int danoDigitado) {
        this.danoDigitado = danoDigitado;
    }

    public int getVidaTotal() {
        return vidaTotal;
    }

    public void setVidaTotal(int vidaTotal) {
        this.vidaTotal = vidaTotal;
    }

    public void setJogadorCausador(int jogadorCausador) {
        this.jogadorCausador = jogadorCausador;
    }

    public int getJogadorCausador() {
        return jogadorCausador;
    }

    public void addVidaGanha (int vidaGanha){
        vidaGanhaTotal += vidaGanha;
    }

    public int getVidaGanhaTotal() {
        return vidaGanhaTotal;
    }

    public void setVidaGanhaTotal(int vidaGanhaTotal) {
        this.vidaGanhaTotal = vidaGanhaTotal;
    }

    public void addVeneno(int venenoDigitado){
        this.venenoDigitado += venenoDigitado;
    }

    public void addDano(int danoDigitado){
        this.danoDigitado += danoDigitado;
    }

    public int getVenenoDigitado() {
        return venenoDigitado;
    }

    public void setVenenoDigitado(int venenoDigitado) {
        this.venenoDigitado = venenoDigitado;
    }
}
