package com.renanrossi.mtgcounter;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.math.BigDecimal;
import java.util.ArrayList;


public class DatabaseCardsHandler extends SQLiteOpenHelper {

// Será que isso vai dar certo?

    private static final int DATABASE_VERSION = ControleConstantes.V_DB_CARDS;
    private static final String DATABASE_NAME = "cards.db";


    private static final String TABELA_CARDS = "tabela_cards_";

    private static final String COLUNA_MULTIVERSE_ID = "multiverse_id";
    private static final String COLUNA_NOME = "nome";
    private static final String COLUNA_CUSTO_MANA = "custo_mana";
    private static final String COLUNA_CMC = "cmc";
    private static final String COLUNA_CORES = "cores";
    private static final String COLUNA_IDENTIDADE_CORES = "identidade_cores";
    private static final String COLUNA_TIPO = "tipo";
    private static final String COLUNA_SUPERTIPOS = "supertipos";
    private static final String COLUNA_TIPOS = "tipos";
    private static final String COLUNA_SUBTIPOS = "subtipos";
    private static final String COLUNA_RARIDADE = "raridade";
    private static final String COLUNA_SET = "nome_set";
    private static final String COLUNA_SET_EXTENSO = "extenso_set";
    private static final String COLUNA_TEXTO = "texto";
    private static final String COLUNA_FLAVOR = "flavor";
    private static final String COLUNA_ARTISTA = "artista";
    private static final String COLUNA_NUMERO = "numero";
    private static final String COLUNA_PODER = "poder";
    private static final String COLUNA_RESISTÊNCIA = "resistência";
    private static final String COLUNA_IMAGEM_URL = "imagem_url";
    private static final String COLUNA_LEGALIDADES = "legalidades";
    private static final String COLUNA_NOMES = "nomes";
    private static final String COLUNA_IMPRESSOES = "impressoes";
    private static final String COLUNA_PRECO_ALTO = "ph";
    private static final String COLUNA_PRECO_MEDIO = "pm";
    private static final String COLUNA_PRECO_BAIXO = "pl";
    private static final String COLUNA_CARD_SIDEBOARD = "sideboard";
    private static final String COLUNA_CARD_MAINBOARD = "mainboard";
    private static final String COLUNA_CARD_MAYBEBOARD = "maybeboard";
    private static final String COLUNA_ULTIMA_ATUALIZACAO = "ultima_atualizacao";


    private static final String TABELA_WISHLIST = "tabela_wishlist";

    private static final String COLUNA_QUANTIDADE = "quantidade";
    private static final String COLUNA_OBSERVAÇOES = "obs";


    private Context context;

    public DatabaseCardsHandler(Context context, String name, SQLiteDatabase.CursorFactory factory, int version) {
        super(context, DATABASE_NAME, factory, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_CARDS);
        onCreate(db);
        db.close();
    }

    public void criarTabelaCartasDeck(Deck deck) {

        Log.d("DatabaseCardsHandler", "Criada a tabela de cartas para o deck: " + deck.getNome() + "cujo ID é igual a " + deck.getId());

        String query = String.format("CREATE TABLE IF NOT EXISTS " + (TABELA_CARDS + deck.getId())
                + " ( "
                + COLUNA_MULTIVERSE_ID + " INTEGER, "
                + COLUNA_NOME + " STRING, "
                + COLUNA_CUSTO_MANA + " STRING, "
                + COLUNA_CMC + " INTEGER, "
                + COLUNA_NOMES + " STRING, "
                + COLUNA_IMPRESSOES + " STRING, "
                + COLUNA_PRECO_ALTO + " REAL, "
                + COLUNA_PRECO_MEDIO + " REAL, "
                + COLUNA_PRECO_BAIXO + " REAL, "
                + COLUNA_CORES + " STRING, "
                + COLUNA_IDENTIDADE_CORES + " STRING, "
                + COLUNA_TIPO + " STRING, "
                + COLUNA_SUPERTIPOS + " STRING, "
                + COLUNA_TIPOS + " STRING, "
                + COLUNA_SUBTIPOS + " STRING, "
                + COLUNA_RARIDADE + " STRING, "
                + COLUNA_SET + " STRING, "
                + COLUNA_SET_EXTENSO + " STRING, "
                + COLUNA_TEXTO + " STRING, "
                + COLUNA_FLAVOR + " STRING, "
                + COLUNA_ARTISTA + " STRING, "
                + COLUNA_NUMERO + " STRING, "
                + COLUNA_PODER + " STRING, "
                + COLUNA_RESISTÊNCIA + " STRING, "
                + COLUNA_IMAGEM_URL + " STRING, "
                + COLUNA_LEGALIDADES + " STRING, "
                + COLUNA_OBSERVAÇOES + " STRING, "
                + COLUNA_CARD_MAINBOARD + " INTEGER, "
                + COLUNA_CARD_SIDEBOARD + " INTEGER, "
                + COLUNA_CARD_MAYBEBOARD + " INTEGER, "
                + COLUNA_ULTIMA_ATUALIZACAO + " STRING, "
                + COLUNA_QUANTIDADE + " INTEGER"
                + ");"
        );

        SQLiteDatabase db = getWritableDatabase();
        db.execSQL(query);
        db.close();

    }


