package com.renanrossi.mtgcounter;

import android.content.Intent;
import android.os.Bundle;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentTransaction;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;


public class TelaPartidas extends FragmentActivity implements IFragOperations{

    DatabasePartidas databasePartidas;
    DatabaseDeckHandler databaseDeckHandler;

    FragListaPartidas fragListaPartidas;

    Deck deck;

    ImageView imgBtnAdd;
    ImageView imgOpcoes;
    LinearLayout llOpcoesMultiplaSelecao;
    boolean exibindoMultiplaSelecao;
    FrameLayout fragContainer;

    TextView txtQtdMultiplaSelecao;
    ImageView imgExcluirMultiplaSelecao, imgCompartilharMultiplaSelecao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_partidas);

        databasePartidas = new DatabasePartidas(getApplicationContext(),null, null, ControleConstantes.V_DB_PARTIDAS);
        databaseDeckHandler = new DatabaseDeckHandler(getApplicationContext(), null, null, ControleConstantes.V_DB_DECKS);

        llOpcoesMultiplaSelecao = (LinearLayout) findViewById(R.id.ll_teladecks_busca_deck);
        imgCompartilharMultiplaSelecao = (ImageView) findViewById(R.id.img_compartilhar);
        imgExcluirMultiplaSelecao = (ImageView) findViewById(R.id.img_excluir);
        txtQtdMultiplaSelecao = (TextView) findViewById(R.id.txt_multipla_selecao_qtd);

        imgBtnAdd = (ImageView) findViewById(R.id.btn_add);
        imgOpcoes = (ImageView) findViewById(R.id.btn_opcoes);
        fragContainer = (FrameLayout) findViewById(R.id.frag_container);

        imgCompartilharMultiplaSelecao.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                gerarQRCMultiplasPartidas();
            }
        });

        imgExcluirMultiplaSelecao.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                excluirMultiplasPartidas();
            }
        });


        filtrarIntent();
        carregarFragListaPartidas();

    }

    void filtrarIntent(){
        switch (getIntent().getIntExtra(ControleConstantes.ACT_CHAMADORA_LABEL, ControleConstantes.ACT_ID_MENU_PRINCIPAL)){
            case ControleConstantes.ACT_ID_DECK:
                deck = databaseDeckHandler.retornarDeckInfos(getIntent().getIntExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK, 0));
                break;
        }
    }


    void carregarFragListaPartidas(){
        fragListaPartidas = new FragListaPartidas();
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(fragContainer.getId(),fragListaPartidas);
        fragmentTransaction.commit();

    }


    void gerarQRCMultiplasPartidas(){
        String[] stringPartidasSelecionadas = new String[fragListaPartidas.getAdapterPartidas().getContPartidasSelecionadas()];

        int j = 0;
        for(int i = 0; i < fragListaPartidas.getPartidas().size() ; i++){
            if(fragListaPartidas.getPartidas().get(i).isSelecionada()){
                stringPartidasSelecionadas[j] = fragListaPartidas.getPartidas().get(i).getSerialRegistros();
                j++;
            }
        }


        Intent intent = new Intent(getApplicationContext(), TelaQRC.class);
        intent.putExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_VETOR_PARTIDAS, stringPartidasSelecionadas);

        fragListaPartidas.getAdapterPartidas().deSelecionarPartidas();
        deSelecionarMultiplasPartidas();

        startActivity(intent);

    }

    void excluirMultiplasPartidas(){
        for(int i = 0; i < fragListaPartidas.getPartidas().size() ; i++){
            if(fragListaPartidas.getPartidas().get(i).isSelecionada()){
                excluirRegistro(i);
            }
        }
        deSelecionarMultiplasPartidas();
        recarregarPartidas();

    }


    void esconderOpcoesMultiplasPartidas(){
        imgBtnAdd.startAnimation(AnimationUtils.loadAnimation(getApplicationContext(), R.anim.ic_fadeout));
        llOpcoesMultiplaSelecao.startAnimation(AnimationUtils.loadAnimation(getApplicationContext(), R.anim.ic_fadein));
       // imgBtnAdd.setVisibility(View.VISIBLE);
       // llOpcoesMultiplaSelecao.setVisibility(View.GONE);
        imgOpcoes.setImageDrawable(getResources().getDrawable(R.drawable.ic_dots_vert_azul));

    }

    void mostrarOpcoesMultiplasPartidas(){
        imgBtnAdd.startAnimation(AnimationUtils.loadAnimation(getApplicationContext(), R.anim.ic_fadein));
        llOpcoesMultiplaSelecao.startAnimation(AnimationUtils.loadAnimation(getApplicationContext(), R.anim.ic_fadeout));
        //llOpcoesMultiplaSelecao.setVisibility(View.VISIBLE);
        //imgBtnAdd.setVisibility(View.GONE);

        imgOpcoes.setImageDrawable(getResources().getDrawable(R.drawable.ic_fechar_azul));
    }


    public void excluirRegistro(int index){
        requisitarDatabasePartidas().removerPartida(fragListaPartidas.getPartidas().get(index) , getDeck());
    }

    public void recarregarPartidas(){
        fragListaPartidas.carregarPartidas();
        fragListaPartidas.limparListViewPartidas();
    }

    public void deSelecionarMultiplasPartidas(){
        fragListaPartidas.getAdapterPartidas().deSelecionarPartidas();
    }

    @Override
    public void onBackPressed() {
        Intent intent;

        switch (getIntent().getIntExtra(ControleConstantes.ACT_CHAMADORA_LABEL, ControleConstantes.ACT_ID_MENU_PRINCIPAL)){
            case ControleConstantes.ACT_ID_DECK:
                intent = new Intent (getApplicationContext(), TelaDeck.class);
                intent.putExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK, deck.getId());
                break;
            default:
                intent = new Intent(getApplicationContext(), MainActivity.class);
                break;
        }


        startActivity(intent);
        finish();
    }

    @Override
    public void onItemSelected(int position) {

        Intent intent = new Intent(getApplicationContext(), TelaQRC.class);
        intent.putExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_VETOR_PARTIDAS, new String[]{fragListaPartidas.getPartidas().get(position).getSerialRegistros()});
        startActivity(intent);

    }


    @Override
    public void onShowMoreCardsClicked() {
        if(exibindoMultiplaSelecao){
            exibindoMultiplaSelecao = false;
            esconderOpcoesMultiplasPartidas();
        }else{
            exibindoMultiplaSelecao = true;
            mostrarOpcoesMultiplasPartidas();

        }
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
        return exibindoMultiplaSelecao;
    }

    @Override
    public void removeCardFromList(MtgCard card) {

    }

    @Override
    public void setThumbDeck(MtgCard card) {

    }

    @Override
    public int getActivityId() {
        return ControleConstantes.ACT_ID_PARTIDAS;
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
        return databasePartidas;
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
}
