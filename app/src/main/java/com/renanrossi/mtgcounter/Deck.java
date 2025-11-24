package com.renanrossi.mtgcounter;


import android.content.Context;

import java.io.Serializable;

public class Deck extends CompactDeck implements Serializable{

    private final static int CORES_CONSIDERADAS = 5;
    private int resultadoPartida = 0;
    private int partidaRegistradaPor;

    private char[] cores = new char[CORES_CONSIDERADAS];

    private int colorAssault[];

    private String imagem;

    private String nomeAdversario;
    private String formatoAdversario;

    private String dataCriaçãoDeck;

    private int partidasJogadas = 0;
    private int partidasGanhas = 0;
    private int partidasEmpatadas = 0;

    private int quantidadeCartas;
    private int quantidadeCartasSide;
    private double valorCartas;

    private float[] vidaPerdida;
    private float[] vidaGanha;
    private float[] danoAtribuído;
    private float[] venenoAtribuído;
    private float[] venenoSofrido;
    private String serialRegistrosPartida;

    private int vitoriasTipoComboConcede;
    private int vitoriasTipoLifeLoss;
    private int vitoriasTipoPoisonCounter;

    private long mediaTempoTurno;
    private int mediaTurnos;
    private int mediaTurnoVitoria;
    private int mediaTurnoDerrota;

    private String idPartida;
    private String dataHoraPartida;


    //Construtor padrão
    public Deck() {
    }

    //Construtor para simples exibição
    public Deck(String nome, EFormato formato, char[] cores, String dataCriaçãoDeck) {

        super.setNome(nome);
        super.setFormato(formato);
        this.cores = cores;
        this.dataCriaçãoDeck = dataCriaçãoDeck;
    }

    //Construtor para uso em FragContador
    public Deck(int id, String nome, EFormato formato, char[] cores, int partidasJogadas) {
        super.setDeckId(id);
        super.setNome(nome);
        super.setFormato(formato);
        this.cores = cores;
        this.partidasJogadas = partidasJogadas;
    }

    //Construtor para uso em TELADECKS
    public Deck(int id, boolean deckFavorito, String nome, EFormato formato, char[] cores, int quantidadeCartas, double valorCartas, String imagem, int partidasGanhas, int partidasJogadas, String dataCriaçãoDeck) {
        super.setDeckId(id);
        super.setFavorito(deckFavorito);
        super.setNome(nome);
        this.quantidadeCartas = quantidadeCartas;
        this.valorCartas = valorCartas;
        this.imagem = imagem;
        super.setFormato(formato);
        this.cores = cores;
        this.partidasJogadas = partidasJogadas;
        this.partidasGanhas = partidasGanhas;
        this.dataCriaçãoDeck = dataCriaçãoDeck;
    }

    //Construtor para visualização detalhada
    public Deck(int id,
                boolean deckFavorito,
                String nome,
                EFormato formato,
                char[] cores,
                int quantidadeCartas,
                int quantidadeCartasSide,
                double valorCartas,
                String imagem,
                int partidasJogadas,
                int partidasGanhas,
                String dataCriaçãoDeck
    ) {

        super.setDeckId(id);
        super.setFavorito(deckFavorito);
        super.setNome(nome);
        super.setFormato(formato);
        this.cores = cores;
        this.quantidadeCartas = quantidadeCartas;
        this.quantidadeCartasSide = quantidadeCartasSide;
        this.valorCartas = valorCartas;
        this.imagem = imagem;
        this.partidasJogadas = partidasJogadas;
        this.partidasGanhas = partidasGanhas;
        this.dataCriaçãoDeck = dataCriaçãoDeck;
    }

    public void setTabelaDano(float[] vidaPerdida, float[] vidaGanha, float[] danoAtribuído, float[] venenoAtribuído){
        this.vidaPerdida = vidaPerdida;
        this.vidaGanha = vidaGanha;
        this.danoAtribuído = danoAtribuído;
        this.venenoAtribuído = venenoAtribuído;
    }

    public Deck getDeck(){
        return this;
    }

    public String getNome() {
        return super.getNome();
    }

    public void setNome(String nome) {
        super.setNome(nome);
    }

    public int getPartidaRegistradaPor() {
        return partidaRegistradaPor;
    }

    public void setPartidaRegistradaPor(int partidaRegistradaPor) {
        this.partidaRegistradaPor = partidaRegistradaPor;
    }

    public void setValorCartas (double valorCartas){
        this.valorCartas = valorCartas;
    }

    public double getValorCartas (){
        return this.valorCartas;
    }

    public char[] getCores() {
        return cores;
    }

    public int getQtdCores() {
        return cores.length;
    }

    public void setCores(char[] cores) {
        this.cores = cores;
    }

    public EFormato getFormato() {
        return super.getFormato();
    }

    public void setFormato(EFormato formato) {
        super.setFormato(formato);
    }


    public int getPartidasJogadas() {
        return partidasJogadas;
    }

    public void setPartidasJogadas(int partidasJogadas) {
        this.partidasJogadas = partidasJogadas;
    }

    public int getPartidasGanhas() {

        return partidasGanhas;
    }

    public void setQuantidadeCartas(int quantidadeCartas){
        this.quantidadeCartas = quantidadeCartas;
    }

    public int getQuantidadeCartas (){
        return this.quantidadeCartas;
    }

    public void setPartidasGanhas(int partidasGanhas) {
        this.partidasGanhas = partidasGanhas;
    }

    public long getMediaTempoTurno() {
        return mediaTempoTurno;
    }

