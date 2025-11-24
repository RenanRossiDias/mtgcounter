package com.renanrossi.mtgcounter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;


public class PartidasAdapter extends BaseAdapter {
    @Override
    public int getCount() {
        return 0;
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
    public View getView(int position, View convertView, ViewGroup parent) {
        return null;
    }
/*
    private static ArrayList <Partida> partidasRegistradas;
    private Context context;

    private SimpleDateFormat dateModulator = new SimpleDateFormat("yyyyMMddhhmm");
    private SimpleDateFormat dateDemodulator = new SimpleDateFormat("dd/MM/yy\nHH:mm");
    private Date date;

    public PartidasAdapter (Context context, ArrayList <Partida> partidasRegistradas){

        this.context = context;
        this.partidasRegistradas = partidasRegistradas;


    }

    public int getCount() {
        if(partidasRegistradas == null)
            return 0;
        else
        return partidasRegistradas.size();
    }


    public Object getItem(int position) {
        return partidasRegistradas.get(position);
    }


    public long getItemId(int position) {
        return position;
    }


    public View getView(int position, View convertView, ViewGroup parent) {

        PartidasAdapter.ViewHolder holder;

        if (convertView == null) {

            convertView = LayoutInflater.from(context).inflate(R.layout.row_partida, parent, false);

            holder = new PartidasAdapter.ViewHolder();
            holder.txtPartidaNum = (TextView) convertView.findViewById(R.id.txt_num_partida);
            holder.txtData = (TextView) convertView.findViewById(R.id.txt_data);
            holder.txtAdversario = (TextView) convertView.findViewById(R.id.txt_adversario);
            holder.txtNumRodadas = (TextView) convertView.findViewById(R.id.txt_rodadas);
            holder.imgResultadoPartida = (ImageView) convertView.findViewById(R.id.img_resultado_partida);
            holder.imgQRC = (ImageView) convertView.findViewById(R.id.btn_share_qrc);


            convertView.setTag(holder);
        } else {
            holder = (PartidasAdapter.ViewHolder) convertView.getTag();
        }

        final Partida aux = partidasRegistradas.get(position);

        holder.txtPartidaNum.setText(aux.getIdPartida());

        date = dateModulator.parse(aux.getDataHora(), new ParsePosition(0));
        holder.txtData.setText(dateDemodulator.format(date));
        holder.txtAdversario.setText(aux.getDeckAdversario());
        holder.txtNumRodadas.setText(Integer.toString(aux.getRodadas()));

        if(aux.getResultado() > 0)
            holder.imgResultadoPartida.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_partidas_win));
        else if (aux.getResultado() < 0)
            holder.imgResultadoPartida.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_partidas_lose));
        else
            holder.imgResultadoPartida.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_partidas_draw));



        holder.imgQRC.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, TelaQRC.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                intent.putExtra("SERIALDECKS", new String [] {aux.getSerialRegistros()});
                context.getApplicationContext().startActivity(intent);
            }
        });



        return convertView;
    }

    private static class ViewHolder {
        TextView txtPartidaNum;
        TextView txtData;
        TextView txtAdversario;
        TextView txtNumRodadas;
        ImageView imgResultadoPartida;
        ImageView imgQRC;
    }

    */
}




