package com.renanrossi.mtgcounter;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.text.Html;
import android.text.Spanned;

import java.util.ArrayList;

public class DatabaseDeckHandler extends SQLiteOpenHelper {

    private static final int DATABASE_VERSION = ControleConstantes.V_DB_DECKS;
    private static final String DATABASE_NAME = "decks.db";


    //TABELA QUE AGRUPA TODOS AS INFORMAÇÕES DOS DECKS ARMAZENADOS.
    //LINHA É DECK, COLUNA É INFO.
    private static final String TABELA_DECKS = "tabela_decks";

    private static final String COLUNA_ID = "_id"; //INTEGER
    private static final String COLUNA_FAVORITO = "favorito"; // INTEGER TO BOOLEAN
    private static final String COLUNA_NOME = "nome"; //STRING
    private static final String COLUNA_FORMATO = "formato"; //INT
    private static final String COLUNA_COR = "cor"; //STRING
    private static final String COLUNA_DATA_CRIAÇÃO = "data_cria"; //INTEGER
    private static final String COLUNA_QUANTIDADE_CARTAS = "qtd_cartas"; //INTEGER
    private static final String COLUNA_QUANTIDADE_CARTAS_SIDE = "qtd_cartas_side"; //INTEGER
    private static final String COLUNA_VALOR_CARTAS = "valor_deck";
    private static final String COLUNA_IMAGEM_THUMB = "imagem";
    private static final String COLUNA_PARTIDAS_JOGADAS = "pj"; //INTEGER
    private static final String COLUNA_PARTIDAS_GANHAS = "pg"; //INTEGER



    private Context context;

    public DatabaseDeckHandler(Context context, String name, SQLiteDatabase.CursorFactory factory, int version) {
        super(context, DATABASE_NAME, factory, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_DECKS);
        onCreate(db);
        db.close();
    }

    public int getDatabaseVersion(){
        return DATABASE_VERSION;
    }

    public void addTabelaDecks() {
        //Criar tabela de lista de decks, caso não exista.
        String query = String.format("CREATE TABLE IF NOT EXISTS " + TABELA_DECKS + " ("
                + COLUNA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUNA_FAVORITO + " INTEGER,"
                + COLUNA_NOME + " TEXT,"
                + COLUNA_FORMATO + " INTEGER,"
                + COLUNA_COR + " TEXT,"
                + COLUNA_QUANTIDADE_CARTAS + " INTEGER,"
                + COLUNA_QUANTIDADE_CARTAS_SIDE + " INTEGER,"
                + COLUNA_VALOR_CARTAS + " REAL,"
                + COLUNA_IMAGEM_THUMB + " STRING ,"
                + COLUNA_DATA_CRIAÇÃO + " STRING,"
                + COLUNA_PARTIDAS_JOGADAS + " INTEGER,"
                + COLUNA_PARTIDAS_GANHAS + " INTEGER"
                + " );"
        );

        SQLiteDatabase db = getWritableDatabase();
        db.execSQL(query);
        db.close();
    }



    public Deck addDeck(Deck deck) {

        ContentValues values = new ContentValues();
        values.put(COLUNA_NOME, deck.getNome().trim());
        values.put(COLUNA_FORMATO, deck.getFormato().getEnumId());
        values.put(COLUNA_COR, new String(deck.getCores()));
        values.put(COLUNA_DATA_CRIAÇÃO, deck.getDataCriaçãoDeck());

        SQLiteDatabase db = getWritableDatabase();
        db.insert(TABELA_DECKS, null, values);

        db.close();

        return deck;
    }



    public String retornarThumb(Deck deck){

        String query = String.format("SELECT %s FROM %s WHERE %s=%d", COLUNA_IMAGEM_THUMB, TABELA_DECKS, COLUNA_ID, deck.getId());
        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.rawQuery(query, null);

        if(c.getCount() == 0)
            return null;

        c.moveToFirst();
        String imagemThumb =  c.getString(c.getColumnIndex(COLUNA_IMAGEM_THUMB));

        c.close();
        db.close();

        return imagemThumb;
    }



