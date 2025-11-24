package com.renanrossi.mtgcounter;

import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;




public class AdapterQRC extends FragmentPagerAdapter {


    private String [] partidas;

    public AdapterQRC(FragmentManager fm, String partidas[]) {
        super(fm);
        this.partidas = partidas;
    }


    @Override
    public int getCount() {
        return partidas.length;
    }

    @Override
    public Fragment getItem(int position) {
        return new FragQRC(partidas[position]);
    }

}