    public void criarTabelaWishlistGlobal() {

        String query = String.format("CREATE TABLE IF NOT EXISTS " + TABELA_WISHLIST
                + " ( "
                + COLUNA_MULTIVERSE_ID + " INTEGER, "
                + COLUNA_NOME + " STRING, "
                + COLUNA_CUSTO_MANA + " STRING, "
                + COLUNA_CMC + " INTEGER, "
                + COLUNA_NOMES + " STRING, "
                + COLUNA_IMPRESSOES + " STRING, "
                + COLUNA_PRECO_ALTO + " REAL, "
                + COLUNA_PRECO_MEDIO + " REAL, "
                + COLUNA_PRECO_BAIXO + " REAL, "
                + COLUNA_CORES + " STRING, "
                + COLUNA_IDENTIDADE_CORES + " STRING, "
                + COLUNA_TIPO + " STRING, "
                + COLUNA_SUPERTIPOS + " STRING, "
                + COLUNA_TIPOS + " STRING, "
                + COLUNA_SUBTIPOS + " STRING, "
                + COLUNA_RARIDADE + " STRING, "
                + COLUNA_SET + " STRING, "
                + COLUNA_SET_EXTENSO + " STRING, "
                + COLUNA_TEXTO + " STRING, "
                + COLUNA_FLAVOR + " STRING, "
                + COLUNA_ARTISTA + " STRING, "
                + COLUNA_NUMERO + " STRING, "
                + COLUNA_PODER + " STRING, "
                + COLUNA_RESISTÊNCIA + " STRING, "
                + COLUNA_IMAGEM_URL + " STRING, "
                + COLUNA_LEGALIDADES + " STRING, "
                + COLUNA_OBSERVAÇOES + " STRING, "
                + COLUNA_CARD_MAINBOARD + " INTEGER, "
                + COLUNA_CARD_SIDEBOARD + " INTEGER, "
                + COLUNA_CARD_MAYBEBOARD + " INTEGER, "
                + COLUNA_ULTIMA_ATUALIZACAO + " STRING, "
                + COLUNA_QUANTIDADE + " INTEGER"
                + ");"
        );

        SQLiteDatabase db = getWritableDatabase();
        db.execSQL(query);
        db.close();

    }

    public int retornarQuantidadeCartasSide(CompactDeck deck, MtgCard card){
        SQLiteDatabase db = getReadableDatabase();

        String query = String.format("SELECT * FROM %s WHERE %s =? AND %s =? AND %s =1", TABELA_CARDS + deck.getId(), COLUNA_NOME, COLUNA_SET, COLUNA_CARD_SIDEBOARD);
        Cursor c = db.rawQuery(query, new String[]{card.getName() , card.getSet()});

        c.moveToLast();

        int count;

        if(c.getCount() > 0)
            count = c.getInt(c.getColumnIndex(COLUNA_QUANTIDADE));
        else
            count = 0;

        db.close();
        c.close();

        return count;
    }


    public int retornarQuantidadeCartasMain(CompactDeck deck, MtgCard card){
        SQLiteDatabase db = getReadableDatabase();

        String query = String.format("SELECT * FROM %s WHERE %s =? AND %s =? AND %s =1", TABELA_CARDS + deck.getId(), COLUNA_NOME, COLUNA_SET, COLUNA_CARD_MAINBOARD);
        Cursor c = db.rawQuery(query, new String[]{card.getName() , card.getSet()});

        c.moveToLast();

        int count;

        if(c.getCount() > 0)
            count = c.getInt(c.getColumnIndex(COLUNA_QUANTIDADE));
        else
            count = 0;

        db.close();
        c.close();

        return count;
    }



    public MtgCard retornarCartaDeck (MtgCard card, Deck deck){

        SQLiteDatabase db = getReadableDatabase();
        String query = null;

        if(card.isMainBoard())
            query = String.format("SELECT * FROM %s WHERE %s =? AND %s =? AND %s =1", TABELA_CARDS + deck.getId(), COLUNA_NOME, COLUNA_SET, COLUNA_CARD_MAINBOARD);
        else if(card.isSideBoard())
            query = String.format("SELECT * FROM %s WHERE %s =? AND %s =? AND %s =1", TABELA_CARDS + deck.getId(), COLUNA_NOME, COLUNA_SET, COLUNA_CARD_SIDEBOARD);
        else if(card.isMaybeboard())
            query = String.format("SELECT * FROM %s WHERE %s =? AND %s =? AND %s =1", TABELA_CARDS + deck.getId(), COLUNA_NOME, COLUNA_SET, COLUNA_CARD_MAYBEBOARD);

        Cursor c = db.rawQuery(query, new String[]{card.getName() , card.getSet()});

        c.moveToLast();
        if (c.getCount() == 0)
            return null;

        MtgCard aux = new MtgCard();
        aux.setQuantity(c.getInt(c.getColumnIndex(COLUNA_QUANTIDADE)));
        aux.setObservations(c.getString(c.getColumnIndex(COLUNA_OBSERVAÇOES)));
        aux.setName(c.getString(c.getColumnIndex(COLUNA_NOME)));
        aux.setMultiverseid(c.getInt(c.getColumnIndex(COLUNA_MULTIVERSE_ID)));
        aux.setColors(CardSerializer.deSerializeColors(c.getString(c.getColumnIndex(COLUNA_CORES))));
        aux.setArtist(c.getString(c.getColumnIndex(COLUNA_ARTISTA)));
        aux.setCmc(c.getDouble(c.getColumnIndex(COLUNA_CMC)));
        aux.setColorIdentity(CardSerializer.deSerializeColorIdentity(c.getString(c.getColumnIndex(COLUNA_IDENTIDADE_CORES))));
        aux.setFlavor(c.getString(c.getColumnIndex(COLUNA_FLAVOR)));
        aux.setManaCost(c.getString(c.getColumnIndex(COLUNA_CUSTO_MANA)));
        aux.setImageUrl(c.getString(c.getColumnIndex(COLUNA_IMAGEM_URL)));
        aux.setLegalities(CardSerializer.deSerializeLegalities(c.getString(c.getColumnIndex(COLUNA_LEGALIDADES))));
        aux.setNames(CardSerializer.deSerializeNames(c.getString(c.getColumnIndex(COLUNA_NOMES))));
        aux.setPower(c.getString(c.getColumnIndex(COLUNA_PODER)));
        aux.setToughness(c.getString(c.getColumnIndex(COLUNA_RESISTÊNCIA)));
        aux.setPrintings(CardSerializer.deSerializePrintings(c.getString(c.getColumnIndex(COLUNA_IMPRESSOES))));
        aux.setSet(c.getString(c.getColumnIndex(COLUNA_SET)));
        aux.setSupertypes(CardSerializer.deSerializeSuperTypes(c.getString(c.getColumnIndex(COLUNA_SUPERTIPOS))));
        aux.setSetName(c.getString(c.getColumnIndex(COLUNA_SET_EXTENSO)));
        aux.setRarity(c.getString(c.getColumnIndex(COLUNA_RARIDADE)));
        aux.setType(c.getString(c.getColumnIndex(COLUNA_TIPO)));
        aux.setTypes(CardSerializer.deSerializeTypes(c.getString(c.getColumnIndex(COLUNA_TIPOS))));
        aux.setSubtypes(CardSerializer.deSerializeSubTypes(c.getString(c.getColumnIndex(COLUNA_SUBTIPOS))));
        aux.setText(c.getString(c.getColumnIndex(COLUNA_TEXTO)));
        aux.setNumber(c.getString(c.getColumnIndex(COLUNA_NUMERO)));
        aux.setPriceHigh(BigDecimal.valueOf(c.getDouble(c.getColumnIndex(COLUNA_PRECO_ALTO))));
        aux.setPriceMid(BigDecimal.valueOf(c.getDouble(c.getColumnIndex(COLUNA_PRECO_MEDIO))));
        aux.setPriceLow(BigDecimal.valueOf(c.getDouble(c.getColumnIndex(COLUNA_PRECO_BAIXO))));
        aux.setHeaderType(findCardHeaderType(aux.getType()));
        aux.setMainBoard(c.getInt(c.getColumnIndex(COLUNA_CARD_MAINBOARD)) == 1);
        aux.setSideBoard(c.getInt(c.getColumnIndex(COLUNA_CARD_SIDEBOARD)) == 1);
        aux.setMaybeboard(c.getInt(c.getColumnIndex(COLUNA_CARD_MAYBEBOARD)) == 1);
        aux.setUltimaAtualizacao(c.getString(c.getColumnIndex(COLUNA_ULTIMA_ATUALIZACAO)));

        c.close();
        db.close();

        return aux;


    }


