package com.renanrossi.mtgcounter;

import android.content.Context;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentTransaction;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TableRow;
import android.widget.TextView;

import java.util.ArrayList;


public class FragContainerCardList extends Fragment{


    private FrameLayout container;
    private IFragOperations iFragOperations;

    private DatabaseDeckHandler databaseDeckHandler;
    private DatabaseCardsHandler databaseCardsHandler;

    private ArrayList <MtgCard> cardsListMain;
    private ArrayList <MtgCard> cardsListSide;

    private ArrayList <MtgCard> cardsList;

    private FragCardsList fragCardsList;
    private FragContainerDetalhesCarta fragContainerDetalhesCarta;

    private boolean mostrandoMain, mostrandoSide, mostrandoDetalhesCarta;

    int corQtdAnterior, corBoardAnterior;
    private TextView txtMainBoard, txtSideBoard, txtBoardAnterior;
    private TextView txtQtdMainBoard, txtQtdSideBoard, txtQtdBoardAnterior;
    private TableRow trMainSide;


    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.frag_container_cardlist, container, false);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        container = (FrameLayout) view.findViewById(R.id.frag_container);

        txtMainBoard = (TextView)view.findViewById(R.id.txt_mainboard);
        txtSideBoard = (TextView) view.findViewById(R.id.txt_sideboard);

        txtQtdMainBoard = (TextView) view.findViewById(R.id.txt_qtd_mainboard);
        txtQtdSideBoard = (TextView) view.findViewById(R.id.txt_qtd_sideboard);

        trMainSide = (TableRow) view.findViewById(R.id.tr_main_side);


        trMainSide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                trocarMainSide();
            }
        });

        mostrandoMain = mostrandoSide = false;

        cardsListMain = iFragOperations.requisitarListaCartas();
        cardsListSide = iFragOperations.requisitarListaCartasSide();

        refreshQuantidadesHeader();
        trocarMainSide();
    }

    public void refreshQuantidadesHeader(){
        txtQtdMainBoard.setText(String.valueOf(iFragOperations.getDeck().getQuantidadeCartas()));
        txtQtdSideBoard.setText(String.valueOf(iFragOperations.getDeck().getQuantidadeCartasSide()));
    }

    void trocarMainSide(){
        if(mostrandoMain) {

            mostrandoMain = false;
            mostrandoSide = true;

            txtBoardAnterior.setTextColor(corBoardAnterior);
            txtQtdBoardAnterior.setTextColor(corQtdAnterior);

            corBoardAnterior = txtSideBoard.getCurrentTextColor();
            corQtdAnterior = txtQtdSideBoard.getCurrentTextColor();

            txtSideBoard.setTextColor(getContext().getResources().getColor(R.color.branco));
            txtQtdSideBoard.setTextColor(getContext().getResources().getColor(R.color.branco));

            txtBoardAnterior = txtSideBoard;
            txtQtdBoardAnterior = txtQtdSideBoard;

            cardsList = cardsListSide; //Configura a lista de cartas atual como sendo o MAIN
            carregarListaCartas(0); //Carrega o mainboard

        }
        else if(mostrandoSide) {
            mostrandoMain = true;
            mostrandoSide = false;

            txtBoardAnterior.setTextColor(corBoardAnterior);
            txtQtdBoardAnterior.setTextColor(corQtdAnterior);

            corBoardAnterior = txtMainBoard.getCurrentTextColor();
            corQtdAnterior = txtQtdMainBoard.getCurrentTextColor();

            txtMainBoard.setTextColor(getContext().getResources().getColor(R.color.branco));
            txtQtdMainBoard.setTextColor(getContext().getResources().getColor(R.color.branco));

            txtBoardAnterior = txtMainBoard;
            txtQtdBoardAnterior = txtQtdMainBoard;

            cardsList = cardsListMain; //Configura a lista de cartas atual como sendo o SIDE
            carregarListaCartas(0); //Carrega o sideboard

        }else{
            mostrandoMain = true;
            mostrandoSide = false;

            corBoardAnterior = txtSideBoard.getCurrentTextColor();
            corQtdAnterior = txtQtdSideBoard.getCurrentTextColor();

            txtMainBoard.setTextColor(getContext().getResources().getColor(R.color.branco));
            txtQtdMainBoard.setTextColor(getContext().getResources().getColor(R.color.branco));

            txtBoardAnterior = txtMainBoard;
            txtQtdBoardAnterior = txtQtdMainBoard;

            cardsList = cardsListMain; //Configura a lista de cartas atual como sendo o MAIN

            carregarListaCartas(0); //Carrega o mainboard
        }

    }



    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        iFragOperations = (IFragOperations) getActivity();
    }


    public void setCardsListMain(ArrayList cardsListMain) {
        this.cardsListMain = cardsListMain;
    }

    public void setCardsListSide(ArrayList cardsListSide) {
        this.cardsListSide = cardsListSide;
    }

    public void carregarListaCartas(int position){

        mostrandoDetalhesCarta = false;

        fragCardsList = FragCardsList.newInstance(false);
        fragCardsList.setCardsHandler(databaseCardsHandler);
        fragCardsList.setDeckHandler(databaseDeckHandler);
        fragCardsList.setCardsList(cardsList);
        fragCardsList.setInterface(getContext());

        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        // if(fragContainerDetalhesCarta != null)
        //     fragmentTransaction.remove(fragContainerDetalhesCarta);
        fragmentTransaction.setCustomAnimations(R.anim.slide_in_left, R.anim.slide_out_right);

        //if(fragContainerDetalhesCarta != null)
        //fragmentTransaction.remove(fragContainerDetalhesCarta);
        //fragmentTransaction.add(container.getId(), fragCardsList);
        fragmentTransaction.replace(container.getId(), fragCardsList);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commit();



    }

    public void carregarDetalhesCartas(int position){

        mostrandoDetalhesCarta = true;

        fragContainerDetalhesCarta = FragContainerDetalhesCarta.newInstance();
        fragContainerDetalhesCarta.setCardsHandler(databaseCardsHandler);
        fragContainerDetalhesCarta.setDeckHandler(databaseDeckHandler);
        fragContainerDetalhesCarta.setDeck(iFragOperations.getDeck());
        fragContainerDetalhesCarta.setCardsList(cardsList);
        fragContainerDetalhesCarta.setPosition(position);

        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        // if(fragCardsList != null)
        //    fragmentTransaction.remove(fragCardsList);
        fragmentTransaction.setCustomAnimations(R.anim.slide_in_left, R.anim.slide_out_right);

       // if(fragCardsList != null)
       // fragmentTransaction.remove(fragCardsList);
       // fragmentTransaction.add(container.getId(), fragContainerDetalhesCarta);

        fragmentTransaction.replace(container.getId(), fragContainerDetalhesCarta);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commit();



        System.out.println("(FragContainerCardList) Carregando fragContainerDetalhesCarta");
    }

    public boolean isMostrandoMain() {
        return mostrandoMain;
    }

    public boolean isMostrandoSide() {
        return mostrandoSide;
    }

    public boolean isMostrandoDetalhesCarta() {
        return mostrandoDetalhesCarta;
    }

    public ArrayList<MtgCard> getCardsList() {
        return cardsList;
    }

    public FragCardsList getFragCardsList() {
        return fragCardsList;
    }

    public FragContainerDetalhesCarta getFragContainerDetalhesCarta() {
        return fragContainerDetalhesCarta;
    }

    public static FragContainerCardList newInstance(){
        return new FragContainerCardList();
    }

}
