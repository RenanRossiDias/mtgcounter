package com.renanrossi.mtgcounter;

import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;

import static android.view.View.GONE;


public class FragCardsList extends Fragment {

    private ListView cardsListView;
    private CardListAdapter cardListAdapter;
    private ArrayList<MtgCard> cardsList;
    private DatabaseCardsHandler cardsHandler;
    private DatabaseDeckHandler deckHandler;
    private TextView txtQtdCards;
   // private ImageView btnWishCreatures, btnWishEnchantments, btnWishArtifacts, btnWishInstants, btnWishSorceryes, btnWishPlaneswalkers, btnWishLands;
    private View view;

    private LinearLayout footerTypes;

    private ImageView iconeAux;
    private boolean displayHeaderTypes;

    private final int typesCount = ECardTypes.values().length;
    private ECardTypes auxTypeButtons[];           //Cria um vetor de boolean para mostrar quais elementos estão sendo mostrados atualmente na tela
    private ECardTypes typeButtonsShowing[] = new ECardTypes[typesCount];
    private int auxTypeButtonsItemsIndex[] = new int [typesCount]; //Guarda o endereço de cada uma das primeiras cartas dos tipos;

    private int primeiraPosVisivel, ultimaPosVisivel;

    IFragOperations iFragOperations;


        @Override

