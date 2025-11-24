package com.renanrossi.mtgcounter;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;


public class CardListAdapter extends BaseAdapter {

    private static List<MtgCard> cardList;
    private Context context;

    private TelaBuscaCartas telaBuscaCartas;

    public CardListAdapter(Context context, List<MtgCard> cards) {
        cardList = cards;
        this.context = context;
    }

    @Override
    public int getViewTypeCount() {
        return getCount();
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    public int getCount() {
        return cardList.size();
    }

    public Object getItem(int position) {
        return cardList.get(position);
    }

    public long getItemId(int position) {
        return position;
    }

    public View getView(final int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.row_wish_card_2, parent, false);

            holder = new ViewHolder();

            convertView.setTag(holder);

            holder.txtNome = (TextView) convertView.findViewById(R.id.card_row_nome);
            holder.txtTipo = (TextView) convertView.findViewById(R.id.card_row_tipo);
            holder.txtQuantidade = (TextView) convertView.findViewById(R.id.txt_card_qtd);
            holder.txtPoderResistencia = (TextView) convertView.findViewById(R.id.card_row_poder_resistencia);
            holder.txtCusto = (TextView) convertView.findViewById(R.id.card_row_custo);
            holder.imgRaridade = (ImageView) convertView.findViewById(R.id.card_row_raridade);
            holder.txtPreco = (TextView) convertView.findViewById(R.id.txt_card_price);

            setData(holder, position);

            convertView.setTag(holder);

        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        return convertView;
    }


    public void setData(ViewHolder holder, int position) {


        MtgCard card = cardList.get(position);
        MtgcSpanner mtgcSpanner = new MtgcSpanner(context);

        try{holder.txtNome.setText(card.getName());}catch (NullPointerException e){e.printStackTrace(); holder.txtNome.setText(null);}
        try{holder.txtTipo.setText(card.getType());}catch (NullPointerException e){e.printStackTrace(); holder.txtTipo.setText(null);}
        try{holder.txtQuantidade.setText(String.format(context.getResources().getString(R.string.CardQuantidade), String.valueOf(card.getQuantity())));}catch (NullPointerException e){e.printStackTrace(); holder.txtQuantidade.setText(null);}
        try{holder.txtPreco.setText(String.format(context.getResources().getString(R.string.CardPrice), card.getPriceMid().floatValue()));}catch (NullPointerException e){e.printStackTrace(); holder.txtPreco.setText(null);}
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
        TextView txtQuantidade;
        TextView txtPoderResistencia;
        TextView txtCusto;
        TextView txtPreco;
        ImageView imgRaridade;
    }
}

