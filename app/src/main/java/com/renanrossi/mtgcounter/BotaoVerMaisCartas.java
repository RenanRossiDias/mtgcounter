package com.renanrossi.mtgcounter;

import android.content.Context;
import android.view.LayoutInflater;
import android.widget.LinearLayout;


public class BotaoVerMaisCartas extends LinearLayout {


    public BotaoVerMaisCartas(Context context) {
        super(context);
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        inflater.inflate(R.layout.row_card_mais_cards, this, true);

    }


    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {

    }

}
