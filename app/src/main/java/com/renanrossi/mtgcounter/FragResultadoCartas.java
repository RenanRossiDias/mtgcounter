package com.renanrossi.mtgcounter;



import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.v4.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.OverScroller;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.StringTokenizer;
import java.util.zip.Inflater;

import io.magicthegathering.javasdk.api.CardAPI;
import io.magicthegathering.javasdk.api.MTGAPI;
import io.magicthegathering.javasdk.resource.Card;


public class FragResultadoCartas extends Fragment {


    private OverScrollListView lv;
    //private TextView txtQtdCartasEncontradas;
    private View footerView;
    private RelativeLayout loadingScreen;
    private ImageView loadingIcon;
    private Animation animFadeIn, animFadeOut;

    private TextView txtQtdTotal;
    private TextView txtQtdAtual;

    private int qtdCards = 0;
    private int posAnterior = 0;

    ArrayList<MtgCard> cardsList;
    List<Card> busca;
    List<String> filters;
    private CardSearchAdapter cardSearchAdapter;
    private boolean novaConsulta = false;

    boolean hadNetworkError = false;

    // RetrieveCardsTask cardsTask;

    private IFragOperations iFragOperations;



    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.frag_resultado_cartas, container, false);
    }

    public void onViewCreated(View view, Bundle savedInstanceState) {


        lv = (OverScrollListView) view.findViewById(R.id.list_cards);
        loadingScreen = (RelativeLayout) view.findViewById(R.id.card_results_loading);
        loadingIcon = (ImageView) view.findViewById(R.id.ic_loading);
        txtQtdAtual = (TextView) view.findViewById(R.id.txt_contador_atual);
        txtQtdTotal = (TextView) view.findViewById(R.id.txt_contador_total);
        // txtQtdCartasEncontradas = (TextView) view.findViewById(R.id.txt_resultado_busca_qtd);


        animFadeOut = AnimationUtils.loadAnimation(getContext(), R.anim.ic_fadeout);
        animFadeIn = AnimationUtils.loadAnimation(getContext(), R.anim.lay_fadein);

        animFadeIn.setAnimationListener(new Animation.AnimationListener() {
            public void onAnimationStart(Animation animation) {
            }

            public void onAnimationRepeat(Animation animation) {
            }

            public void onAnimationEnd(Animation animation) {
                loadingIcon.getAnimation().cancel();
                loadingScreen.setVisibility(View.INVISIBLE);

            }
        });

        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                iFragOperations.onItemSelected(position);
            }
        });

    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        iFragOperations = (IFragOperations) context;
    }

    public static FragResultadoCartas newInstance() {
        return new FragResultadoCartas();
    }



    public void animarBusca() {
        loadingScreen.setVisibility(View.VISIBLE);
        loadingScreen.startAnimation(animFadeOut);
        loadingIcon.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.ic_loading_rotating));
    }

    public void fimAnimacao() {
        loadingScreen.startAnimation(animFadeIn);
    }



    public CardSearchAdapter getCardSearchAdapter() {
        return cardSearchAdapter;
    }

    public void resetarTermosBusca() {

        if(cardsList != null) {
            cardsList.clear();
        }


            removerBotaoMaisCards();


        posAnterior = 0;
        cardSearchAdapter = null;
        lv.setAdapter(null);
        setInformacaoQuantidadeCartas(qtdCards, 0);
    }


    public void setInformacaoQuantidadeCartas(int totalCards, int cardsCarregados){
        txtQtdAtual.setText(String.valueOf(cardsCarregados));
        txtQtdTotal.setText(String.valueOf(totalCards));
    }

    public void setCardsList(ArrayList <MtgCard> cardsList){
        this.cardsList = cardsList;
        if(this.cardsList.size() > 0) {
            cardSearchAdapter = new CardSearchAdapter(getContext(), cardsList);
            lv.setAdapter(cardSearchAdapter);
        }
    }

    public void setLvSelection(int pos){
        lv.setSelection(pos);
    }


    public void removerBotaoMaisCards(){
        if(footerView != null) {
            lv.removeFooterView(footerView);
        }
    }

    public void mostrarBotaoMaisCards(){

        lv.setOverScrollOffsetY(300);
       // lv.setOverscrollFooter(getResources().getDrawable(R.drawable.ic_mana_azul_completa));
        footerView = LayoutInflater.from(getContext()).inflate(R.layout.row_card_mais_cards, null , false);
       final ImageView imgMaisCards = (ImageView) footerView.findViewById(R.id.img_mais_cards);
        final TextView txtMaisCards = (TextView) footerView.findViewById(R.id.txt_mais_cards);

        lv.addFooterView(footerView);
        lv.setOverScrollListener(new OverScrollListView.OverScrolledListener() {
            @Override
            public void overScrolled(int scrollY, int maxY, boolean exceededOffset, boolean didFinishOverScroll) {
                // You can check the scrollY value and use it however you need. (0-maxY)
                if(scrollY < (maxY/2)) { // you are on the lower half of the offset.
                    // do something
                }else if(scrollY == maxY) { // you are at full offset.
                    System.out.println("(FragResultadoCartas) fulloffset ");
                    txtMaisCards.setText(getContext().getResources().getString(R.string.InfoCarregando));
                   imgMaisCards.setImageDrawable(getContext().getResources().getDrawable(R.drawable.ic_mtgc));
                    imgMaisCards.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.ic_loading_rotating));
                    iFragOperations.onShowMoreCardsClicked();
                    lv.removeOverScrollListener();
                }else{  // anything below half offset.
                    // do Something
                }

                // Still pulling down after full offset. Value satying at maxY.
                if(exceededOffset){
                    System.out.println("(FragResultadoCartas) exceededOffset ");
                }

                // You can check if the view is back to 0 offset after its been pulled.
                // This will currently be true if you swipe it back or let it go and let
                // the view bounce.
                if(didFinishOverScroll){
                    System.out.println("(FragResultadoCartas) didFinishOVerScroll ");

                }
            }

        });




    }


    public int getFirstLvVisiblePosition(){
        return lv.getFirstVisiblePosition();
    }

    // FUNÇÕES ASSÍNCRONAS