        public void onAttach(Context context) {
            super.onAttach(context);
            iFragOperations = (IFragOperations) context;
        }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.frag_cardslist, container, false);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {

        this.view = view;

        cardsListView = (ListView) view.findViewById(R.id.lv_card_wishlist);
        txtQtdCards = (TextView) view.findViewById(R.id.txt_qtd_cards);
        footerTypes = (LinearLayout) view.findViewById(R.id.footer_card_types);

        cardsListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                iFragOperations.onItemSelected(position);
                System.out.println("(FragCardsList) onItemClick - Recebido o evento de click!");
            }
        });

        if(displayHeaderTypes){

            cardsListView.setOnScrollListener(new AbsListView.OnScrollListener() {
                @Override
                public void onScrollStateChanged(AbsListView view, int scrollState) {
                }
                @Override
                public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                    destacarIconesTipos();
                }
            });
        }else{
            footerTypes.setVisibility(GONE);
        }

        inicializarWishList();

    }


    public void setCardsHandler(DatabaseCardsHandler cardsHandler){
        this.cardsHandler = cardsHandler;
    }

    public void setDeckHandler (DatabaseDeckHandler deckHandler){
        this.deckHandler = deckHandler;
    }


    public void destacarIconesTipos() {

        primeiraPosVisivel = cardsListView.getFirstVisiblePosition(); //Capta a primeira view mostrada na tela
        ultimaPosVisivel = cardsListView.getLastVisiblePosition();     //Capta a última view mostrada na tela


        auxTypeButtons = new ECardTypes[typesCount];

        for (int i = primeiraPosVisivel; i <= ultimaPosVisivel; i++) {     // Laço entre todas as views mostradas na tela atualmente
            auxTypeButtons[cardsList.get(i).getHeaderType().getPosition()] = cardsList.get(i).getHeaderType();  //Capta a posição do tipo e seta o mesmo em verdadeiro
        }


        for (int i = 0; i < typesCount; i++) {
            if (typeButtonsShowing[i] == null && auxTypeButtons[i] != null) { //Se não houver este tipo nos tipos, e houver no auxiliar, então este tipo é novo. Adicione este tipo aos tipos.
                typeButtonsShowing[i] = auxTypeButtons[i];
                animarIconesTipos(typeButtonsShowing[i].getBtnId(), true);

            } else if (typeButtonsShowing[i] != null && auxTypeButtons[i] == null) { //Se não houver este tipo no auxiliar, e houver nos tipos sendo exibidos, então este tipo não está sendo exibido. Remova este tipo dos tipos.
                animarIconesTipos(typeButtonsShowing[i].getBtnId(), false);
                typeButtonsShowing[i] = null;

            }
        }


    }

    public void scrollToHeaderOfType(int posicao) {


        cardsListView.setSelectionFromTop(posicao, 0);
        System.out.println(String.format("Now scrolling to position: %d", posicao));
//
//        int i;
//
//        for( i = 0; i < cardsList.size(); ){
//
//            System.out.println(String.format("Checando se %s é igual à %s",cardsList.get(i).getHeaderType().name(), type.name()));
//
//            if(cardsList.get(i).getHeaderType() == type){
//                cardsListView.setSelectionFromTop(i, 0);
//                System.out.println(String.format("Now scrolling to position: %d", i));
//                break;
//            }else{
//                i++;
//            }
//        }

    }


    public void animarIconesTipos(int iconId, boolean fatUp) {
        if (fatUp) {
            iconeAux = (ImageView) view.findViewById(iconId);
           // iconeAux.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.ic_fatup));
           iconeAux.setColorFilter(null);
        } else {
            iconeAux = (ImageView) view.findViewById(iconId);
           // iconeAux.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.ic_fatdown));
            iconeAux.setColorFilter(new PorterDuffColorFilter(getResources().getColor(R.color.sombra), PorterDuff.Mode.SRC_IN));
        }

    }



    public void setCardsList(ArrayList <MtgCard> cardsList){
        this.cardsList = cardsList;
    }

    public void inicializarWishList(){

        if (cardsList != null && cardsList.size() > 0 ) { //Se houverem cards na lista de desejos
            CardSorter.retornarListaTipos(cardsList);
            cardListAdapter = new CardListAdapter(getActivity(), cardsList);
            cardsListView.setAdapter(cardListAdapter);
            txtQtdCards.setText(String.format("%d", cardsList.size()));
            if(displayHeaderTypes){
                setListHeaders(cardsList);
                destacarIconesTipos();

            }
        }
    }


    @Override
    public void onResume() {
        super.onResume();
    }

    public static FragCardsList newInstance(boolean displayHeaderTypes) {
        FragCardsList fragCardsList = new FragCardsList();
        fragCardsList.setDisplayHeaderTypes(displayHeaderTypes);
        return fragCardsList;
    }

    public void setListHeaders(ArrayList <MtgCard> cardsList){



        MtgCard cardAtual;
        auxTypeButtons = new ECardTypes[typesCount];
        for(int i = 0; i < auxTypeButtonsItemsIndex.length ; i++){
            auxTypeButtonsItemsIndex[i] = -1;
        }

        for(int i = cardsList.size() - 1; i > -1 ; i--){
            cardAtual = cardsList.get(i);
            auxTypeButtons[cardAtual.getHeaderType().getPosition()] = cardAtual.getHeaderType();  //Capta a posição do tipo e seta o mesmo em verdadeiro
            auxTypeButtonsItemsIndex[cardAtual.getHeaderType().getPosition()] = i;

        }

        LayoutInflater inflater = LayoutInflater.from(getContext());

        for (int i = 0; i < typesCount; i++) {

            if (auxTypeButtons[i] != null) {

                iconeAux = (ImageView) inflater.inflate(R.layout.col_icon_headertype, footerTypes, false);
                footerTypes.addView(iconeAux);

                iconeAux.setImageDrawable(auxTypeButtons[i].getDrawableType(getContext()));
                iconeAux.setId(auxTypeButtons[i].getBtnId());
                //iconeAux.setLayoutParams(new LinearLayout.LayoutParams(0 , ViewGroup.LayoutParams.MATCH_PARENT, 1));


                final int j = i;

                iconeAux.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        System.out.println("Tentando scroll para a posição: " + String.valueOf(j));
                        scrollToHeaderOfType(auxTypeButtonsItemsIndex[j]);

                    }
                });

                //iconeAux = (ImageView) view.findViewById(auxTypeButtons[i].getBtnId());

                   // iconeAux.setVisibility(View.VISIBLE);

            }
        }


    }



    public void setInterface(Context context){
        iFragOperations = (IFragOperations) context;
    }

    public void refreshPagerCards(){
        cardListAdapter = new CardListAdapter(getContext(), cardsList);
        if(cardsList.size() > 0)
            cardsListView.setAdapter(cardListAdapter);
        txtQtdCards.setText(String.format("%d", cardsList.size()));

        System.out.println("(FragCardsList) Recebida a notificaçao para atualizar a minha listView");

    }

    public boolean isDisplayHeaderTypes() {
        return displayHeaderTypes;
    }

    public void setDisplayHeaderTypes(boolean displayHeaderTypes) {
        this.displayHeaderTypes = displayHeaderTypes;
    }

    public ListView getCardsListView() {
        return cardsListView;
    }
}



