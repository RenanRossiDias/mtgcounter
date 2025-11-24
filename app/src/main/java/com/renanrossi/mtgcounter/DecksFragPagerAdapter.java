package com.renanrossi.mtgcounter;

import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.util.SparseArray;
import android.view.ViewGroup;

import java.util.ArrayList;


public class DecksFragPagerAdapter extends FragmentStatePagerAdapter {



    //private SparseArray<Fragment> registeredFragments = new SparseArray<Fragment>();
    private ArrayList<Deck> decks;


    public DecksFragPagerAdapter(FragmentManager fm, ArrayList <Deck> decks) {
        super(fm);
        this.decks = decks;
    }



    @Override
    public Fragment getItem(int pos) {
        FragDeck fragDeck = new FragDeck();
        fragDeck.setFragmentDeck(decks.get(pos));
        fragDeck.setFragmentId(pos);
       return fragDeck;
    }

    @Override
    public int getItemPosition(Object object) {
        return POSITION_NONE; //SÓ ISSO JÁ GARANTE QUE O ADAPTER VAI ATUALIZAR SOZINHO TODA VEZ QUE ALGUM ELEMENTO FOR ALTERADO.

    }

    @Override
    public Object instantiateItem(ViewGroup container, int position) {
        Fragment fragment = (Fragment) super.instantiateItem(container, position);
        //registeredFragments.put(position, fragment);
        return fragment;
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        super.destroyItem(container, position, object);
        //registeredFragments.remove(position);
    }

    @Override
    public float getPageWidth(int position) {
        return 1;
    }



    @Override
    public int getCount() {
        return decks.size();
    }

    /*
    public SparseArray<Fragment> getRegisteredFragments() {
        return registeredFragments;
    }

    public FragDeck getRegisteredFragment (int pos) {
        return (FragDeck) registeredFragments.get(pos);
    }
    */
}