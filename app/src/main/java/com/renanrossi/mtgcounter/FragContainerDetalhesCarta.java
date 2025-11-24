package com.renanrossi.mtgcounter;

import android.content.Context;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.view.ViewPager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.ArrayList;


public class FragContainerDetalhesCarta extends Fragment{


    private DatabaseCardsHandler cardsHandler;
    private DatabaseDeckHandler deckHandler;
    private ArrayList <MtgCard> cardsList;
    private Deck deck;
    private int position = 0;


    private ViewPager pager;
    private CubicDotItemViewer itemIndicador;
    private TextView txtQtdTotal;
    private TextView txtQtdAtual;

    private IFragOperations iFragOperations;
   //private TextView txtQtdCardsAtual, txtQtdCardsTotal;



    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.frag_container_card_detalhes, container, false);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        pager = (ViewPager) view.findViewById(R.id.pager_detalhes_carta);
        itemIndicador = (CubicDotItemViewer) view.findViewById(R.id.item_indicadores);
        txtQtdAtual = (TextView) view.findViewById(R.id.txt_contador_atual);
        txtQtdTotal = (TextView) view.findViewById(R.id.txt_contador_total);
       // txtQtdCardsAtual = (TextView) view.findViewById(R.id.txt_card_qtd_atual);
       // txtQtdCardsTotal = (TextView) view.findViewById(R.id.txt_card_qtd_total);

        triggerAdapter(cardsList);
        //refreshPageCounter(pager.getCurrentItem());
    }

    public void refreshPageCounter(int position){
        //txtQtdCardsAtual.setText(String.valueOf(position + 1));
    }

    public void setCardsHandler(DatabaseCardsHandler cardsHandler){
        this.cardsHandler = cardsHandler;
    }

    @Override
    public void onAttach(Context context) {
        iFragOperations = (IFragOperations) getActivity();
        super.onAttach(context);
    }

    public void setDeckHandler (DatabaseDeckHandler deckHandler){
        this.deckHandler = deckHandler;
    }


    public void setCardsList(ArrayList <MtgCard> cardsList){
        this.cardsList = cardsList;
    }

    public void triggerAdapter(ArrayList <MtgCard> cardsList){
        if(cardsList != null) {
            setCardsList(cardsList);
            pager.setAdapter(new CardsFragPagerAdapter(getChildFragmentManager(), cardsList));
            setCardPosition(position);
            itemIndicador.setPager(pager);
            itemIndicador.setTotalElementsTextView(txtQtdTotal);
            itemIndicador.setActualPositionTextView(txtQtdAtual);
        }
    }

    public void setDeck(Deck deck){
        this.deck = deck;
    }



    public static FragContainerDetalhesCarta newInstance() {
        return new FragContainerDetalhesCarta();
    }

    public void refreshPagerCards(){
        if(pager.getAdapter() != null) {
            pager.getAdapter().notifyDataSetChanged();
            System.out.println("(FragContainerDetalhesCarta) Recebida a notificaçao para atualizar a minha listView");
        }
    }


    public ViewPager getPager() {
        return pager;
    }

    public void setPosition(int position){
        this.position = position;
    }

    public void setCardPosition (int position){
        pager.setCurrentItem(position, false);
    }

}