    public MtgCard retornarCartaDeck (MtgCard card, CompactDeck deck){

        SQLiteDatabase db = getReadableDatabase();
        String query = null;

        if(card.isMainBoard())
            query = String.format("SELECT * FROM %s WHERE %s =? AND %s =? AND %s =1", TABELA_CARDS + deck.getId(), COLUNA_NOME, COLUNA_SET, COLUNA_CARD_MAINBOARD);
        else if(card.isSideBoard())
            query = String.format("SELECT * FROM %s WHERE %s =? AND %s =? AND %s =1", TABELA_CARDS + deck.getId(), COLUNA_NOME, COLUNA_SET, COLUNA_CARD_SIDEBOARD);
        else if(card.isMaybeboard())
            query = String.format("SELECT * FROM %s WHERE %s =? AND %s =? AND %s =1", TABELA_CARDS + deck.getId(), COLUNA_NOME, COLUNA_SET, COLUNA_CARD_MAYBEBOARD);

        Cursor c = db.rawQuery(query, new String[]{card.getName() , card.getSet()});

        c.moveToLast();
        if (c.getCount() == 0)
            return null;

        MtgCard aux = new MtgCard();
        aux.setQuantity(c.getInt(c.getColumnIndex(COLUNA_QUANTIDADE)));
        aux.setObservations(c.getString(c.getColumnIndex(COLUNA_OBSERVAÇOES)));
        aux.setName(c.getString(c.getColumnIndex(COLUNA_NOME)));
        aux.setMultiverseid(c.getInt(c.getColumnIndex(COLUNA_MULTIVERSE_ID)));
        aux.setColors(CardSerializer.deSerializeColors(c.getString(c.getColumnIndex(COLUNA_CORES))));
        aux.setArtist(c.getString(c.getColumnIndex(COLUNA_ARTISTA)));
        aux.setCmc(c.getDouble(c.getColumnIndex(COLUNA_CMC)));
        aux.setColorIdentity(CardSerializer.deSerializeColorIdentity(c.getString(c.getColumnIndex(COLUNA_IDENTIDADE_CORES))));
        aux.setFlavor(c.getString(c.getColumnIndex(COLUNA_FLAVOR)));
        aux.setManaCost(c.getString(c.getColumnIndex(COLUNA_CUSTO_MANA)));
        aux.setImageUrl(c.getString(c.getColumnIndex(COLUNA_IMAGEM_URL)));
        aux.setLegalities(CardSerializer.deSerializeLegalities(c.getString(c.getColumnIndex(COLUNA_LEGALIDADES))));
        aux.setNames(CardSerializer.deSerializeNames(c.getString(c.getColumnIndex(COLUNA_NOMES))));
        aux.setPower(c.getString(c.getColumnIndex(COLUNA_PODER)));
        aux.setToughness(c.getString(c.getColumnIndex(COLUNA_RESISTÊNCIA)));
        aux.setPrintings(CardSerializer.deSerializePrintings(c.getString(c.getColumnIndex(COLUNA_IMPRESSOES))));
        aux.setSet(c.getString(c.getColumnIndex(COLUNA_SET)));
        aux.setSupertypes(CardSerializer.deSerializeSuperTypes(c.getString(c.getColumnIndex(COLUNA_SUPERTIPOS))));
        aux.setSetName(c.getString(c.getColumnIndex(COLUNA_SET_EXTENSO)));
        aux.setRarity(c.getString(c.getColumnIndex(COLUNA_RARIDADE)));
        aux.setType(c.getString(c.getColumnIndex(COLUNA_TIPO)));
        aux.setTypes(CardSerializer.deSerializeTypes(c.getString(c.getColumnIndex(COLUNA_TIPOS))));
        aux.setSubtypes(CardSerializer.deSerializeSubTypes(c.getString(c.getColumnIndex(COLUNA_SUBTIPOS))));
        aux.setText(c.getString(c.getColumnIndex(COLUNA_TEXTO)));
        aux.setNumber(c.getString(c.getColumnIndex(COLUNA_NUMERO)));
        aux.setPriceHigh(BigDecimal.valueOf(c.getDouble(c.getColumnIndex(COLUNA_PRECO_ALTO))));
        aux.setPriceMid(BigDecimal.valueOf(c.getDouble(c.getColumnIndex(COLUNA_PRECO_MEDIO))));
        aux.setPriceLow(BigDecimal.valueOf(c.getDouble(c.getColumnIndex(COLUNA_PRECO_BAIXO))));
        aux.setHeaderType(findCardHeaderType(aux.getType()));
        aux.setMainBoard(c.getInt(c.getColumnIndex(COLUNA_CARD_MAINBOARD)) == 1);
        aux.setSideBoard(c.getInt(c.getColumnIndex(COLUNA_CARD_SIDEBOARD)) == 1);
        aux.setMaybeboard(c.getInt(c.getColumnIndex(COLUNA_CARD_MAYBEBOARD)) == 1);
        aux.setUltimaAtualizacao(c.getString(c.getColumnIndex(COLUNA_ULTIMA_ATUALIZACAO)));

        c.close();
        db.close();

        return aux;


    }

