package com.renanrossi.mtgcounter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.ArrayList;


public class TabelaDanoDeckAdapter extends RecyclerView.Adapter<TabelaDanoDeckAdapter.MyViewHolder> {
    private Deck deck;

    public TabelaDanoDeckAdapter(Deck deck) {
        this.deck = deck;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        LayoutInflater inflater = LayoutInflater.from(parent.getContext());

        View v = inflater.inflate(R.layout.col_turno, parent, false);

        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(TabelaDanoDeckAdapter.MyViewHolder holder, int position) {

        holder.txtTurno.setText(String.format("%dª", position + 1));
        holder.txtDanoCausado.setText(String.format("%.1f", deck.getDanoAtribuído()[position]));
        holder.txtVenenoCausado.setText(String.format("%.1f", deck.getVenenoAtribuído()[position]));
        holder.txtVidaPerdida.setText(String.format("%.1f", deck.getVidaPerdida()[position]));
        holder.txtVidaRecuperada.setText(String.format("%.1f", deck.getVidaGanha()[position]));
    }

    @Override
    public int getItemCount() {
        return deck.getMediaTurnos();
    }




    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView txtTurno;
        public TextView txtDanoCausado;
        public TextView txtVenenoCausado;
        public TextView txtVidaPerdida;
        public TextView txtVidaRecuperada;




        public MyViewHolder(View itemView) {
            super(itemView);
            txtTurno = (TextView) itemView.findViewById(R.id.texto_turno_numero);
            txtDanoCausado = (TextView) itemView.findViewById(R.id.texto_dano_causado_turno);
            txtVenenoCausado = (TextView) itemView.findViewById(R.id.texto_veneno_causado_turno);
            txtVidaPerdida = (TextView) itemView.findViewById(R.id.texto_vida_perdida);
            txtVidaRecuperada = (TextView) itemView.findViewById(R.id.texto_vida_recuperada);

        }
    }

}