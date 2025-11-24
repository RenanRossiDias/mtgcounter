package com.renanrossi.mtgcounter;

import android.content.Context;
import android.content.SharedPreferences;

import static android.content.Context.MODE_PRIVATE;


public class DatabasePreferencias {

    private SharedPreferences sharedPreferences;

    //GLOBAIS
    public static final String CH_TEMPO_USO_APP = "tempo_uso";      //long
    public static final String CH_APP_AVALIADO = "app_avaliado"; //boolean
    public static final String CH_INTRO_MOSTRADA = "intro_mostrada"; //boolean
    public static final String CH_MOTOR_DE_BUSCA_DE_CARTAS_PREFERENCIAL = "motorBuscaCartas"; //int

    //TELA CONTADORES
    public static final String CH_VIDA_INICIAL = "vida_inicial";        //int
    public static final String CH_TEMPO_PARTIDA = "tempo_partida";      //int



    //COMO EDITAR
    /*

     SharedPreferences.Editor editor = databasePreferencias.getSharedPreferences().edit();
                editor.putInt(DatabasePreferencias.CH_VIDA_INICIAL, vidaInicialContadores);
                editor.apply();
     */


    public DatabasePreferencias(Context context){

        sharedPreferences = context.getApplicationContext().getSharedPreferences(ControleConstantes.NOME_ARQUIVO_PREFS, MODE_PRIVATE);
    }

    public SharedPreferences getSharedPreferences(){

        return sharedPreferences;
    }


}