    public void editarDeck(Deck deck) {
        ContentValues values = new ContentValues();
        values.put(COLUNA_NOME, deck.getNome().trim());
        values.put(COLUNA_FAVORITO, (deck.isDeckFavorito() ? 1 : 0));
        values.put(COLUNA_COR, new String(deck.getCores()));
        values.put(COLUNA_IMAGEM_THUMB, deck.getImagem());
        values.put(COLUNA_VALOR_CARTAS,  deck.getValorCartas());

        SQLiteDatabase db = getWritableDatabase();

        db.update(TABELA_DECKS, values, COLUNA_ID + "=?", new String[]{Integer.toString(deck.getId())});
        db.close();
    }





    public void resetarInformaçõesDeck(Deck deck) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COLUNA_PARTIDAS_JOGADAS, 0);
        values.put(COLUNA_PARTIDAS_GANHAS, 0);

        db.update(TABELA_DECKS, values, COLUNA_ID + "=?", new String[]{Integer.toString(deck.getId())});
        db.close();
    }

    public void excluirDeck(Deck deck) {
        System.out.println("Deck id para exclusão é: " + deck.getId());
        SQLiteDatabase db = getWritableDatabase();

        db.delete((TABELA_DECKS), COLUNA_ID + "=?", new String[]{Integer.toString(deck.getId())});    //Drop na linha do deck, na tabela de decks.

        db.close();
    }

    public Deck encontrarDeck(String nome, EFormato formato) {
        SQLiteDatabase db = getReadableDatabase();

        String query = String.format("SELECT * FROM %s WHERE %s =? AND %s=?", TABELA_DECKS, COLUNA_NOME, COLUNA_FORMATO);
        String[] args = new String[]{nome , String.valueOf(formato.getEnumId())};
        Cursor c = db.rawQuery(query, args);
        c.moveToFirst();

        Deck deck;
        if (c.getCount() == 0) {
            return null;
        }
        deck = new Deck(c.getInt(c.getColumnIndex(COLUNA_ID)),
                c.getString(c.getColumnIndex(COLUNA_NOME)),
                EFormato.valueOf(c.getInt(c.getColumnIndex(COLUNA_FORMATO))),
                c.getString(c.getColumnIndex(COLUNA_COR)).toCharArray(),
                c.getInt(c.getColumnIndex(COLUNA_PARTIDAS_JOGADAS))
        );

        c.close();
        db.close();

        return deck;
    }


    // Método de retorno de informações de decks, podendo retornar informações para simples consulta e informações para consulta completa.
    public Deck retornarDeckInfos(int deckId) {

        SQLiteDatabase db = getReadableDatabase();

        String query = String.format("SELECT * FROM %s WHERE %s=?", TABELA_DECKS, COLUNA_ID);
        Cursor c = db.rawQuery(query, new String[]{Integer.toString(deckId)});

        c.moveToFirst();

        if (c.getCount() == 0) {
            return null;
        }
        Deck deck;
        deck = new Deck(
                c.getInt(c.getColumnIndex(COLUNA_ID)),
                (c.getInt(c.getColumnIndex(COLUNA_FAVORITO)) != 0), //Transforma o valor inteiro armazenado em SQLITE para boolean, V = favorito dif. de zero; F = favorito igual zero;
                c.getString(c.getColumnIndex(COLUNA_NOME)),
                EFormato.valueOf(c.getInt(c.getColumnIndex(COLUNA_FORMATO))),
                c.getString(c.getColumnIndex(COLUNA_COR)).toCharArray(),
                c.getInt(c.getColumnIndex(COLUNA_QUANTIDADE_CARTAS)),
                c.getInt(c.getColumnIndex(COLUNA_QUANTIDADE_CARTAS_SIDE)),
                c.getDouble(c.getColumnIndex(COLUNA_VALOR_CARTAS)),
                c.getString(c.getColumnIndex(COLUNA_IMAGEM_THUMB)),
                c.getInt(c.getColumnIndex(COLUNA_PARTIDAS_JOGADAS)),
                c.getInt(c.getColumnIndex(COLUNA_PARTIDAS_GANHAS)),
                c.getString(c.getColumnIndex(COLUNA_DATA_CRIAÇÃO))
        );

        c.close();
        db.close();

        return deck;
    }




    public boolean hasDeck(String nome, EFormato formato){
        SQLiteDatabase db = getReadableDatabase();

        String query = String.format("SELECT * FROM %s WHERE %s=? AND %s=?", TABELA_DECKS, COLUNA_NOME, COLUNA_FORMATO);
        Cursor c = db.rawQuery(query, new String[]{nome, String.valueOf(formato.getEnumId())});

        db.execSQL(query);
        int count = c.getCount();

        db.close();
        c.close();

        return (count > 0);


    }



    public void atualizarContagemCartas(Deck deck){

        ContentValues values = new ContentValues();
        values.put(COLUNA_QUANTIDADE_CARTAS, deck.getQuantidadeCartas());
        values.put(COLUNA_QUANTIDADE_CARTAS_SIDE, deck.getQuantidadeCartasSide());
        values.put (COLUNA_VALOR_CARTAS, deck.getValorCartas());
        SQLiteDatabase db = getWritableDatabase();
        db.update(TABELA_DECKS, values, COLUNA_ID + "=?", new String[]{Integer.toString(deck.getId())});

        db.close();
    }

    public void atualizarContagemCartas(CompactDeck deck, int quantidadeCartas, int quantidadeCartasSide, double valorCartas){

        ContentValues values = new ContentValues();
        values.put(COLUNA_QUANTIDADE_CARTAS, quantidadeCartas);
        values.put(COLUNA_QUANTIDADE_CARTAS_SIDE, quantidadeCartasSide);
        values.put (COLUNA_VALOR_CARTAS, valorCartas);
        SQLiteDatabase db = getWritableDatabase();
        db.update(TABELA_DECKS, values, COLUNA_ID + "=?", new String[]{Integer.toString(deck.getId())});

        db.close();
    }


    public ArrayList<Deck> retornarDecks() {

        SQLiteDatabase db = getReadableDatabase();

        String query = "SELECT * FROM " + TABELA_DECKS;

        Cursor c = db.rawQuery(query, null);
        c.moveToFirst();

        ArrayList<Deck> results = new ArrayList<>();
        Deck aux;
        while (!c.isAfterLast()) {
            aux = new Deck(c.getInt(c.getColumnIndex(COLUNA_ID)),
                    (c.getInt(c.getColumnIndex(COLUNA_FAVORITO)) != 0),
                    c.getString(c.getColumnIndex(COLUNA_NOME)),
                    EFormato.valueOf(c.getInt(c.getColumnIndex(COLUNA_FORMATO))),
                    c.getString(c.getColumnIndex(COLUNA_COR)).toCharArray(),
                    c.getInt(c.getColumnIndex(COLUNA_QUANTIDADE_CARTAS)),
                    c.getDouble(c.getColumnIndex(COLUNA_VALOR_CARTAS)),
                    c.getString(c.getColumnIndex(COLUNA_IMAGEM_THUMB)),
                    c.getInt(c.getColumnIndex(COLUNA_PARTIDAS_GANHAS)),
                    c.getInt(c.getColumnIndex(COLUNA_PARTIDAS_JOGADAS)),
                    c.getString(c.getColumnIndex(COLUNA_DATA_CRIAÇÃO))
            );
            results.add(aux);
            c.moveToNext();
        }

        c.close();
        db.close();

        return results;
    }

    public CompactDeck[] retornarCompactDecks() {
        SQLiteDatabase db = getReadableDatabase();

        String query = String.format("SELECT * FROM %s", TABELA_DECKS);

        Cursor c = db.rawQuery(query, null);
        CompactDeck[] compactDecks = new CompactDeck[c.getCount()];
        c.moveToFirst();

        for (int i = 0; i < compactDecks.length; i++) {
            compactDecks[i] = new CompactDeck(c.getString(c.getColumnIndex(COLUNA_NOME)) , EFormato.valueOf(c.getInt(c.getColumnIndex(COLUNA_FORMATO))));
            compactDecks[i].setDeckId(c.getInt(c.getColumnIndex(COLUNA_ID)));
            compactDecks[i].setFavorito(c.getInt(c.getColumnIndex(COLUNA_FAVORITO)) == 1);
            if (!c.isLast())
                c.moveToNext();
        }


        c.close();
        db.close();

        return compactDecks;
    }

}
