package com.renanrossi.mtgcounter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;


public class AdapterDanoContador extends BaseAdapter {


    List <DanoContador> listaDano;
    Context context;

    public AdapterDanoContador(Context context, List<DanoContador> listaDano){
        this.context = context;
        this.listaDano = listaDano;
    }


    @Override
    public int getCount() {
        return listaDano.size();
    }

    @Override
    public Object getItem(int position) {
        return listaDano.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        ViewHolder holder;
        DanoContador auxDano = listaDano.get(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.row_dano_contador2, parent, false);

            holder = new ViewHolder();

            holder.txtDano = (TextView) convertView.findViewById(R.id.txt_row_contador_dano);
            holder.txtVidaTotal = (TextView) convertView.findViewById(R.id.txt_row_contador_vida);


            convertView.setTag(holder);

        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        if(auxDano.isDanoTipoVeneno()){
            holder.txtVidaTotal.setTextColor(context.getResources().getColor(R.color.poison));
            holder.txtDano.setTextColor(context.getResources().getColor(R.color.poison));
            System.out.println("(AdapterDanoContador) O dano é veneno: " + position);
        }else{
            holder.txtVidaTotal.setTextColor(context.getResources().getColor(R.color.cinzaClaro));
            holder.txtDano.setTextColor(context.getResources().getColor(R.color.cinzaClaro));
        }

        holder.txtDano.setText(auxDano.getDanoDigitado() > 0 ? "+" + String.valueOf(auxDano.getDanoDigitado()) : String.valueOf(auxDano.getDanoDigitado()));
        holder.txtVidaTotal.setText(String.valueOf(auxDano.getVidaTotal()));



        return convertView;
    }


    private static class ViewHolder {
        TextView txtDano;
        TextView txtVidaTotal;

    }
}
