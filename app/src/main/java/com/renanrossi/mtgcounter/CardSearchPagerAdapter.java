package com.renanrossi.mtgcounter;


import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import android.util.SparseArray;
import android.view.ViewGroup;

import java.util.ArrayList;


public class CardSearchPagerAdapter extends FragmentPagerAdapter {

    SparseArray<Fragment> registeredFragments = new SparseArray<Fragment>();

    private FragBuscaCartas fragBuscaCartas;
    private FragResultadoCartas fragResultadoCartas;
    private FragContainerDetalhesCarta fragContainerDetalhesCarta;


    public CardSearchPagerAdapter(FragmentManager fm) {
        super(fm);
    }

    @Override
    public Fragment getItem(int pos) {
        switch(pos) {

            case 0:
                fragBuscaCartas = FragBuscaCartas.newInstance();
                return fragBuscaCartas;
            case 1:
                fragResultadoCartas = FragResultadoCartas.newInstance();
                return fragResultadoCartas;
            case 2:
                fragContainerDetalhesCarta = FragContainerDetalhesCarta.newInstance();;
                return fragContainerDetalhesCarta;
            default:
                fragBuscaCartas = FragBuscaCartas.newInstance();
                return fragBuscaCartas;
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
        return 3;
    }


    public FragBuscaCartas getFragBuscaCartas() {
        return fragBuscaCartas;
    }

    public FragResultadoCartas getFragResultadoCartas() {
        return fragResultadoCartas;
    }

    public FragContainerDetalhesCarta getFragContainerDetalhesCarta() {
        return fragContainerDetalhesCarta;
    }
}
