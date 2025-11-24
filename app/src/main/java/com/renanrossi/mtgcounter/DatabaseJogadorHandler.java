package com.renanrossi.mtgcounter;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseJogadorHandler extends SQLiteOpenHelper {

    Context context;

    private static final int DATABASE_VERSION = ControleConstantes.V_DB_JOGADORES;
    private static final String DATABASE_NAME = "lista_dano.db";

    private static final String TABELA_DANO_JOGADOR = "tabela_dano_"; //Tabela de dano criada para cada jogador numa partida.

    private static final String COLUNA_DANO_ID = "_id";
    private static final String COLUNA_DANO_TIPO_VENENO = "tipo_dano_veneno";
    private static final String COLUNA_DANO_TOTAL = "dano";
    private static final String COLUNA_DANO_VIDA = "vida";
    private static final String COLUNA_DANO_RODADA = "rodada";


    private static final String TABELA_INFO_JOGADORES = "tabela_info_jogadores"; //Tabela única com as informações de todos os jogadores.

    private static final String COLUNA_JOGADOR_ID = "_id_jogador";
    private static final String COLUNA_JOGADOR_NOME = "nome_jogador";
    private static final String COLUNA_JOGADOR_DECK = "deck";
    private static final String COLUNA_JOGADOR_VIDA = "cont_vida";
    private static final String COLUNA_JOGADOR_VENENO = "cont_veneno";
    private static final String COLUNA_JOGADOR_ENERGIA = "cont_energia";
    private static final String COLUNA_JOGADOR_RODADA = "cont_rodada";
    private static final String COLUNA_JOGADOR_TEMPO = "tempo_turno";
    private static final String COLUNA_JOGADOR_TOKEN = "token_turno";
    private static final String COLUNA_JOGADOR_INICIANTE = "id_jogador_inicial"; //ID do jogador que iniciou a partida, para contabilização da rodada;
    private static final String COLUNA_JOGADOR_EXCLUÍDO = "jogador_excluido";

    public DatabaseJogadorHandler(Context context, String name, SQLiteDatabase.CursorFactory factory, int version) {
        super(context, DATABASE_NAME, factory, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_DANO_JOGADOR);
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_INFO_JOGADORES);
        onCreate(db);
    }

    public void addTabelaJogadores(){
        SQLiteDatabase db = getWritableDatabase();

        //Criar tabela de lista de informações de jogadores (uma única para todos os jogadores), caso não exista.
        String queryInfo = String.format("CREATE TABLE IF NOT EXISTS %s " +
                "( " +
                "%s INTEGER, " +
                "%s TEXT, " +
                "%s TEXT, " +
                "%s INTEGER, " +
                "%s INTEGER, " +
                "%s INTEGER, " +
                "%s INTEGER, " +
                "%s INTEGER, " +
                "%s TEXT, " +
                "%s INTEGER, " +
                "%s INTEGER" +
                ");", (TABELA_INFO_JOGADORES), COLUNA_JOGADOR_ID, COLUNA_JOGADOR_NOME, COLUNA_JOGADOR_DECK, COLUNA_JOGADOR_VIDA, COLUNA_JOGADOR_VENENO, COLUNA_JOGADOR_ENERGIA, COLUNA_JOGADOR_RODADA, COLUNA_JOGADOR_TEMPO, COLUNA_JOGADOR_TOKEN, COLUNA_JOGADOR_INICIANTE, COLUNA_JOGADOR_EXCLUÍDO);
        db.execSQL(queryInfo);

        db.close();
    }


    public void addTabelaJogadorDano(int idJogador) {
        SQLiteDatabase db = getWritableDatabase();

        System.out.println("(DatabaseJogadorHandler) Adicionando a tabela de danos para o jogador " + idJogador);

        //Criar tabela de lista de dano (para cada jogador), caso não exista.
        String queryDano = String.format("CREATE TABLE IF NOT EXISTS %s " +
                        "( " +
                        "%s INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "%s INTEGER, " +
                        "%s INTEGER, " +
                        "%s INTEGER, " +
                        "%s INTEGER " +
                        ");"
                ,
                (TABELA_DANO_JOGADOR + idJogador), COLUNA_DANO_ID, COLUNA_DANO_RODADA, COLUNA_DANO_TOTAL, COLUNA_DANO_VIDA, COLUNA_DANO_TIPO_VENENO);
        db.execSQL(queryDano);

        System.out.println("(DatabaseJogadorHandler) Criada a tabela " + TABELA_DANO_JOGADOR + idJogador);

        db.close();


    }

    //############################ MANIPULAÇÃO DE INFORMAÇÕES DO JOGADOR #########################################################

    public boolean existeContadorSalvo(FragContador2 fragContador){
        SQLiteDatabase db = getReadableDatabase();
        String query = String.format("SELECT * FROM %s WHERE %s = ? AND %s = ?", TABELA_INFO_JOGADORES, COLUNA_JOGADOR_ID, COLUNA_JOGADOR_EXCLUÍDO);
        Cursor c = db.rawQuery(query, new String[] {String.valueOf(fragContador.getFragId()) , "0"});

        if(c.getCount() == 0)
        {
            c.close();
            db.close();
            return false;
        }

        c.close();
        db.close();

        return true;

    }

    public void salvarContador(FragContador2 fragContador){

        addTabelaJogadorDano(fragContador.getFragId());

        ContentValues values = new ContentValues();

        values.put(COLUNA_JOGADOR_ID, fragContador.getFragId());
        values.put(COLUNA_JOGADOR_NOME, fragContador.getNomeJogador());
        values.put(COLUNA_JOGADOR_DECK, fragContador.getInfoDeckSerial());
        values.put(COLUNA_JOGADOR_VIDA, fragContador.getQtdVida());
        values.put(COLUNA_JOGADOR_VENENO, fragContador.getQtdVeneno());
        values.put(COLUNA_JOGADOR_ENERGIA, fragContador.getQtdEnergia());
        values.put(COLUNA_JOGADOR_RODADA, fragContador.getRodada());
        values.put(COLUNA_JOGADOR_TOKEN, fragContador.isTokenTurno()? 1 : 0);
        values.put(COLUNA_JOGADOR_INICIANTE, fragContador.isTokenJogadorInicial()? 1 : 0);
        values.put(COLUNA_JOGADOR_TEMPO, fragContador.getContTempoJogo());
        values.put(COLUNA_JOGADOR_EXCLUÍDO, fragContador.isJogadorExcluido() ? 1 : 0);

        SQLiteDatabase db = getWritableDatabase();


        db.insert(TABELA_INFO_JOGADORES, null, values);

        salvarListaDano(fragContador);

        db.close();
    }

    public void atualizarContador(FragContador2 fragContador){
        ContentValues values = new ContentValues();

        values.put(COLUNA_JOGADOR_ID, fragContador.getFragId());
        values.put(COLUNA_JOGADOR_NOME, fragContador.getNomeJogador());
        values.put(COLUNA_JOGADOR_DECK, fragContador.getInfoDeckSerial());
        values.put(COLUNA_JOGADOR_VIDA, fragContador.getQtdVida());
        values.put(COLUNA_JOGADOR_VENENO, fragContador.getQtdVeneno());
        values.put(COLUNA_JOGADOR_ENERGIA, fragContador.getQtdEnergia());
        values.put(COLUNA_JOGADOR_RODADA, fragContador.getRodada());
        values.put(COLUNA_JOGADOR_TOKEN, fragContador.isTokenTurno()? 1 : 0);
        values.put(COLUNA_JOGADOR_INICIANTE, fragContador.isTokenJogadorInicial()? 1 : 0);
        values.put(COLUNA_JOGADOR_TEMPO, fragContador.getContTempoJogo());
        values.put(COLUNA_JOGADOR_EXCLUÍDO, fragContador.isJogadorExcluido() ? 1 : 0);

        SQLiteDatabase db = getWritableDatabase();
        String query = String.format("%s = (SELECT %s FROM %s)", COLUNA_JOGADOR_ID, fragContador.getFragId(), TABELA_INFO_JOGADORES);
        db.update(TABELA_INFO_JOGADORES, values, query, null);
        db.close();

        atualizarListaDano(fragContador);
    }


    public void salvarContadorIniciante(FragContador2 fragContador){

        ContentValues values = new ContentValues();

        values.put(COLUNA_JOGADOR_INICIANTE, fragContador.getFragId());

        SQLiteDatabase db = getWritableDatabase();
        String query = String.format("%s = (SELECT %s FROM %s)", COLUNA_JOGADOR_ID, fragContador.getFragId(), TABELA_INFO_JOGADORES);
        db.update(TABELA_INFO_JOGADORES, values, query, null);

        db.close();

    }

    public void adicionarContadorExcluido(){

    }

    public void removerContador(FragContador2 fragContador){
        SQLiteDatabase db = getWritableDatabase();

        String query = String.format("%s = (SELECT %s FROM %s)", COLUNA_JOGADOR_ID, fragContador.getFragId(), TABELA_INFO_JOGADORES);
        db.delete(TABELA_INFO_JOGADORES, query, null);

        query = String.format("DROP TABLE IF EXISTS %s", TABELA_DANO_JOGADOR + fragContador.getFragId());
        db.execSQL(query);

        db.close();
    }

    public ArrayList <FragContador2> carregarContadores(){

        ArrayList<FragContador2> listaContadores = new ArrayList<>();

        FragContador2 auxFragContador;

        String query = String.format("SELECT * FROM %s WHERE %s = ?", TABELA_INFO_JOGADORES, COLUNA_JOGADOR_EXCLUÍDO);
        SQLiteDatabase db = getReadableDatabase();
        Cursor c =  db.rawQuery(query, new String[]{"0"});

        if (c.getCount() == 0) {
            c.close();
            db.close();
            return listaContadores;
        }

        c.moveToFirst();

        while (!c.isAfterLast()){
            auxFragContador = new FragContador2();
            listaContadores.add(auxFragContador);

            auxFragContador.setFragId(c.getInt(c.getColumnIndex(COLUNA_JOGADOR_ID)));
            auxFragContador.setNomeJogador(c.getString(c.getColumnIndex(COLUNA_JOGADOR_NOME)));
            auxFragContador.setInfoDeckSerial(c.getString(c.getColumnIndex(COLUNA_JOGADOR_DECK)));
            auxFragContador.setQtdVida(c.getInt(c.getColumnIndex(COLUNA_JOGADOR_VIDA)));
            auxFragContador.setQtdVeneno(c.getInt(c.getColumnIndex(COLUNA_JOGADOR_VENENO)));
            auxFragContador.setQtdEnergia(c.getInt(c.getColumnIndex(COLUNA_JOGADOR_ENERGIA)));
            auxFragContador.setTokenTurno(c.getInt(c.getColumnIndex(COLUNA_JOGADOR_TOKEN)) == 1);
            auxFragContador.setJogadorExcluido(c.getInt(c.getColumnIndex(COLUNA_JOGADOR_EXCLUÍDO)) == 1);
            auxFragContador.setTokenJogadorInicial(c.getInt(c.getColumnIndex(COLUNA_JOGADOR_INICIANTE)) == 1);
            auxFragContador.setRodada(c.getInt(c.getColumnIndex(COLUNA_JOGADOR_RODADA)));
            auxFragContador.setContTempoJogo(c.getLong(c.getColumnIndex(COLUNA_JOGADOR_TEMPO)));
            auxFragContador.setListaDano(carregarListaDano(auxFragContador));

            c.moveToNext();
        }

        c.close();
        db.close();

        return listaContadores;

    }

    public ArrayList <FragContador2>  carregarContadoresExcluidos(){

        ArrayList<FragContador2> listaContadores = new ArrayList<>();

        FragContador2 auxFragContador;

        String query = String.format("SELECT * FROM %s WHERE %s = ?", TABELA_INFO_JOGADORES, COLUNA_JOGADOR_EXCLUÍDO);
        SQLiteDatabase db = getReadableDatabase();
        Cursor c =  db.rawQuery(query, new String[]{"1"});

        if (c.getCount() == 0) {
            c.close();
            db.close();
            return listaContadores;
        }

        c.moveToFirst();

        while (!c.isAfterLast()){
            auxFragContador = new FragContador2();
            listaContadores.add(auxFragContador);

            auxFragContador.setFragId(c.getInt(c.getColumnIndex(COLUNA_JOGADOR_ID)));
            auxFragContador.setNomeJogador(c.getString(c.getColumnIndex(COLUNA_JOGADOR_NOME)));
            auxFragContador.setInfoDeckSerial(c.getString(c.getColumnIndex(COLUNA_JOGADOR_DECK)));
            auxFragContador.setQtdVida(c.getInt(c.getColumnIndex(COLUNA_JOGADOR_VIDA)));
            auxFragContador.setQtdVeneno(c.getInt(c.getColumnIndex(COLUNA_JOGADOR_VENENO)));
            auxFragContador.setQtdEnergia(c.getInt(c.getColumnIndex(COLUNA_JOGADOR_ENERGIA)));
            auxFragContador.setTokenTurno(c.getInt(c.getColumnIndex(COLUNA_JOGADOR_TOKEN)) == 1);
            auxFragContador.setJogadorExcluido(c.getInt(c.getColumnIndex(COLUNA_JOGADOR_EXCLUÍDO)) == 1);
            auxFragContador.setTokenJogadorInicial(c.getInt(c.getColumnIndex(COLUNA_JOGADOR_INICIANTE)) == 1);
            auxFragContador.setRodada(c.getInt(c.getColumnIndex(COLUNA_JOGADOR_RODADA)));
            auxFragContador.setContTempoJogo(c.getLong(c.getColumnIndex(COLUNA_JOGADOR_TEMPO)));
            auxFragContador.setListaDano(carregarListaDano(auxFragContador));

            c.moveToNext();
        }

        c.close();
        db.close();

        return listaContadores;
    }





    public void salvarListaDano(FragContador2 fragContador){


        SQLiteDatabase db = getWritableDatabase();
        ContentValues values;

        for(DanoContador dano : fragContador.getListaDano()){
            values = new ContentValues();
            values.put(COLUNA_DANO_RODADA, dano.getRodada());
            values.put(COLUNA_DANO_TIPO_VENENO, dano.isDanoTipoVeneno()? 1 : 0);
            values.put(COLUNA_DANO_TOTAL, dano.getDanoDigitado());
            values.put(COLUNA_DANO_VIDA, dano.getVidaTotal());

            db.insert(TABELA_DANO_JOGADOR + fragContador.getFragId(), null, values);
        }

        System.out.println("(DatabaseJogadorHandler) A tabela de danos foi salva para o jogador " + fragContador.getFragId());
        db.close();
    }

    public void atualizarListaDano(FragContador2 fragContador){
        String query = String.format("SELECT %s FROM %s", COLUNA_DANO_ID, TABELA_DANO_JOGADOR + fragContador.getFragId());
        SQLiteDatabase db = getWritableDatabase();
        Cursor c = db.rawQuery(query, null);
        c.moveToLast();

        ContentValues values;

        for(int i = c.getCount(); i < fragContador.getListaDano().size(); i++){
            values = new ContentValues();
            DanoContador auxDano = fragContador.getListaDano().get(i);

            values.put(COLUNA_DANO_RODADA, auxDano.getRodada());
            values.put(COLUNA_DANO_TOTAL, auxDano.getDanoDigitado());
            values.put(COLUNA_DANO_VIDA, auxDano.getVidaTotal());
            values.put(COLUNA_DANO_TIPO_VENENO, auxDano.isDanoTipoVeneno() ? 1 : 0);

            db.insert(TABELA_DANO_JOGADOR + fragContador.getFragId(), null, values);
        }
        c.close();
        db.close();


    }

    public ArrayList <DanoContador> carregarListaDano(FragContador2 fragContador){
        ArrayList <DanoContador> listaDano = new ArrayList<>();

        String query = String.format("SELECT * FROM %s", TABELA_DANO_JOGADOR + fragContador.getFragId());
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(query, null);

        if(c.getCount() == 0){

            c.close();
            db.close();

            return listaDano;
        }

        c.moveToFirst();
        DanoContador auxDano;

        while (!c.isAfterLast()){
            auxDano = new DanoContador();
            listaDano.add(auxDano);

            auxDano.setDanoDigitado(c.getInt(c.getColumnIndex(COLUNA_DANO_TOTAL)));
            auxDano.setVidaTotal(c.getInt(c.getColumnIndex(COLUNA_DANO_VIDA)));
            auxDano.setRodada(c.getInt(c.getColumnIndex(COLUNA_DANO_RODADA)));
            auxDano.setDanoTipoVeneno(c.getInt(c.getColumnIndex(COLUNA_DANO_TIPO_VENENO)) == 1);
            c.moveToNext();

        }

        c.close();
        db.close();
        return listaDano;


    }


















