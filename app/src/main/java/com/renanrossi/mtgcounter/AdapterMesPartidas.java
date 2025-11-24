package com.renanrossi.mtgcounter;


import android.animation.LayoutTransition;

import android.content.Context;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

public class AdapterMesPartidas {

    Context context;
    ArrayList<MesPartidas> mesesPartidas;
    LinearLayout layoutContainer;
    View selectedItem;
    IClick iClick;


    public AdapterMesPartidas(ArrayList<MesPartidas> mesesPartidas, LinearLayout layoutContainer, Context context, Fragment fragment){
        this.mesesPartidas = mesesPartidas;
        this.layoutContainer = layoutContainer;
        this.context = context;

        iClick = (IClick) fragment;

        preencherLista();
    }


    public void preencherLista(){

        limparLista();

        layoutContainer.setOrientation(LinearLayout.HORIZONTAL);
        layoutContainer.setLayoutTransition(new LayoutTransition());

        LayoutInflater layoutInflater = LayoutInflater.from(context);
        View view;

        for(final MesPartidas mesPartidas : mesesPartidas){
            view =  layoutInflater.inflate(R.layout.item_partidas_mes,layoutContainer, false);

            TextView txtMes = (TextView) view.findViewById(R.id.txt_mes);
            TextView txtAno = (TextView) view.findViewById(R.id.txt_ano);
            TextView txtQtdPartidas = (TextView) view.findViewById(R.id.txt_qtd_registros);

            txtAno.setText(String.valueOf(mesPartidas.getAno()));
            txtMes.setText(EMeses.getMesExtensoFromInt(mesPartidas.getMes(), context));
            txtQtdPartidas.setText(String.valueOf(mesPartidas.getContPartidas()));

            final View finalView = view;
            view.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    if(selectedItem != null) {
                        selectedItem.startAnimation(AnimationUtils.loadAnimation(context, R.anim.ic_fatdown));
                    }
                    selectedItem = finalView;
                    selectedItem.startAnimation(AnimationUtils.loadAnimation(context, R.anim.ic_fatup));
                    iClick.onItemClicked(mesPartidas);

                }
            });

            layoutContainer.addView(view);
        }
    }

    public void limparLista(){
        layoutContainer.removeAllViews();
    }


}
