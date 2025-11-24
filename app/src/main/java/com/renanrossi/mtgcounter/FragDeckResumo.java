package com.renanrossi.mtgcounter;



import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;


public class FragDeckResumo extends Fragment {


    private Deck deck;

    private ArrayList<Partida> listaPartidas;

    private RecyclerView rv;
    private IFragOperations iFragOperations;

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        iFragOperations = (IFragOperations) context;
    }

    private TextView txtIndiceVitoria, txtPgPj, txtPE, txtMediaTurnos, txtMediaTempoTurno, txtMediaTempoPartida, txtTurnoVitoria, txtTurnoDerrota;
    private TextView txtVitCC, txtVitDV, txtVitEV;
    private TextView txtTblHead, txtTblDano, txtTblVeneno, txtTblCura, txtTblVida;
    private LinearLayout btnTblDanoDeck;




    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
     View view = inflater.inflate(R.layout.frag_deck_resumo, container, false);
        return view;
    }

    public void onViewCreated(View view, Bundle savedInstanceState) {

        btnTblDanoDeck = (LinearLayout) view.findViewById(R.id.tabl_dano_head);
        txtTblHead = (TextView) view.findViewById(R.id.tabl_dano_head_rodada_txt);
        txtTblDano = (TextView) view.findViewById(R.id.tabl_dano_dano_causado_txt);
        txtTblVeneno = (TextView) view.findViewById(R.id.tabl_dano_veneno_causado_txt);
        txtTblCura = (TextView) view.findViewById(R.id.tabl_dano_vida_ganha_txt);
        txtTblVida = (TextView) view.findViewById(R.id.tabl_dano_dano_obtido_txt);

        txtIndiceVitoria = (TextView) view.findViewById(R.id.texto_indice_vitoria);
        txtPgPj = (TextView) view.findViewById(R.id.texto_pg_pj);
        txtPE = (TextView) view.findViewById(R.id.texto_empate);

        txtVitCC = (TextView) view.findViewById(R.id.texto_vit_cc);
        txtVitDV = (TextView) view.findViewById(R.id.texto_vit_dv);
        txtVitEV = (TextView) view.findViewById(R.id.texto_vit_vn);

        txtMediaTurnos = (TextView) view.findViewById(R.id.texto_media_turnos);
        txtMediaTempoTurno = (TextView) view.findViewById(R.id.texto_media_tempo_turno);
        txtMediaTempoPartida = (TextView) view.findViewById(R.id.texto_media_tempo_partida);
        txtTurnoVitoria = (TextView) view.findViewById(R.id.texto_turno_vitoria);
        txtTurnoDerrota = (TextView) view.findViewById(R.id.texto_turno_derrota);

        rv = (RecyclerView) view.findViewById(R.id.rv);



        btnTblDanoDeck.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                manipularHeaderTabelaDano();
            }
        });


        new ContentLoader().execute();

    }


    public void setInformacoesDeck() {

        int mediaTempoPartida = (int)(deck.getMediaTurnos() * deck.getMediaTempoTurno());
        int mediaTempoPartidaMinutos = mediaTempoPartida / 60;
        int mediaTempoPartidaSegundos = mediaTempoPartida % 60;

        txtIndiceVitoria.setText(String.format(getString(R.string.PorcentagemIndiceVitoria), (deck.getPartidasGanhas()*100)/ deck.getPartidasJogadas()));
        txtPgPj.setText(String.format(getString(R.string.DeUmtotalDe), deck.getPartidasGanhas(), deck.getPartidasJogadas()));
        txtPE.setText(String.valueOf(deck.getPartidasEmpatadas()));
        txtMediaTurnos.setText(String.format("%d",deck.getMediaTurnos()));

        txtVitCC.setText(String.valueOf(deck.getVitoriasTipoComboConcede()));
        txtVitDV.setText(String.valueOf(deck.getVitoriasTipoLifeLoss()));
        txtVitEV.setText(String.valueOf(deck.getVitoriasTipoPoisonCounter()));

        txtMediaTempoTurno.setText(String.format(getString(R.string.MediaTempoTurno), deck.getMediaTempoTurno()));
        txtMediaTempoPartida.setText(String.format(getString(R.string.MediaTempoPartida), mediaTempoPartidaMinutos, mediaTempoPartidaSegundos));
        txtTurnoVitoria.setText(String.format(getString(R.string.TurnoContagemGraus), deck.getMediaTurnoVitoria()));
        txtTurnoDerrota.setText(String.format(getString(R.string.TurnoContagemGraus), deck.getMediaTurnoDerrota()));

    }


    void setarAdapterTabelaPartida() {


        rv.setAdapter(new TabelaDanoDeckAdapter(deck));
        rv.setLayoutManager(new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false));
    }



    void manipularHeaderTabelaDano() {
        if (txtTblHead.getVisibility() == View.GONE) {
            txtTblHead.setVisibility(View.VISIBLE);
            txtTblDano.setVisibility(View.VISIBLE);
            txtTblVeneno.setVisibility(View.VISIBLE);
            txtTblCura.setVisibility(View.VISIBLE);
            txtTblVida.setVisibility(View.VISIBLE);
        } else {
            txtTblHead.setVisibility(View.GONE);
            txtTblDano.setVisibility(View.GONE);
            txtTblVeneno.setVisibility(View.GONE);
            txtTblCura.setVisibility(View.GONE);
            txtTblVida.setVisibility(View.GONE);
        }
    }





    public void setDeck(Deck deck){
        this.deck = deck;
    }


    public static FragDeckResumo newInstance() {
        return new FragDeckResumo();
    }











    //ASYNCTASKS ============================================================================



    private class ContentLoader extends AsyncTask<Void, Void, Void>{


        @Override
        protected Void doInBackground(Void... params) {

            listaPartidas = iFragOperations.retornarPartidas();
            deck = iFragOperations.getDeck();
            return null;
        }


        @Override
        protected void onPostExecute(Void aVoid) {
            if(listaPartidas != null) {
                setInformacoesDeck();
                if (deck.getPartidasJogadas() > 0) {
                    setarAdapterTabelaPartida();
                }
            }
        }
    }




}