/*

    //Old;
    public void addInfo(int idJogador, Contador contador) {
        ContentValues values = new ContentValues();

        values.put(COLUNA_JOGADOR_ID, idJogador);
        values.put(COLUNA_JOGADOR_NOME, contador.getNome());
        values.put(COLUNA_JOGADOR_DECK, contador.getNomeDeck());
        values.put(COLUNA_JOGADOR_VIDA, contador.getVida());
        values.put(COLUNA_JOGADOR_VENENO, contador.getVeneno());
        values.put(COLUNA_JOGADOR_RODADA, contador.getTurno());
        values.put(COLUNA_JOGADOR_TEMPO, contador.getTempo());
        values.put(COLUNA_JOGADOR_TOKEN, contador.getTokenTurno());
        values.put(COLUNA_JOGADOR_INICIANTE, (contador.getTokenPrimeiroJogadorDaPartida() ? contador.getIdJogador() : -1)); //CHECA SE ESTE É O JOGADOR QUE INICIOU O JOGO, SE SIM, SALVA O ID DO MESMO. CASO CONTRÁRIO, SALVA -1.

        SQLiteDatabase db = getWritableDatabase();
        db.insert(TABELA_INFO_JOGADORES, null, values);

        db.close();
    }

    public void editInfo(int idJogador, Contador contador) {
        ContentValues values = new ContentValues();

        values.put(COLUNA_JOGADOR_NOME, contador.getNome());
        values.put(COLUNA_JOGADOR_DECK, contador.getNomeDeck());
        values.put(COLUNA_JOGADOR_VIDA, contador.getVida());
        values.put(COLUNA_JOGADOR_VENENO, contador.getVeneno());
        values.put(COLUNA_JOGADOR_RODADA, contador.getTurno());
        values.put(COLUNA_JOGADOR_TEMPO, contador.getTempo());
        values.put(COLUNA_JOGADOR_TOKEN, contador.getTokenTurnoInt());
        values.put(COLUNA_JOGADOR_INICIANTE, (contador.getTokenPrimeiroJogadorDaPartida() ? contador.getIdJogador() : -1));

        SQLiteDatabase db = getWritableDatabase();
        String query = String.format("%s = (SELECT %s FROM %s)", COLUNA_JOGADOR_ID, idJogador, TABELA_INFO_JOGADORES);
        db.update((TABELA_INFO_JOGADORES), values, query, null);

        db.close();
    }

    public boolean encontrarIdJogador(int idJogador) {

        SQLiteDatabase db = getReadableDatabase();

        String query = String.format("SELECT * FROM %s WHERE %s = ?;", TABELA_INFO_JOGADORES, COLUNA_JOGADOR_ID);
        String[] args = new String[]{String.valueOf(idJogador)};
        Cursor c = db.rawQuery(query, args);
        c.moveToFirst();


        if (c.getCount() == 0) {
            c.close();
            db.close();

            return false;
        }
        c.close();
        db.close();

        return true;
    }

    public Contador restaurarContador(int idJogador) {

        SQLiteDatabase db = getReadableDatabase();

        String query = String.format("SELECT * FROM %s WHERE %s = ?;", TABELA_INFO_JOGADORES, COLUNA_JOGADOR_ID);
        String[] args = new String[]{String.valueOf(idJogador)};

        Cursor c = db.rawQuery(query, args);
        c.moveToFirst();

        // Cria um nvo contador e armazena nele, as iformações restauradas da tabela
        Contador contador = new Contador(c.getString(c.getColumnIndex(COLUNA_JOGADOR_NOME)),
                c.getString(c.getColumnIndex(COLUNA_JOGADOR_DECK)),
                c.getInt(c.getColumnIndex(COLUNA_JOGADOR_VIDA)),
                c.getInt(c.getColumnIndex(COLUNA_JOGADOR_VENENO)),
                c.getInt(c.getColumnIndex(COLUNA_JOGADOR_RODADA)),
                c.getLong(c.getColumnIndex(COLUNA_JOGADOR_TEMPO)),
                c.getInt(c.getColumnIndex(COLUNA_JOGADOR_TOKEN)),
                c.getInt(c.getColumnIndex(COLUNA_JOGADOR_INICIANTE)));

        c.close();
        db.close();

        return contador;
    }


    //############################ MANIPULAÇÃO DE INFORMAÇÕES DOS REGISTROS DOS JOGADORES #######################################################


    public void addRegistro(Registro registro, String idJogador) {
        ContentValues values = new ContentValues();

        values.put(COLUNA_DANO_RODADA, registro.getRodada());

        if (registro.getDanoÉVeneno()) {
            values.put(COLUNA_DANO_VENENO, registro.getVenenoSofrido());
            values.put(COLUNA_VIDA_VENENO, registro.getVidaVeneno());
        } else {
            values.put(COLUNA_DANO_TOTAL, registro.getDanoSofrido());
            values.put(COLUNA_DANO_VIDA, registro.getVida());
        }

        SQLiteDatabase db = getWritableDatabase();
        db.insert(TABELA_DANO_JOGADOR + idJogador, null, values);
        db.close();
    }


    public void deletarTodosOsRegistros(String idJogador) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABELA_DANO_JOGADOR + idJogador, null, null);
        db.close();
    }


    public ArrayList<Registro> restaurarRegistros(String idJogador) {
        ArrayList<Registro> results = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String query = "SELECT * FROM " + (TABELA_DANO_JOGADOR + idJogador);

        Cursor c = db.rawQuery(query, null);
        c.moveToFirst();

        while (!c.isAfterLast()) {
            Registro aux = new Registro();

            if (c.getInt(c.getColumnIndex(COLUNA_DANO_VENENO)) > 0) {
                aux.setDanoÉVeneno(true);
                aux.setVenenoSofrido(c.getInt(c.getColumnIndex(COLUNA_DANO_VENENO)));
                aux.setVidaVeneno(c.getInt(c.getColumnIndex(COLUNA_VIDA_VENENO)));
            } else {
                aux.setDanoSofrido(c.getInt(c.getColumnIndex(COLUNA_DANO_TOTAL)));
                aux.setVida(aux.getDanoSofrido(), c.getInt(c.getColumnIndex(COLUNA_DANO_VIDA)));
            }

            results.add(aux);
            c.moveToNext();
        }
        c.close();
        db.close();
        return results;
    }

    */

}

