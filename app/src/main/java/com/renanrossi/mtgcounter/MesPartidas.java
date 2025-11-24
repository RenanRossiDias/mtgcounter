package com.renanrossi.mtgcounter;


public class MesPartidas {

    private int ano;
    private int mes;
    private int contPartidas;

    public MesPartidas(){
        ano = 0;
        mes = 0;
        contPartidas = 1;
    }

    public int getMes() {
        return mes;
    }

    public void setMes(int mes) {
        this.mes = mes;
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        this.ano = ano;
    }

    public int getContPartidas() {
        return contPartidas;
    }

    public void setContPartidas(int contPartidas) {
        this.contPartidas = contPartidas;
    }

    public int addPartida(){
        return ++contPartidas;
    }
}
