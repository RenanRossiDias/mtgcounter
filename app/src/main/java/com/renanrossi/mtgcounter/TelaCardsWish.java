package com.renanrossi.mtgcounter;

import android.content.Intent;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentActivity;

import java.util.ArrayList;
import java.util.ResourceBundle;


public class TelaCardsWish extends FragmentActivity implements IFragOperations{


    SwipedViewPager pager;
    private DatabaseCardsHandler cardsHandler;
    private DatabaseDeckHandler deckHandler;
    private ArrayList<MtgCard> cardsList;
    private FragContainerDetalhesCarta fragContainerDetalhesCarta;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wishlist);

        cardsHandler = new DatabaseCardsHandler(this, null, null, ControleConstantes.V_DB_CARDS);
        cardsHandler.criarTabelaWishlistGlobal();

        deckHandler = new DatabaseDeckHandler(this, null, null, ControleConstantes.V_DB_DECKS);
        deckHandler.addTabelaDecks();

        cardsList = cardsHandler.retornarCartasWishlistGlobal();

        pager = (SwipedViewPager) findViewById(R.id.viewCartaPager);
        pager.setPagingEnabled(false);
        pager.setAdapter(new CardWishPagerAdapter(getSupportFragmentManager(), cardsHandler, deckHandler, cardsList));
    }


    @Override
    protected void onResumeFragments() {
        super.onResumeFragments();
    }


    @Override
    protected void onPostResume() {
        super.onPostResume();

    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    public DatabaseCardsHandler getCardsHandler(){
        return this.cardsHandler;
    }

    public DatabaseDeckHandler getDeckHandler(){
        return this.deckHandler;
    }



    public void retornarParaResultados() {
        pager.setCurrentItem(0, true);
    }



    @Override
    public void onBackPressed() {
        switch (pager.getCurrentItem()) {
            case 1:
                retornarParaResultados();
                break;
            case 0:
            default:
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                startActivity(intent);
                finish();
        }
    }



    @Override
    public void onItemSelected(int position) {
        //fragContainerDetalhesCarta = (FragContainerDetalhesCarta) getSupportFragmentManager().findFragmentByTag("android:switcher:" + R.id.viewCartaPager + ":1");
        //fragContainerDetalhesCarta.setCardPosition(position);
        ((CardWishPagerAdapter)(pager.getAdapter())).setFragContainerDetalhesCartaPosition(position);
        pager.setCurrentItem(1, true);
    }

    @Override
    public void onShowMoreCardsClicked() {

    }

    @Override
    public void refreshPagerCards() {

    }

    @Override
    public ArrayList<Partida> retornarPartidas() {
        return null;
    }

    @Override
    public Deck getDeck() {
        return null;
    }

    @Override
    public boolean getEstadoAuxiliar() {
        return false;
    }

    @Override
    public void removeCardFromList(MtgCard card) {

    }

    @Override
    public void setThumbDeck(MtgCard card) {

    }

    @Override
    public int getActivityId() {
        return ControleConstantes.ACT_ID_LISTA_DESEJOS;
    }

    @Override
    public void pesquisarCartas(ArrayList<String> filtros) {

    }

    @Override
    public ArrayList<MtgCard> requisitarListaCartas() {
        return null;
    }

    @Override
    public ArrayList<MtgCard> requisitarListaCartasSide() {
        return null;
    }

    @Override
    public DatabasePartidas requisitarDatabasePartidas() {
        return null;
    }

    @Override
    public DatabaseCardsHandler requisitarDatabaseCards() {
        return cardsHandler;
    }

    @Override
    public DatabasePreferencias requisitarDatabasePreferencias() {
        return null;
    }

    @Override
    public DatabaseDeckHandler requisitarDatabasedeck() {
        return deckHandler;
    }

}
