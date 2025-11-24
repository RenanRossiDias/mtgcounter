package com.renanrossi.mtgcounter;

import android.content.Context;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import android.util.SparseArray;
import android.view.ViewGroup;

import java.util.ArrayList;



public class CardsDeckPagerAdapter extends FragmentPagerAdapter implements IFragOperations{
   // SparseArray<Fragment> registeredFragments = new SparseArray<Fragment>();
    private DatabaseCardsHandler cardsHandler;
    private DatabaseDeckHandler deckHandler;
    private ArrayList<MtgCard> cardsList;
    private Deck deck;

    IFragOperations iFragOperations;

    FragCardsList fragCardsList;
    FragContainerDetalhesCarta fragContainerDetalhesCarta;


    public CardsDeckPagerAdapter(FragmentManager fm, Context context, DatabaseCardsHandler cardsHandler, DatabaseDeckHandler deckHandler, ArrayList<MtgCard> cardsList, Deck deck) {
        super(fm);
        iFragOperations = (IFragOperations) context;
        this.cardsHandler = cardsHandler;
        this.deckHandler = deckHandler;
        this.cardsList = cardsList;
        this.deck = deck;
    }



    @Override
    public Fragment getItem(int pos) {
        switch(pos) {

            case 0:
                fragCardsList = FragCardsList.newInstance(false);
                fragCardsList.setCardsHandler(cardsHandler);
                fragCardsList.setDeckHandler(deckHandler);
                fragCardsList.setCardsList(cardsList);
                return fragCardsList;
            case 1:
                fragContainerDetalhesCarta = FragContainerDetalhesCarta.newInstance();
                fragContainerDetalhesCarta.setCardsHandler(cardsHandler);
                fragContainerDetalhesCarta.setDeckHandler(deckHandler);
               fragContainerDetalhesCarta.setCardsList(cardsList);
               fragContainerDetalhesCarta.setDeck(deck);
                return fragContainerDetalhesCarta;
            default:
                fragCardsList = FragCardsList.newInstance(false);
                fragCardsList.setCardsHandler(cardsHandler);
                fragCardsList.setDeckHandler(deckHandler);
                fragCardsList.setCardsList(cardsList);
                return fragCardsList;
        }
    }

    @Override
    public Object instantiateItem(ViewGroup container, int position) {
        Fragment fragment = (Fragment) super.instantiateItem(container, position);
       // registeredFragments.put(position, fragment);
        return fragment;
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        //registeredFragments.remove(position);
        super.destroyItem(container, position, object);

    }



    @Override
    public long getItemId(int position) {
        return super.getItemId(position);
    }


    @Override
    public int getCount() {
        return 2;
    }



    public DatabaseCardsHandler getCardsHandler(){
        return this.cardsHandler;
    }

    public DatabaseDeckHandler deckHandler(){
        return this.deckHandler;
    }

    public ArrayList <MtgCard> getCardsList(){
        return this.cardsList;
    }

    public void setFragContainerDetalhesCartaPosition(int position){
        fragContainerDetalhesCarta.setCardPosition(position);
    }

    @Override
    public void onItemSelected(int position) {
        iFragOperations.onItemSelected(position);
    }

    @Override
    public void onShowMoreCardsClicked() {

    }

    @Override
    public void refreshPagerCards() {
        fragCardsList.refreshPagerCards();
        fragContainerDetalhesCarta.refreshPagerCards();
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
        return 0;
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
        return null;
    }

    @Override
    public DatabasePreferencias requisitarDatabasePreferencias() {
        return null;
    }

    @Override
    public DatabaseDeckHandler requisitarDatabasedeck() {
        return null;
    }
}


