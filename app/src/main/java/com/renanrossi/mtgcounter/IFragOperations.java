package com.renanrossi.mtgcounter;


import java.util.ArrayList;

public interface IFragOperations {


    void onItemSelected(int position);

    void onShowMoreCardsClicked();

    void refreshPagerCards();

    ArrayList<Partida> retornarPartidas();

    Deck getDeck();

    boolean getEstadoAuxiliar();

    void removeCardFromList(MtgCard card);

    void setThumbDeck(MtgCard card);

    int getActivityId();

    void pesquisarCartas(ArrayList <String> filtros);

    ArrayList<MtgCard> requisitarListaCartas();

    ArrayList<MtgCard> requisitarListaCartasSide();

    DatabasePartidas requisitarDatabasePartidas();

    DatabaseCardsHandler requisitarDatabaseCards();

    DatabasePreferencias requisitarDatabasePreferencias();

    DatabaseDeckHandler requisitarDatabasedeck();

}
