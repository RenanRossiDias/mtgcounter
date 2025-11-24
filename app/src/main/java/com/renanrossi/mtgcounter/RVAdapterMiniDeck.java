package com.renanrossi.mtgcounter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;


public class RVAdapterMiniDeck extends RecyclerView.Adapter<RVAdapterMiniDeck.MyViewHolder> {

    private CompactDeck [] compactDecks;
    private Context context;


    public RVAdapterMiniDeck(Context context, CompactDeck[] compactDecks) {
        this.compactDecks = compactDecks;
        this.context = context;
    }
    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View v = inflater.inflate(R.layout.row_deck_mini, parent, false);
        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, final int position) {

        final CompactDeck aux = compactDecks[position];

        holder.txtTitulo.setText(aux.getNome());
        holder.txtFormato.setText(context.getResources().getString(aux.getFormato().getStringFormatoId()));

        holder.imgFavorito.setImageDrawable((aux.isFavorito() ? context.getResources().getDrawable(R.drawable.ic_star_whte) : null));

        holder.imgAddMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                aux.addAltMain();
                holder.txtQtdCardsMain.setText(String.valueOf(aux.getAltMain()));
                holder.txtTotalMain.setText(String.valueOf(aux.getAltMain() + aux.getQtdMain()));
            }
        });

        holder.imgRmvMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                aux.rmvAltMain();
                holder.txtQtdCardsMain.setText(String.valueOf(aux.getAltMain()));
                holder.txtTotalMain.setText(String.valueOf(aux.getAltMain() + aux.getQtdMain()));
            }
        });

        holder.imgAddSide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                aux.addAltSide();
                holder.txtQtdCardsSide.setText(String.valueOf(aux.getAltSide()));
                holder.txtTotalSide.setText(String.valueOf(aux.getAltSide() + aux.getQtdSide()));
            }
        });

        holder.imgRmvSide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                aux.rmvAltSide();
                holder.txtQtdCardsSide.setText(String.valueOf(aux.getAltSide()));
                holder.txtTotalSide.setText(String.valueOf(aux.getAltSide() + aux.getQtdSide()));
            }
        });


        holder.txtQtdCardsMain.setText(String.valueOf(aux.getAltMain()));
        holder.txtTotalMain.setText(String.valueOf(aux.getAltMain() + aux.getQtdMain()));
        holder.txtQtdCardsSide.setText(String.valueOf(aux.getAltSide()));
        holder.txtTotalSide.setText(String.valueOf(aux.getAltSide() + aux.getQtdSide()));
    }

    @Override
    public int getItemCount() {return compactDecks.length;
    }



    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView txtTitulo, txtFormato, txtQtdCardsMain, txtQtdCardsSide, txtTotalMain, txtTotalSide;
        public ImageView imgFavorito, imgAddMain, imgAddSide, imgRmvMain, imgRmvSide;


        public MyViewHolder(View itemView) {
            super(itemView);
            imgFavorito = (ImageView) itemView.findViewById(R.id.img_favorito);
            txtTitulo = (TextView) itemView.findViewById(R.id.txt_nome);
            txtFormato = (TextView) itemView.findViewById(R.id.txt_formato);
            txtTotalMain = (TextView) itemView.findViewById(R.id.txt_qtd_mainboard);
            txtTotalSide= (TextView) itemView.findViewById(R.id.txt_qtd_sideboard);
            txtQtdCardsMain = (TextView) itemView.findViewById(R.id.txt_atual_main);
            txtQtdCardsSide = (TextView) itemView.findViewById(R.id.txt_atual_side);
            imgAddMain = (ImageView) itemView.findViewById(R.id.img_add_main);
            imgAddSide = (ImageView) itemView.findViewById(R.id.img_add_side);
            imgRmvMain = (ImageView) itemView.findViewById(R.id.img_rmv_main);
            imgRmvSide = (ImageView) itemView.findViewById(R.id.img_rmv_side);
        }
    }





}
