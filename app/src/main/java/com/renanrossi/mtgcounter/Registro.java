package com.renanrossi.mtgcounter;


public class Registro {

    private int rodada = 0;
    private int danoSofrido = 0;
    private int venenoSofrido = 0;
    private int vida = 0;

    private int vidaVeneno = 0;
    private boolean danoÉVeneno = false;


    public int getRodada() {
        return rodada;
    }

    public void setRodada(int rodada) {
        this.rodada = rodada;
    }

    public void setDanoSofrido(int danoSofrido) {
        this.danoSofrido = danoSofrido;
    }

    public int getDanoSofrido() {
        return danoSofrido;
    }

    public void setVida(int dano, int vida) {
        this.danoSofrido = dano;
        this.vida = vida;
    }

    public int getVenenoSofrido() {
        return venenoSofrido;
    }

    public void setVenenoSofrido(int venenoSofrido) {
        this.venenoSofrido = venenoSofrido;
    }

    public int getVida() {
        return vida;
    }

    public void setVeneno(int dano, int veneno) {
        this.danoSofrido = dano;
        vidaVeneno = veneno;
        vida = veneno;
        venenoSofrido = dano;
        danoÉVeneno = true;
    }

    public int getVidaVeneno() {
        return vidaVeneno;
    }

    public void setVidaVeneno(int vidaVeneno) {
        this.vidaVeneno = vidaVeneno;
    }

    public void setDanoÉVeneno(boolean contV) {
        this.danoÉVeneno = contV;
    }

    public boolean getDanoÉVeneno() {
        return danoÉVeneno;
    }

    public boolean éVazio(){
       if( danoSofrido != 0 || venenoSofrido != 0)
           return false;
        else
           return true;
    }

    public void resetarRegistro(){
        danoSofrido = 0;
        venenoSofrido = 0;
    }
}
