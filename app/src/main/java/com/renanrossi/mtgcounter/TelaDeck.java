package com.renanrossi.mtgcounter;


import android.content.Intent;

import android.graphics.Bitmap;
import android.graphics.drawable.TransitionDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.v4.app.FragmentActivity;

import android.support.v4.view.ViewPager;

import android.support.v7.app.AlertDialog;
import android.support.v7.widget.PopupMenu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewTreeObserver;

import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;

import android.widget.LinearLayout;
import android.widget.ListView;

import android.widget.ScrollView;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Random;


public class TelaDeck extends FragmentActivity implements IFragOperations{

    private Deck deck;
    private MtgCard mtgCardCapa;
    private RetrieveThumbTask retrieveThumbTask;
    private TextView txtNomeDeck, txtNomeDeckFixo, txtPagerHeader, txtFormatoDeck, txtQtdCards;
    private ImageView imgThumbDeck;
    private ImageView btnFavoritar, btnMaisOpcoes, btnFavoritarHeader, btnMaisOpcoesHeader;
    private ImageView btnHeaderPagerEstats, btnHeaderPagerCards, btnHeaderPagerGraficos, btnAnterior, imgPartidasDeck, imgTestDeck;
    private NestedViewPager pager;
    private ScrollView scrollDeckInfo;
    private LinearLayout fixedDeckHeader;
    private DatabaseDeckHandler deckHandler;
    private DatabaseCardsHandler cardsHandler;
    private DatabasePartidas databasePartidas;
    private ArrayList<MtgCard> cardsList;
    private ArrayList<MtgCard> cardsListSide;
    private ArrayList<Partida> listaPartidas;
    private FrameLayout flFundoEstats, flFundoCards, flFundoGraficos, flFundoAnterior;
    private int iconeAnterior;
    private TableRow trManaSymbols;
    private View viewImage;
    private Animation animFadeIn;
    private ImageView loadingIcon;
    private LinearLayout loadingScreen;
    private DeckInfoPagerAdapter adapter;

    ContentLoader contentLoader;



    private LinearLayout btnPartidasDeck, btnTestDeck, btnAddCardDeck;

