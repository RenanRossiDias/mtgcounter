package com.renanrossi.mtgcounter;

import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;

/**
 * Created by Renan Rossi on 18/08/2017.
 */

public class FragDeckList extends Fragment {

    private NonScrollableListView cardsListView;
    private ArrayList<MtgCard> cardsList;
    private DatabaseCardsHandler cardsHandler;
    private DatabaseDeckHandler deckHandler;
    private TextView qtdCards;

    private final int typesCount = ECardTypes.values().length;

    IFragOperations itemSelecionado;

    // INTERFACES DO MÉTODO ===========================================

    public interface OnItemSelected{
        void onItemSelected(int position);
    }

    // FIM DE INTERFACES ==============================================

/*
    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        iFragOperations = (OnItemSelected) activity;
    }
*/

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        itemSelecionado = (IFragOperations) context;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.frag_decklist, container, false);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {

        cardsListView = (NonScrollableListView) view.findViewById(R.id.lv_card_wishlist);



        cardsListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (cardsList.get(position).getName() != null) {
                    itemSelecionado.onItemSelected(position);
                }
            }
        });


        inicializarWishList();

    }


    public void setCardsHandler(DatabaseCardsHandler cardsHandler){
        this.cardsHandler = cardsHandler;
    }

    public void setDeckHandler (DatabaseDeckHandler deckHandler){
        this.deckHandler = deckHandler;
    }




    public void setCardsList(ArrayList <MtgCard> cardsList){
        this.cardsList = cardsList;
    }

    public void inicializarWishList(){

        if (cardsList.size() > 0) { //Se houverem cards na lista de desejos
            cardsListView.setAdapter(new CardListAdapter(getActivity(), cardsList));
        }
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    public static FragDeckList newInstance() {
        return new FragDeckList();
    }
}

