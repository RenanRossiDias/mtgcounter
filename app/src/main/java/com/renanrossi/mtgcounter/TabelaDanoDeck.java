package com.renanrossi.mtgcounter;


public class TabelaDanoDeck {

    private int turnos;

    private float[] vidaPerdida;
    private float[] vidaGanha;
    private float[] danoAtribuído;
    private float[] venenoAtribuído;

    public TabelaDanoDeck(int turnos){

        this.turnos = turnos;
        vidaPerdida = new float[this.turnos];
        vidaGanha = new float[this.turnos];
        danoAtribuído = new float[this.turnos];
        venenoAtribuído = new float[this.turnos];
    }

    public int getTurnos() {
        return turnos;
    }

    public float[] getVidaPerdida() {
        return vidaPerdida;
    }

    public void setVidaPerdida(float vidaPerdida, int posição) {
        this.vidaPerdida[posição] = vidaPerdida;
    }

    public float[] getVidaGanha() {
        return vidaGanha;
    }

    public void setVidaGanha(float vidaGanha, int posição) {
        this.vidaGanha[posição] = vidaGanha;
    }

    public float[] getDanoAtribuído() {
        return danoAtribuído;
    }

    public void setDanoAtribuído(float danoAtribuído, int posição) {
        this.danoAtribuído[posição] = (-1 * danoAtribuído); //-1 vezes dano atribuído troca o operador, que até este ponto é negativo, e dano atribuído não é negativo.
    }

    public float[] getVenenoAtribuído() {
        return venenoAtribuído;
    }

    public void setVenenoAtribuído(float venenoAtribuído, int posição) {
        this.venenoAtribuído[posição] = venenoAtribuído;
    }





}
