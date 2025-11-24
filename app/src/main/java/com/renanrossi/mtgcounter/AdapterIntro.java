package com.renanrossi.mtgcounter;


import android.content.Context;
import android.support.v4.view.PagerAdapter;
import android.support.v4.view.ViewPager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;


public class AdapterIntro extends PagerAdapter {

    Context context;

    public AdapterIntro (Context context){
    this.context = context;
    }

    @Override
    public int getCount() {
        return ControleConstantes.PAGER_TELAINTRO_ITENS.length;
    }


    @Override
    public float getPageWidth(int position) {
        return 1;
    }


    @Override
    public boolean isViewFromObject(View view, Object object) {
        return view == object;
    }


    @Override
    public Object instantiateItem(ViewGroup container, int position) {

        RelativeLayout rlIntro = (RelativeLayout)  LayoutInflater.from(context).inflate(context.getResources().getLayout(ControleConstantes.PAGER_TELAINTRO_ITENS[position]), null);
        (container).addView(rlIntro);
        return rlIntro;
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        container.removeView((View)object);
    }
}