    public void setMediaTempoTurno(long mediaTempoTurno) {
        this.mediaTempoTurno = mediaTempoTurno;
    }

    public int getMediaTurnos() {
        return mediaTurnos;
    }

    public void setMediaTurnos(int mediaTurnos) {
        this.mediaTurnos = mediaTurnos;
    }

    public boolean isDeckFavorito() {
        return super.isFavorito();
    }

    public void setDeckFavorito(boolean deckFavorito) {
        super.setFavorito(deckFavorito);
    }

    public float[] getVidaPerdida() {
        return vidaPerdida;
    }

    public String getImagem() {
        return imagem;
    }

    public void setImagem(String imagem) {
        this.imagem = imagem;
    }

    public void setVidaPerdida(float[] vidaPerdida) {
        this.vidaPerdida = vidaPerdida;
    }

    public float[] getVidaGanha() {
        return vidaGanha;
    }

    public void setVidaGanha(float[] vidaGanha) {
        this.vidaGanha = vidaGanha;
    }

    public float[] getDanoAtribuído() {
        return danoAtribuído;
    }

    public void setDanoAtribuído(float[] danoAtribuído) {
        this.danoAtribuído = danoAtribuído;
    }

    public int getId() {
        return super.getId();
    }

    public void setId(int id) {
        super.setDeckId(id);
    }

    public int getPartidasEmpatadas() {
        return partidasEmpatadas;
    }

    public void setPartidasEmpatadas(int partidasEmpatadas) {
        this.partidasEmpatadas = partidasEmpatadas;
    }

    public String getDataCriaçãoDeck() {
        return dataCriaçãoDeck;
    }

    public void setDataCriaçãoDeck(String dataCriaçãoDeck) {
        this.dataCriaçãoDeck = dataCriaçãoDeck;
    }

    public float[] getVenenoAtribuído() {
        return venenoAtribuído;
    }

    public void setVenenoAtribuído(float[] venenoAtribuído) {
        this.venenoAtribuído = venenoAtribuído;
    }


    public int getVitoriasTipoComboConcede() {
        return vitoriasTipoComboConcede;
    }

    public void setVitoriasTipoComboConcede(int vitoriasTipoComboConcede) {
        this.vitoriasTipoComboConcede = vitoriasTipoComboConcede;
    }

    public int getVitoriasTipoLifeLoss() {
        return vitoriasTipoLifeLoss;
    }

    public void setVitoriasTipoLifeLoss(int vitoriasTipoLifeLoss) {
        this.vitoriasTipoLifeLoss = vitoriasTipoLifeLoss;
    }

    public int getVitoriasTipoPoisonCounter() {
        return vitoriasTipoPoisonCounter;
    }

    public void setVitoriasTipoPoisonCounter(int vitoriasTipoPoisonCounter) {
        this.vitoriasTipoPoisonCounter = vitoriasTipoPoisonCounter;
    }

    public int getMediaTurnoVitoria() {
        return mediaTurnoVitoria;
    }

    public void setMediaTurnoVitoria(int mediaTurnoVitoria) {
        this.mediaTurnoVitoria = mediaTurnoVitoria;
    }

    public int getMediaTurnoDerrota() {
        return mediaTurnoDerrota;
    }

    public void setMediaTurnoDerrota(int mediaTurnoDerrota) {
        this.mediaTurnoDerrota = mediaTurnoDerrota;
    }

    public float[] getVenenoSofrido() {
        return venenoSofrido;
    }

    public void setVenenoSofrido(float[] venenoSofrido) {
        this.venenoSofrido = venenoSofrido;
    }

    public String toString() {
        return super.getNome();
    }

    public int getResultadoPartida() {
        return resultadoPartida;
    }

    public void setResultadoPartida(int resultadoPartida) {
        this.resultadoPartida = resultadoPartida;
    }

    public String getIdPartida() {
        return idPartida;
    }

    public void setIdPartida(String idPartida) {
        this.idPartida = idPartida;
    }

    public String getDataHoraPartida() {
        return dataHoraPartida;
    }

    public void setDataHoraPartida(String dataHoraPartida) {
        this.dataHoraPartida = dataHoraPartida;
    }

    public String getNomeAdversario() {
        return nomeAdversario;
    }

    public void setNomeAdversario(String nomeAdversario) {
        this.nomeAdversario = nomeAdversario;
    }

    public String getFormatoAdversario() {
        return formatoAdversario;
    }

    public void setFormatoAdversario(String formatoAdversario) {
        this.formatoAdversario = formatoAdversario;
    }

    public void setSelecionado(boolean selecionado){
      super.setSelecionado(selecionado);
    }

    public boolean isSelecionado(){
        return super.isSelecionado();
    }


    public String getSerialRegistrosPartida() {
        return serialRegistrosPartida;
    }

    public void setSerialRegistrosPartida(String serialRegistrosPartida) {
        this.serialRegistrosPartida = serialRegistrosPartida;
    }

    public int getQuantidadeCartasSide() {
        return quantidadeCartasSide;
    }

    public void setQuantidadeCartasSide(int quantidadeCartasSide) {
        this.quantidadeCartasSide = quantidadeCartasSide;
    }

    public void setColorAssault(int[] colorAssault) {
        this.colorAssault = colorAssault;
    }

    public int[] getColorAssault() {
        return colorAssault;
    }

    public String toString(Context context){
        return String.format(context.getResources().getString(R.string.NomeDeckFormatoDeck),super.getNome(), context.getResources().getString(super.getFormato().getStringFormatoId())) ;
    }
}

