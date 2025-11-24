package com.renanrossi.mtgcounter;

import android.view.View;


public interface IContOperations {

    void removerContador(FragContador2 fragContador, boolean serializarPartida);
    void passarTurno(FragContador2 fragContador2);
    void scrollParentTo(int y);

    void setInfoJogadoresEmFrag(int fragId, String nomeJogador, Deck deck);

    int getRodada();
    int getVidaInicial();
    int getQtdContadores();
    int getActyId();

    int getIdContadorTokenTurno(int indexContador);
    int getIndexContadorTokenTurno();
    View getFragmentContainer();

    DatabaseDeckHandler requisitarDatabaseDeck();
    DatabaseJogadorHandler requisitarDatabaseJogador();

}
