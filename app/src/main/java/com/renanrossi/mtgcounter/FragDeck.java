package com.renanrossi.mtgcounter;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.TransitionDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;
import java.net.URL;
import java.util.StringTokenizer;

import io.magicthegathering.javasdk.resource.Card;


public class FragDeck extends Fragment {


    View view;
    Deck deck;
    int id;

    TextView txtNome;
    TextView txtFormato;
    TextView txtPartidas;
    TextView txtDataDia, txtDataMes, txtDataAno;
    TextView txtQtdCards;
    TableRow trContainerCores;
    FrameLayout shadow;
    ImageView imgDeckFavorito, imgThumbDeck;
    LinearLayout deckHeader, fragDeckBody;

    IFragOperations iFragOperations;

    TransitionDrawable transition;

    RetrieveThumbTask retrieveThumbTask;


    private final int tempoTransiçãoDaAnimação = 400; //<<<<<<<<<<<<<<<<<< TEMPO CONSTANTE DA ANIMAÇÃO DE TRANSIÇÃO DOS BACKGROUNDS

    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.frag_deck, container, false);
    }


    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        iFragOperations = (IFragOperations) context;
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        this.view = view;

        fragDeckBody = (LinearLayout) view.findViewById(R.id.ll_fragdeck_listadecks);
        deckHeader = (LinearLayout) view.findViewById(R.id.lay_deck_header);
        txtNome = (TextView) view.findViewById(R.id.deck_edit_row_nome);
        txtFormato = (TextView) view.findViewById(R.id.deck_edit_row_formato);
        txtPartidas = (TextView) view.findViewById(R.id.deck_edit_row_partidas);
        txtDataDia = (TextView) view.findViewById(R.id.txt_data_dia);
        txtDataMes = (TextView) view.findViewById(R.id.txt_data_mes);
        txtDataAno = (TextView) view.findViewById(R.id.txt_data_ano);
        trContainerCores = (TableRow) view.findViewById(R.id.tr_color_container);
        txtQtdCards = (TextView) view.findViewById(R.id.txt_decks_cards_qtd);
        imgDeckFavorito = (ImageView) view.findViewById(R.id.deck_favorito);
        imgThumbDeck = (ImageView) view.findViewById(R.id.img_thumb_deck);
        shadow = (FrameLayout) view.findViewById(R.id.lay_fragdeck_shadow);


        imgDeckFavorito.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                favoritarDeck(deck);
            }
        });

        fragDeckBody.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                iFragOperations.onItemSelected(id);
            }
        });

        retrieveThumbTask = new RetrieveThumbTask();
       retrieveThumbTask.execute();
        setFragDeckInfo(this.deck);
    }


    public void setFragmentDeck(Deck deck) {

        this.deck = deck;

    }

    public void setFragmentId(int id){
        this.id = id;
    }

    public int getFragmentId(){
        return this.id;
    }

    public boolean isShadowVisisble(){
        return shadow.getVisibility() == View.VISIBLE;
    }

    public void alternarSombra(){
        if(shadow.getVisibility() == View.VISIBLE)
            shadow.setVisibility(View.GONE);
        else
            shadow.setVisibility(View.VISIBLE);
    }


    public void setFragDeckInfo(Deck deck) {

        txtNome.setText(deck.getNome());
        txtFormato.setText(getContext().getResources().getString(deck.getFormato().getStringFormatoId()));
        txtPartidas.setText(String.format(getResources().getString(R.string.DeUmtotalDe),deck.getPartidasGanhas(),deck.getPartidasJogadas()));

        StringTokenizer stringTokenizer = new StringTokenizer(deck.getDataCriaçãoDeck(), ControleConstantes.CHAR_SEPARADOR_DATA);
        txtDataAno.setText(stringTokenizer.nextElement().toString());
        txtDataMes.setText(stringTokenizer.nextElement().toString());
        txtDataDia.setText(stringTokenizer.nextElement().toString());

        txtQtdCards.setText(String.valueOf(deck.getQuantidadeCartas()));
        setUiDeckFavorito();

        configurarCores(deck.getCores());

    }



    public void setUiDeckFavorito(){
        imgDeckFavorito.setImageDrawable((deck.isDeckFavorito() ? getResources().getDrawable(R.drawable.ic_star_whte) : getResources().getDrawable(R.drawable.ic_hollow_star_cinza)));
    }


    private void configurarCores( char[] coresDeck){

        View corView;

    for (char corMana : coresDeck) {
        corView = getActivity().getLayoutInflater().inflate(R.layout.col_color_frag_deck, trContainerCores, false);
        corView.setBackground(getResources().getDrawable(Ecor.retornarCorDeChar(corMana)));
       trContainerCores.addView(corView);
        System.out.println("(FragDeck) configurarCores : Inflando view cuja cor é: " + corMana);
    }


    }

    @Override
    public void onPause() {
        if(retrieveThumbTask != null)
            retrieveThumbTask.cancel(true);
        super.onPause();
    }

    public void favoritarDeck(Deck deck) {
        String mensagem;
        if (!deck.isDeckFavorito()) { //Se o deck não estiver favoritado
            deck.setDeckFavorito(true);
            mensagem = String.format(getResources().getString(R.string.ToastDeckFavoritado), deck.getNome());
        } else {
            deck.setDeckFavorito(false);
            mensagem = String.format(getResources().getString(R.string.ToastDeckDesfavoritado), deck.getNome());
        }
        Toast.makeText(getContext(), mensagem, Toast.LENGTH_SHORT).show();
        ((TelaDecks)getActivity()).getDeckDatabase().editarDeck(deck);
        setUiDeckFavorito();
    }


    public Deck getDeck(){
        return this.deck;
    }

    @Override
    public void onResume() {
        super.onResume();

    }



    // ASYNCTASKS ===========================================================


    private class RetrieveThumbTask extends AsyncTask<Void, Void, Void> {

        Bitmap downloadedImgCard;

        // boolean hadError;

        @Override
        protected Void doInBackground(Void... params) {

            if(deck.getImagem() != null) {   //O cara não definiu uma imagem para o deck, mas existem cartas neste deck.

                downloadedImgCard = CardImageLoader.carregarImagem(getActivity().getApplicationContext(), deck.getImagem());
                if(downloadedImgCard != null) {
                    downloadedImgCard = CardImageLoader.cropCard(downloadedImgCard);
                }
                /*
                if (CardImageLoader.findCard(getActivity(), deck.getImagem())){
                    downloadedImgCard = CardImageLoader.cropLoadCardImage(getActivity(), deck.getImagem());
                    System.out.println("(FragDeck) Estou carregando a thumb na inicialização da activity.");
                }
                */
            }

            return null;
        }




        @Override
        protected void onPostExecute(Void aVoid) {
            // if(!hadError){
            if(downloadedImgCard != null) {
                imgThumbDeck.setImageBitmap(downloadedImgCard);
            }else{
                imgThumbDeck.startAnimation(AnimationUtils.loadAnimation(getActivity(), R.anim.ic_loading_rotating_slow));
            }
            //imgThumbDeck.startAnimation(AnimationUtils.loadAnimation(getApplicationContext(), R.anim.ic_fadeout));
            //}
        }

        @Override
        protected void onCancelled(Void aVoid) {
            // if(!hadError)

            super.onCancelled(aVoid);
        }
    }







}
