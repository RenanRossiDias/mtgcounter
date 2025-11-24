package com.renanrossi.mtgcounter;

import android.app.Activity;

import android.content.Intent;

import android.os.AsyncTask;
import android.os.Bundle;
import android.support.v4.app.FragmentActivity;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.Toast;


import java.util.ArrayList;


public class TelaBuscaCartas extends FragmentActivity implements IFragOperations{

    private int qtdTotalCards;
    private Deck deck;

    private SwipedViewPager pager;
    private ImageView btnPesquisar;

    private DatabasePreferencias databasePreferencias;
    private DatabaseCardsHandler databaseCardsHandler;
    private DatabaseDeckHandler databaseDeckHandler;
    private ArrayList<MtgCard> cardsList;
    public ArrayList<String> filtros;

    private BuscaCartasMTGAPI mtgapi;

    private BuscaCartas buscaCartas;
    private ResumirBuscaCartas resumirBuscaCartas;
    private ContentLoader contentLoader;

    private CardSearchPagerAdapter cardSearchPagerAdapter;


    private int cardSelecionado;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_busca_cartas);

        pager = (SwipedViewPager) findViewById(R.id.viewCartaPager);
        btnPesquisar = (ImageView) findViewById(R.id.btn_pesquisar_carta);

        btnPesquisar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                iniciarBusca();
            }
        });


        contentLoader = new ContentLoader();
        contentLoader.execute();
    }

    @Override
    protected void onResume() {
        super.onResume();
    }






    public void resetarTermos() {

        cardSearchPagerAdapter.getFragResultadoCartas().resetarTermosBusca();
        cardSearchPagerAdapter.getFragContainerDetalhesCarta().refreshPagerCards();
    }

    public void retornarParaResultados() {
        pager.setCurrentItem(1, true);
    }

    public void retornarParaBusca(boolean retornoErro, String erro) {

        pager.setCurrentItem(0, true);
        btnPesquisar.setImageDrawable(getApplication().getResources().getDrawable(R.drawable.ic_busca_cartas));
        //resetarTermos();

        if (retornoErro) {
            displayMensagemErro(erro);
            switch (databasePreferencias.getSharedPreferences().getInt(DatabasePreferencias.CH_MOTOR_DE_BUSCA_DE_CARTAS_PREFERENCIAL, ControleConstantes.MOTOR_BUSCA_PADRÃO)) {
                case ControleConstantes.MOTOR_BUSCA_CARTAS_MTGAPI:
                    mtgapi.setPaginaAnterior();
                    break;
                case ControleConstantes.MOTOR_BUSCA_CARTAS_TCGP:
                    break;
                case ControleConstantes.MOTOR_BUSCA_CARTAS_LOCAL:
                    break;
            }
        }
    }

    public void displayMensagemErro(String erro) {
        Toast.makeText(getApplicationContext(), erro, Toast.LENGTH_LONG).show();
    }


