package com.renanrossi.mtgcounter;

public class Turno {

    private int turnoNumero;

    private float MédiaVidaAdquirida;
    private float MédiaVidaPerdida;
    private float MédiaDanoCausado;
    private float MédiaVenenoCausado;

    public Turno (){}


    public Turno (int turnoNumero, float médiaDanoCausado, float médiaVenenoCausado, float médiaVidaAdquirida, float médiaVidaPerdida){
        setTurnoNumero(turnoNumero + 1);
        setMédiaDanoCausado(médiaDanoCausado);
        setMédiaVenenoCausado(médiaVenenoCausado);
        setMédiaVidaPerdida(médiaVidaPerdida);
        setMédiaVidaAdquirida(médiaVidaAdquirida);
    }

    public float getMédiaVenenoCausado() {
        return MédiaVenenoCausado;
    }

    public void setMédiaVenenoCausado(float médiaVenenoCausado) {
        MédiaVenenoCausado = médiaVenenoCausado;
    }

    public int getTurnoNumero() {
        return turnoNumero;
    }

    public void setTurnoNumero(int turnoNumero) {
        this.turnoNumero = turnoNumero;
    }

    public float getMédiaVidaAdquirida() {
        return MédiaVidaAdquirida;
    }

    public void setMédiaVidaAdquirida(float médiaVidaAdquirida) {
        MédiaVidaAdquirida = médiaVidaAdquirida;
    }

    public float getMédiaVidaPerdida() {
        return MédiaVidaPerdida;
    }

    public void setMédiaVidaPerdida(float médiaVidaPerdida) {
        MédiaVidaPerdida = médiaVidaPerdida;
    }

    public float getMédiaDanoCausado() {
        return MédiaDanoCausado;
    }

    public void setMédiaDanoCausado(float médiaDanoCausado) {
        MédiaDanoCausado = médiaDanoCausado;
    }

}