    public ArrayList<MtgCard> retornarCartasDeckMainBoard(Deck deck) {
        return retornarCartasDeck(String.format("SELECT * FROM %s WHERE %s =1", TABELA_CARDS + deck.getId(), COLUNA_CARD_MAINBOARD));
    }

    public ArrayList<MtgCard> retornarCartasDeckSideBoard(Deck deck){
        return retornarCartasDeck(String.format("SELECT * FROM %s WHERE %s =1", TABELA_CARDS + deck.getId(), COLUNA_CARD_SIDEBOARD));
    }

    public ArrayList<MtgCard> retornarCartasDeckMaybeBoard(Deck deck){
        return retornarCartasDeck(String.format("SELECT * FROM %s WHERE %s =1", TABELA_CARDS + deck.getId(), COLUNA_CARD_MAYBEBOARD));
    }

    public ArrayList<MtgCard> retornarCartasDeck(String query) {

        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(query, null);
        c.moveToFirst();

        ArrayList<MtgCard> cards = new ArrayList<>();

        if (c.getCount() == 0) {
            db.close();
            c.close();
            return cards;
        }

        MtgCard aux;

        while (!c.isAfterLast()) {
            aux = new MtgCard();
            aux.setQuantity(c.getInt(c.getColumnIndex(COLUNA_QUANTIDADE)));
            aux.setObservations(c.getString(c.getColumnIndex(COLUNA_OBSERVAÇOES)));
            aux.setName(c.getString(c.getColumnIndex(COLUNA_NOME)));
            aux.setMultiverseid(c.getInt(c.getColumnIndex(COLUNA_MULTIVERSE_ID)));
            aux.setColors(CardSerializer.deSerializeColors(c.getString(c.getColumnIndex(COLUNA_CORES))));
            aux.setArtist(c.getString(c.getColumnIndex(COLUNA_ARTISTA)));
            aux.setCmc(c.getDouble(c.getColumnIndex(COLUNA_CMC)));
            aux.setColorIdentity(CardSerializer.deSerializeColorIdentity(c.getString(c.getColumnIndex(COLUNA_IDENTIDADE_CORES))));
            aux.setFlavor(c.getString(c.getColumnIndex(COLUNA_FLAVOR)));
            aux.setManaCost(c.getString(c.getColumnIndex(COLUNA_CUSTO_MANA)));
            aux.setImageUrl(c.getString(c.getColumnIndex(COLUNA_IMAGEM_URL)));
            aux.setLegalities(CardSerializer.deSerializeLegalities(c.getString(c.getColumnIndex(COLUNA_LEGALIDADES))));
            aux.setNames(CardSerializer.deSerializeNames(c.getString(c.getColumnIndex(COLUNA_NOMES))));
            aux.setPower(c.getString(c.getColumnIndex(COLUNA_PODER)));
            aux.setToughness(c.getString(c.getColumnIndex(COLUNA_RESISTÊNCIA)));
            aux.setPrintings(CardSerializer.deSerializePrintings(c.getString(c.getColumnIndex(COLUNA_IMPRESSOES))));
            aux.setSet(c.getString(c.getColumnIndex(COLUNA_SET)));
            aux.setSupertypes(CardSerializer.deSerializeSuperTypes(c.getString(c.getColumnIndex(COLUNA_SUPERTIPOS))));
            aux.setSetName(c.getString(c.getColumnIndex(COLUNA_SET_EXTENSO)));
            aux.setRarity(c.getString(c.getColumnIndex(COLUNA_RARIDADE)));
            aux.setType(c.getString(c.getColumnIndex(COLUNA_TIPO)));
            aux.setTypes(CardSerializer.deSerializeTypes(c.getString(c.getColumnIndex(COLUNA_TIPOS))));
            aux.setSubtypes(CardSerializer.deSerializeSubTypes(c.getString(c.getColumnIndex(COLUNA_SUBTIPOS))));
            aux.setText(c.getString(c.getColumnIndex(COLUNA_TEXTO)));
            aux.setNumber(c.getString(c.getColumnIndex(COLUNA_NUMERO)));
            aux.setPriceHigh(BigDecimal.valueOf(c.getDouble(c.getColumnIndex(COLUNA_PRECO_ALTO))));
            aux.setPriceMid(BigDecimal.valueOf(c.getDouble(c.getColumnIndex(COLUNA_PRECO_MEDIO))));
            aux.setPriceLow(BigDecimal.valueOf(c.getDouble(c.getColumnIndex(COLUNA_PRECO_BAIXO))));
            aux.setHeaderType(findCardHeaderType(aux.getType()));
            aux.setMainBoard(c.getInt(c.getColumnIndex(COLUNA_CARD_MAINBOARD)) == 1);
            aux.setSideBoard(c.getInt(c.getColumnIndex(COLUNA_CARD_SIDEBOARD)) == 1);
            aux.setMaybeboard(c.getInt(c.getColumnIndex(COLUNA_CARD_MAYBEBOARD)) == 1);
            aux.setUltimaAtualizacao(c.getString(c.getColumnIndex(COLUNA_ULTIMA_ATUALIZACAO)));

            System.out.println("(DatabaseCardsHandler) retornarCartasDeck - O card " + aux.getName() + " tem valor em mainBoard de: " + String.valueOf(c.getInt(c.getColumnIndex(COLUNA_CARD_MAINBOARD))));
            System.out.println("(DatabaseCardsHandler) retornarCartasDeck - O card " + aux.getName() + " é " + (aux.isMainBoard()? "Mainboard" : "NaDA"));
            System.out.println("(DatabaseCardsHandler) retornarCartasDeck - O card " + aux.getName() + " é " + (aux.isSideBoard()? "SideBoard" : "Nada"));

            cards.add(aux);
            c.moveToNext();
        }

        db.close();
        c.close();
        return cards;
    }

