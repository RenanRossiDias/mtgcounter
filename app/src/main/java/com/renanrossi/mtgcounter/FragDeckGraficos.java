package com.renanrossi.mtgcounter;

import android.app.Activity;
import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.media.Image;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.text.SpannableString;
import android.text.Spanned;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TableRow;
import android.widget.TextView;

import com.github.mikephil.charting.charts.RadarChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.RadarData;
import com.github.mikephil.charting.data.RadarDataSet;
import com.github.mikephil.charting.data.RadarEntry;
import com.github.mikephil.charting.formatter.IAxisValueFormatter;
import com.github.mikephil.charting.formatter.IValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.IRadarDataSet;
import com.github.mikephil.charting.utils.ViewPortHandler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;


public class FragDeckGraficos extends Fragment {

    private ArrayList <MtgCard> cardsList;
    private TableRow trCardsMaoInicialMedia, trCardsTipo, trCardsCMC, trCardsCor, trCardsMana;
    private RadarChart crtAssaltoCores;

    private IFragOperations iFragOperations;

    ContentLoader contentLoader;


    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.frag_graficos_deck, container, false);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        trCardsMaoInicialMedia = (TableRow) view.findViewById(R.id.tr_container_graficos_maoinicial);
        trCardsTipo = (TableRow) view.findViewById(R.id.tr_container_graficos_portipo);
        trCardsCMC = (TableRow) view.findViewById(R.id.tr_container_graficos_porcmc);
        trCardsCor = (TableRow) view.findViewById(R.id.tr_container_graficos_porcor);
        trCardsMana = (TableRow) view.findViewById(R.id.tr_container_graficos_portipomana);

        crtAssaltoCores = (RadarChart) view.findViewById(R.id.crt_frag_graficos_radar);




        contentLoader = new ContentLoader();
        contentLoader.execute();

    }

    public void refreshContent(){
        contentLoader = new ContentLoader();
        contentLoader.execute();
    }


    @Override
    public void onAttach(Context context) {
        iFragOperations = (IFragOperations) getActivity();
        super.onAttach(context);
    }



   ImageView setWeightInfo(TableRow trContainer, float qtd, int cor, int icone, float qtdTotal){

        System.out.println("(FragDeckGraficos) setWeightInfo - Estou inflando o seguinte pedaco de grafico: " + qtd);


        int qtdPercent = (int)((qtd * 100) / qtdTotal) ;

        LayoutInflater inflater = LayoutInflater.from(getContext());
        LinearLayout colGraph = (LinearLayout) inflater.inflate(R.layout.col_grafico, null);
        trContainer.addView(colGraph);

        View viewBar = colGraph.findViewById(R.id.view_bar);
        TextView txtBar = (TextView)colGraph.findViewById(R.id.txt_bar);
        ImageView imgBar = (ImageView) colGraph.findViewById(R.id.img_bar);

        TableRow.LayoutParams layoutParams = new TableRow.LayoutParams(0, TableRow.LayoutParams.MATCH_PARENT, qtdPercent);
        colGraph.setLayoutParams(layoutParams);
        //((LinearLayout.LayoutParams)colGraph.getLayoutParams()).weight = qtdPercent;

        txtBar.setText(String.format(getContext().getResources().getString(R.string.PorcentagemIndiceVitoria), qtdPercent));
        viewBar.setBackgroundColor(getContext().getResources().getColor(cor));
        imgBar.setImageDrawable(getContext().getResources().getDrawable(icone));

       return imgBar;

    }

    void setCmcWeightInfo(TableRow trContainer, CardCMCCounter cmcCounter, int qtdTotal){

        int qtdPercent = ((cmcCounter.getQuantidade() * 100) / qtdTotal) ;

        LayoutInflater inflater = LayoutInflater.from(getContext());
        LinearLayout colGraph = (LinearLayout) inflater.inflate(R.layout.col_grafico_cmc, null);
        trContainer.addView(colGraph);

        TextView txtBar = (TextView) colGraph.findViewById(R.id.txt_bar);
        View viewBar = colGraph.findViewById(R.id.view_bar);
        TableRow trSubContainer = (TableRow) colGraph.findViewById(R.id.tr_bar_container);

        TableRow.LayoutParams layoutParams = new TableRow.LayoutParams(0, TableRow.LayoutParams.MATCH_PARENT, qtdPercent);
        colGraph.setLayoutParams(layoutParams);

        txtBar.setText(String.format("%.0f",cmcCounter.getValorCMC()));

        setCmcSubWeightInfo(trSubContainer, cmcCounter);

    }

    void setCmcSubWeightInfo(TableRow trContainer, CardCMCCounter cmcCounter ){
        LayoutInflater inflater = LayoutInflater.from(getContext());
        LinearLayout colGraph;
        View bar;
        TextView txtQtd;

        for(int i = 0 ; i < cmcCounter.getTypesQtd().length; i++){
            if(cmcCounter.getTypesQtd()[i] > 0){
                colGraph = (LinearLayout) inflater.inflate(R.layout.col_grafico_sub_cmc, null);
                trContainer.addView(colGraph);

                int qtdPercent = ((cmcCounter.getTypesQtd()[i] * 100) / cmcCounter.getQuantidade()) ;

                bar = colGraph.findViewById(R.id.view_bar);
                txtQtd = (TextView) colGraph.findViewById(R.id.txt_bar);

                TableRow.LayoutParams layoutParams = new TableRow.LayoutParams(0, TableRow.LayoutParams.MATCH_PARENT, qtdPercent);
                colGraph.setLayoutParams(layoutParams);

                bar.setBackgroundColor(getContext().getResources().getColor(ECardTypes.values()[i].getColor()));
                txtQtd.setText(String.valueOf(cmcCounter.getTypesQtd()[i]));

            }
        }

    }

    void setStartingCardWeight(TableRow trContainer, MtgCard card){

        LayoutInflater inflater = LayoutInflater.from(getContext());
        ImageView colGraph;

        for(int i = 0 ; i < card.getQuantity(); i++){
            colGraph = (ImageView) inflater.inflate(R.layout.col_grafico_card_mao_inicial_media, trContainer, false);
            trContainer.addView(colGraph);

            colGraph.setImageDrawable(getResources().getDrawable(card.getHeaderType().getIconId()));
            colGraph.setBackground(getResources().getDrawable(card.getHeaderType().getColor()));
            colGraph.setColorFilter(new PorterDuffColorFilter(getResources().getColor(R.color.contadorPreto), PorterDuff.Mode.SRC_IN));
            //TableRow.LayoutParams layoutParams = new TableRow.LayoutParams(0, TableRow.LayoutParams.MATCH_PARENT, 1);
            //colGraph.setLayoutParams(layoutParams);
        }

    }



    void setRadarChart(){

        XAxis xAxis = crtAssaltoCores.getXAxis();
        xAxis.setXOffset(0f);
        xAxis.setYOffset(0f);
        xAxis.setAxisMinimum(0);
        xAxis.setAxisMaximum(0);
        xAxis.setDrawLabels(false);



        YAxis yAxis = crtAssaltoCores.getYAxis();
        yAxis.setAxisMinimum(-10);
        yAxis.setAxisMaximum(10);
        yAxis.setLabelCount(0, true);
        yAxis.setDrawLabels(false);
        //yAxis.setAxisLineColor(R.color.vermelho);

        crtAssaltoCores.getLegend().setEnabled(false);
        crtAssaltoCores.getDescription().setEnabled(false);
        crtAssaltoCores.setTouchEnabled(false);
        //crtAssaltoCores.setWebColorInner(getResources().getColor(R.color.azulEscuro));
        crtAssaltoCores.setDrawWeb(false);

        ArrayList<RadarEntry> entries = new ArrayList<>();
       ArrayList<IRadarDataSet> dataSets = new ArrayList<>();
        ArrayList<Integer> entriesColors = new ArrayList<>();


        if(iFragOperations.getDeck().getColorAssault() != null) {
            for (int i = 0; i < Ecor.values().length; i++) {
                entries.add(new RadarEntry(iFragOperations.getDeck().getColorAssault()[i]));
                entriesColors.add(getContext().getResources().getColor(Ecor.values()[i].getCorMana()));
            }
        }else{
            for (int i = 0; i < Ecor.values().length; i++) {
                entries.add(new RadarEntry(ControleConstantes.QTD_ZERO));
            }
        }

        RadarDataSet dataSet = new RadarDataSet(entries, "");

        dataSet.setColor(getResources().getColor(R.color.transparente));
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(getActivity().getResources().getColor(R.color.azulEscuro));
        dataSet.setFillAlpha(200);

        dataSets.add(dataSet);

        RadarData data = new RadarData(dataSets);
        data.setValueTextColor(getContext().getResources().getColor(R.color.branco));
        //data.setValueTextColors(entriesColors); //< -- LINHA COM BUG! NÃO TENHO IDEIA DO PORQUÊ! DEIXE COMENTADO, E USE A DE CIMA, COMO PADRÃO.
        data.setValueTextSize(15f);
        data.setValueFormatter(new IValueFormatter() {
            @Override
            public String getFormattedValue(float value, Entry entry, int dataSetIndex, ViewPortHandler viewPortHandler) {
                return String.format("%.0f", value);
            }
        });


        crtAssaltoCores.setData(data);
        crtAssaltoCores.invalidate();
    }






    public void setCardsList(ArrayList<MtgCard> cardsList) {
        this.cardsList = cardsList;
    }


    public static FragDeckGraficos newInstance(){
        return new FragDeckGraficos();
    }


    //ASYNCTASKS =====================================================================================

    private class ContentLoader extends AsyncTask<Void, Void, Void> {

        ArrayList<CardCMCCounter> cmcList;
        ArrayList<MtgCard>cardsMaoInicialMedia;

        int qtdSemLands;
        int qtdTotal;

        int tipos[] = new int [ECardTypes.values().length];
        /*
        int     lQtd = 0,  //lands
                cQtd = 0,  //creatures
                aQtd = 0,  //artifacts
                iQtd = 0,  //instants
                sQtd = 0,  //sorceryes
                pQtd = 0,  //planeswalkers
                eQtd = 0;  //enchants
*/
        int cores[] = new int[Ecor.values().length];
        int inc = 0; //cor incolor
        float manaCores[] = new float[Ecor.values().length];
        float minc = 0, //cor incolor
                mtotal = 0; // total de mana

        @Override
        protected Void doInBackground(Void... params) {

            if(iFragOperations == null){
                System.out.println("(FragDeckGraficos) ContentLoader doInBackground - IFRAGOPERATIONS É NULO!");
            }

            setCardsList(iFragOperations.requisitarListaCartas());

            cmcList = new ArrayList<>();
            for(MtgCard card : cardsList){
                if(card.getAuxiliarHeader() == null){
                    if(card.getHeaderType() == ECardTypes.Land) {

                        mtotal += card.getQuantity();

                        int quantidadeCores = card.getColorIdentity().length;

                        if(quantidadeCores == 0){
                            minc += card.getQuantity();
                        }else{
                            for(int j=0; j < quantidadeCores; j++) {

                                manaCores[Ecor.retornarCorAbreviada(card.getColorIdentity()[j]).getIndexMana()] += (card.getQuantity() / quantidadeCores);
                            }
                        }
                    }
                    else {
                        if (CardCMCCounter.cmcExisteEmLista(card.getCmc(), cmcList)) {
                            CardCMCCounter cmcAux = CardCMCCounter.getCmcDeLista(card.getCmc(), cmcList);
                            cmcAux.setQuantidade(card.getQuantity(), card.getHeaderType());
                        }else{
                            CardCMCCounter cCmc = new CardCMCCounter(card.getCmc());
                            cCmc.setQuantidade(card.getQuantity() , card.getHeaderType());
                            cmcList.add( cCmc );
                        }


                    }

                    for(int i = 0; i < card.getColors().length ; i++){
                        cores[Ecor.retornarCorNomeExtenso(card.getColors()[i]).getIndexMana()] += (card.getQuantity());
                    }


                    tipos[card.getHeaderType().getPosition()] += card.getQuantity();

                    /*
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
                            break;
                    }
*/

                }
            }

            CardSorter.ordenarCMCCounter(cmcList);


            qtdSemLands = iFragOperations.getDeck().getQuantidadeCartas() - tipos[ECardTypes.Land.getPosition()];
            qtdTotal = iFragOperations.getDeck().getQuantidadeCartas();


            int qtdTotalAux = qtdTotal;
            int tiposAux[] = new int [tipos.length];
            for(int i = 0 ; i < tipos.length; i++){
                tiposAux[i] = tipos[i];
            }

            cardsMaoInicialMedia = DeckCalculator.calcularMaoMedia(tiposAux, qtdTotalAux);


            return null;
        }


        @Override
        protected void onPostExecute(Void aVoid) {


            trCardsMaoInicialMedia.removeAllViews();
            trCardsTipo.removeAllViews();
            trCardsCor.removeAllViews();
            trCardsCMC.removeAllViews();
            trCardsMana.removeAllViews();



            for(int i = 0; i < tipos.length ; i++){
                if(tipos[i] > 0){
                    setWeightInfo(trCardsTipo, tipos[i], ECardTypes.values()[i].getColor(), ECardTypes.values()[i].getIconId(), qtdTotal);
                }
            }



            /*
            if (cQtd > 0)
                setWeightInfo(trCardsTipo, cQtd, ECardTypes.Creature.getColor(), ECardTypes.Creature.getIconId(), qtdTotal);
            if (iQtd > 0)
                setWeightInfo(trCardsTipo, iQtd, ECardTypes.Instant.getColor(), ECardTypes.Instant.getIconId(), qtdTotal);
            if (aQtd > 0)
                setWeightInfo(trCardsTipo, aQtd, ECardTypes.Artifact.getColor(), ECardTypes.Artifact.getIconId(), qtdTotal);
            if (sQtd > 0)
                setWeightInfo(trCardsTipo, sQtd, ECardTypes.Sorcery.getColor(), ECardTypes.Sorcery.getIconId(), qtdTotal);
            if (eQtd > 0)
                setWeightInfo(trCardsTipo, eQtd, ECardTypes.Enchantment.getColor(), ECardTypes.Enchantment.getIconId(), qtdTotal);
            if (pQtd > 0)
                setWeightInfo(trCardsTipo, pQtd, ECardTypes.Planeswalker.getColor(), ECardTypes.Planeswalker.getIconId(), qtdTotal);
            if (lQtd > 0)
                setWeightInfo(trCardsTipo, lQtd, ECardTypes.Land.getColor(), ECardTypes.Land.getIconId(), qtdTotal);

*/
            for(int i = 0 ; i < cores.length; i++){
                if(cores[i] > 0){
                    setWeightInfo(trCardsCor , cores[i] , Ecor.values()[i].getCorMana() , Ecor.values()[i].getIconeMana(), qtdSemLands);
                }
            }
            if(inc > 0) {
                setWeightInfo(trCardsCor, inc, R.color.cinzaClaro, R.drawable.ic_mana_incolor, qtdSemLands);
            }


            for(int i = 0; i < manaCores.length ; i++){
                if(manaCores[i] > 0){
                    ImageView colGraph = setWeightInfo(trCardsMana , manaCores[i] , Ecor.values()[i].getCorMana() , R.drawable.ic_lands , mtotal);
                    colGraph.setColorFilter(new PorterDuffColorFilter(getResources().getColor(Ecor.values()[i].getCorMana()), PorterDuff.Mode.SRC_IN));
                }
            }
            if(minc > 0) {
                ImageView colGraph = setWeightInfo(trCardsMana, minc, R.color.cinzaClaro, R.drawable.ic_lands, mtotal);
                colGraph.setColorFilter(new PorterDuffColorFilter(getResources().getColor(R.color.cinzaClaro), PorterDuff.Mode.SRC_IN));
            }

            for(CardCMCCounter cmcCounter : cmcList){
                setCmcWeightInfo(trCardsCMC, cmcCounter, qtdTotal);
            }



            Collections.sort(cardsMaoInicialMedia, new Comparator<MtgCard>() {
                @Override
                public int compare(MtgCard o1, MtgCard o2) {
                    if(o1.getQuantity() < o2.getQuantity()){
                        return -1;
                    }
                    return 0;
                }
            });

            for(MtgCard card : cardsMaoInicialMedia){
                setStartingCardWeight(trCardsMaoInicialMedia, card);
            }

            setRadarChart();

        }
    }
}
