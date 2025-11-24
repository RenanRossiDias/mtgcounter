package com.renanrossi.mtgcounter;

import android.content.Context;
import android.os.Parcelable;
import android.support.v4.view.PagerAdapter;
import android.support.v4.view.ViewPager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;


public class AdapterDados extends PagerAdapter {

    Context context;

    public AdapterDados (Context context){
        this.context = context;
    }

    @Override
    public float getPageWidth(int position) {
        return 1;
    }

    @Override
    public Object instantiateItem(View collection, int position) {

        FrameLayout flDiceView;
        flDiceView = (FrameLayout) LayoutInflater.from(context).inflate(context.getResources().getLayout(R.layout.row_pager_dado), null);

        ((TextView) flDiceView.findViewById(R.id.txt_dado_total)).setText(String.valueOf(Edados.values()[position].getQtdLados()));
        ((ImageView) flDiceView.findViewById(R.id.img_dado)).setImageDrawable(context.getResources().getDrawable(Edados.values()[position].getIcone()));
        // imageView = (ImageView) LayoutInflater.from(context).inflate(context.getResources().getLayout(ControleConstantes.PAGER_FRAGCONTADOR_ITENS[position]), null);

        ((ViewPager)collection).addView(flDiceView);
        return flDiceView;
    }




    @Override
    public void destroyItem(View collection, int position, Object view) {
        ((ViewPager) collection).removeView((View) view);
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
        return Edados.values().length;
    }

}