    public ArrayList<MtgCard> retornarCartasWishlistGlobal() {

        SQLiteDatabase db = getReadableDatabase();
        String query = String.format("SELECT * FROM %s", TABELA_WISHLIST);
        Cursor c = db.rawQuery(query, null);
        c.moveToFirst();

        if (c.getCount() == 0) {
            db.close();
            c.close();
            return null;
        }
        ArrayList<MtgCard> cards = new ArrayList<>();
        MtgCard aux;

        while (!c.isAfterLast()) {
            aux = new MtgCard();
            aux.setQuantity(c.getInt(c.getColumnIndex(COLUNA_QUANTIDADE)));
            aux.setObservations(c.getString(c.getColumnIndex(COLUNA_OBSERVAÇOES)));
            aux.setName(c.getString(c.getColumnIndex(COLUNA_NOME)));
            aux.setMultiverseid(c.getInt(c.getColumnIndex(COLUNA_MULTIVERSE_ID)));
            aux.setColors(CardSerializer.deSerializeColors(c.getString(c.getColumnIndex(COLUNA_CORES))));
            aux.setArtist(c.getString(c.getColumnIndex(COLUNA_ARTISTA)));
            aux.setCmc(c.getDouble(c.getColumnIndex(COLUNA_CMC)));
            aux.setColorIdentity(CardSerializer.deSerializeColorIdentity(c.getString(c.getColumnIndex(COLUNA_IDENTIDADE_CORES))));
            aux.setFlavor(c.getString(c.getColumnIndex(COLUNA_FLAVOR)));
            aux.setManaCost(c.getString(c.getColumnIndex(COLUNA_CUSTO_MANA)));
            aux.setImageUrl(c.getString(c.getColumnIndex(COLUNA_IMAGEM_URL)));
            aux.setLegalities(CardSerializer.deSerializeLegalities(c.getString(c.getColumnIndex(COLUNA_LEGALIDADES))));
            aux.setNames(CardSerializer.deSerializeNames(c.getString(c.getColumnIndex(COLUNA_NOMES))));
            aux.setPower(c.getString(c.getColumnIndex(COLUNA_PODER)));
            aux.setToughness(c.getString(c.getColumnIndex(COLUNA_RESISTÊNCIA)));
            aux.setPrintings(CardSerializer.deSerializePrintings(c.getString(c.getColumnIndex(COLUNA_IMPRESSOES))));
            aux.setSet(c.getString(c.getColumnIndex(COLUNA_SET)));
            aux.setSupertypes(CardSerializer.deSerializeSuperTypes(c.getString(c.getColumnIndex(COLUNA_SUPERTIPOS))));
            aux.setSetName(c.getString(c.getColumnIndex(COLUNA_SET_EXTENSO)));
            aux.setRarity(c.getString(c.getColumnIndex(COLUNA_RARIDADE)));
            aux.setType(c.getString(c.getColumnIndex(COLUNA_TIPO)));
            aux.setTypes(CardSerializer.deSerializeTypes(c.getString(c.getColumnIndex(COLUNA_TIPOS))));
            aux.setSubtypes(CardSerializer.deSerializeSubTypes(c.getString(c.getColumnIndex(COLUNA_SUBTIPOS))));
            aux.setText(c.getString(c.getColumnIndex(COLUNA_TEXTO)));
            aux.setNumber(c.getString(c.getColumnIndex(COLUNA_NUMERO)));
            aux.setHeaderType(findCardHeaderType(aux.getType()));
            aux.setPriceHigh(BigDecimal.valueOf(c.getDouble(c.getColumnIndex(COLUNA_PRECO_ALTO))));
            aux.setPriceMid(BigDecimal.valueOf(c.getDouble(c.getColumnIndex(COLUNA_PRECO_MEDIO))));
            aux.setPriceLow(BigDecimal.valueOf(c.getDouble(c.getColumnIndex(COLUNA_PRECO_BAIXO))));
            aux.setMainBoard(c.getInt(c.getColumnIndex(COLUNA_CARD_MAINBOARD)) == 1);
            aux.setSideBoard(c.getInt(c.getColumnIndex(COLUNA_CARD_SIDEBOARD)) == 1);
            aux.setMaybeboard(c.getInt(c.getColumnIndex(COLUNA_CARD_MAYBEBOARD)) == 1);
            aux.setUltimaAtualizacao(c.getString(c.getColumnIndex(COLUNA_ULTIMA_ATUALIZACAO)));



            cards.add(aux);
            c.moveToNext();
        }

        db.close();
        c.close();
        return cards;
    }

    private ECardTypes findCardHeaderType (String cardTypes){
        for(ECardTypes cardType : ECardTypes.values()){
            if(cardTypes.contains(cardType.name())){
                return cardType;
            }
        }
        return null;
    }



    public CompactDeck retornarCompactDecksComQuantidadeDeCarta(CompactDeck compactDeck, MtgCard card){

        String query= String.format("SELECT * FROM %s WHERE %s=? AND (%s=? OR %s=?);", TABELA_CARDS + compactDeck.getId(), COLUNA_NOME, COLUNA_CARD_MAINBOARD, COLUNA_CARD_SIDEBOARD);

        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(query, new String[]{card.getName(), "1", "1"});

        c.moveToFirst();

        if (c.getCount() == 0) {
            db.close();
            c.close();
            return compactDeck;
        }

        while(!c.isAfterLast()){

            boolean mainboard, sideboard;
            int qtd = 0;

            mainboard = c.getInt(c.getColumnIndex(COLUNA_CARD_MAINBOARD)) == 1;
            sideboard = c.getInt(c.getColumnIndex(COLUNA_CARD_SIDEBOARD)) == 1;
            qtd = c.getInt(c.getColumnIndex(COLUNA_QUANTIDADE));

            if(mainboard){
                compactDeck.setQtdMain(compactDeck.getQtdMain() + qtd);
                Log.d("DatabaseCardsHandler", "retornarCompactDecksComQuantidadeDeCarta : Main: " + qtd + " x " + c.getString(c.getColumnIndex(COLUNA_NOME)));

            }else if(sideboard){
                compactDeck.setQtdSide(compactDeck.getQtdSide() + qtd);
                Log.d("DatabaseCardsHandler", "retornarCompactDecksComQuantidadeDeCarta : Side: " + qtd + " x " + c.getString(c.getColumnIndex(COLUNA_NOME)));

            }else{
                Log.d("DatabaseCardsHandler", "retornarCompactDecksComQuantidadeDeCarta : Encontrada uma carta fantasma: " + qtd + " x " + c.getString(c.getColumnIndex(COLUNA_NOME)));
            }
            c.moveToNext();
        }

        db.close();
        c.close();

        return compactDeck;
    }