/*
    private class RetrieveConnectionTask extends AsyncTask<Void, Void, Void> { //Assync para verificar se há conexão com a internet.

        @Override
        protected Void doInBackground(Void... params) {

            try {
                HttpURLConnection urlc = (HttpURLConnection)
                        (new URL("http://clients3.google.com/generate_204")
                                .openConnection());
                urlc.setRequestProperty("User-Agent", "Android");
                urlc.setRequestProperty("Connection", "close");
                urlc.setConnectTimeout(1500);
                urlc.connect();
                System.out.println("Connection Succesfull");

            } catch (IOException e) {
                hadNetworkError = true;
                System.out.println("Error checking internet connection" + e);


            }

            return null;
        }


        @Override
        protected void onPostExecute(Void aVoid) {
           // cardsTask = new RetrieveCardsTask();
           // if (hadNetworkError)
           //     cardsTask.cancel(true);
          //  else
            //    cardsTask.execute();
        }
    }








/*
    private class RetrieveCardsTask extends AsyncTask<Void, Void, Void> { //Assync para retornar lista de cartas conforme termos pesquisados.


        @Override
        protected Void doInBackground(Void... params) {


            if (hadNetworkError)
                cardsTask.cancel(true);

            if (cardsList.size() > 0) { // Se a lista de cartas já estiver populada, então esta é uma nova consulta
                posAnterior = cardsList.size() - 1;
                novaConsulta = true;
            }

            try {

                busca = CardAPI.iniciarNovaBusca(filters);

                System.out.println("Buscando cartas...");
            } catch (Exception e) {
                hadNetworkError = true;
                this.cancel(true);
            }
            qtdCards = busca.size();
            for(Card card : busca){
                cardsList.add(new MtgCard(card));
            }

            return null;
        }

        @Override
        protected void onCancelled(Void aVoid) {
            System.out.println("Connection aborted");
            if (hadNetworkError) {
                if (cardsList.size() > 0) {
                    fimAnimacao();
                    ((TelaBuscaCartas) getActivity()).reduzirPagiNum();
                    ((TelaBuscaCartas) getActivity()).displayMensagemErro(getResources().getString(R.string.NãoConectoÀInternet));
                } else {
                    ((TelaBuscaCartas) getActivity()).retornarParaBusca(true, getResources().getString(R.string.NãoConectoÀInternet));
                }
            }
            hadNetworkError = false;
            super.onCancelled(aVoid);
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            if (cardsList.size() > 0) {
                boolean mostrarBotaoMaisCartas = false;
                cardsList = organizarCards(cardsList);

                System.out.println(String.format("(FragResultadoCartas)Tamanho cards: %d", cardsList.size()));

//                txtQtdCartasEncontradas.setText(String.format("%d", cardsList.size()));

                if (qtdCards % 100 == 0) {
                    mostrarBotaoMaisCartas = true;
                }
                fimAnimacao();
                setCardAdapter(mostrarBotaoMaisCartas);


            } else {
                ((TelaBuscaCartas) getActivity()).retornarParaBusca(true, getResources().getString(R.string.NãoEncontreiCards));
            }

        }


    }
*/
}
