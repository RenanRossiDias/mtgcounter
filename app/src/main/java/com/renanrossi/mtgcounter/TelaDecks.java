package com.renanrossi.mtgcounter;


import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.v4.app.FragmentActivity;
import android.support.v4.view.ViewPager;
import android.text.Editable;
import android.text.Layout;
import android.text.TextWatcher;
import android.view.Display;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TableRow;
import android.widget.TextView;

import java.util.ArrayList;


public class TelaDecks extends FragmentActivity implements IFragOperations{

    private int actualPosition;
    private int lastPosition;

    private ViewPager pager;
    private ArrayList<Deck> decks;
    private ImageView btnAddDeck;
    private EditText editBuscaDeck;
    private CubicDotItemViewer itemIndicadores;
    LinearLayout llBuscaDeck;
    TextView vazio;
    TextView txtDeckCount;
    private TextView txtQtdTotal;
    private TextView txtQtdAtual;
    ImageView btnPesquisar;
    DatabaseDeckHandler deckHandler;
    //DatabaseCardsHandler cardsHandler;
    DecksFragPagerAdapter deckAdapter;




    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deck_list);

        actualPosition = 0;

        editBuscaDeck = (EditText) findViewById(R.id.edt_teladecks_busca_deck);
        llBuscaDeck = (LinearLayout) findViewById(R.id.ll_teladecks_busca_deck);
        pager = (ViewPager) findViewById(R.id.list_decks);
        btnAddDeck = (ImageView) findViewById(R.id.btn_add_deck);
        txtDeckCount = (TextView) findViewById(R.id.txt_decks_qtd);
        vazio = (TextView) findViewById(R.id.texto_vazio);
        itemIndicadores = (CubicDotItemViewer) findViewById(R.id.item_indicadores);
        txtQtdAtual = (TextView) findViewById(R.id.txt_contador_atual);
        txtQtdTotal = (TextView) findViewById(R.id.txt_contador_total);

        btnPesquisar = (ImageView) findViewById(R.id.btn_pesquisar_decks);

        btnAddDeck.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Intent intent = new Intent(view.getContext(), TelaAddDeck.class);
                startActivity(intent);
            }
        });

        btnPesquisar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(llBuscaDeck.getVisibility() == View.VISIBLE){
                    btnAddDeck.setVisibility(View.VISIBLE);
                    llBuscaDeck.setVisibility(View.GONE);
                    btnPesquisar.setImageDrawable(getResources().getDrawable(R.drawable.ic_lupa_cinza));
                    editBuscaDeck.setText("");
                    hideSoftKeyboard(v);
                }else{
                    llBuscaDeck.setVisibility(View.VISIBLE);
                    btnAddDeck.setVisibility(View.GONE);
                    btnPesquisar.setImageDrawable(getResources().getDrawable(R.drawable.ic_fechar_azul));
                }
            }
        });

        editBuscaDeck.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                buscarDeck();
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }


    @Override
    protected void onResume() {
        super.onResume();
        new ContentLoader().execute();
    }

    @Override
    public void onBackPressed() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    public DatabaseDeckHandler getDeckDatabase(){
        return this.deckHandler;
    }


    public void buscarDeck(){
        if(editBuscaDeck.getText().toString().length() >= ControleConstantes.QTD_MINIMA_CARACTERES_PARA_BUSCA){
            Deck deck;
            for(int i = 0; i < decks.size(); i++){
                deck = decks.get(i);
                String nomeDeck = deck.getNome().toLowerCase();
                if(nomeDeck.contains(editBuscaDeck.getText().toString().toLowerCase())){
                    pager.setCurrentItem(i);
                    System.out.println("Encontrado um match: " + deck.getNome());
                    break;
                }
            }
        }
    }


    @Override
    public void onItemSelected(int position) {
        Intent intent = new Intent(this, TelaDeck.class);
        intent.putExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK, decks.get(position).getId());
        startActivity(intent);
        finish();
    }

    @Override
    public void onShowMoreCardsClicked() {

    }

    @Override
    public void refreshPagerCards() {

    }

    @Override
    public ArrayList<Partida> retornarPartidas() {
        return null;
    }

    @Override
    public Deck getDeck() {
        return null;
    }

    @Override
    public boolean getEstadoAuxiliar() {
        return false;
    }

    @Override
    public void removeCardFromList(MtgCard card) {

    }

    @Override
    public void setThumbDeck(MtgCard card) {

    }

    @Override
    public int getActivityId() {
        return ControleConstantes.ACT_ID_LISTA_DECKS;
    }

    @Override
    public void pesquisarCartas(ArrayList<String> filtros) {

    }

    @Override
    public ArrayList<MtgCard> requisitarListaCartas() {
        return null;
    }

    @Override
    public ArrayList<MtgCard> requisitarListaCartasSide() {
        return null;
    }

    @Override
    public DatabasePartidas requisitarDatabasePartidas() {
        return null;
    }

    @Override
    public DatabaseCardsHandler requisitarDatabaseCards() {
        return null;
    }

    @Override
    public DatabasePreferencias requisitarDatabasePreferencias() {
        return null;
    }

    @Override
    public DatabaseDeckHandler requisitarDatabasedeck() {
        return null;
    }

    public void hideSoftKeyboard(View view) {
        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
        inputMethodManager.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }


   // ======================= ASYNC TASKS ======================

    private class ContentLoader extends AsyncTask<Void, Void, Void>{

        @Override
        protected Void doInBackground(Void... params) {

            deckHandler = new DatabaseDeckHandler(getBaseContext(), null, null, ControleConstantes.V_DB_DECKS);
            deckHandler.addTabelaDecks();

            decks = deckHandler.retornarDecks();
            deckAdapter = new DecksFragPagerAdapter(getSupportFragmentManager(), decks);

            return null;
        }


        @Override
        protected void onPostExecute(Void aVoid) {
            itemIndicadores.setTotalElementsTextView(txtQtdTotal);
            itemIndicadores.setActualPositionTextView(txtQtdAtual);
            pager.setAdapter(deckAdapter);
            if(decks.size() > 0) {
                itemIndicadores.setPager(pager);

                if (getIntent().hasExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK)) {
                    int deckId = (int) getIntent().getSerializableExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK);
                    for(int i = 0; i < decks.size(); i++){
                        if(decks.get(i).getId() == deckId) {

                            actualPosition = i;
                            break;
                        }
                    }
                    System.out.println("(TelaDecks) Este é o meu valor para Serializable DeckId: " + (int) getIntent().getSerializableExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK));
                    pager.setCurrentItem(actualPosition, false);
                }


            }
            pager.setPageMargin(0);
        }
    }









}