package com.renanrossi.mtgcounter;

import android.content.Context;
import android.media.Image;
import android.os.Parcelable;
import android.support.v4.view.PagerAdapter;
import android.support.v4.view.ViewPager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.util.zip.Inflater;


public class AdapterContador extends PagerAdapter {


    Context context;

    public AdapterContador (Context context){
        this.context = context;
    }


    @Override
    public float getPageWidth(int position) {
        return 1;
    }

    @Override
    public Object instantiateItem(View collection, int position) {

        ImageView imageView;
        imageView = (ImageView) LayoutInflater.from(context).inflate(context.getResources().getLayout(ControleConstantes.PAGER_FRAGCONTADOR_ITENS[position]), null);

        ((ViewPager)collection).addView(imageView);
        return imageView;
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        (container).removeView((View) object);
    }

    @Override
    public boolean isViewFromObject(View view, Object object) {
        return view == object;
    }

    @Override
    public Parcelable saveState() {
        return null;
    }

    @Override
    public void restoreState(Parcelable arg0, ClassLoader arg1) {
    }

    @Override
    public int getCount() {
        return ControleConstantes.PAGER_FRAGCONTADOR_ITENS.length;
    }

    @Override
    public void startUpdate(View arg0) {
    }

    @Override
    public void finishUpdate(View arg0) {
    }
}