    private final int TEMPO_TRANSIÇÃO = 200;



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deck);


        loadingIcon = (ImageView) findViewById(R.id.ic_loading);
        loadingIcon.startAnimation(AnimationUtils.loadAnimation(this, R.anim.ic_loading_rotating));
        loadingScreen = (LinearLayout) findViewById(R.id.ll_loading_screen);

        animFadeIn = AnimationUtils.loadAnimation(this, R.anim.lay_fadein);

        animFadeIn.setAnimationListener(new Animation.AnimationListener() {
            public void onAnimationStart(Animation animation) {
            }

            public void onAnimationRepeat(Animation animation) {
            }

            public void onAnimationEnd(Animation animation) {
                //loadingIcon.getAnimation().cancel();
                loadingScreen.setVisibility(View.GONE);
            }
        });



        scrollDeckInfo = (ScrollView) findViewById(R.id.scroll_deck_info);

        viewImage = findViewById(R.id.lay_deck_img);

        txtNomeDeck = (TextView) findViewById(R.id.deck_titulo);
        txtNomeDeckFixo = (TextView) findViewById(R.id.deck_tituloHeader);
        txtFormatoDeck = (TextView) findViewById(R.id.deck_formato);
        txtPagerHeader = (TextView) findViewById(R.id.txt_act_deck_navigation_pager);
        txtQtdCards = (TextView) findViewById(R.id.txt_deck_cards_qtd);

        btnFavoritarHeader = (ImageView) findViewById(R.id.btn_deck_favoritarHeader);
        btnMaisOpcoesHeader = (ImageView) findViewById(R.id.btn_deck_mais_opcoesHeader);

        pager = (NestedViewPager) findViewById(R.id.viewP_deck);

        trManaSymbols = (TableRow) findViewById(R.id.tr_deck_mana_symbols);

        btnFavoritar = (ImageView) findViewById(R.id.btn_deck_favoritar);
        btnMaisOpcoes = (ImageView) findViewById(R.id.btn_deck_mais_opcoes);
        fixedDeckHeader = (LinearLayout) findViewById(R.id.deck_header_titulo);

        btnHeaderPagerEstats = (ImageView) findViewById(R.id.btn_header_pager_estatisticas);
        btnHeaderPagerCards = (ImageView) findViewById(R.id.btn_header_pager_cards);
        btnHeaderPagerGraficos = (ImageView) findViewById(R.id.btn_header_pager_graficos);

        btnPartidasDeck = (LinearLayout) findViewById(R.id.btn_partidas_deck);
        btnTestDeck = (LinearLayout) findViewById(R.id.btn_test_deck);
        btnAddCardDeck = (LinearLayout) findViewById(R.id.btn_add_card_deck);

        flFundoEstats = (FrameLayout) findViewById(R.id.fundo_header_pager_estatisticas);
        flFundoCards = (FrameLayout) findViewById(R.id.fundo_header_pager_cards);
        flFundoGraficos = (FrameLayout) findViewById(R.id.fundo_header_pager_graficos);

        imgPartidasDeck = (ImageView) findViewById(R.id.img_partidas_deck);
        imgTestDeck = (ImageView) findViewById(R.id.img_test_card);
        imgThumbDeck = (ImageView) findViewById(R.id.img_thumb_deck);


        pager.setOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                System.out.println("(TelaDeck) Meu pager está indo para a posição: " + position + " e estou com este vlr em positionOffset: " + positionOffset);

            }

            public void onPageScrollStateChanged(int state) {
                System.out.println("(TelaDeck) onPageScrollStateChanged - Meu estado foi alterado!");

            }

            public void onPageSelected(int position) {
                System.out.println("(TelaDeck) onPageSelected - Minha página foi modificada, e a nova é: " + position);
                animarBotaoMenuFragmentos(position);
            }
        });



        scrollDeckInfo.getViewTreeObserver().addOnScrollChangedListener(new ViewTreeObserver.OnScrollChangedListener() {
            @Override
            public void onScrollChanged() {

                if (!VisibilityCheck.isVisibleInsideScrollView(scrollDeckInfo, viewImage)) {
                    fixedDeckHeader.setVisibility(View.VISIBLE);
                } else {
                    fixedDeckHeader.setVisibility(View.GONE);
                }
            }
        });

        btnMaisOpcoesHeader.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarPopupMaisOpcoes(v);
            }
        });
        btnMaisOpcoes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarPopupMaisOpcoes(v);
            }
        });

        btnFavoritarHeader.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                favoritarDeck();
            }
        });
        btnFavoritar.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                favoritarDeck();
            }
        });


        btnHeaderPagerCards.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pager.setCurrentItem(1, true);
            }
        });

        btnHeaderPagerEstats.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pager.setCurrentItem(0, true);
            }
        });

        btnHeaderPagerGraficos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pager.setCurrentItem(2, true);
            }
        });


        btnPartidasDeck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                    listarPartidasJogadas();
            }
        });
        btnAddCardDeck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                chamarTelaAdicionarCartas();
            }
        });

        btnTestDeck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                iniciarPlayTest();
            }
        });



        contentLoader = new ContentLoader();
        contentLoader.execute();
        retrieveThumbTask = new RetrieveThumbTask();
        retrieveThumbTask.execute();
    }


    public void animarPagerHeaders(int position){
    }





    public void favoritarDeck() {
        String mensagem;
        if (!deck.isDeckFavorito()) { //Se o deck não estiver favoritado
            deck.setDeckFavorito(true);
            mensagem = String.format(getResources().getString(R.string.ToastDeckFavoritado), deck.getNome());
        } else {
            deck.setDeckFavorito(false);
            mensagem = String.format(getResources().getString(R.string.ToastDeckDesfavoritado), deck.getNome());
        }

        deckHandler.editarDeck(deck);

        btnFavoritar.setImageDrawable((deck.isDeckFavorito() ? getResources().getDrawable(R.drawable.ic_star_whte) : getResources().getDrawable(R.drawable.ic_hollow_star_cinza)));
        btnFavoritarHeader.setImageDrawable((deck.isDeckFavorito() ? getResources().getDrawable(R.drawable.ic_star_whte) : getResources().getDrawable(R.drawable.ic_hollow_star_cinza)));

        Toast.makeText(getApplicationContext(), mensagem, Toast.LENGTH_SHORT).show();
    }




    public void chamarTelaAdicionarCartas(){
        Intent intent = new Intent(getApplicationContext(), TelaBuscaCartas.class);
        intent.putExtra(ControleConstantes.ACT_CHAMADORA_LABEL, getActivityId());
        intent.putExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK, deck.getId());
        startActivity(intent);
        finish();
    }




    public void carregarInformacoes(){
        cardsHandler = new DatabaseCardsHandler(getApplicationContext(), null, null, ControleConstantes.V_DB_CARDS); //Instancia a database de cards
        deckHandler = new DatabaseDeckHandler(getApplicationContext(), null, null, ControleConstantes.V_DB_DECKS); //Instancia a database de decks
        databasePartidas = new DatabasePartidas(getApplicationContext(), null, null, ControleConstantes.V_DB_PARTIDAS); // Instancia a database de partidas

        deck = deckHandler.retornarDeckInfos((int)getIntent().getSerializableExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK)); //busca o deck enviado e o armazena nesta activity

        //Persistência de tabelas
        cardsHandler.criarTabelaCartasDeck(deck);
        databasePartidas.addTabelaPartidasDeck(deck);

        cardsList = cardsHandler.retornarCartasDeckMainBoard(deck);
        cardsList = CardSorter.retornarListaTipos(cardsList);
        cardsListSide = cardsHandler.retornarCartasDeckSideBoard(deck);
        cardsListSide = CardSorter.retornarListaTipos(cardsListSide);
        listaPartidas = databasePartidas.retornarTodasAsPartidas(deck);
        deck.setQuantidadeCartas(cardsHandler.contarCardsDeck(deck));
        deck.setQuantidadeCartasSide(cardsHandler.contarCardsDeckSide(deck));
        deckHandler.atualizarContagemCartas(deck);
    }

    public void mostrarPopupMaisOpcoes(View v){
        PopupMenu config = new PopupMenu(this, v);
        MenuInflater inflater = config.getMenuInflater();
        inflater.inflate(R.menu.popup_tela_deck_mais_opcoes,config.getMenu());

        config.show();

        config.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                switch (item.getItemId()){
                    case R.id.popup_editar:
                        editarDeck();
                        break;
                    case R.id.popup_resetar:
                        resetarDeck();
                        break;
                    case R.id.popup_excluir:
                        excluirDeck();
                        break;
                }
                return false;
            }
        });
    }




    public void editarDeck(){
        Intent editarDeck = new Intent(getApplicationContext(), TelaAddDeck.class);
        editarDeck.putExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK, deck.getId());
        startActivity(editarDeck);
        finish();
    }




    public void excluirDeck() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_simples_padrao, null );

        TextView título = (TextView) view.findViewById(R.id.txt_alert_padrao_titulo);
        TextView corpoMensagem = (TextView) view.findViewById(R.id.txt_alert_padrao_texto);
        ImageView cancelar = (ImageView) view.findViewById(R.id.img_btn_voltar);
        ImageView ok = (ImageView) view.findViewById(R.id.img_btn_ok);

        builder.setView(view);
        final AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(getApplicationContext().getResources().getDrawable(R.color.transparente));

        título.setText(getString(R.string.AlertPadrãoConfirmaExcluirDeckTítulo));
        corpoMensagem.setText(String.format(getString(R.string.AlertPadrãoConfirmaExcluirDeckCorpo), deck.getNome(), deck.getFormato()));

        cancelar.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        ok.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {

                String mensagem = String.format(getResources().getString(R.string.ToastDeckExcluído), deck.getNome());
                Toast.makeText(getApplication(), mensagem, Toast.LENGTH_SHORT).show();
                cardsHandler.excluirTabelaCardsDeck(deck.getId());
                deckHandler.excluirDeck(deck);
                databasePartidas.removerTabelaDeck(deck);

                dialog.dismiss();
                Intent intent = new Intent(getApplicationContext(), TelaDecks.class);
                startActivity(intent);
                finish();

            }
        });

        dialog.show();

    }



    public void resetarDeck() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = this.getLayoutInflater().inflate(R.layout.dialog_simples_padrao, null);

        TextView título = (TextView) view.findViewById(R.id.txt_alert_padrao_titulo);
        TextView corpoMensagem = (TextView) view.findViewById(R.id.txt_alert_padrao_texto);
        ImageView cancelar = (ImageView) view.findViewById(R.id.img_btn_voltar);
        ImageView ok = (ImageView) view.findViewById(R.id.img_btn_ok);

        builder.setView(view);
        final AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(getApplicationContext().getResources().getDrawable(R.color.transparente));

        título.setText(getString(R.string.AlertPadrãoConfirmaResetarDeckTítulo));
        corpoMensagem.setText(String.format(getString(R.string.AlertPadrãoConfirmaResetarDeckCorpo), deck.getNome(), deck.getFormato()));

        cancelar.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        ok.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {

                deckHandler.resetarInformaçõesDeck(deck);
                String mensagem = String.format(getResources().getString(R.string.ToastDeckResetado), deck.getNome());
                Toast.makeText(getApplication(), mensagem, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        });

        dialog.show();

    }




    public void iniciarPlayTest(){
        if(deck.getQuantidadeCartas() > 0) {
            Intent intent = new Intent(getApplicationContext(), TelaPlayTest.class);
            intent.putExtra(ControleConstantes.ACT_CHAMADORA_LABEL, getActivityId());
            intent.putExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK, deck.getId());
            startActivity(intent);
            finish();
        }else{
            Toast.makeText(getApplicationContext(), getString(R.string.ToastDeckNaoPossuiCardsParaTeste), Toast.LENGTH_LONG).show();
        }
    }




    void listarPartidasJogadas(){
        if(listaPartidas != null){
            Intent intent = new Intent (getApplicationContext(), TelaPartidas.class);
            intent.putExtra(ControleConstantes.ACT_CHAMADORA_LABEL, getActivityId());
            intent.putExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK, deck.getId());
            startActivity(intent);
            finish();
        }else{
            Toast.makeText(getApplicationContext(), getString(R.string.ToastDeckNaoPossuiPartidasRegistradas), Toast.LENGTH_LONG).show();
        }

    }



    public void setCabeçalhoDeck() {
        txtNomeDeck.setText(deck.getNome());
        txtNomeDeckFixo.setText(deck.getNome());
        txtFormatoDeck.setText(getResources().getString(deck.getFormato().getStringFormatoId()));
        txtQtdCards.setText(String.valueOf(deck.getQuantidadeCartas()));
        btnFavoritar.setImageDrawable((deck.isDeckFavorito() ? getResources().getDrawable(R.drawable.ic_star_whte) : getResources().getDrawable(R.drawable.ic_hollow_star_cinza)));
        btnFavoritarHeader.setImageDrawable((deck.isDeckFavorito() ? getResources().getDrawable(R.drawable.ic_star_whte) : getResources().getDrawable(R.drawable.ic_hollow_star_cinza)));
        imgTestDeck.setImageDrawable(getResources().getDrawable((deck.getQuantidadeCartas() > 0 ? R.drawable.ic_controle_branco : R.drawable.ic_controle_cinza )));
        imgPartidasDeck.setImageDrawable(getResources().getDrawable(listaPartidas != null ? R.drawable.ic_lista_ativa : R.drawable.ic_lista));
    }




    public void animarBotaoMenuFragmentos(int position) {

        if (btnAnterior != null) {
            btnAnterior.startAnimation(AnimationUtils.loadAnimation(getApplicationContext(), R.anim.ic_fatdown));
            btnAnterior.setImageDrawable(getResources().getDrawable(iconeAnterior));

        }
        if(flFundoAnterior != null){
            ((TransitionDrawable)flFundoAnterior.getBackground()).reverseTransition(TEMPO_TRANSIÇÃO);
        }

        switch (position) {
            case 0:
                txtPagerHeader.setText(getResources().getText(R.string.DeckEstatisticas));
                btnHeaderPagerEstats.startAnimation(AnimationUtils.loadAnimation(this, R.anim.ic_fatup));
                btnHeaderPagerEstats.setImageDrawable(getResources().getDrawable(R.drawable.ic_flag_haste_branca));
                btnAnterior = btnHeaderPagerEstats;
                ((TransitionDrawable)flFundoEstats.getBackground()).startTransition(TEMPO_TRANSIÇÃO);
                flFundoAnterior = flFundoEstats;

                iconeAnterior = R.drawable.ic_flag_haste_cinza;
                //((TransitionDrawable)flFundoCards.getBackground()).reverseTransition(TEMPO_TRANSIÇÃO);
                System.out.println("(TelaDeck) animarBotaoMenuFragmentos está com a posição: " + position + " e animou o botão Estats");
                break;
            case 1:
                txtPagerHeader.setText(getResources().getText(R.string.Cartas));
                btnHeaderPagerCards.startAnimation(AnimationUtils.loadAnimation(this, R.anim.ic_fatup));
                btnHeaderPagerCards.setImageDrawable(getResources().getDrawable(R.drawable.ic_main_cards_branco));
                btnAnterior = btnHeaderPagerCards;
                ((TransitionDrawable)flFundoCards.getBackground()).startTransition(TEMPO_TRANSIÇÃO);
                flFundoAnterior = flFundoCards;
                iconeAnterior = R.drawable.ic_main_cards;
                //((TransitionDrawable)flFundoEstats.getBackground()).reverseTransition(TEMPO_TRANSIÇÃO);
                System.out.println("(TelaDeck) animarBotaoMenuFragmentos está com a posição: " + position + " e animou o botão Cards");
                break;
            case 2:
                txtPagerHeader.setText(getResources().getText(R.string.GraficosDeckTitulo));
                btnHeaderPagerGraficos.startAnimation(AnimationUtils.loadAnimation(this, R.anim.ic_fatup));
                btnHeaderPagerGraficos.setImageDrawable(getResources().getDrawable(R.drawable.ic_estatisticas_branca));
                btnAnterior = btnHeaderPagerGraficos;
                ((TransitionDrawable)flFundoGraficos.getBackground()).startTransition(TEMPO_TRANSIÇÃO);
                flFundoAnterior = flFundoGraficos;
                iconeAnterior = R.drawable.ic_estatisticas;
               // ((TransitionDrawable)flFundoCards.getBackground()).reverseTransition(TEMPO_TRANSIÇÃO);
                System.out.println("(TelaDeck) animarBotaoMenuFragmentos está com a posição: " + position + " e animou o botão Grafics");
                break;
        }

    }


    public void animarBusca() {
        loadingIcon.startAnimation(AnimationUtils.loadAnimation(getApplicationContext(), R.anim.ic_loading_rotating));
    }

    public void fimAnimacao() {
        loadingScreen.startAnimation(animFadeIn);
    }


    public void definirSimbolosMana() {
        for (byte i = 0; i < deck.getQtdCores(); i++) {
                ImageView manaSymbol = new ImageView(getApplicationContext());
                manaSymbol.setImageDrawable(getResources().getDrawable(Ecor.retornarIconeDeChar(deck.getCores()[i])));
                manaSymbol.setPadding(8,8,8,8);
                TableRow.LayoutParams layoutParams = new TableRow.LayoutParams(trManaSymbols.getHeight(), TableRow.LayoutParams.MATCH_PARENT);
                manaSymbol.setLayoutParams(layoutParams);
                trManaSymbols.addView(manaSymbol);
        }
    }


    public DatabaseDeckHandler getDeckHandler() {
        return deckHandler;
    }

    public DatabaseCardsHandler getCardHandler(){
        return cardsHandler;
    }


    @Override
    public void onBackPressed() {

if(adapter.getFragContainerCardsList().isMostrandoDetalhesCarta() && pager.getCurrentItem() == 1){ //Se estiver mostrando os detalhes da carta e estiver sendo mostrado o fragmento de cartas na tela
    adapter.getFragContainerCardsList().carregarListaCartas(0);
}else {
    Intent intent = new Intent(this, TelaDecks.class);
    intent.putExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK, deck.getId());
    startActivity(intent);
    finish();
}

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
        if(adapter.getFragContainerCardsList().isMostrandoDetalhesCarta()){
            ViewPager detalhesPager =  adapter.getFragContainerCardsList().getFragContainerDetalhesCarta().getPager();
            ArrayList <MtgCard> cardsList = adapter.getFragContainerCardsList().getCardsList();

            synchronized (detalhesPager.getAdapter()){
                cardsHandler.removeCardDeck(card, deck);
                cardsList.remove(card);
                detalhesPager.getAdapter().notifyDataSetChanged();
            }

        }else{
            ListView listView = adapter.getFragContainerCardsList().getFragCardsList().getCardsListView();
            ArrayList <MtgCard> cardsList = adapter.getFragContainerCardsList().getCardsList();

            synchronized (listView.getAdapter()){
                cardsHandler.removeCardDeck(card, deck);
                cardsList.remove(card);
                listView.removeViewAt(cardsList.indexOf(card));
            }


        }

        System.out.println("(TelaDeck) removeCardFromList - O card é : " + (card.isMainBoard()? "Mainboard" : "Sideboard"));

        //cardsHandler.removeCardDeck(card, deck);
        //adapter.getFragContainerCardsList().getCardsList().remove(card);

        refreshPagerCards();
    }


    @Override
    public void setThumbDeck(MtgCard card) {
        mtgCardCapa = card;
        new RetrieveThumbTask().execute();
    }

    @Override
    public int getActivityId() {
        return ControleConstantes.ACT_ID_DECK;
    }

    @Override
    public void pesquisarCartas(ArrayList<String> filtros) {

    }

    @Override
    public ArrayList<MtgCard> requisitarListaCartas() {
        return cardsList;
    }

    @Override
    public ArrayList<MtgCard> requisitarListaCartasSide() {
        return cardsListSide;
    }

    @Override
    public DatabasePartidas requisitarDatabasePartidas() {
        return databasePartidas;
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

    @Override
    public void onItemSelected(int position) {

       adapter.getFragContainerCardsList().carregarDetalhesCartas(position);
        System.out.println("(TelaDeck) Recebido parametro de interface onItemSelected na posição " + position );

    }

    @Override
    public void onShowMoreCardsClicked() { //Este método está sendo utilizado indevidamente por esta activity. Isto é uma GAMBIARRA. Porém ele provavelmente nunca será utilizado aqui. :)
    }

    @Override
    public void refreshPagerCards() {
        deck.setQuantidadeCartas(cardsHandler.contarCardsDeck(deck));
        deck.setQuantidadeCartasSide(cardsHandler.contarCardsDeckSide(deck));

        deckHandler.atualizarContagemCartas(deck);

        cardsListSide = cardsHandler.retornarCartasDeckSideBoard(deck);
        cardsList = cardsHandler.retornarCartasDeckMainBoard(deck);

        adapter.getFragContainerCardsList().setCardsListSide(cardsListSide);
        adapter.getFragContainerCardsList().setCardsListMain(cardsList);

        adapter.getFragContainerCardsList().getFragCardsList().refreshPagerCards();
        adapter.getFragContainerCardsList().refreshQuantidadesHeader();

        //adapter.getFragDeckGraficos().setCardsList(cardsList);
        adapter.getFragDeckGraficos().refreshContent();

        setCabeçalhoDeck();
    }

    @Override
    public ArrayList<Partida> retornarPartidas() {
        return listaPartidas;
    }


    //ASYNC TASKS ================================================================================================================================


    private class ContentLoader extends AsyncTask <Void, Void, Void>{


        @Override
        protected Void doInBackground(Void... params) {


            carregarInformacoes();
            if(listaPartidas != null) {
                new DeckCalculator(listaPartidas, deck, true);
            }
            return null;
        }



        @Override
        protected void onPostExecute(Void aVoid) {
            setCabeçalhoDeck();
            definirSimbolosMana();
            adapter = new DeckInfoPagerAdapter(getSupportFragmentManager());
            pager.setAdapter(adapter);
            fimAnimacao();
            pager.setCurrentItem(1, false);
                }
    }





    private class RetrieveThumbTask extends AsyncTask<Void, Void, Void> {

        Bitmap downloadedImgCard;
        boolean taskCancelada = false;
        boolean chamarEmRecursividade = false;
        boolean redefinirCapa = false;

        // boolean hadError;

        @Override
        protected Void doInBackground(Void... params) {

            System.out.println("(TelaDeck) Teste!!!!!!!!!!!!!!");


            int cardsSize = cardsList.size();

            if(deck.getImagem() == null && cardsSize > 0){   //O cara não definiu uma imagem para o deck, mas existem cartas neste deck.

                mtgCardCapa = cardsList.get(cardsSize > 1 ? new Random().nextInt(cardsSize - 1) : 0);                     //A capa será uma carta aleatória do deck, sem delongas.
                deck.setImagem(mtgCardCapa.getName() + mtgCardCapa.getSet());                        //E esta passará a ser a imagem do deck.
                deckHandler.editarDeck(deck);                       //Salve esta informação no banco de dados de decks.
                redefinirCapa = true;
                System.out.println("(TelaDeck) Eu não possuo uma thumb, mas tenho cartas, e vou selecionar uma para ser a sua thumb!" );

            }else if(deck.getImagem() != null){  //Já foi definida uma imagem para o deck anteriormente.

                if(mtgCardCapa != null){        // Não é nulo, logo, estou tentando inserir uma nova thumb, sendo que já existe uma definida.
                    if((mtgCardCapa.getName() + mtgCardCapa.getSet()).equals(deckHandler.retornarThumb(deck))){  //Se o nome da thumb que eu estiver tentando inserir for o mesmo nome já armazenado, então pare imediatamente. Estou reconfigurando a mesma thumb porquê?
                        System.out.println("(TelaDeck) Você está tentando adicionar a mesma carta para minha thumb denovo!");
                        taskCancelada = true;
                        retrieveThumbTask.cancel(true);
                    }else{
                        System.out.println("(TelaDeck) Eu já possuo uma thumb, mas memorizei a que você indicou.");
                        redefinirCapa = true;
                        deck.setImagem(mtgCardCapa.getName() + mtgCardCapa.getSet());
                        deckHandler.editarDeck(deck);   //Se o nome da thumb que eu estiver tentando inserir for diferente do já armazenado, então atualize as informações sobre a nova thumb no deck, e prossiga.

                    }
                }else{              //Se for nulo, então estou carregando isto na criação da activity.
                    System.out.println("(TelaDeck) Estou tentando carregar a thumb na inicialização da activity.");

                    if(deck.getQuantidadeCartas() > 0) {
                        boolean cardEncontrado = false;
                        System.out.println("(TelaDeck) Existem cartas no deck, então vou buscar a referência da thumb meio as cartas deste deck.");
                        for (MtgCard card : cardsList) {
                            if ((card.getName() + card.getSet()).equals(deck.getImagem())) {
                                mtgCardCapa = card;
                                cardEncontrado = true;
                                break;

                            }
                        }
                        if (cardEncontrado) {
                            if (CardImageLoader.findCard(getApplicationContext(), mtgCardCapa.getName() + mtgCardCapa.getSet())) {
                                System.out.println("(TelaDeck) Carta e Thumb encontradas. Vou mostrá-las.");
                            } else {
                                System.out.println("(TelaDeck) Carta encontrada no deck, mas a thumb não está localizada na pasta de imagens. Ela provavelmente foi excluída ou não foi possível baixá-la da última vez.");
                                redefinirCapa = true;
                            }
                        }else{
                            System.out.println("(TelaDeck) Existe uma Thumb configurada para este deck, mas não encontrei a carta na lista de cartas deste deck. Vou reiniciar meu processamento para encontrar uma nova Thumb com base nas cartas existentes neste deck!");
                            deck.setImagem(null);
                            mtgCardCapa = null;
                            chamarEmRecursividade = true;
                            taskCancelada = true;
                            retrieveThumbTask.cancel(true);
                        }
                    }
                    else{
                        System.out.println("(TelaDeck) Não existem cartas neste deck. Mas existe uma thumb configurada para este deck. Se as cartas foram excluídas, é pouco provável que exista a imagem para a thumb, e sem esta certeza, não posso sustentar isto. Vou resetar a thumb.");
                        deck.setImagem(null);
                        deckHandler.editarDeck(deck);
                        taskCancelada = true;
                        retrieveThumbTask.cancel(true);
                    }

                }

            }else{                                                  //Então não foi definida uma imagem para o deck, e não existem cartas neste deck, ainda.
                System.out.println("(TelaDeck) Estou paralisando o carregamento da thumb para o deck " + deck.getNome() + ", pois não encontrei uma imagem configurada, e não existem cartas no deck para eu escolher uma.");
                taskCancelada = true;
                retrieveThumbTask.cancel(true);                                  //Pare o procedimento imediatamente.
            }




            if(!taskCancelada) {

                //boolean cardExisteDiretorio = CardImageLoader.findCard(getApplicationContext(), mtgCardCapa.getName());

                downloadedImgCard = CardImageLoader.carregarImagem(getApplicationContext(), (mtgCardCapa.getName() + mtgCardCapa.getSet()));

                if(downloadedImgCard != null) {
                    if (redefinirCapa) {
                        CardImageLoader.salvarCartaImagem(getApplicationContext(), downloadedImgCard, (mtgCardCapa.getName() + mtgCardCapa.getSet()), ControleConstantes.DIR_IMAGENS_CARTA);
                        System.out.println("(TelaDeck) Estou salvando a thum para o deck " + deck.getNome() + ", pois uma nova thumb foi carregada com sucesso.");
                    }
                    downloadedImgCard = CardImageLoader.cropCard(downloadedImgCard);
                }else{
                    this.cancel(true);
                }



/*
                else if (cardExisteDiretorio) {
                    downloadedImgCard = CardImageLoader.cropLoadCardImage(getApplicationContext(), mtgCardCapa.getName());
                    System.out.println("(TelaDeck) Em RetrieveThumbTask, o downloadedImgCard é " + (downloadedImgCard == null ? "nulo" : "não-nulo"));
                } else {
                    try {
                        InputStream is = (InputStream) new URL(mtgCardCapa.getImageUrl()).getContent();
                        Bitmap rawBitmap = BitmapFactory.decodeStream(is);
                        downloadedImgCard = CardImageLoader.cropCard(rawBitmap);
                        CardImageLoader.salvarCartaImagem(getApplicationContext(), rawBitmap, mtgCardCapa.getName(), ControleConstantes.DIR_IMAGENS_CARTA);
                    } catch (Exception e) {
                        retrieveThumbTask.cancel(true);
                    }
                }
            }
            */
            }
            return null;
        }


        @Override
        protected void onPostExecute(Void aVoid) {
            // if(!hadError){
            imgThumbDeck.setImageBitmap(downloadedImgCard);
            imgThumbDeck.startAnimation(AnimationUtils.loadAnimation(getApplicationContext(), R.anim.ic_fadeout));
            //}
        }

        @Override
        protected void onCancelled() {

            System.out.println("(TelaDeck) RetrieveThumbCard OnCancelled() invocado!");
            if(chamarEmRecursividade){
                System.out.println("(TelaDeck) Estou iniciando uma chamada recursiva para verificar a possibilidade de encontrar uma nova thumb para " + deck.getNome());
                new RetrieveThumbTask().execute();
            }else {
                System.out.println("(TelaDeck) Carregamento de thumbnail abortado pelo sistema. Não foi possível baixar a thumbnail para o deck " + deck.getNome());
            }
            super.onCancelled();
        }
    }



}

