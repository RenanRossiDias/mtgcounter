package com.renanrossi.mtgcounter;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.support.annotation.Nullable;
import android.widget.Toast;

import java.util.ArrayList;


public class DatabasePartidas extends SQLiteOpenHelper {

    Context context;

    private static final int DATABASE_VERSION = ControleConstantes.V_DB_PARTIDAS;
    private static final String DATABASE_NAME = "lista_partidas.db";



    private static final String TABELA_PARTIDAS = "tabela_partidas";
    private static final String TABELA_PARTIDAS_DECK = "tabela_partidas_deck_";

    private static final String COLUNA_ID_PARTIDA = "id_partida";
    private static final String COLUNA_ORIGEM_PARTIDA = "origem_partida";
    private static final String COLUNA_DADOS_PARTIDA = "dados";


    public DatabasePartidas(Context context, String name, SQLiteDatabase.CursorFactory factory, int version) {
        super(context, DATABASE_NAME, factory, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = String.format("CREATE TABLE IF NOT EXISTS %s ( %s INTEGER PRIMARY KEY AUTOINCREMENT, %s INTEGER, %s STRING );",
                TABELA_PARTIDAS,
                COLUNA_ID_PARTIDA,
                COLUNA_ORIGEM_PARTIDA,
                COLUNA_DADOS_PARTIDA
        );

        db.execSQL(query);
    }



    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }


    public void addTabelaPartidasDeck(Deck deck){

        SQLiteDatabase db = getWritableDatabase();

        String query = String.format("CREATE TABLE IF NOT EXISTS %s ( %s INTEGER PRIMARY KEY AUTOINCREMENT, %s INTEGER, %s STRING );",
                TABELA_PARTIDAS_DECK + deck.getId(),
                COLUNA_ID_PARTIDA,
                COLUNA_ORIGEM_PARTIDA,
                COLUNA_DADOS_PARTIDA
        );

        db.execSQL(query);
        db.close();
    }

    public void removerTabelaDeck(Deck deck){
        String query = String.format("DROP TABLE IF EXISTS %s", TABELA_PARTIDAS_DECK + deck.getId());
        SQLiteDatabase db = getWritableDatabase();

        db.execSQL(query);

        db.close();
    }



    public ArrayList <Partida> retornarTodasAsPartidas(@Nullable Deck deck){

        if(deck != null){
            addTabelaPartidasDeck(deck);
        }


        SQLiteDatabase db = getReadableDatabase();
        String query = String.format("SELECT * FROM %s",(deck == null ? TABELA_PARTIDAS : (TABELA_PARTIDAS_DECK + deck.getId())));
        Cursor c = db.rawQuery(query, null);
        c.moveToFirst();

        if(c.getCount() == 0)
            return null;

        ArrayList <Partida> listaPartidas = new ArrayList <>();

        while(!c.isAfterLast()){
            listaPartidas.add(new Partida(c.getString(c.getColumnIndex(COLUNA_DADOS_PARTIDA))));
            c.moveToNext();
        }

        db.close();
        c.close();

        return listaPartidas;
    }

    public void adicionarPartida(Partida partida, @Nullable Deck deck){

        if(deck != null){
            addTabelaPartidasDeck(deck);
        }

        if(ePartidaNaoAdicionada(partida.getSerialRegistros(), deck)) {
            SQLiteDatabase db = getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COLUNA_DADOS_PARTIDA, partida.getSerialRegistros());
            values.put(COLUNA_ORIGEM_PARTIDA, partida.getOrigemPartida());
            db.insert((deck == null ? TABELA_PARTIDAS : (TABELA_PARTIDAS_DECK + deck.getId())), null, values);
            db.close();

        }else{
            String toastText = (deck == null? context.getResources().getString(R.string.PartidaJaExistente) : String.format(context.getResources().getString(R.string.PartidaJaExistenteDeck) , deck.getNome()));
            Toast.makeText(context,toastText,Toast.LENGTH_SHORT).show();
        }

    }

    public void removerPartida(Partida partida, @Nullable Deck deck){
        SQLiteDatabase db = getWritableDatabase();
        String clause = String.format("%s=?", COLUNA_DADOS_PARTIDA);
        db.delete((deck == null ? TABELA_PARTIDAS : (TABELA_PARTIDAS_DECK + deck.getId())),clause, new String[]{partida.getSerialRegistros()});
        db.close();
    }

    public boolean ePartidaNaoAdicionada(String partida, @Nullable Deck deck){
        SQLiteDatabase db = getReadableDatabase();
        String query = String.format("SELECT * FROM %s WHERE %s=?",(deck == null ? TABELA_PARTIDAS : (TABELA_PARTIDAS_DECK + deck.getId())), COLUNA_DADOS_PARTIDA);
        Cursor c = db.rawQuery(query, new String[]{partida});
        c.moveToFirst();
        int cont = c.getCount();
        c.close();
        db.close();
        return cont == 0;
    }

    public ArrayList<Partida> retornarPartidasDeMesAno(int mes, int ano, @Nullable Deck deck){

        ArrayList <Partida> partidas = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = String.format("SELECT * FROM %s",(deck == null ? TABELA_PARTIDAS : (TABELA_PARTIDAS_DECK + deck.getId())));
        Cursor c = db.rawQuery(query, null);
        c.moveToFirst();

        while (!c.isAfterLast()){
            Partida auxPartida = new Partida(c.getString(c.getColumnIndex(COLUNA_DADOS_PARTIDA)));
            if(auxPartida.getMes() == mes && auxPartida.getAno() == ano){
                partidas.add(auxPartida);
            }
            c.moveToNext();
        }

        c.close();
        db.close();

        return partidas;
    }

    public ArrayList<MesPartidas> retornarMeses(@Nullable Deck deck){
        ArrayList <MesPartidas> mesPartidas = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();
        String query = String.format("SELECT * FROM %s",(deck == null ? TABELA_PARTIDAS : (TABELA_PARTIDAS_DECK + deck.getId())));
        Cursor c = db.rawQuery(query, null);
        c.moveToFirst();

        while(!c.isAfterLast()){
            Partida auxPartida = new Partida(c.getString(c.getColumnIndex(COLUNA_DADOS_PARTIDA)));
            boolean mesEncontrado = false;
            MesPartidas auxMesPartida;

            for (int j = 0; j < mesPartidas.size(); j++) {
               auxMesPartida =  mesPartidas.get(j);
                if (auxMesPartida.getAno() == auxPartida.getAno() && auxMesPartida.getMes() == auxPartida.getMes()) {
                    auxMesPartida.setContPartidas(auxMesPartida.addPartida());
                    mesEncontrado = true;
                    break;
                }
            }
            if (!mesEncontrado) {
                auxMesPartida = new MesPartidas();
                auxMesPartida.setMes(auxPartida.getMes());
                auxMesPartida.setAno(auxPartida.getAno());
                mesPartidas.add(auxMesPartida);
            }
            c.moveToNext();
        }

        c.close();
        db.close();

        return mesPartidas;
    }






}
