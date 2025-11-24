package com.renanrossi.mtgcounter;


import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;


public class CardSearchAdapter extends BaseAdapter {

    private ArrayList<MtgCard> cardsList;
    private Context context;


    public CardSearchAdapter(Context context, ArrayList<MtgCard> cards) {
        cardsList = cards;
        this.context = context;

    }

    @Override
    public int getViewTypeCount() {
        Log.d("CardSearchAdapter", "getViewTypeCount - " + getCount());
        return getCount();
    }

    @Override
    public int getItemViewType(int position) {
        Log.d("CardSearchAdapter", "getItemViewType - " + position);
        return position > getCount() ? getCount() : position;
    }

    public int getCount() {
        return cardsList.size();
    }

    public Object getItem(int position) {
        return cardsList.get(position);
    }

    public long getItemId(int position) {
        return position;
    }

    public View getView(final int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.row_card, parent, false);

            holder = new ViewHolder();

            convertView.setTag(holder);

            holder.txtNome = (TextView) convertView.findViewById(R.id.card_row_nome);
            holder.txtTipo = (TextView) convertView.findViewById(R.id.card_row_tipo);
            holder.txtTexto = (TextView) convertView.findViewById(R.id.txt_card_text);
            holder.txtPoderResistencia = (TextView) convertView.findViewById(R.id.card_row_poder_resistencia);
            holder.txtCusto = (TextView) convertView.findViewById(R.id.card_row_custo);
            holder.txtEdicao = (TextView) convertView.findViewById(R.id.card_row_edicao);
            holder.imgRaridade = (ImageView) convertView.findViewById(R.id.card_row_raridade);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        try {
            setData(holder, position);
        }catch(NullPointerException n){
            n.printStackTrace();
        }
        return convertView;
    }

    public void setData(ViewHolder holder, int position){


        MtgCard card = cardsList.get(position);
        MtgcSpanner mtgcSpanner = new MtgcSpanner(context);


        try{holder.txtNome.setText(card.getName());}catch (NullPointerException e){e.printStackTrace(); holder.txtNome.setText(null);}
        try{holder.txtTipo.setText(card.getType());}catch (NullPointerException e){e.printStackTrace(); holder.txtTipo.setText(null);}
        try{holder.txtEdicao.setText(card.getSetName());}catch (NullPointerException e){e.printStackTrace(); holder.txtEdicao.setText(null);}
        try{holder.txtTexto.setText(mtgcSpanner.putSpannableIcon(card.getText()));}catch (NullPointerException e){e.printStackTrace(); holder.txtTexto.setText(null);}
        try{ holder.txtPoderResistencia.setText(card.getToughness() == null? null: String.format("%s / %s", card.getPower(), card.getToughness()));}catch (NullPointerException e){e.printStackTrace(); holder.txtPoderResistencia.setText(null);}
        try{ holder.txtCusto.setText(mtgcSpanner.putSpannableIcon(card.getManaCost()));}catch (NullPointerException e){e.printStackTrace(); holder.txtCusto.setText(null);}


        switch (card.getRarity()) {

            case "Common":
                holder.imgRaridade.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_rarity_common));
                break;
            case "Uncommon":
                holder.imgRaridade.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_rarity_uncommon));
                break;
            case "Rare":
                holder.imgRaridade.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_rarity_rare));
                break;
            case "Mythic Rare":
                holder.imgRaridade.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_rarity_mythic));
        }
    }


    private static class ViewHolder {
        TextView txtNome;
        TextView txtTipo;
        TextView txtTexto;
        TextView txtPoderResistencia;
        TextView txtCusto;
        TextView txtEdicao;
        ImageView imgRaridade;

    }


    @Override
    public void notifyDataSetChanged() {
        Log.d("CardSearchAdapter", "NOTIFICAR MINHA VIEW DO CARALHO!");
        super.notifyDataSetChanged();
    }
}
