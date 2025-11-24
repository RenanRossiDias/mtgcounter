package com.renanrossi.mtgcounter;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;


public class FragListaPartidas extends Fragment implements IClick{



    private IFragOperations iFragOperations;
    private ArrayList <Partida> partidas;
    private ArrayList <MesPartidas> mesesPartidas;
    private AdapterPartidas adapterPartidas;
    private AdapterMesPartidas adapterMesPartidas;
    private ListView lvPartidas;


    private LinearLayout llListaMesesPartidas;

    private ContentLoader contentLoader;


    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.frag_partidas, container, false);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        llListaMesesPartidas = (LinearLayout) view.findViewById(R.id.ll_lista_meses);
        lvPartidas = (ListView) view.findViewById(R.id.lv_partidas);

        carregarPartidas();
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        iFragOperations = (IFragOperations) context;
    }

    public void selecionarMes(int mes, int ano){
        partidas = iFragOperations.requisitarDatabasePartidas().retornarPartidasDeMesAno(mes, ano, iFragOperations.getDeck());
        adapterPartidas = new AdapterPartidas(getContext(), partidas);
        lvPartidas.setAdapter(adapterPartidas);
    }

    public void limparListViewPartidas(){
        partidas = null;
        adapterPartidas = null;
        lvPartidas.setAdapter(null);
    }

    public void carregarPartidas(){
        contentLoader = new ContentLoader();
        contentLoader.execute();
    }


    public FragListaPartidas getFragListaPartidas(){
        return this;
    }

    @Override
    public void onItemClicked(Object item) {
        MesPartidas mesPartidas = (MesPartidas) item;
        selecionarMes(mesPartidas.getMes(), mesPartidas.getAno());
    }

    @Override
    public void onItemRemoved(Object item) {

    }

    @Override
    public void onItemSelected() {

    }

    @Override
    public void onItemCalledActivity(Object item) {

    }

    @Override
    public void onItemLongClicked(Object item) {

    }

    @Override
    public void onMultipleOptionsActivated() {
    }


    public class ContentLoader extends AsyncTask<Void, Void, Void>{

        @Override
        protected Void doInBackground(Void... params) {
                mesesPartidas = iFragOperations.requisitarDatabasePartidas().retornarMeses(iFragOperations.getDeck());
                Collections.sort(mesesPartidas, new Comparator<MesPartidas>() {
                    @Override
                    public int compare(MesPartidas o1, MesPartidas o2) {
                        if (o1.getAno() > o2.getAno()) {
                            return 1;
                        } else if (o1.getAno() < o2.getAno()) {
                            return -1;
                        } else if (o1.getMes() > o2.getMes()) {
                            return 1;
                        } else {
                            return -1;
                        }
                    }
                });
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
                adapterMesPartidas = new AdapterMesPartidas(mesesPartidas, llListaMesesPartidas, getContext(), getFragListaPartidas());
            }
    }


    public AdapterPartidas getAdapterPartidas() {
        return adapterPartidas;
    }

    public ArrayList<Partida> getPartidas() {
        return partidas;
    }
}