    public void editCardDeck (MtgCard card, Deck deck) {

        ContentValues values = new ContentValues();
        values.put(COLUNA_QUANTIDADE, card.getQuantity());
        values.put(COLUNA_OBSERVAÇOES, card.getObservations());
        values.put(COLUNA_CARD_MAINBOARD, card.isMainBoard());
        values.put(COLUNA_CARD_SIDEBOARD, card.isSideBoard());
        values.put(COLUNA_CARD_MAYBEBOARD, card.isMaybeboard());
        values.put(COLUNA_ULTIMA_ATUALIZACAO, card.getUltimaAtualizacao());


        SQLiteDatabase db = getWritableDatabase();
        if(card.isMainBoard())

            db.update(TABELA_CARDS + deck.getId(), values, String.format("%s=? AND %s =? AND %s=1", COLUNA_NOME, COLUNA_SET, COLUNA_CARD_MAINBOARD), new String[]{card.getName(), card.getSet()});
        else if(card.isSideBoard())
            db.update(TABELA_CARDS + deck.getId(), values,String.format("%s=? AND %s =? AND %s=1", COLUNA_NOME, COLUNA_SET, COLUNA_CARD_SIDEBOARD), new String[]{card.getName(), card.getSet()});
        else if(card.isMaybeboard())
            db.update(TABELA_CARDS + deck.getId(), values, String.format("%s=? AND %s =? AND %s=1", COLUNA_NOME, COLUNA_SET, COLUNA_CARD_MAYBEBOARD), new String[]{card.getName(), card.getSet()});

        db.close();

    }

    public void editCardDeck (MtgCard card, CompactDeck deck) {

        ContentValues values = new ContentValues();
        values.put(COLUNA_QUANTIDADE, card.getQuantity());
        values.put(COLUNA_OBSERVAÇOES, card.getObservations());
        values.put(COLUNA_CARD_MAINBOARD, card.isMainBoard());
        values.put(COLUNA_CARD_SIDEBOARD, card.isSideBoard());
        values.put(COLUNA_CARD_MAYBEBOARD, card.isMaybeboard());
        values.put(COLUNA_ULTIMA_ATUALIZACAO, card.getUltimaAtualizacao());


        SQLiteDatabase db = getWritableDatabase();
        if(card.isMainBoard())

            db.update(TABELA_CARDS + deck.getId(), values, String.format("%s=? AND %s =? AND %s=1", COLUNA_NOME, COLUNA_SET, COLUNA_CARD_MAINBOARD), new String[]{card.getName(), card.getSet()});
        else if(card.isSideBoard())
            db.update(TABELA_CARDS + deck.getId(), values,String.format("%s=? AND %s =? AND %s=1", COLUNA_NOME, COLUNA_SET, COLUNA_CARD_SIDEBOARD), new String[]{card.getName(), card.getSet()});
        else if(card.isMaybeboard())
            db.update(TABELA_CARDS + deck.getId(), values, String.format("%s=? AND %s =? AND %s=1", COLUNA_NOME, COLUNA_SET, COLUNA_CARD_MAYBEBOARD), new String[]{card.getName(), card.getSet()});

        db.close();

    }

    public void removeCardDeck(MtgCard card, Deck deck){

        SQLiteDatabase db = getWritableDatabase();
        String query = null;

        if(card.isMainBoard())
            query = String.format("DELETE FROM %s WHERE %s =? AND %s =? AND %s =1", TABELA_CARDS + deck.getId(), COLUNA_NOME, COLUNA_SET, COLUNA_CARD_MAINBOARD);
        else if(card.isSideBoard())
            query = String.format("DELETE FROM %s WHERE %s =? AND %s =? AND %s =1", TABELA_CARDS + deck.getId(), COLUNA_NOME, COLUNA_SET, COLUNA_CARD_SIDEBOARD);
        else if(card.isMaybeboard())
            query = String.format("DELETE FROM %s WHERE %s =? AND %s =? AND %s =1", TABELA_CARDS + deck.getId(), COLUNA_NOME, COLUNA_SET, COLUNA_CARD_MAYBEBOARD);

        db.execSQL(query, new String[] {card.getName(), card.getSet()});

        db.close();
    }

    public void editCardWishListGlobal(MtgCard card) {

        ContentValues values = new ContentValues();
        values.put(COLUNA_QUANTIDADE, card.getQuantity());
        values.put(COLUNA_OBSERVAÇOES, card.getObservations());
        values.put(COLUNA_CARD_MAINBOARD, card.isMainBoard());
        values.put(COLUNA_CARD_SIDEBOARD, card.isSideBoard());
        values.put(COLUNA_CARD_MAYBEBOARD, card.isMaybeboard());
        values.put(COLUNA_ULTIMA_ATUALIZACAO, card.getUltimaAtualizacao());

        SQLiteDatabase db = getWritableDatabase();
        db.update(TABELA_WISHLIST, values, COLUNA_NOME + "=? AND " + COLUNA_SET + "=?", new String[]{card.getName(), card.getSet()});
        db.close();

    }

    public boolean cardExistsInDeck(MtgCard card, Deck deck){

        SQLiteDatabase db = getReadableDatabase();
        String query = null;

        if(card.isMainBoard())
            query = String.format("SELECT * FROM %s WHERE %s =? AND %s =? AND %s =1", TABELA_CARDS + deck.getId(), COLUNA_NOME, COLUNA_SET, COLUNA_CARD_MAINBOARD);
        else if(card.isSideBoard())
            query = String.format("SELECT * FROM %s WHERE %s =? AND %s =? AND %s =1", TABELA_CARDS + deck.getId(), COLUNA_NOME, COLUNA_SET, COLUNA_CARD_SIDEBOARD);
        else if(card.isMaybeboard())
            query = String.format("SELECT * FROM %s WHERE %s =? AND %s =? AND %s =1", TABELA_CARDS + deck.getId(), COLUNA_NOME, COLUNA_SET, COLUNA_CARD_MAYBEBOARD);

        Cursor c = db.rawQuery(query, new String[]{card.getName(), card.getSet()});

        c.moveToLast();
        int count = c.getCount();

        c.close();
        db.close();

        return count > 0;


    }

