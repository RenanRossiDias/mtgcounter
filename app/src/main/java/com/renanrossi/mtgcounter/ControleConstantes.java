package com.renanrossi.mtgcounter;



public class ControleConstantes {

    public static final float V_APP = 1.0f;


    public static final int MOTOR_BUSCA_PADRÃO = 2;
    public static final int MOTOR_BUSCA_CARTAS_LOCAL = 1;
    public static final int MOTOR_BUSCA_CARTAS_MTGAPI = 2;
    public static final int MOTOR_BUSCA_CARTAS_TCGP = 3;

    public static final String ACT_CHAMADORA_LABEL = "act_caller";
    public static final int ACT_ID_MENU_PRINCIPAL = 1;
    public static final int ACT_ID_CONTADORES = 2;
    public static final int ACT_ID_LISTA_DECKS = 3;
    public static final int ACT_ID_DECK = 4;
    public static final int ACT_ID_PLAYTEST = 5;
    public static final int ACT_ID_BUSCA_CARTAS = 6;
    public static final int ACT_ID_LISTA_DESEJOS = 7;
    public static final int ACT_ID_ADICIONAR_DECK = 8;
    public static final int ACT_ID_PARTIDAS = 9;

    public static final String DIR_IMAGENS_CARTA = "cardImages";
    public static final String DIR_IMAGENS_CARTA_CACHE = "cachedCardImages";
    public static final int V_DB_DECKS = 1;
    public static final int V_DB_CARDS = 1;
    public static final int V_DB_JOGADORES = 1;
    public static final int V_DB_PARTIDAS = 1;
    public static final int QTD_INICIAL_CARDS = 7;
    public static final int QTD_INICIAL_JOGADORES = 2;
    public static final int QTD_VIDA_INICIAL = 20;
    public static final int QTD_VIDA_INICIAL_GIGANTE = 30;
    public static final int QTD_VIDA_INICIAL_COMMANDER = 40;
    public static final int QTD_VENENO_NECESSARIO_PERDER = 10;
    public static final int QTD_VIDA_NECESSARIA_PERDER = 0;

    public static final int QTD_ZERO = 0;

    public static final String NOME_ARQUIVO_PREFS = "MTGCprefs";
    public static final String ACT_LABEL_SERIALIZAVEL_ID_DECK = "deckId";
    public static final String ACT_LABEL_SERIALIZAVEL_VETOR_PARTIDAS = "stringPartidas";

    public static final String STRING_FORMATO_DATA = "yyyyMMddHHmm";

    public static final char CHAR_MTGDEVELOPERSAPI_START_SPANNABLE_ICON = '{';
    public static final char CHAR_MTGDEVELOPERSAPI_END_SPANNABLE_ICON = '}';

    public static final String CHAR_SEPARADOR_DATA = "/";
    public static final String CHAR_SEPARADOR_PARTIDA_SERIAL = ";";
    public static final char CHAR_INDICADOR_DE_REPETICAO_STRING_PARTIDA = 'r';
    public static final int INTEIRO_AGRUPADO_EM_STRING_PARTIDA = 0;
    public static final int QTD_MINIMA_PARA_AGRUPAR_INTEIROS_STRING_PARTIDA = 2;

    public static final int QTD_MINIMA_CARACTERES_PARA_BUSCA = 3;

    public static final int VITORIA_DV = 1;
    public static final int VITORIA_CC = 2;
    public static final int VITORIA_EV = 3;
    public static final int EMPATE = 0;
    public static final int DERROTA_DV = -1;
    public static final int DERROTA_CC = -2;
    public static final int DERROTA_EV = -3;

    public static final int[] PAGER_FRAGCONTADOR_ITENS = {R.layout.row_contador_vida, R.layout.row_contador_veneno, R.layout.row_contador_energia};
    public static final int[] PAGER_TELAINTRO_ITENS = {R.layout.screen_intro_bemvindo, R.layout.screen_intro_deck, R.layout.screen_intro_partidas, R.layout.screen_intro_cards, R.layout.screen_intro_fim};

    public static final int QTD_TEMPO_DEFINIR_DANO_CONTADORES = 2500;


}
