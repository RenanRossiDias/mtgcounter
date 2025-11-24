package com.renanrossi.mtgcounter;


import android.util.Log;

import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

public class Partida {

    private int versaoDB;
    private int origemPartida;
    private String dataHora;
    private String cores;
    private String coresAdversarias;
    private int numJogador;
    private EFormato formato;
    private int contAdversarios;
    private int rodadas;
    private int tempoDecorrido;
    private int resultado;
    private AtaqueContador listaAtaque[];
    private DanoContador listaDano[];
    private String serialRegistros;
    private String token;
    private String nomeDeck;

    private String idPartida;
    private boolean selecionada;

    private int dia;
    private int mes;
    private int ano;
    private int hora;
    private int minuto;

    private String TAG = "Partida";

    public Partida(){

    }

    public Partida (String serialRegistros){

        this.serialRegistros = serialRegistros;
        deSerializar();

    }

    public Partida(int origemPartida,
                   String nomeDeck,
                   String cores,
                   EFormato formato,
                   int numJogador,
                   String dataHora,
                   int contAdversarios,
                   String coresAdversarias,
                   int rodadas,
                   int tempoDecorrido,
                   int resultado,
                   DanoContador listaDano[],
                   AtaqueContador listaAtaque[]
    ){
        this.dataHora = dataHora;
        this.origemPartida = origemPartida;
        this.numJogador = numJogador;
        this.nomeDeck = nomeDeck;
        this.formato = formato;
        this.contAdversarios = contAdversarios;
        this.coresAdversarias = coresAdversarias;
        this.rodadas = rodadas;
        this.tempoDecorrido = tempoDecorrido;
        this.resultado = resultado;
        this.listaDano = listaDano;
        this.listaAtaque = listaAtaque;
        this.cores = cores;

        preencherCamposData();

        serializar();
    }

    private void deSerializar(){

        StringTokenizer stringTokenizer = new StringTokenizer(serialRegistros, ControleConstantes.CHAR_SEPARADOR_PARTIDA_SERIAL);

        this.versaoDB = Integer.valueOf(stringTokenizer.nextToken());       //1
        this.nomeDeck = stringTokenizer.nextToken();                        //Auras
        this.cores = stringTokenizer.nextToken();
        this.formato = EFormato.valueOf(ConversorDeBases.base36paraBase10(stringTokenizer.nextToken()).intValue());
        this.rodadas = ConversorDeBases.base36paraBase10(stringTokenizer.nextToken()).intValue();      //4


        String stringNumJogador = stringTokenizer.nextToken();
        this.numJogador = ConversorDeBases.base36paraBase10(stringNumJogador).intValue() ;   //3

        String stringDataId = stringTokenizer.nextToken();
        this.dataHora = String.valueOf(ConversorDeBases.base36paraBase10(stringDataId));                    //2017/11/19/20/09

        this.contAdversarios = ConversorDeBases.base36paraBase10(stringTokenizer.nextToken()).intValue(); //1
        this.coresAdversarias = String.valueOf(ConversorDeBases.base36paraBase10(stringTokenizer.nextToken()).intValue());                //53
        this.tempoDecorrido = ConversorDeBases.base36paraBase10(stringTokenizer.nextToken()).intValue();  //24
        this.resultado = Integer.valueOf(stringTokenizer.nextToken());      //3

        this.idPartida = stringNumJogador + stringDataId;

        listaAtaque = new AtaqueContador[rodadas];
        listaDano = new DanoContador[rodadas];

        for(int i = 0 ; i < rodadas ; i++){
            listaAtaque[i] = new AtaqueContador();              //Instanciar novo AtaqueContador
            listaAtaque[i].setRodada(i + 1);                    //Set da rodada
            listaDano[i] = new DanoContador();                  //Instanciar novo DanoContador
            listaDano[i].setRodada(i + 1);                      //Set da rodada
        }

        //6;r2;-3;0;3;r2;-2;0;6;r4;
        for(int i = 0 ; i < rodadas ; i ++){
                //1. i = 0
                //2. i = 1

            for(int j = 1; j <= 5 ;){
                //1. i = 0
                //1. j = 1

                //1. i = 0
                //2. j = 4

                //1. i = 0
                //3. j = 5

                String tokenizedString = stringTokenizer.nextToken();
                //1. tokenizedString = r3
                //2. tokenizedString = -4
                //3. tokenizedString = 0

                if(tokenizedString.charAt(0) == ControleConstantes.CHAR_INDICADOR_DE_REPETICAO_STRING_PARTIDA){

                    int repeatCount = Character.getNumericValue(tokenizedString.charAt(1));
                    int totalCount = j + repeatCount;

                //1. repeatCount = 3 totalCount = 4

                    for(int k = j; k < totalCount; k++){
                        //1. i = 0
                        //1. j = 1
                        //1. k = 1 //2. k = 2 //3. k = 3
                        seletorTokensPartida(k, i, ControleConstantes.INTEIRO_AGRUPADO_EM_STRING_PARTIDA);
                    }

                    j = totalCount;
                    //1. j = 4

                }else{
                    seletorTokensPartida(j, i , ConversorDeBases.base36paraBase10(tokenizedString).intValue());
                    j++;
                    //2. j = 5
                    //3. j = 6
                }

            }
        }

  preencherCamposData();

    }