    public boolean cardExistsInWishList(MtgCard card){

        SQLiteDatabase db = getReadableDatabase();

        String query = String.format("SELECT * FROM %s WHERE %s =? AND %s =?", TABELA_WISHLIST, COLUNA_NOME, COLUNA_SET);
        Cursor c = db.rawQuery(query, new String[]{card.getName(), card.getSet()});

        c.moveToLast();
        int count = c.getCount();

        c.close();
        db.close();

        return count > 0;


    }

    public int contarCardsDeck(Deck deck){

        String query = String.format("SELECT * FROM %s WHERE %s =1", TABELA_CARDS + deck.getId(), COLUNA_CARD_MAINBOARD);

        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.rawQuery(query, null);

        int count = 0;

        c.moveToFirst();
        while (!c.isAfterLast()){
            count += c.getInt(c.getColumnIndex(COLUNA_QUANTIDADE));
            c.moveToNext();
        }


        c.close();
        db.close();

        return count;
    }

    public int contarCardsDeckSide(Deck deck){

        String query = String.format("SELECT * FROM %s WHERE %s =1", TABELA_CARDS + deck.getId(), COLUNA_CARD_SIDEBOARD);

        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.rawQuery(query, null);

        int count = 0;

        c.moveToFirst();
        while (!c.isAfterLast()){
            count += c.getInt(c.getColumnIndex(COLUNA_QUANTIDADE));
            c.moveToNext();
        }


        c.close();
        db.close();

        return count;
    }



    public boolean cardExistsInDeck(MtgCard card, CompactDeck deck){

        SQLiteDatabase db = getReadableDatabase();
        String query = null;

        if(card.isMainBoard())
            query = String.format("SELECT * FROM %s WHERE %s =? AND %s =? AND %s =1", TABELA_CARDS + deck.getId(), COLUNA_NOME, COLUNA_SET, COLUNA_CARD_MAINBOARD);
        else if(card.isSideBoard())
            query = String.format("SELECT * FROM %s WHERE %s =? AND %s =? AND %s =1", TABELA_CARDS + deck.getId(), COLUNA_NOME, COLUNA_SET, COLUNA_CARD_SIDEBOARD);
        else if(card.isMaybeboard())
            query = String.format("SELECT * FROM %s WHERE %s =? AND %s =? AND %s =1", TABELA_CARDS + deck.getId(), COLUNA_NOME, COLUNA_SET, COLUNA_CARD_MAYBEBOARD);

        Cursor c = db.rawQuery(query, new String[]{card.getName(), card.getSet()});

        c.moveToLast();
        int count = c.getCount();

        c.close();
        db.close();

        return count > 0;


    }

    public void addCardDeck(MtgCard card, CompactDeck deck) {

        if(cardExistsInDeck(card, deck)) {
            card.setQuantity(retornarCartaDeck(card, deck).getQuantity() + card.getQuantity());
            editCardDeck(card, deck);
        }else {
            System.out.println("(DatabaseCardsHandler) addCardDeck - O card não existe nesse deck!");
            System.out.println("(DatabaseCardsHandler) addCardDeck - O card é: " + (card.isMainBoard() ? "MainBoard" : "SideBoard"));
            ContentValues values = new ContentValues();

            values.put(COLUNA_QUANTIDADE, card.getQuantity());
            values.put(COLUNA_OBSERVAÇOES, card.getObservations());
            values.put(COLUNA_NOME, card.getName());
            values.put(COLUNA_MULTIVERSE_ID, card.getMultiverseid());
            values.put(COLUNA_CORES, CardSerializer.serializeColors(card));
            values.put(COLUNA_ARTISTA, card.getArtist());
            values.put(COLUNA_CMC, card.getCmc());
            values.put(COLUNA_NUMERO, card.getNumber());
            values.put(COLUNA_IDENTIDADE_CORES, CardSerializer.serializeColorIdentity(card));
            values.put(COLUNA_FLAVOR, card.getFlavor());
            values.put(COLUNA_CUSTO_MANA, card.getManaCost());
            values.put(COLUNA_IMAGEM_URL, card.getImageUrl());
            values.put(COLUNA_LEGALIDADES, CardSerializer.serializeLegalities(card));
            values.put(COLUNA_NOMES, CardSerializer.serializeNames(card));
            values.put(COLUNA_PODER, card.getPower());
            values.put(COLUNA_RESISTÊNCIA, card.getToughness());
            values.put(COLUNA_IMPRESSOES, CardSerializer.serializePrintings(card));
            values.put(COLUNA_SET, card.getSet());
            values.put(COLUNA_SET_EXTENSO, card.getSetName());
            values.put(COLUNA_RARIDADE, card.getRarity());
            values.put(COLUNA_TEXTO, card.getText());
            values.put(COLUNA_TIPO, card.getType());
            values.put(COLUNA_TIPOS, CardSerializer.serializeTypes(card));
            values.put(COLUNA_SUBTIPOS, CardSerializer.serializeSubTypes(card));
            values.put(COLUNA_SUPERTIPOS, CardSerializer.serializeSuperTypes(card));
            values.put(COLUNA_PRECO_ALTO, card.getPriceHigh() == null ? 0 : card.getPriceHigh().doubleValue());
            values.put(COLUNA_PRECO_MEDIO, card.getPriceMid() == null ? 0 : card.getPriceMid().doubleValue());
            values.put(COLUNA_PRECO_BAIXO, card.getPriceLow() == null ? 0 : card.getPriceLow().doubleValue());
            values.put(COLUNA_CARD_MAINBOARD, (card.isMainBoard() ? 1 : 0));
            values.put(COLUNA_CARD_SIDEBOARD, (card.isSideBoard() ? 1 : 0));
            values.put(COLUNA_CARD_MAYBEBOARD, (card.isMaybeboard() ? 1 : 0));
            values.put(COLUNA_ULTIMA_ATUALIZACAO, card.getUltimaAtualizacao());


            SQLiteDatabase db = getWritableDatabase();
            db.insert(TABELA_CARDS + deck.getId(), null, values);
            db.close();
        }

    }

