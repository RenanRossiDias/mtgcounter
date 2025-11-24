package com.renanrossi.mtgcounter;

import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import android.util.SparseArray;
import android.view.ViewGroup;

import java.util.ArrayList;


public class CardWishPagerAdapter extends FragmentPagerAdapter {



    SparseArray<Fragment> registeredFragments = new SparseArray<Fragment>();
    private DatabaseCardsHandler cardsHandler;
    private DatabaseDeckHandler deckHandler;
    private ArrayList<MtgCard> cardsList;

    FragCardsList fragCardsList;
    FragContainerDetalhesCarta fragContainerDetalhesCarta;

    public CardWishPagerAdapter(FragmentManager fm, DatabaseCardsHandler cardsHandler, DatabaseDeckHandler deckHandler, ArrayList<MtgCard> cardsList) {
        super(fm);
        this.cardsHandler = cardsHandler;
        this.deckHandler = deckHandler;
        this.cardsList = cardsList;
    }

    @Override
    public Fragment getItem(int pos) {
        switch(pos) {

            case 0:
                fragCardsList = FragCardsList.newInstance(true);
                fragCardsList.setCardsHandler(cardsHandler);
                fragCardsList.setDeckHandler(deckHandler);
                fragCardsList.setCardsList(cardsList);
                return fragCardsList;
            case 1:
                fragContainerDetalhesCarta = FragContainerDetalhesCarta.newInstance();
                fragContainerDetalhesCarta.setCardsHandler(cardsHandler);
                fragContainerDetalhesCarta.setDeckHandler(deckHandler);
                fragContainerDetalhesCarta.setCardsList(cardsList);
                return fragContainerDetalhesCarta;
            default:
                fragCardsList = FragCardsList.newInstance(true);
                fragCardsList.setCardsHandler(cardsHandler);
                fragCardsList.setDeckHandler(deckHandler);
                fragCardsList.setCardsList(cardsList);
                return fragCardsList;
        }
    }

    @Override
    public Object instantiateItem(ViewGroup container, int position) {
        Fragment fragment = (Fragment) super.instantiateItem(container, position);
        registeredFragments.put(position, fragment);
        return fragment;
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        registeredFragments.remove(position);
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
}