    private void serializar(){

        serialRegistros = "";
        token = ControleConstantes.CHAR_SEPARADOR_PARTIDA_SERIAL;
        String data = ConversorDeBases.base10paraBase36(Long.parseLong(dataHora));
        String stringNumJogador = ConversorDeBases.base10paraBase36(numJogador);
        idPartida = stringNumJogador + data;
        //NOME_DECK;            ID_PARTIDA;     RODADA; DATA_HORA;              CONT_ADVERSARIOS;   CORES_ADVERSARIAS;   TEMPO_DECORRIDO;   RESULTADO;   (ATK;  ATK_VEN;    ATK_VIDA;   DANO;   DANO_VEN;)
        //1;12ef6ec3254;Auras (Modern);5;2017/11/17/01/32;1;125;16730;1;6;0;0;-5;0;0;0;0;0;0;2;0;0;-2;0;2;0;0;-2;0;2;0;0;-2;0;
        putToken(String.valueOf(ControleConstantes.V_DB_DECKS));
        putToken(nomeDeck);
        putToken(ConversorDeBases.base10paraBase36(Integer.parseInt(cores)));
        putToken(ConversorDeBases.base10paraBase36(formato.getEnumId()));
        putToken(ConversorDeBases.base10paraBase36(rodadas));
        putToken(stringNumJogador);
        putToken(data);
        putToken(ConversorDeBases.base10paraBase36(contAdversarios));
        putToken(ConversorDeBases.base10paraBase36(Integer.parseInt(coresAdversarias)));
        putToken(ConversorDeBases.base10paraBase36(tempoDecorrido));
        putToken(String.valueOf(resultado));

        //(ATK;ATK_VEN;ATK_VIDA;DANO;DANO_VEN;)
        /*
        for(int i = 0 ; i < rodadas ; i++){
            listaAtaque[i] = new AtaqueContador();              //Instanciar novo AtaqueContador
            listaAtaque[i].setRodada(i + 1);                    //Set da rodada
            listaDano[i] = new DanoContador();                  //Instanciar novo DanoContador
            listaDano[i].setRodada(i + 1);                      //Set da rodada
        }
*/
        for(int i = 0; i < rodadas ; i++){

            int contRepetidos;
            List<Integer> listaRegistrosDaRodada = new ArrayList<>();

            int ataqueTotal = -1 * listaAtaque[i].getAtaqueTotal();
            int ataqueVenenoTotal = listaAtaque[i].getAtaqueVenenoTotal();
            int vidaGanhaTotal = listaDano[i].getVidaGanhaTotal();
            int danoDigitado = listaDano[i].getDanoDigitado();
            int venenoDigitado = listaDano[i].getVenenoDigitado();

            listaRegistrosDaRodada.add(ataqueTotal);
            listaRegistrosDaRodada.add(ataqueVenenoTotal);
            listaRegistrosDaRodada.add(vidaGanhaTotal);
            listaRegistrosDaRodada.add(danoDigitado);
            listaRegistrosDaRodada.add(venenoDigitado);


            for(int j = 0; j < listaRegistrosDaRodada.size();){
                contRepetidos = 0;
                //j=0, contRepetidos = 0
                //j=1, contRepetidos = 0

                    for(int k = j ; k < listaRegistrosDaRodada.size() && listaRegistrosDaRodada.get(k) == ControleConstantes.INTEIRO_AGRUPADO_EM_STRING_PARTIDA; k++){
                        contRepetidos ++;
                        //j=1 k=1 contRepetidos=0+1 -> contRepetidos = 1
                        //j=1 k=2 contRepetidos=1+1 -> contRepetidos = 2
                    }

                    if(contRepetidos >= ControleConstantes.QTD_MINIMA_PARA_AGRUPAR_INTEIROS_STRING_PARTIDA){
                        putToken(String.valueOf(ControleConstantes.CHAR_INDICADOR_DE_REPETICAO_STRING_PARTIDA) + String.valueOf(contRepetidos));
                        j += contRepetidos;
                        //j=1+2 -> j=3

                    }else{
                        putToken(ConversorDeBases.base10paraBase36(listaRegistrosDaRodada.get(j)));
                        j++;
                        //j = 0 + 1 -> j=1
                    }
            }




/*
            ultimoToken = putToken(String.valueOf(ataqueTotal));

            if(ultimoToken.charAt(0) == '0'){

                ultimoToken = putToken()
            }else{
                ultimoToken = putToken(String.valueOf(ataqueVenenoTotal));
            }


            if(ultimoToken.charAt(0) == '0' || ultimoToken.charAt(0) == ControleConstantes.CHAR_INDICADOR_DE_REPETICAO_STRING_PARTIDA){

            }
            putToken(String.valueOf(vidaGanhaTotal));
            putToken(String.valueOf(danoDigitado));
            putToken(String.valueOf(venenoDigitado));

*/


        }

    }

