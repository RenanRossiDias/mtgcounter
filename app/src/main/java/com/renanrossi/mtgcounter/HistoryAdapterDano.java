package com.renanrossi.mtgcounter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;


public class HistoryAdapterDano extends BaseAdapter {

    private static ArrayList<Registro> searchArrayList;
    private Context context;

    public HistoryAdapterDano(Context context, ArrayList<Registro> results) {
        searchArrayList = results;
        this.context = context;
    }

    public int getCount() {
        return searchArrayList.size();
    }

    public Object getItem(int position) {
        return searchArrayList.get(position);
    }

    public long getItemId(int position) {
        return position;
    }

    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.row_dano_contador, parent, false);
            holder = new ViewHolder();
            holder.txtDano = (TextView) convertView.findViewById(R.id.dano_causado);
            holder.txtVida = (TextView) convertView.findViewById(R.id.vida_total);


            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }


        if (searchArrayList.get(position).getDanoÉVeneno()) {

            holder.txtDano.setText(String.valueOf(searchArrayList.get(position).getVenenoSofrido()));
            holder.txtVida.setText(String.valueOf(searchArrayList.get(position).getVidaVeneno()));

            holder.txtDano.setBackgroundColor(context.getResources().getColor(R.color.contadorPoison));
            holder.txtDano.setTextColor(context.getResources().getColor(R.color.contadorPreto));
            holder.txtVida.setBackgroundColor(context.getResources().getColor(R.color.contadorPoison));
            holder.txtVida.setTextColor(context.getResources().getColor(R.color.contadorPreto));
        } else {

            holder.txtDano.setText(String.valueOf(searchArrayList.get(position).getDanoSofrido()));
            holder.txtVida.setText(String.valueOf(searchArrayList.get(position).getVida()));
            int d = Integer.valueOf(holder.txtDano.getText().toString());

            if (d > 0) {
                holder.txtDano.setBackgroundColor(context.getResources().getColor(R.color.contadorVerde));
                holder.txtDano.setTextColor(context.getResources().getColor(R.color.contadorBranco));
                holder.txtVida.setBackgroundColor(context.getResources().getColor(R.color.contadorVerde));
                holder.txtVida.setTextColor(context.getResources().getColor(R.color.contadorBranco));
            } else {
                holder.txtDano.setBackgroundColor(context.getResources().getColor(R.color.contadorVermelho));
                holder.txtDano.setTextColor(context.getResources().getColor(R.color.contadorBranco));
                holder.txtVida.setBackgroundColor(context.getResources().getColor(R.color.contadorVermelho));
                holder.txtVida.setTextColor(context.getResources().getColor(R.color.contadorBranco));
            }
        }
        return convertView;
    }


    static class ViewHolder {
        TextView txtDano;
        TextView txtVida;
    }
}

