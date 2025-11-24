package com.renanrossi.mtgcounter;

import android.content.Intent;
import android.graphics.Point;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.SystemClock;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentTransaction;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.Display;
import android.view.DragEvent;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Chronometer;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.util.ArrayList;

public class TelaPlayTest extends FragmentActivity implements IPlayTest, IFragOperations{


    ArrayList<MtgCard> cardDeck;
    ArrayList<MtgCard> cardsDeck;
    ArrayList<MtgCard> cardsHand;
    ArrayList<MtgCard> cardsField;
    ArrayList<AdapterRVCards.MyViewHolder> holderCardsField;

    DatabaseCardsHandler cardsHandler;
    DatabaseDeckHandler deckHandler;
    AdapterRVCards adapterRVCardsHand;
    AdapterRVCards adapterRVCardsDeck;
    Deck deck;
    TestCardsOperations testCardsOperations;
    RelativeLayout rlDeckInfo;
    FragDetalhesCarta fragDetalhesCarta;

    boolean displayedLastElement = false;
    boolean displayedFirstElement = false;
    boolean podeMuligar;

    View viewShadowHandCardsRight, viewShadowHandCardsLeft;
    TextView txtQtdCardsHand, txtQtdCardsDeck, txtQtdCardsField, txtTurnos, txtVida;
    ImageView imgDeckMaisOpcoes, imgCardBack, imgPassarTurno;

    FrameLayout fragContainer;

    Chronometer cronoJogo, cronoTurno;

    RecyclerView recyclerViewCardsHand;
    RelativeLayout rlField;
    RecyclerView recyclerViewCardsDeck;

