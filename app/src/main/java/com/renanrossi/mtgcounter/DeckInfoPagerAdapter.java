package com.renanrossi.mtgcounter;


import android.content.Context;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;

import java.util.ArrayList;


public class DeckInfoPagerAdapter extends FragmentPagerAdapter{



    FragDeckResumo fragDeckResumo;
    FragContainerCardList fragDeckCardsList;
    FragDeckGraficos fragDeckGraficos;


    public DeckInfoPagerAdapter(FragmentManager fm) {
        super(fm);
    }

    @Override
    public Fragment getItem(int pos) {
        switch(pos) {

            case 0:
                fragDeckResumo = FragDeckResumo.newInstance();
                //fragDeckResumo.setCardsHandler(databaseCardsHandler);
                //fragDeckResumo.setDeckHandler(databaseDeckHandler);
                //fragDeckResumo.setDeck(deck);
                return fragDeckResumo;

            case 1:
               fragDeckCardsList = FragContainerCardList.newInstance();
                //fragDeckCardsList.setDatabaseCardsHandler(databaseCardsHandler);
                //fragDeckCardsList.setDatabaseDeckHandler(databaseDeckHandler);
               // fragDeckCardsList.setCardsListMain(cardsList);
                //fragDeckCardsList.setCardsListSide(cardsListSide);
                return fragDeckCardsList;

            case 2:
                fragDeckGraficos = FragDeckGraficos.newInstance();
                //fragDeckGraficos.refreshContent();
                return fragDeckGraficos;

            default:
                fragDeckResumo = FragDeckResumo.newInstance();
                return fragDeckResumo;
        }
    }

    public FragContainerCardList getFragContainerCardsList(){
        return fragDeckCardsList;
    }

    public FragDeckGraficos getFragDeckGraficos() {
        return fragDeckGraficos;
    }

    @Override
    public int getCount() {
        return 3;
    }
}
