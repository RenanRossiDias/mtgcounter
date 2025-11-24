package com.renanrossi.mtgcounter;

import android.content.Context;

public class Contador {

    private String nome;
    private String deck;
    private int vida;
    private int veneno;
    private int turno;
    private long tempo;
    private boolean tokenTurno = false;
    private boolean tokenPrimeiroJogadorDaPartida = false;
    private int idJogador;


    //CONSTRUTOR PADRÃO
    public Contador (){
    }

    //CONSTRUTOR CHAMADO PARA RESETAR TOTALMENTE TUDO
    public Contador(Context context, int idJogador) {
        nome = String.format(context.getResources().getString(R.string.Jogador_num), idJogador );
        vida = 20;
        veneno = 0;
        turno = 0;
        tempo = 0;
        tokenTurno = false;
        tokenPrimeiroJogadorDaPartida = false;
        idJogador = -1;
    }

    //CONSTRUTOR CHAMADO PARA RESTAURAR INFORMAÇÕES DA DATABASE PARA UM NOVO CONTADOR
    public Contador(String nome, String deck, int vida, int veneno, int turno, long tempo, int tokenTurno, int tokenPrimeiroJogadorDaPartida) {

        this.nome = nome;
        this.deck = deck;
        this.vida = vida;
        this.veneno = veneno;
        this.turno = turno;
        this.tempo = tempo;
        this.tokenTurno = setTokenTurnoInt(tokenTurno);
        this.tokenPrimeiroJogadorDaPartida = fromIntSetTokenPrimeiroJogadorDaPartida(tokenPrimeiroJogadorDaPartida);

        this.idJogador = tokenPrimeiroJogadorDaPartida;
    }

    public int getTokenTurnoInt() {
        if (tokenTurno)
            return 1;
        else
            return 0;
    }

    public boolean setTokenTurnoInt(int tokenTurno) {
        if (tokenTurno > 0) {
            this.tokenTurno = true;
            return true;
        } else {
            this.tokenTurno = false;
            return false;
        }
    }

    public boolean getTokenTurno() {
        return tokenTurno;
    }

    public void setTokenTurno(boolean tokenTurno) {
        this.tokenTurno = tokenTurno;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setTokenPrimeiroJogadorDaPartida(boolean token){
        tokenPrimeiroJogadorDaPartida = token;
    }

    public boolean fromIntSetTokenPrimeiroJogadorDaPartida(int token){
        return (token >= 0);
    }

    public boolean getTokenPrimeiroJogadorDaPartida(){
        return tokenPrimeiroJogadorDaPartida;
    }

    public void setIdJogador(int idJogador){
        this.idJogador = idJogador;
    }

    public int getIdJogador (){
        return idJogador;
    }

    public long getTempo() {
        return tempo;
    }

    public void setTempo(long tempo) {
        this.tempo = tempo;
    }

    public int getVida() {
        return vida;
    }

    public void setVida(int vida) {
        this.vida += vida;
    }

    public int getVeneno() {
        return veneno;
    }

    public void setVeneno(int veneno) {
        if (veneno + this.veneno < 0)
            this.veneno = -1 * veneno;
        this.veneno += veneno;
    }

    public int getTurno() {
        return turno;
    }

    public void setTurno(int turno) {

        this.turno += turno;
    }

    public String getNomeDeck() {
        return deck;
    }

    public void setNomeDeck(String deck) {
        this.deck = deck;
    }

}