    int alturaTela, larguraTela;
    int rodada;
    int mulligan;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_playtest);

        viewShadowHandCardsRight = findViewById(R.id.view_shadow_more_cards_end);
        viewShadowHandCardsLeft = findViewById(R.id.view_shadow_more_cards_start);

        cronoJogo = (Chronometer) findViewById(R.id.crono_playtest_tempo);
        cronoTurno = (Chronometer) findViewById(R.id.crono_playtest_tempo_turno);

        txtQtdCardsHand = (TextView) findViewById(R.id.txt_hand_qtd);
        txtQtdCardsDeck = (TextView) findViewById(R.id.txt_deck_qtd);
        txtQtdCardsField = (TextView) findViewById(R.id.txt_field_qtd);
        txtTurnos = (TextView) findViewById(R.id.txt_turnos);
        txtVida = (TextView) findViewById(R.id.txt_vida);
        rlDeckInfo = (RelativeLayout) findViewById(R.id.rl_deck_info_container);
        recyclerViewCardsDeck = (RecyclerView) findViewById(R.id.rv_playtest_mini_cards_deck);
        imgDeckMaisOpcoes = (ImageView) findViewById(R.id.btn_deck_mais_opcoes);
        imgCardBack = (ImageView) findViewById(R.id.img_cardback);
        imgPassarTurno = (ImageView) findViewById(R.id.btn_passar_turno);
        recyclerViewCardsHand = (RecyclerView) findViewById(R.id.rv_playtest_mini_cards);
        rlField = (RelativeLayout) findViewById(R.id.rl_playtest_field);

        fragContainer = (FrameLayout) findViewById(R.id.frag_container);


        rlField.setOnDragListener(new View.OnDragListener() {
            @Override
            public boolean onDrag(View v, DragEvent event) {
                return testCardsOperations.drop(v, event);
            }
        });

        recyclerViewCardsHand.setOnDragListener(new View.OnDragListener() {
            @Override
            public boolean onDrag(View v, DragEvent event) {
                return testCardsOperations.drop(v, event);
            }
        });

        recyclerViewCardsDeck.setOnDragListener(new View.OnDragListener() {
            @Override
            public boolean onDrag(View v, DragEvent event) {
                return testCardsOperations.drop(v, event);
            }
        });

        recyclerViewCardsDeck.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()){
                    case MotionEvent.ACTION_DOWN:
                        testCardsOperations.scry(true);
                        podeMuligar = false;
                        return true;


                }
                return false;
            }
        });


        recyclerViewCardsHand.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {

                if(((LinearLayoutManager)recyclerView.getLayoutManager()).findLastCompletelyVisibleItemPosition() == (cardsHand.size() - 1)){
                    viewShadowHandCardsRight.startAnimation(AnimationUtils.loadAnimation(getApplicationContext(), R.anim.ic_fadein));
                    displayedLastElement = true;
                }else if(displayedLastElement){
                    viewShadowHandCardsRight.startAnimation(AnimationUtils.loadAnimation(getApplicationContext(), R.anim.ic_fadeout));
                    displayedLastElement = false;
                }

                if(((LinearLayoutManager)recyclerView.getLayoutManager()).findFirstCompletelyVisibleItemPosition() == 0){
                    viewShadowHandCardsLeft.startAnimation(AnimationUtils.loadAnimation(getApplicationContext(), R.anim.ic_fadein));
                    displayedFirstElement = true;
                }else if(displayedFirstElement){
                    viewShadowHandCardsLeft.startAnimation(AnimationUtils.loadAnimation(getApplicationContext(), R.anim.ic_fadeout));
                    displayedFirstElement = false;
                }
                super.onScrolled(recyclerView, dx, dy);
            }
        });

        imgPassarTurno.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                podeMuligar = false;
                passarTurno();
            }
        });

        imgDeckMaisOpcoes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                optionsPopupMenu();
            }
        });

        new ContentLoader().execute();

    }




    public void optionsPopupMenu(){

        if (testCardsOperations.deckIsSearching) {
            testCardsOperations.minimizeDeck();
        } else {
            PopupMenu config = new PopupMenu(this, imgDeckMaisOpcoes);
            MenuInflater inflater = config.getMenuInflater();
            inflater.inflate(R.menu.popup_tela_teste_deck_deck_mais_opcoes, config.getMenu());

            config.show();

            if(!podeMuligar){
                MenuItem menuItem = config.getMenu().findItem(R.id.menu_muligan);
                SpannableString s = new SpannableString(menuItem.getTitle());
                s.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.cinzaClaro)), 0, s.length(), 0);
                menuItem.setTitle(s);
            }

            config.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem item) {

                    switch (item.getItemId()) {
                        case (R.id.menu_buscar):
                            testCardsOperations.buscar();
                            break;
                        case (R.id.menu_embaralhar):
                            testCardsOperations.embaralhar(cardsDeck);
                            break;
                        case (R.id.menu_reiniciar):
                            mulligan = 0;
                            podeMuligar = true;
                            reiniciar();
                            break;
                        case (R.id.menu_muligan):
                            if(podeMuligar) {
                                muligan();
                            }
                            break;
                    }

                    return false;
                }
            });
        }
    }


    public void reiniciar(){

        testCardsOperations.restart();

        for(MtgCard card : retornarDatabaseCardsDeck()){
            for(int i = 1 ; i <= card.getQuantity(); i++){
                cardsDeck.add(card);
            }
        }

        rodada = 1;
        txtTurnos.setText(String.valueOf(rodada));
        cronoTurno.stop();
        cronoJogo.stop();
        cronoJogo.setBase(SystemClock.elapsedRealtime());
        cronoTurno.setBase(SystemClock.elapsedRealtime());

        testCardsOperations.embaralhar(cardsDeck);
        iniciar();
        refreshInfos();
    }



    public void passarTurno(){
        txtTurnos.setText(String.valueOf(++rodada));
        cronoTurno.setBase(SystemClock.elapsedRealtime());

        AdapterRVCards.MyViewHolder myViewHolder;
        for(int i = 0; i < rlField.getChildCount(); i++){
            myViewHolder = (holderCardsField.get(i));
            if(myViewHolder.tapped) {
                testCardsOperations.tap(myViewHolder.itemView, myViewHolder);
            }
        }

        if(cardsDeck.size() > 0){
            testCardsOperations.quickDraw(true);
            refreshQtdInfos();
        }
    }

    public void iniciar(){
        for(int i = 0; (i < (ControleConstantes.QTD_INICIAL_CARDS - mulligan))&& cardsDeck.size() > 0; i++){
                testCardsOperations.quickDraw(true);
        }
        cronoJogo.start();
        cronoTurno.start();
        txtTurnos.setText(String.valueOf(rodada));
    }

    public void muligan(){
        mulligan ++;
        reiniciar();
    }


    public ArrayList <MtgCard> retornarDatabaseCardsDeck(){
        return  cardsHandler.retornarCartasDeckMainBoard(deck);
    }

    public ArrayList <MtgCard> retornarCardsField(){
        return cardsField;
    }

    public ArrayList <MtgCard> retornarCardsDeck(){
        return cardsDeck;
    }





    public void refreshInfos(){
        //recyclerViewCardsHand.setAdapter(new AdapterRVCards(getApplicationContext(), viewCardsHand));
        adapterRVCardsHand.notifyDataSetChanged();
        adapterRVCardsDeck.notifyDataSetChanged();
        refreshQtdInfos();
    }

    public void refreshQtdInfos(){
        txtQtdCardsDeck.setText(String.valueOf(cardsDeck.size()));
        txtQtdCardsHand.setText(String.valueOf(cardsHand.size()));
        txtQtdCardsField.setText(String.valueOf(cardsField.size()));
    }


    @Override
    public void onBackPressed() {

        if(fragDetalhesCarta != null){
            FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
            ft.setCustomAnimations(R.anim.slide_in_left, R.anim.slide_out_right,R.anim.slide_in_left, R.anim.slide_out_right);
            ft.remove(fragDetalhesCarta);
            ft.commit();
            fragDetalhesCarta = null;
            fragContainer.setVisibility(View.GONE);
        }else {
            Intent intent = new Intent(getApplicationContext(), TelaDeck.class);
            intent.putExtra(ControleConstantes.ACT_CHAMADORA_LABEL, ControleConstantes.ACT_ID_PLAYTEST);
            intent.putExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK, deck.getId());
            startActivity(intent);
            finish();
        }
    }

    @Override
    public void mostrarDetalhesCard(MtgCard card) {

        fragContainer.setVisibility(View.VISIBLE);
        fragDetalhesCarta = new FragDetalhesCarta();
        fragDetalhesCarta.setFragMtgCard(card);
        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        ft.setCustomAnimations(R.anim.slide_in_left, R.anim.slide_out_right);
        ft.add(fragContainer.getId(),fragDetalhesCarta);
        ft.commit();
    }

    @Override
    public void onItemSelected(int position) {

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
        return deck;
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
        return ControleConstantes.ACT_ID_PLAYTEST;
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
        return cardsHandler;
    }

    @Override
    public DatabasePreferencias requisitarDatabasePreferencias() {
        return null;
    }

    @Override
    public DatabaseDeckHandler requisitarDatabasedeck() {
        return deckHandler;
    }


    //ASYNCTASKS ==========================================================================

    private class ContentLoader extends AsyncTask <Void, Void, Void>{


        @Override
        protected Void doInBackground(Void... params) {

            Display display = getWindowManager().getDefaultDisplay();
            Point point = new Point();
            display.getSize(point);

            alturaTela = point.y;
            larguraTela = point.x;

            rodada = 1;
            mulligan = 0;
            podeMuligar = true;

            cardsHandler = new DatabaseCardsHandler(getApplicationContext(), null, null, ControleConstantes.V_DB_CARDS);
            deckHandler = new DatabaseDeckHandler(getApplicationContext(), null, null, ControleConstantes.V_DB_DECKS);

            deck = deckHandler.retornarDeckInfos(getIntent().getIntExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK, 1));

            cardsDeck = new ArrayList<>();
            cardDeck = new ArrayList<>();
            cardsHand = new ArrayList<>();
            cardsField = new ArrayList<>();
            holderCardsField = new ArrayList<>();

            for(MtgCard card : retornarDatabaseCardsDeck()){
                for(int i = 0 ; i < card.getQuantity(); i++){
                    //System.out.println("(TelaPlayTest) Adicionado " + card.getName() + " ao deck.");
                    cardsDeck.add(card);
                }
            }




            testCardsOperations = new TestCardsOperations(
                    getApplicationContext(),
                    larguraTela,
                    alturaTela,
                    imgDeckMaisOpcoes,
                    recyclerViewCardsHand,
                    rlField,
                    recyclerViewCardsDeck,
                    cardsDeck,
                    cardDeck,
                    cardsHand,
                    cardsField,
                    holderCardsField,
                    rlDeckInfo,
                    txtQtdCardsHand,
                    txtQtdCardsDeck,
                    txtQtdCardsField,
                    imgCardBack
            );

            testCardsOperations.embaralhar(cardsDeck);

            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {

            recyclerViewCardsHand.setLayoutManager(new LinearLayoutManager(getApplicationContext(), LinearLayoutManager.HORIZONTAL, false));
            LinearLayoutManager viewDeckManager = new LinearLayoutManager(getApplicationContext(), LinearLayoutManager.HORIZONTAL, false);
            viewDeckManager.setReverseLayout(true);
            recyclerViewCardsDeck.setLayoutManager(viewDeckManager);

            adapterRVCardsHand = new AdapterRVCards(getApplicationContext(), cardsHand, testCardsOperations);
            adapterRVCardsDeck = new AdapterRVCards(getApplicationContext(), cardDeck, testCardsOperations );
            recyclerViewCardsHand.setAdapter(adapterRVCardsHand);
            recyclerViewCardsDeck.setAdapter(adapterRVCardsDeck);

            iniciar();
            refreshInfos();

        }
    }



}
