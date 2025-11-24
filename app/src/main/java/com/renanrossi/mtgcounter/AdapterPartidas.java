package com.renanrossi.mtgcounter;

import android.animation.LayoutTransition;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;

import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;
import android.widget.TableRow;
import android.widget.TextView;

import org.joda.time.DateTime;
import org.joda.time.Days;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.zip.Inflater;


public class AdapterPartidas extends BaseAdapter{


    private String LOG = "AdapterPartidas";

    ArrayList<Partida> partidas;
    Context context;
    IFragOperations iFragOperations;
    ViewGroup parent;



    public AdapterPartidas(Context context, ArrayList<Partida> partidas){
        this.partidas = partidas;
        this.context = context;
        this.iFragOperations = (IFragOperations) context;
    }

    @Override
    public int getCount() {
        return partidas.size();
    }

    @Override
    public Object getItem(int position) {
        return null;
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    @Override
    public View getView(final int position, View convertView, final ViewGroup parent) {

        final Holder holder;
        this.parent = parent;
        Partida auxPartida = partidas.get(position);

        if(convertView == null){
            convertView = LayoutInflater.from(context).inflate(R.layout.row_partida, parent, false);
            holder = new Holder();
            holder.rlCard = (RelativeLayout) convertView.findViewById(R.id.rl_card);
            holder.imgResultado = (ImageView) convertView.findViewById(R.id.img_resultado);
            holder.txtNomeDeck = (TextView) convertView.findViewById(R.id.txt_deck_nome);
            holder.txtFormatoDeck = (TextView) convertView.findViewById(R.id.txt_deck_formato);
            holder.txtPartidasInfo = (TextView) convertView.findViewById(R.id.txt_partida_info);
            holder.txtPartidasData = (TextView) convertView.findViewById(R.id.txt_partida_data);
            holder.trContainerIndicador = (TableRow) convertView.findViewById(R.id.tr_indicador_container);
            holder.imgOpcoes = (ImageView) convertView.findViewById(R.id.img_row_partida_opcoes);
            convertView.setTag(holder);

            convertView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    if (iFragOperations.getEstadoAuxiliar()) {
                        deSelecionarPartidas();
                    } else {
                        if (!partidas.get(position).isSelecionada()) {
                            partidas.get(position).setSelecionada(true);
                            holder.rlCard.setBackground(context.getResources().getDrawable(R.color.cardAzul));
                            iFragOperations.onShowMoreCardsClicked();
                        }

                    }
                    return true;
                }
            });

            convertView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if(iFragOperations.getEstadoAuxiliar()){
                        if(partidas.get(position).isSelecionada()){
                            partidas.get(position).setSelecionada(false);
                            holder.rlCard.setBackground(context.getResources().getDrawable(R.color.cardCinza));
                            if(getContPartidasSelecionadas() == 0){
                                iFragOperations.onShowMoreCardsClicked();
                            }
                        }else{
                            partidas.get(position).setSelecionada(true);
                            holder.rlCard.setBackground(context.getResources().getDrawable(R.color.cardAzul));

                        }

                    }
                }
            });

            holder.imgOpcoes.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    partidaMaisOpcoes(v, position);
                }
            });

        }else{
            holder = (Holder) convertView.getTag();
        }



        DateTime dataAgora = new DateTime();
        DateTime dataReferencia = new DateTime(auxPartida.getAno(),auxPartida.getMes(),auxPartida.getDia(),auxPartida.getHora(),auxPartida.getMinuto());
         long diffDays = Days.daysBetween(dataReferencia.toLocalDate(), dataAgora.toLocalDate()).getDays();


        String dias;
        if(diffDays > 1 ){
            dias = String.format(context.getResources().getString(R.string.PartidaTextData), diffDays, auxPartida.getHora(), auxPartida.getMinuto());
        }
        else if(diffDays > 0){
            dias = String.format(context.getResources().getString(R.string.PartidaTextDataOntem), auxPartida.getHora(), auxPartida.getMinuto());
        }
        else{
            dias = String.format(context.getResources().getString(R.string.PartidaTextDataHoje), auxPartida.getHora(), auxPartida.getMinuto());
        }

        Log.d(LOG, "DiffDays: " + String.valueOf(diffDays));
        Log.d(LOG, "Data: " + auxPartida.getAno() + " " + auxPartida.getMes() + " " + auxPartida.getDia());

        if(auxPartida.getResultado() > 0){
            holder.imgResultado.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_flag_haste_verde));
        }else if (auxPartida.getResultado() < 0){
            holder.imgResultado.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_flag_haste_vermelha));
        }else{
            holder.imgResultado.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_flag_haste_amarela));
        }

        holder.txtNomeDeck.setText(auxPartida.getNomeDeck());
        holder.txtFormatoDeck.setText(context.getResources().getString(auxPartida.getFormato().getStringFormatoId()));
        holder.txtPartidasInfo.setText(String.format(context.getResources().getString(R.string.PartidaTextoInfo), auxPartida.getContAdversarios(), auxPartida.getRodadas()));
        holder.txtPartidasData.setText(dias);

        return convertView;
    }


    private void partidaMaisOpcoes(View view, final int position){
        PopupMenu config = new PopupMenu(context, view);

        MenuInflater inflater = config.getMenuInflater();
        inflater.inflate(R.menu.popup_partida,config.getMenu());

        config.show();

        if(iFragOperations.getDeck() != null){
            config.getMenu().getItem(R.id.popup_adicionar).getActionView().setVisibility(View.GONE);
        }

        config.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                switch (item.getItemId()){
                    case R.id.popup_adicionar:

                        break;
                    case R.id.popup_excluir:

                        break;
                    case R.id.popup_compartilhar:
                       iFragOperations.onItemSelected(position);
                        break;
                }
                return false;
            }
        });
    }


    public int getContPartidasSelecionadas(){
        int contPartidasSelecionadas = 0;
        for(Partida partida : partidas){
            if(partida.isSelecionada()){
                contPartidasSelecionadas ++;
            }
        }


        return contPartidasSelecionadas;
    }





    private static class Holder{
        ImageView imgResultado, imgOpcoes;
        TextView txtNomeDeck, txtFormatoDeck, txtPartidasInfo, txtPartidasData;
        TableRow trContainerIndicador;
        RelativeLayout rlCard;
    }

    public void deSelecionarPartidas(){
        for (int i = 0; i < partidas.size(); i++) {
            if (partidas.get(i).isSelecionada()) {
                partidas.get(i).setSelecionada(false);
                parent.getChildAt(i).findViewById(R.id.rl_card).setBackground(context.getResources().getDrawable(R.color.cardCinza));
            }
        }
        iFragOperations.onShowMoreCardsClicked();
    }




}