    private void seletorTokensPartida(int indice, int i, int valor){
        //1. indice = 1
        //1. i = 0
        //1. valor = 0

        //2. indice = 2
        //2. i = 0
        //2. valor = 0

        //3. indice = 3
        //3. i = 0
        //3. valor = 0

        //4. indice = 4
        //4. i = 0
        //valor = -4

        //4. indice = 5
        //4. i = 0
        //valor = 0
        switch (indice){
            case 1:
                listaAtaque[i].setAtaqueTotal(valor);
                //1. listaAtaque[0].setAtaqueTotal(0);
                break;
            case 2:
                listaAtaque[i].setAtaqueVenenoTotal(valor);
                //2. listaAtaque[0].setAtaqueTotal(0);
                break;
            case 3:
                listaDano[i].setVidaGanhaTotal(valor);
                //3. listaAtaque[0].setAtaqueTotal(0);
                break;
            case 4:
                listaDano[i].setDanoDigitado(valor);
                //4. listaAtaque[0].set(-4)
                break;
            case 5:
                listaDano[i].setVenenoDigitado(valor);
                //4. listaAtaque[0].set(0)
                break;
        }
    }

    private String putToken(String data){
        String tokenizedData = data+ token;
        serialRegistros += (tokenizedData);
        return tokenizedData;
    }

    private void preencherCamposData(){
        DateTimeFormatter formatter = DateTimeFormat.forPattern(ControleConstantes.STRING_FORMATO_DATA);
        Log.d(TAG, "Data: " + dataHora);
        DateTime dt = formatter.parseDateTime(dataHora);



        ano = dt.year().get();
        mes = dt.monthOfYear().get();
        dia = dt.dayOfMonth().get();
        hora = dt.hourOfDay().get();
        minuto =  dt.minuteOfHour().get();
    }


    public int getOrigemPartida() {
        return origemPartida;
    }

    public void setOrigemPartida(int origemPartida) {
        this.origemPartida = origemPartida;
    }

    public String getNomeDeck() {
        return nomeDeck;
    }

    public EFormato getFormato(){
        return formato;
    }

    public boolean isSelecionada() {
        return selecionada;
    }

    public void setSelecionada(boolean selecionada) {
        this.selecionada = selecionada;
    }

    public String getDataHora() {
        return dataHora;
    }

    public int getContAdversarios() {
        return contAdversarios;
    }

    public void setDataHora(String dataHora) {
        this.dataHora = dataHora;
    }

    public int getRodadas() {
        return rodadas;
    }

    public void setRodadas(int rodadas) {
        this.rodadas = rodadas;
    }

    public int getTempoDecorrido() {
        return tempoDecorrido;
    }

    public void setTempoDecorrido(int tempoDecorrido) {
        this.tempoDecorrido = tempoDecorrido;
    }

    public int getResultado() {
        return resultado;
    }

    public void setResultado(int resultado) {
        this.resultado = resultado;
    }


    public String getSerialRegistros() {
        return serialRegistros;
    }

    public void setSerialRegistros(String serialRegistros) {
        this.serialRegistros = serialRegistros;
    }

    public String getIdPartida() {
        return idPartida;
    }

    public String getCoresAdversarias() {
        return coresAdversarias;
    }

    public int getAno() {
        return ano;
    }

    public int getMes() {
        return mes;
    }

    public int getDia() {
        return dia;
    }

    public int getHora() {
        return hora;
    }

    public int getMinuto() {
        return minuto;
    }

    public AtaqueContador[] getListaAtaque() {
        return listaAtaque;
    }

    public DanoContador[] getListaDano() {
        return listaDano;
    }

    public String toString(){

        String string;

        string = (String.format("\n\n\nDeck: %s\n Rodadas: %d \n Data: %s \n QtdAdversarios: %d \n CoresAdversarias: %s \n Tempo: %d \n Resultado: %d \n SerialRegistros: %s"
                ,nomeDeck, rodadas, dataHora, contAdversarios, coresAdversarias, tempoDecorrido, resultado, serialRegistros));


        for(int i = 0 ; i < rodadas ; i++) {
            string += (String.format("\nRodada: %-10d  Ataque: %-5d  AtaqueVeneno: %-5d  VidaGanha: %-5d  Dano: %-5d  Veneno: %-5d",
                    i + 1, listaAtaque[i].getAtaqueTotal(), listaAtaque[i].getAtaqueVenenoTotal(), listaDano[i].getVidaGanhaTotal()
                    , listaDano[i].getDanoDigitado(), listaDano[i].getVenenoDigitado()));
        }

        return string;
    }
}
