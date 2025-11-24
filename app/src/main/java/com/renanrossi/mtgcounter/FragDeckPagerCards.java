package com.renanrossi.mtgcounter;

import android.content.Context;
import android.graphics.Typeface;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TableRow;
import android.widget.TextView;

import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.List;


public class FragDeckPagerCards extends Fragment implements IFragOperations{

    SwipedViewPager pager;
    private ArrayList<MtgCard> cardsList;
    private DatabaseCardsHandler cardsHandler;
    private DatabaseDeckHandler deckHandler;
    private Deck deck;

    private IFragOperations iFragOperations;

    private TextView txtQtdCardsCriatura, txtQtdCardsArtefato, txtQtdCardsInstantanea, txtQtdCardsFeitico, txtQtdCardsEncantamento, txtQtdCardsLands, txtQtdCardsPlaneswalkers;
    private ImageView imgCardsCriatura, imgCardsArtefato, imgCardsInstantanea, imgCardsFeitico, imgCardsEncantamento, imgCardsLands, imgCardsPlaneswalkers;

    private TableRow trGraphCmc, trGraphCmcIcons, trGraphCmcTypes;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,  Bundle savedInstanceState) {
        return inflater.inflate(R.layout.frag_deck_pager_cards, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        pager = (SwipedViewPager) view.findViewById(R.id.pager_deck_cards);

        txtQtdCardsCriatura = (TextView) view.findViewById(R.id.txt_qtd_creatures);
        txtQtdCardsInstantanea = (TextView) view.findViewById(R.id.txt_qtd_instants);
        txtQtdCardsArtefato = (TextView) view.findViewById(R.id.txt_qtd_artifacts);
        txtQtdCardsEncantamento = (TextView) view.findViewById(R.id.txt_qtd_enchants);
        txtQtdCardsFeitico = (TextView) view.findViewById(R.id.txt_qtd_sorcery);
        txtQtdCardsLands = (TextView) view.findViewById(R.id.txt_qtd_lands);
        txtQtdCardsPlaneswalkers = (TextView) view.findViewById(R.id.txt_qtd_planes);


        imgCardsCriatura = (ImageView) view.findViewById(R.id.txt_qtd_creatures_ic);
        imgCardsInstantanea = (ImageView) view.findViewById(R.id.txt_qtd_instants_ic);
        imgCardsArtefato = (ImageView) view.findViewById(R.id.txt_qtd_artifacts_ic);
        imgCardsEncantamento = (ImageView) view.findViewById(R.id.txt_qtd_enchants_ic);
        imgCardsFeitico = (ImageView) view.findViewById(R.id.txt_qtd_sorcery_ic);
        imgCardsLands = (ImageView) view.findViewById(R.id.txt_qtd_lands_ic);
        imgCardsPlaneswalkers = (ImageView) view.findViewById(R.id.txt_qtd_planes_ic);

        trGraphCmc = (TableRow) view.findViewById(R.id.tr_graph_deck_costs);
        trGraphCmcIcons = (TableRow) view.findViewById(R.id.tr_graph_deck_costs_icons);
        trGraphCmcTypes = (TableRow) view.findViewById(R.id.tr_graph_deck_cmc_types);

        setInfo();
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        iFragOperations = (IFragOperations) context;
    }

    public void setDeck(Deck deck){
        this.deck = deck;
    }

    public void setCardsList(ArrayList <MtgCard> cardsList){
        this.cardsList = cardsList;
    }

    public void setCardsHandler(DatabaseCardsHandler cardsHandler){
        this.cardsHandler = cardsHandler;
    }

    public void setDeckHandler (DatabaseDeckHandler deckHandler){
        this.deckHandler = deckHandler;
    }

    public void setInfo(){
        refreshDeckCardsInfo();
        pager.setPagingEnabled(false);
        pager.setAdapter(new CardsDeckPagerAdapter(getFragmentManager(),getContext(), cardsHandler, deckHandler, cardsList, deck));
    }

    public void setPagerItem(int position){
        pager.setCurrentItem(position, true);

    }

    public void setCardPosition(int position){
        ((CardsDeckPagerAdapter)pager.getAdapter()).setFragContainerDetalhesCartaPosition(position);
    }

    public static FragDeckPagerCards newInstance(){
        return new FragDeckPagerCards();
    }


    public void refreshDeckCardsInfo(){
        new ContentLoader().execute();
    }


    public void setWeightInfo(TextView textView, ImageView imageView, int qtd){

        int qtdPercent = ((qtd * 100) / deck.getQuantidadeCartas());

        LinearLayout.LayoutParams layout = (LinearLayout.LayoutParams) textView.getLayoutParams();
        layout.weight = qtdPercent < 15 ? 15 : qtdPercent;

        textView.setLayoutParams(layout);
        imageView.setLayoutParams(layout);
        textView.setText(String.format(getContext().getResources().getString(R.string.PorcentagemIndiceVitoria), qtdPercent));
    }


    @Override
    public void onItemSelected(int position) {
        iFragOperations.onItemSelected(position);
        System.out.println("(FragDeckPagerCards) Recebido parametro de interface onItemSelected na posição " + position );
    }

    @Override
    public void onShowMoreCardsClicked() {

    }

    @Override
    public void refreshPagerCards() {
        //((CardsDeckPagerAdapter) pager.getAdapter()).refreshPagerCards();
        refreshDeckCardsInfo();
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
        return 0;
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


    //ASYNCTASKS =====================================================================================

    private class ContentLoader extends AsyncTask<Void, Void, Void>{

        ArrayList <CardCMCCounter> cmcList;
        int     lQtd = 0,  //lands
                cQtd = 0,  //creatures
                aQtd = 0,  //artifacts
                iQtd = 0,  //instants
                sQtd = 0,  //sorceryes
                pQtd = 0,  //planeswalkers
                eQtd = 0;  //enchants


        @Override
        protected Void doInBackground(Void... params) {

            cmcList = new ArrayList<>();





            for(MtgCard card : cardsList){
                if(card.getAuxiliarHeader() == null){

                    boolean listOver = true;
                    for(int i = 0; listOver; i++){
                        if(card.getHeaderType() == ECardTypes.Land)
                            listOver = false;
                        else {
                            if (i == cmcList.size()) {
                                CardCMCCounter cCmc = new CardCMCCounter(card.getCmc());
                                cCmc.setQuantidade(card.getQuantity() , card.getHeaderType());
                                cmcList.add( cCmc );

                                listOver = false;
                            } else {

                                CardCMCCounter cmcAux = cmcList.get(i);

                                if (cmcAux.getValorCMC() == card.getCmc()) {
                                    cmcAux.setQuantidade(card.getQuantity() , card.getHeaderType());
                                    listOver = false;
                                }

                            }
                        }
                    }

                    switch (card.getHeaderType()){
                        case Land:
                            lQtd += card.getQuantity();
                            break;
                        case Creature:
                            cQtd += card.getQuantity();
                            break;
                        case Instant:
                            iQtd += card.getQuantity();
                            break;
                        case Artifact:
                            aQtd += card.getQuantity();
                            break;
                        case Sorcery:
                            sQtd += card.getQuantity();
                            break;
                        case Enchantment:
                            eQtd += card.getQuantity();
                            break;
                        case Planeswalker:
                            pQtd += card.getQuantity();
                    }
                }
            }

            CardSorter.ordenarCMCCounter(cmcList);
            return null;
        }


        @Override
        protected void onPostExecute(Void aVoid) {
            trGraphCmc.removeAllViews();
            trGraphCmcIcons.removeAllViews();
            trGraphCmcTypes.removeAllViews();

            if (lQtd > 0)
                setWeightInfo(txtQtdCardsLands, imgCardsLands, lQtd);
            if (cQtd > 0)
                setWeightInfo(txtQtdCardsCriatura, imgCardsCriatura, cQtd);
            if (iQtd > 0)
                setWeightInfo(txtQtdCardsInstantanea, imgCardsInstantanea, iQtd);
            if (aQtd > 0)
                setWeightInfo(txtQtdCardsArtefato, imgCardsArtefato, aQtd);
            if (sQtd > 0)
                setWeightInfo(txtQtdCardsFeitico, imgCardsFeitico, sQtd);
            if (eQtd > 0)
                setWeightInfo(txtQtdCardsEncantamento, imgCardsEncantamento, eQtd);
            if (pQtd > 0)
                setWeightInfo(txtQtdCardsPlaneswalkers, imgCardsPlaneswalkers, pQtd);

            for (CardCMCCounter cardCMCCounter : cmcList){

                TextView cmcGraph = new TextView(getContext());
                cmcGraph.setBackground(getResources().getDrawable(R.color.cinzaMedio));
                cmcGraph.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18);
                cmcGraph.setTextColor(getResources().getColor(R.color.cinzaClaro));
                cmcGraph.setTextAlignment(View.TEXT_ALIGNMENT_GRAVITY);
                cmcGraph.setGravity(Gravity.CENTER_VERTICAL);
                cmcGraph.setPadding(10, 0, 0 ,0);
                cmcGraph.setTypeface(cmcGraph.getTypeface(), Typeface.BOLD);
                cmcGraph.setText(String.valueOf((int)cardCMCCounter.getValorCMC()));

                TextView cmcGraphQtd = new TextView(getContext());
                cmcGraphQtd.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
                cmcGraphQtd.setTextColor(getResources().getColor(R.color.branco));
                cmcGraphQtd.setTextAlignment(View.TEXT_ALIGNMENT_GRAVITY);
                cmcGraphQtd.setGravity(Gravity.CENTER);
                cmcGraphQtd.setText(String.valueOf(cardCMCCounter.getQuantidade()));

                TableRow cmcGraphTypeQtd = new TableRow(getContext());

                int qtdPercent = ((cardCMCCounter.getQuantidade() * 100) / deck.getQuantidadeCartas());
                trGraphCmc.addView(cmcGraph);
                trGraphCmcIcons.addView(cmcGraphQtd);
                trGraphCmcTypes.addView(cmcGraphTypeQtd);

                TableRow.LayoutParams layout =  new TableRow.LayoutParams(0, TableRow.LayoutParams.MATCH_PARENT, (qtdPercent < 15 ? 15 : qtdPercent));
                layout.setMarginStart(2);
                layout.setMarginEnd(2);

                cmcGraph.setLayoutParams(layout);
                cmcGraphQtd.setLayoutParams(layout);
                cmcGraphTypeQtd.setLayoutParams(layout);

                for(int i = 0; i < cardCMCCounter.getTypesQtd().length; i++){

                    if( cardCMCCounter.getTypesQtd()[i] > 0){

                        ECardTypes cardType = ECardTypes.values()[i]; // Mais tarde configurar as cores dos tipos em ECardTypes e usá-las aqui.

                        TextView cmcType = new TextView(getContext());
                        cmcType.setBackground(getResources().getDrawable(cardType.getColor()));
                        cmcType.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
                        cmcType.setTextColor(getResources().getColor(R.color.branco));
                        cmcType.setTextAlignment(View.TEXT_ALIGNMENT_GRAVITY);
                        cmcType.setGravity(Gravity.CENTER);
                        cmcType.setText(String.valueOf(cardCMCCounter.getTypesQtd()[i]));
                        cmcGraphTypeQtd.addView(cmcType);

                        cmcType.setLayoutParams(new TableRow.LayoutParams(0, TableRow.LayoutParams.MATCH_PARENT, (cardCMCCounter.getTypesQtd()[i])));

                    }
                }


            }
        }
    }


}
