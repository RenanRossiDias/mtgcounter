package com.renanrossi.mtgcounter;

import android.os.AsyncTask;
import android.os.Parcel;
import android.os.Parcelable;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.util.SparseArray;
import android.view.ViewGroup;

import java.util.ArrayList;



public class CardsFragPagerAdapter extends FragmentStatePagerAdapter {

    private ArrayList<MtgCard> cardsList;


    public CardsFragPagerAdapter(FragmentManager fm, ArrayList<MtgCard> cardsList) {
        super(fm);
        this.cardsList = cardsList;
    }


    @Override
    public Fragment getItem(int position) {
            FragDetalhesCarta fragDetalhesCarta = new FragDetalhesCarta();
            fragDetalhesCarta.setFragMtgCard(cardsList.get(position));
            return fragDetalhesCarta;
    }

    @Override
    public Object instantiateItem(ViewGroup container, int position) {
            return super.instantiateItem(container, position);
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        super.destroyItem(container, position, object);
    }


    @Override
    public int getItemPosition(Object object) {
        //return super.getItemPosition(object); // <<< ----------- SE DER BUG, REMOVER ESTA LINHA E DESCOMENTAR A DE BAIXO;
        return POSITION_NONE; //SÓ ISSO JÁ GARANTE QUE O ADAPTER VAI ATUALIZAR SOZINHO TODA VEZ QUE ALGUM ELEMENTO FOR ALTERADO.

    }

    @Override
    public float getPageWidth(int position) {
        return 1;
    }

    @Override
    public int getCount() {
        return cardsList.size();
    }

    @Override
    public void startUpdate(ViewGroup container) {
        super.startUpdate(container);
    }



    //ASYNC TASKS -----------------------------------------------------



}