public void pararServicos(){

    if(contentLoader != null){
      contentLoader.cancel(true);
    }
    if(buscaCartas != null){
        buscaCartas.cancel(true);
    }
    if(resumirBuscaCartas != null){
        resumirBuscaCartas.cancel(true);
    }

}

    public void onBackPressed() {

        switch (pager.getCurrentItem()) {
            case 1:
                retornarParaBusca(false, "");
                break;
            case 2:
                retornarParaResultados();
                break;
            default:
                Intent intent;
                if (getIntent().hasExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK)) {
                    intent = new Intent(getApplicationContext(), TelaDeck.class);
                    intent.putExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK, getIntent().getIntExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK, 1));
                    startActivity(intent);
                } else {
                    intent = new Intent(getApplicationContext(), MainActivity.class);
                    startActivity(intent);
                }
                pararServicos();
                finish();
        }

    }



    public void iniciarBusca(){
        hideSoftKeyboard();
        resetarTermos();
        cardSearchPagerAdapter.getFragResultadoCartas().animarBusca();

        pager.setCurrentItem(1);
        buscaCartas = new BuscaCartas();
        buscaCartas.execute();
    }


    @Override
    public void pesquisarCartas(ArrayList <String> filtros){


    }

    @Override
    public ArrayList<MtgCard> requisitarListaCartas() {
        return cardsList;
    }

    @Override
    public ArrayList<MtgCard> requisitarListaCartasSide() {
        return null;
    }

    public void hideSoftKeyboard() {
       try {
           InputMethodManager inputMethodManager =
                   (InputMethodManager) this.getSystemService(
                           Activity.INPUT_METHOD_SERVICE);
           inputMethodManager.hideSoftInputFromWindow(
                   this.getCurrentFocus().getWindowToken(), 0);
       }catch(NullPointerException np){
           np.printStackTrace();
       }
    }

    @Override
    public void onItemSelected(int position) {
        pager.setCurrentItem(2);
        cardSearchPagerAdapter.getFragContainerDetalhesCarta().getPager().setCurrentItem(position, false);
    }

    @Override
    public void onShowMoreCardsClicked() {
        resumirBuscaCartas = new ResumirBuscaCartas();
        resumirBuscaCartas.execute();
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
        return ControleConstantes.ACT_ID_BUSCA_CARTAS;
    }

    @Override
    public DatabasePartidas requisitarDatabasePartidas() {
        return null;
    }

    @Override
    public DatabaseCardsHandler requisitarDatabaseCards() {
        return databaseCardsHandler;
    }

    @Override
    public DatabasePreferencias requisitarDatabasePreferencias() {
        return null;
    }

    @Override
    public DatabaseDeckHandler requisitarDatabasedeck() {
        return databaseDeckHandler;
    }



    public class ResumirBuscaCartas extends AsyncTask<Void, Void, Void>{

        boolean hadNetworkError;
        ArrayList<MtgCard> auxCardsList;

        @Override
        protected Void doInBackground(Void... params) {

            switch (databasePreferencias.getSharedPreferences().getInt(DatabasePreferencias.CH_MOTOR_DE_BUSCA_DE_CARTAS_PREFERENCIAL, ControleConstantes.MOTOR_BUSCA_PADRÃO)){
                case ControleConstantes.MOTOR_BUSCA_CARTAS_MTGAPI:
                    try {
                        auxCardsList = mtgapi.proximaPagina();
                    } catch (Exception e) {
                        e.printStackTrace();
                        hadNetworkError = true;
                        this.cancel(true);
                    }
                    break;
                case ControleConstantes.MOTOR_BUSCA_CARTAS_TCGP:
                    break;
                case ControleConstantes.MOTOR_BUSCA_CARTAS_LOCAL:
                    break;
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);


            switch (databasePreferencias.getSharedPreferences().getInt(DatabasePreferencias.CH_MOTOR_DE_BUSCA_DE_CARTAS_PREFERENCIAL, ControleConstantes.MOTOR_BUSCA_PADRÃO)){
                case ControleConstantes.MOTOR_BUSCA_CARTAS_MTGAPI:
                    int lastPos = cardSearchPagerAdapter.getFragResultadoCartas().getFirstLvVisiblePosition();
                    cardsList.addAll(auxCardsList);
                    cardSearchPagerAdapter.getFragResultadoCartas().removerBotaoMaisCards();

                    cardSearchPagerAdapter.getFragResultadoCartas().setCardsList(cardsList);
                    cardSearchPagerAdapter.getFragResultadoCartas().setLvSelection(lastPos);
                    cardSearchPagerAdapter.getFragResultadoCartas().setInformacaoQuantidadeCartas(qtdTotalCards, cardsList.size());
                    if(mtgapi.existeProximaPagina()) {
                        cardSearchPagerAdapter.getFragResultadoCartas().mostrarBotaoMaisCards();
                    }
                    if( cardSearchPagerAdapter.getFragContainerDetalhesCarta() != null) {
                        //     cardSearchPagerAdapter.getFragContainerDetalhesCarta().refreshPagerCards();
                        cardSearchPagerAdapter.getFragContainerDetalhesCarta().triggerAdapter(cardsList);
                    }
                    break;
                case ControleConstantes.MOTOR_BUSCA_CARTAS_TCGP:
                    break;
                case ControleConstantes.MOTOR_BUSCA_CARTAS_LOCAL:
                    break;
            }


        }
    }


    public class BuscaCartas extends AsyncTask<Void, Void, Void>{

        boolean hadNetworkError;

        @Override
        protected Void doInBackground(Void... params) {

            System.out.println("(TelaBuscaCartas) Buscando cartas...");

            switch (databasePreferencias.getSharedPreferences().getInt(DatabasePreferencias.CH_MOTOR_DE_BUSCA_DE_CARTAS_PREFERENCIAL, ControleConstantes.MOTOR_BUSCA_PADRÃO)){
                case ControleConstantes.MOTOR_BUSCA_CARTAS_MTGAPI:
                    try {
                        filtros = cardSearchPagerAdapter.getFragBuscaCartas().capturarFiltrosMTGAPI();
                        mtgapi = new BuscaCartasMTGAPI(filtros);
                        cardsList = mtgapi.iniciarNovaBusca();
                        qtdTotalCards = mtgapi.getQtdResultados();
                        System.out.println("(TelaBuscaCartas) cartas carregadas!");
                    } catch (Exception e) {
                        e.printStackTrace();
                        hadNetworkError = true;
                        this.cancel(true);
                    }
                    break;
                case ControleConstantes.MOTOR_BUSCA_CARTAS_TCGP:
                    break;
                case ControleConstantes.MOTOR_BUSCA_CARTAS_LOCAL:
                    break;
            }



            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            //super.onPostExecute(aVoid);

            if(mtgapi.existeProximaPagina()){
                cardSearchPagerAdapter.getFragResultadoCartas().mostrarBotaoMaisCards();
            }
            cardSearchPagerAdapter.getFragResultadoCartas().setCardsList(cardsList);
            cardSearchPagerAdapter.getFragResultadoCartas().fimAnimacao();
            cardSearchPagerAdapter.getFragResultadoCartas().setInformacaoQuantidadeCartas(qtdTotalCards, cardsList.size());
            if( cardSearchPagerAdapter.getFragContainerDetalhesCarta() != null) {
                cardSearchPagerAdapter.getFragContainerDetalhesCarta().triggerAdapter(cardsList);
            }
        }


        @Override
        protected void onCancelled(Void aVoid) {
            System.out.println("Connection aborted");
            if (hadNetworkError) {
                if (cardsList != null && cardsList.size() > 0) {
                    displayMensagemErro(getResources().getString(R.string.NãoConectoÀInternet));
                } else {
                    retornarParaBusca(true, getResources().getString(R.string.NãoConectoÀInternet));
                }
            }
            super.onCancelled(aVoid);
        }
    }


    public class ContentLoader extends AsyncTask <Void, Void, Void>{

        @Override
        protected Void doInBackground(Void... params) {

            databaseCardsHandler = new DatabaseCardsHandler(getApplicationContext(), null, null, ControleConstantes.V_DB_CARDS);
            databaseDeckHandler = new DatabaseDeckHandler(getApplicationContext(), null, null, ControleConstantes.V_DB_DECKS);
            databasePreferencias = new DatabasePreferencias(getApplicationContext());

            databaseCardsHandler.criarTabelaWishlistGlobal();
            databaseDeckHandler.addTabelaDecks();

            cardSearchPagerAdapter = new CardSearchPagerAdapter(getSupportFragmentManager());


            switch (getIntent().getIntExtra(ControleConstantes.ACT_CHAMADORA_LABEL, ControleConstantes.ACT_ID_MENU_PRINCIPAL)){
                case ControleConstantes.ACT_ID_DECK:
                    deck = databaseDeckHandler.retornarDeckInfos(getIntent().getIntExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK, 0));
                    break;
            }

            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            pager.setPagingEnabled(true);
            pager.setOffscreenPageLimit(cardSearchPagerAdapter.getCount());
            pager.setAdapter(cardSearchPagerAdapter);
        }
    }








    /*
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_busca_cartas);

        pager = (SwipedViewPager) findViewById(R.id.viewCartaPager);
        btnPesquisar = (ImageView) findViewById(R.id.btn_pesquisar_carta);



        btnPesquisar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switch (pager.getCurrentItem()) {
                    case 0:
                        buscaCartas = (FragBuscaCartas) getSupportFragmentManager().findFragmentByTag("android:switcher:" + R.id.viewCartaPager + ":0");
                        buscaCartas.setFiltros(filtros);
                        filtros = buscaCartas.getTermosDaPesquisa(); // Capta os filtros no fragmento filho "FragBuscaCartas"
                        if(filtros.size() > 1){
                            btnPesquisar.setImageDrawable(getApplication().getResources().getDrawable(R.drawable.ic_voltar));

                            pesquisarCartas();
                            pager.setCurrentItem(1, true);
                            hideSoftKeyboard();
                        }
                        else
                        {
                            Toast.makeText(getApplicationContext(), getResources().getString(R.string.BuscaCartasInsiraMaisTermosToast),Toast.LENGTH_LONG).show();
                        }
                        break;
                    case 1:
                        retornarParaBusca(false, "");
                        break;
                    case 2:
                        retornarParaResultados();
                        break;
                }
            }
        });



        databaseCardsHandler = new DatabaseCardsHandler(this, null, null, ControleConstantes.V_DB_CARDS);
        databaseDeckHandler = new DatabaseDeckHandler(this, null, null, ControleConstantes.V_DB_DECKS);

        databaseCardsHandler.criarTabelaWishlistGlobal();
        databaseDeckHandler.addTabelaDecks();

        pager.setPagingEnabled(false);
        pager.setAdapter((new CardSearchPagerAdapter(getSupportFragmentManager(), databaseCardsHandler, databaseDeckHandler, cardsList)));

        if(getIntent().hasExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK)){
            deck = databaseDeckHandler.retornarDeckInfos((int)getIntent().getSerializableExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    public void hideSoftKeyboard() {
        InputMethodManager inputMethodManager =
                (InputMethodManager) this.getSystemService(
                        Activity.INPUT_METHOD_SERVICE);
        inputMethodManager.hideSoftInputFromWindow(
                this.getCurrentFocus().getWindowToken(), 0);
    }

    @Override
    public void onBackPressed() {
        switch (pager.getCurrentItem()) {
            case 1:
                retornarParaBusca(false, "");
                break;
            case 2:
                retornarParaResultados();
                break;
            default:
                Intent intent;
                if(deck != null){
                    intent = new Intent (getApplicationContext(), TelaDeck.class);
                    intent.putExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK, deck.getId());
                    startActivity(intent);
                }else {
                    intent = new Intent(getApplicationContext(), MainActivity.class);
                    startActivity(intent);
                }
                finish();
        }
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);


    }

    public void resetPagiNum() {
        pagiNum = 1;
    }

    public void setPagiNum(int pagiNum) {
        this.pagiNum = pagiNum;
    }

    public void reduzirPagiNum() {
        this.pagiNum--;
    }

    public int getPagiNum() {
        return pagiNum;
    }

    public void removerPaginaFiltro() {
        filtros.remove(filtros.get(0));
    }

    public void pesquisarCartas() {

        filtros.add(0, "page=" + pagiNum);
        resultadoCartas = (FragResultadoCartas) getSupportFragmentManager().findFragmentByTag("android:switcher:" + R.id.viewCartaPager + ":1");
        resultadoCartas.buscarCartas(filtros);       //Executa os filtros salvos nesta classe no fragmento filho "FragResultadoCartas"

    }

    public void animarBusca() {
        resultadoCartas = (FragResultadoCartas) getSupportFragmentManager().findFragmentByTag("android:switcher:" + R.id.viewCartaPager + ":1");
        resultadoCartas.animarBusca();
    }

    public void resetarTermos() {
        resultadoCartas = (FragResultadoCartas) getSupportFragmentManager().findFragmentByTag("android:switcher:" + R.id.viewCartaPager + ":1");
        resultadoCartas.resetarTermosBusca();
    }

    public void retornarParaResultados() {
        pager.setCurrentItem(1, true);
    }

    public void retornarParaBusca(boolean retornoErro, String erro) {

        pager.setCurrentItem(0, true);

        btnPesquisar.setImageDrawable(getApplication().getResources().getDrawable(R.drawable.ic_busca_cartas));
        resetarTermos();

        if (retornoErro)
            displayMensagemErro(erro);
    }

    public void displayMensagemErro(String erro) {
        Toast.makeText(getApplicationContext(), erro, Toast.LENGTH_LONG).show();
    }

    public int getCardSelecionado() {
        return cardSelecionado;
    }

    public void setCardSelecionado(int cardSelecionado) {
        pager.setCurrentItem(2, true);
        this.cardSelecionado = cardSelecionado;
        fragContainerDetalhesCarta = (FragContainerDetalhesCarta) getSupportFragmentManager().findFragmentByTag("android:switcher:" + R.id.viewCartaPager + ":2");
        //fragContainerDetalhesCarta.triggerAdapter(cardsList);
        fragContainerDetalhesCarta.setCardsList(cardsList);
       // fragContainerDetalhesCarta.setPosCard(cardSelecionado);

    }

    public void refreshCards(ArrayList <MtgCard> cardsList){
        this.cardsList = cardsList;
        fragContainerDetalhesCarta = (FragContainerDetalhesCarta) getSupportFragmentManager().findFragmentByTag("android:switcher:" + R.id.viewCartaPager + ":2");
        fragContainerDetalhesCarta.triggerAdapter(this.cardsList);
    }


    @Override
    public void onItemSelected(int position) {
        pager.setCurrentItem(2, true);
        fragContainerDetalhesCarta = (FragContainerDetalhesCarta) getSupportFragmentManager().findFragmentByTag("android:switcher:" + R.id.viewCartaPager + ":2");
        fragContainerDetalhesCarta.setCardPosition(position);
    }

    @Override
    public void onShowMoreCardsClicked() {
        setPagiNum(pagiNum + 1);
        animarBusca();
        removerPaginaFiltro();
        pesquisarCartas();
    }

    @Override
    public void refreshPagerCards() {
        refreshCards(cardsList);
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
    public void removeCardFromList(MtgCard card) {

    }

    @Override
    public void setThumbDeck(MtgCard card) {

    }

    @Override
    public int getActivityId() {
        return ControleConstantes.ACT_ID_BUSCA_CARTAS;
    }

    @Override
    public DatabasePartidas requisitarDatabasePartidas() {
        return null;
    }

*/
}