    public void addCardDeck(MtgCard card, Deck deck) {

        if(cardExistsInDeck(card, deck)) {
            card.setQuantity(retornarCartaDeck(card, deck).getQuantity() + card.getQuantity());
            editCardDeck(card, deck);
        }else {
            System.out.println("(DatabaseCardsHandler) addCardDeck - O card não existe nesse deck!");
            System.out.println("(DatabaseCardsHandler) addCardDeck - O card é: " + (card.isMainBoard() ? "MainBoard" : "SideBoard"));
            ContentValues values = new ContentValues();

            values.put(COLUNA_QUANTIDADE, card.getQuantity());
            values.put(COLUNA_OBSERVAÇOES, card.getObservations());
            values.put(COLUNA_NOME, card.getName());
            values.put(COLUNA_MULTIVERSE_ID, card.getMultiverseid());
            values.put(COLUNA_CORES, CardSerializer.serializeColors(card));
            values.put(COLUNA_ARTISTA, card.getArtist());
            values.put(COLUNA_CMC, card.getCmc());
            values.put(COLUNA_NUMERO, card.getNumber());
            values.put(COLUNA_IDENTIDADE_CORES, CardSerializer.serializeColorIdentity(card));
            values.put(COLUNA_FLAVOR, card.getFlavor());
            values.put(COLUNA_CUSTO_MANA, card.getManaCost());
            values.put(COLUNA_IMAGEM_URL, card.getImageUrl());
            values.put(COLUNA_LEGALIDADES, CardSerializer.serializeLegalities(card));
            values.put(COLUNA_NOMES, CardSerializer.serializeNames(card));
            values.put(COLUNA_PODER, card.getPower());
            values.put(COLUNA_RESISTÊNCIA, card.getToughness());
            values.put(COLUNA_IMPRESSOES, CardSerializer.serializePrintings(card));
            values.put(COLUNA_SET, card.getSet());
            values.put(COLUNA_SET_EXTENSO, card.getSetName());
            values.put(COLUNA_RARIDADE, card.getRarity());
            values.put(COLUNA_TEXTO, card.getText());
            values.put(COLUNA_TIPO, card.getType());
            values.put(COLUNA_TIPOS, CardSerializer.serializeTypes(card));
            values.put(COLUNA_SUBTIPOS, CardSerializer.serializeSubTypes(card));
            values.put(COLUNA_SUPERTIPOS, CardSerializer.serializeSuperTypes(card));
            values.put(COLUNA_PRECO_ALTO, card.getPriceHigh() == null ? 0 : card.getPriceHigh().doubleValue());
            values.put(COLUNA_PRECO_MEDIO, card.getPriceMid() == null ? 0 : card.getPriceMid().doubleValue());
            values.put(COLUNA_PRECO_BAIXO, card.getPriceLow() == null ? 0 : card.getPriceLow().doubleValue());
            values.put(COLUNA_CARD_MAINBOARD, (card.isMainBoard() ? 1 : 0));
            values.put(COLUNA_CARD_SIDEBOARD, (card.isSideBoard() ? 1 : 0));
            values.put(COLUNA_CARD_MAYBEBOARD, (card.isMaybeboard() ? 1 : 0));
            values.put(COLUNA_ULTIMA_ATUALIZACAO, card.getUltimaAtualizacao());


            SQLiteDatabase db = getWritableDatabase();
            db.insert(TABELA_CARDS + deck.getId(), null, values);
            db.close();
        }

    }

    public void addCardWishlistGlobal(MtgCard card) {

        ContentValues values = new ContentValues();
        values.put(COLUNA_QUANTIDADE, card.getQuantity());
        values.put(COLUNA_OBSERVAÇOES, card.getObservations());
        values.put(COLUNA_NOME, card.getName());
        values.put(COLUNA_MULTIVERSE_ID, card.getMultiverseid());
        values.put(COLUNA_CORES, CardSerializer.serializeColors(card));
        values.put(COLUNA_ARTISTA, card.getArtist());
        values.put(COLUNA_CMC, card.getCmc());
        values.put(COLUNA_NUMERO, card.getNumber());
        values.put(COLUNA_IDENTIDADE_CORES, CardSerializer.serializeColorIdentity(card));
        values.put(COLUNA_FLAVOR, card.getFlavor());
        values.put(COLUNA_CUSTO_MANA, card.getManaCost());
        values.put(COLUNA_IMAGEM_URL, card.getImageUrl());
        values.put(COLUNA_LEGALIDADES, CardSerializer.serializeLegalities(card));
        values.put(COLUNA_NOMES, CardSerializer.serializeNames(card));
        values.put(COLUNA_PODER, card.getPower());
        values.put(COLUNA_RESISTÊNCIA, card.getToughness());
        values.put(COLUNA_IMPRESSOES, CardSerializer.serializePrintings(card));
        values.put(COLUNA_SET, card.getSet());
        values.put(COLUNA_SET_EXTENSO, card.getSetName());
        values.put(COLUNA_RARIDADE, card.getRarity());
        values.put(COLUNA_TEXTO, card.getText());
        values.put(COLUNA_TIPO, card.getType());
        values.put(COLUNA_TIPOS, CardSerializer.serializeTypes(card));
        values.put(COLUNA_SUBTIPOS, CardSerializer.serializeSubTypes(card));
        values.put(COLUNA_SUPERTIPOS, CardSerializer.serializeSuperTypes(card));
        values.put(COLUNA_PRECO_ALTO, card.getPriceHigh() == null ? 0 : card.getPriceHigh().doubleValue());
        values.put(COLUNA_PRECO_MEDIO, card.getPriceMid() == null ? 0 : card.getPriceMid().doubleValue());
        values.put(COLUNA_PRECO_BAIXO, card.getPriceLow() == null ? 0 : card.getPriceLow().doubleValue());
        values.put(COLUNA_CARD_MAINBOARD, card.isMainBoard());
        values.put(COLUNA_CARD_SIDEBOARD, card.isSideBoard());
        values.put(COLUNA_CARD_MAYBEBOARD, card.isMaybeboard());
        values.put(COLUNA_ULTIMA_ATUALIZACAO, card.getUltimaAtualizacao());


        SQLiteDatabase db = getWritableDatabase();
        db.insert(TABELA_WISHLIST, null, values);


        db.close();


    }

    public void removerCardWishlistGlobal(MtgCard card) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABELA_WISHLIST, COLUNA_NOME + "=? AND " + COLUNA_SET + "=?", new String[]{card.getName(), card.getSet()});
        db.close();
    }


    public void excluirTabelaCardsDeck(int id){
        System.out.println("Deck id para exclusão é: " + id);
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_CARDS + id);
        db.close();
    }


}
