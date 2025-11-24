package com.renanrossi.mtgcounter;


import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.SystemClock;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.view.ViewPager;
import android.support.v7.app.AlertDialog;
import android.text.Spanned;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Chronometer;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;


import com.google.gson.internal.Primitives;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.StringTokenizer;


public class FragContador2 extends Fragment {

    static final String LOG = "FragContador2";

    //Interfaces -----------------
    private IContOperations iContOperations;

    //UI--------------------------
    private View container;
    private VerticalViewPager pagerContador;
    private ImageView btnAddVida;
    private ImageView btnSubVida;
    private ListView lvListaDano;
    private ImageView imgMaisOpcoes;
    private TextView txtNomeJogador;
    private TextView txtDeckJogador;
    private Chronometer cronoFragContador;
    private LinearLayout btnPassarturno;
    private TextView txtContador;
    private FrameLayout trBodyContador;
    private View trBodyContadorShadow;
    private AdapterDanoContador adapterDanoContador;

    //Auxiliadores voláteis---------
    private int pagViewPager;
    private int danoTotalDigitado;
    private boolean mostrandoVeneno, mostrandoEnergia;
    private boolean digitandoDano;
    private DanoContador auxDano;
    private CountDownTimer cronometroDigitandoDano;

    //Atributos --------------------
    private int fragId;
    private int fragIndex;
    private int rodada;
    private int qtdVida;
    private int qtdVeneno;
    private int qtdEnergia;
    private long contTempoJogo;
    private boolean tokenTurno;
    private boolean jogadorExcluido;

    private boolean tokenJogadorInicial;
    private String nomeJogadorPadrao;
    private String nomeJogador;
    private String nomeDeck;
    private String infoDeckSerial;
    private Deck deck;
    private int resultadoPartida;

    private List<DanoContador> listaDano;



    public FragContador2(){

    }



    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        this.setContainer(container);
        View viewContador = inflater.inflate(R.layout.frag_contador2, container, false);

        return viewContador;
    }

    @Override
    public void onResume() {
        super.onResume();
        int height = iContOperations.getFragmentContainer().getHeight() + getView().getLayoutParams().height;
        // System.out.println("(fragContador2) - onResume - height = " + height + "; Fragment height = " + getView().getLayoutParams().height);
        iContOperations.scrollParentTo(height);
    }


    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setTxtContador((TextView) view.findViewById(R.id.txt_contador_vida));
        setBtnAddVida((ImageView) view.findViewById(R.id.img_vida_add));
        setBtnSubVida((ImageView) view.findViewById(R.id.img_vida_sub));
        setLvListaDano((ListView) view.findViewById(R.id.lv_contador_lista_dano));
        imgMaisOpcoes = (ImageView) view.findViewById(R.id.img_mais_opcoes);
        txtNomeJogador = (TextView) view.findViewById(R.id.txt_nome_jogador);
        txtDeckJogador = (TextView) view.findViewById(R.id.txt_nome_deck);
        cronoFragContador = (Chronometer) view.findViewById(R.id.crono_frag_contador);
        btnPassarturno = (LinearLayout) view.findViewById(R.id.btn_passar_turno);

        btnPassarturno.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                iContOperations.passarTurno(getFragContador());
            }
        });

        setTrBodyContador((FrameLayout) view.findViewById(R.id.tr_body_contador));

        imgMaisOpcoes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                popupMaisOpcoes();
            }
        });

        getBtnAddVida().setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                manipularContador(1);
            }
        });

        getBtnSubVida().setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                manipularContador(-1);
            }
        });

        setPagerContador((VerticalViewPager) view.findViewById(R.id.pager_contador));
        getPagerContador().setPageMargin(0);
        getPagerContador().setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()){
                    case MotionEvent.ACTION_UP:
                        //System.out.println("(FragContador2) Ontouch ACTION_UP: pagViewPager=" + String.valueOf(pagViewPager) + " Current Item= " + String.valueOf(pagerContador.getCurrentItem()) );
                        if(pagViewPager == pagerContador.getCurrentItem())
                            getPagerContador().setCurrentItem(getPagerContador().getCurrentItem() + 1 == getPagerContador().getAdapter().getCount() ? 0 : getPagerContador().getCurrentItem() + 1, true);
                        return false;
                    case MotionEvent.ACTION_DOWN:
                        getContainer().getParent().requestDisallowInterceptTouchEvent(true);
                        pagViewPager = pagerContador.getCurrentItem();
                        return false;

                }
                return false;
            }
        });
        getLvListaDano().setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                getContainer().getParent().requestDisallowInterceptTouchEvent(true);
                return false;
            }
        });
        getPagerContador().setOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                if(digitandoDano) {
                    cronometroDigitandoDano.onFinish();
                }

                switch(position){
                    case 0: //ControleConstantes.PAGER_FRAGCONTADOR_ITENS[0] == R.layout.row_contador_vida;
                        mostrarVida();
                        break;
                    case 1:
                        mostrarVeneno();
                        break;
                    case 2:
                        mostrarEnergia();
                        break;
                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });

        carregarElementosUI();


    }




    public void receberTurno(){
        tokenTurno = true;
        cronoFragContador.setBase(SystemClock.elapsedRealtime() - getContTempoJogo());
        cronoFragContador.start();

        cronoFragContador.setTextColor(getContext().getResources().getColor(R.color.azul));

    }

    public void passarTurno(){
        tokenTurno = false;
        cronoFragContador.stop();
        setContTempoJogo(SystemClock.elapsedRealtime() - cronoFragContador.getBase());

        cronoFragContador.setTextColor(getContext().getResources().getColor(R.color.cinzaClaro));
    }

    public void removerFoco(){
        if(digitandoDano)
            cronometroDigitandoDano.onFinish();
        if(tokenTurno)
            contTempoJogo = (SystemClock.elapsedRealtime() - cronoFragContador.getBase());
    }


    public void carregarElementosUI(){

        Log.d(LOG, "carregarElementosUI invocado!");

        danoTotalDigitado = 0;
        mostrandoVeneno = false;
        digitandoDano = false;
        nomeJogadorPadrao = String.format(getResources().getString(R.string.Jogador_num), getFragId());


        Log.d("FragContador2", "O valor de infoDeckSerial  é: " + infoDeckSerial);
        if(infoDeckSerial == null){
            infoDeckSerial = "";
        }else {
            StringTokenizer stringTokenizer = new StringTokenizer(infoDeckSerial, ControleConstantes.CHAR_SEPARADOR_PARTIDA_SERIAL);
            if (stringTokenizer.hasMoreTokens()) {
                deck = iContOperations.requisitarDatabaseDeck().encontrarDeck(stringTokenizer.nextToken(), EFormato.valueOf(Integer.valueOf(stringTokenizer.nextToken())));
            }
        }
        if(tokenTurno) {
            receberTurno();
        }
        if(nomeJogador == null) {
            nomeJogador = nomeJogadorPadrao;
        }
        if(deck == null) {
            nomeDeck = getResources().getString(R.string.Deck);
        }
        else {
            nomeDeck = deck.toString(getContext());
        }
        if(listaDano == null) {
            listaDano = new ArrayList<>();
        }

        refreshInfoJogadores();

        cronoFragContador.setBase(SystemClock.elapsedRealtime() - contTempoJogo);
        adapterDanoContador = new AdapterDanoContador(getContext(), listaDano);
        lvListaDano.setAdapter(adapterDanoContador);
        pagerContador.setAdapter(new AdapterContador(getActivity()));
        pagerContador.setOffscreenPageLimit(3);
        refreshContador();

    }



    public void newContent(Context context){
        iContOperations = (IContOperations) context;
        qtdVida = iContOperations.getVidaInicial();
        tokenTurno = false;
        qtdVeneno = 0;
        qtdEnergia = 0;
        rodada = 0;
    }

    public void manipularContador(int dano){

        //setDanoTotalDigitado(getDanoTotalDigitado() + dano);
        danoTotalDigitado += dano;

        if(mostrandoEnergia){
            setQtdEnergia(getQtdEnergia() + dano);
            refreshContador();
        }
        else if(mostrandoVeneno){
            setQtdVeneno(getQtdVeneno() + dano);
            atualizarRegistro();
        }else{
            setQtdVida(getQtdVida() + dano);
            atualizarRegistro();
        }
    }

    public void atualizarRegistro(){
        if(isDigitandoDano()){
            cancelarCronometro();
            iniciarCronometro();
        }else{
            iniciarCronometro();
            adicionarRegistroDano();
            auxDano.setRodada(rodada == 0 ? 1 : rodada);
            System.out.println("(FragContador) - adicionarRegistroDano() - Registro adicionado, rodada de auxDano: " + auxDano.getRodada() + "; rodada do fragmento: " + rodada);
        }
        auxDano.setJogadorCausador(iContOperations.getIdContadorTokenTurno(iContOperations.getIndexContadorTokenTurno() == -1 ? fragIndex : iContOperations.getIndexContadorTokenTurno() ));

        if(mostrandoVeneno){
            auxDano.setDanoDigitado(danoTotalDigitado);
            auxDano.setVidaTotal(qtdVeneno);
        }else{
            auxDano.setVidaTotal(qtdVida);
            if(danoTotalDigitado < 0){
                auxDano.setDanoDigitado(danoTotalDigitado);
            }else{
                auxDano.setDanoDigitado(danoTotalDigitado);
                auxDano.setVidaGanhaTotal(danoTotalDigitado);
            }


        }
        adapterDanoContador.notifyDataSetChanged();

        refreshContador();
    }

    public void adicionarRegistroDano(){
        synchronized (getAdapterDanoContador()){
            setAuxDano(new DanoContador());
            if(isMostrandoVeneno()) {
                auxDano.setDanoTipoVeneno(true);
            }
            getListaDano().add(getAuxDano());
            getAdapterDanoContador().notifyDataSetChanged();
            getLvListaDano().smoothScrollToPosition(getListaDano().size()-1);
        }
    }

    public void removerRegistroDano(){
        synchronized (getAdapterDanoContador()){
            setAuxDano(new DanoContador());
            if(isMostrandoVeneno())
                getAuxDano().setDanoTipoVeneno(true);
            getListaDano().add(getAuxDano());
            getAdapterDanoContador().notifyDataSetChanged();
            getLvListaDano().smoothScrollToPosition(getListaDano().size()-1);
        }
    }

    public void refreshContador(){
        String textoContador;

        if(mostrandoVeneno)
            textoContador = String.valueOf(qtdVeneno);
        else if(mostrandoEnergia)
            textoContador = String.valueOf(qtdEnergia);
        else
            textoContador = String.valueOf(qtdVida);

        getTxtContador().setText(textoContador);
    }

    public void mostrarVeneno(){
        mostrandoVeneno = true;
        mostrandoEnergia = false;

        getTxtContador().setTextColor(getContext().getResources().getColor(R.color.poison));
        refreshContador();
    }

    public void mostrarEnergia(){
        mostrandoEnergia = true;
        mostrandoVeneno = false;

        getTxtContador().setTextColor(getContext().getResources().getColor(R.color.azul));
        refreshContador();
    }

    public void mostrarVida(){
        mostrandoVeneno = false;
        mostrandoEnergia = false;
        getTxtContador().setTextColor(getContext().getResources().getColor(R.color.branco));
        refreshContador();
    }
    /*
        public void configurarDeck(String nomeDeck){
            if (iContOperations.requisitarDatabaseDeck().encontrarDeck(nomeDeck) == null)
                Toast.makeText(getContext(), String.format(getString(R.string.AlertDeckNãoEncontrado), nomeDeck), Toast.LENGTH_SHORT).show();
            else {
                deck = iContOperations.requisitarDatabaseDeck().encontrarDeck(nomeDeck);
                txtDeckJogador.setText(nomeDeck);
            }

        }
    */
    public void popupMaisOpcoes(){
        PopupMenu config = new PopupMenu(getContext(), imgMaisOpcoes);

        MenuInflater inflater = config.getMenuInflater();
        inflater.inflate(R.menu.popup_contador_opcoes_frag,config.getMenu());

        config.show();

        if(iContOperations.getQtdContadores() <= ControleConstantes.QTD_INICIAL_JOGADORES) { //Remover opção de remover jogador se o mínimo de jogadores tiver sido atingido
            config.getMenu().removeItem(R.id.popup_remover_jogador);
        }

        config.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                switch (item.getItemId()){
                    case R.id.popup_configurar_jogador:
                        alertMudarInformaçõesJogador();
                        break;
                    case R.id.popup_remover_jogador:
                        alertRemoverContador();
                        break;
                }
                return false;
            }
        });
    }

    public void alertMudarInformaçõesJogador() {

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        final View view = getActivity().getLayoutInflater().inflate(R.layout.dialog_configurar_jogador, null);

        final EditText edtNomeJogador = (EditText) view.findViewById(R.id.edit_nome_jogador);
        final AutoCompleteTextView autoCompDeckJogador = (AutoCompleteTextView) view.findViewById(R.id.edit_deck_jogador);
        ImageView addDeck = (ImageView) view.findViewById(R.id.btn_add_deck_alert);
        ImageView cancelar = (ImageView) view.findViewById(R.id.img_btn_voltar);
        ImageView ok = (ImageView) view.findViewById(R.id.img_btn_ok);
        ImageView clear = (ImageView) view.findViewById(R.id.btn_clear_data_alert);

        builder.setView(view);

        final AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(getContext().getResources().getDrawable(R.color.transparente));



        // if (!txtNomeJogador.getText().equals(""))
        edtNomeJogador.setText(nomeJogador);
        edtNomeJogador.setHint(nomeJogador);
        // if (!txtDeckJogador.getText().equals(""))
        autoCompDeckJogador.setText(nomeDeck);
        autoCompDeckJogador.setHint(nomeDeck);


        clear.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                edtNomeJogador.setText("");
                autoCompDeckJogador.setText("");
            }
        });

        edtNomeJogador.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()){
                    case MotionEvent.ACTION_DOWN:
                        edtNomeJogador.setText("");
                        break;
                }
                return false;
            }
        });

        autoCompDeckJogador.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()){
                    case MotionEvent.ACTION_DOWN:
                        autoCompDeckJogador.setText("");
                        break;
                }
                return false;
            }
        });


        // Atualizar o adapter de Strings que mostra a lista de decks para a função autocompletar, toda vez que a edição de texto ganhar ou perder foco.
        autoCompDeckJogador.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View v, boolean hasFocus) {
                CompactDeck[] auxCompactDecks = iContOperations.requisitarDatabaseDeck().retornarCompactDecks();
                String [] stringList = new String[auxCompactDecks.length];
                for(int i=0 ; i < stringList.length ; i++){
                    stringList[i] = auxCompactDecks[i].toString(getContext());
                }
                ArrayAdapter adapter = new ArrayAdapter<String>(getContext(), R.layout.row_autotext_deck_nome, stringList);

                autoCompDeckJogador.setAdapter(adapter);
            }
        });


        ok.setOnClickListener(new View.OnClickListener() {
            CompactDeck deckExiste(){

                CompactDeck[] compactDecks = iContOperations.requisitarDatabaseDeck().retornarCompactDecks();

                for(int i = 0; i < compactDecks.length ; i++){
                    if( compactDecks[i].toString(getContext()).equals(autoCompDeckJogador.getText().toString())){
                        Log.d(LOG, "O adapter diz que na posicao " + i + " o texto " + compactDecks[i].toString(getContext()) + " é igual ao texto " + autoCompDeckJogador.getText().toString());
                        return compactDecks[i];
                    }
                }
                return null;
            }
            @Override
            public void onClick(View v) {

                CompactDeck compactDeck;
                boolean dismiss;

                //Checagem do nome do jogador
                if (edtNomeJogador.getText().toString().equals("")) {
                    nomeJogador = nomeJogadorPadrao;
                }
                else if(!(edtNomeJogador.getText().toString()).equals(nomeJogador)){
                    nomeJogador = edtNomeJogador.getText().toString();
                }

                //Checagem do deck do jogador
                if(autoCompDeckJogador.getText().toString().equals("")) {
                    Log.d(LOG, "O texto do deck é vazio.");
                    deck = null;
                    nomeDeck = getResources().getString(R.string.Deck);
                    dismiss = true;
                }else if(autoCompDeckJogador.getText().toString().equals(nomeDeck)){
                    Log.d(LOG, "O texto do deck é o mesmo do nomeDeck.");
                    dismiss = true;
                }else if((compactDeck = deckExiste()) != null){


                    deck = iContOperations.requisitarDatabaseDeck().encontrarDeck(compactDeck.getNome(), compactDeck.getFormato());
                    nomeDeck = deck.toString(getContext());
                    setInfoDeckSerial(getInfoDeckSerial());
                    dismiss = true;
                    Log.d(LOG, "O deck foi configurado! o nome do deck é: " + nomeDeck);
                }else{
                    Toast.makeText(getContext(), String.format(getString(R.string.AlertDeckNãoEncontrado), autoCompDeckJogador.getText().toString().trim()), Toast.LENGTH_SHORT).show();
                    dismiss = false;
                    Log.d(LOG, "O deck não está presente!");
                }


                if (dismiss){

                    if(deck != null) {
                        Log.d(LOG, "O nome do deck é: " + deck.getNome());
                    }else{
                        Log.d(LOG, "O DECK É NULO, CABEÇÃO!");
                    }

                   iContOperations.setInfoJogadoresEmFrag(getFragId(),nomeJogador, deck);
                    dialog.dismiss();
                }
            }
        });

        addDeck.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {

                String nomeDeckSugerido;
                nomeDeckSugerido = autoCompDeckJogador.getText().toString();
                Intent intent = new Intent(getContext(), TelaAddDeck.class);
                intent.putExtra("Sugerido", nomeDeckSugerido);
                intent.putExtra("id", getFragId());
                startActivity(intent);
                autoCompDeckJogador.clearFocus(); //Limpa o foco, para que quando o usuário teclar o nome do deck novamente, a função abaixo seja chamada.
            }
        });


        cancelar.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        dialog.show();
    }




    private void alertRemoverContador(){

        final FragContador2 auxFragContador = this;
        //Verifica se o contador sendo removido está possivelmente sendo removido indevidamente.
        if(iContOperations.getRodada() == 0 || qtdVida == ControleConstantes.QTD_VIDA_NECESSARIA_PERDER || qtdVeneno == ControleConstantes.QTD_VENENO_NECESSARIO_PERDER){
            iContOperations.removerContador(auxFragContador , true);
        }else {
            AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
            View view = getActivity().getLayoutInflater().inflate(R.layout.dialog_simples_padrao, null);
            TextView txtTitulo = (TextView) view.findViewById(R.id.txt_alert_padrao_titulo);
            TextView txtCorpo = (TextView) view.findViewById(R.id.txt_alert_padrao_texto);

            ImageView cancelar = (ImageView) view.findViewById(R.id.img_btn_voltar);
            ImageView ok = (ImageView) view.findViewById(R.id.img_btn_ok);

            builder.setView(view);

            final AlertDialog dialog = builder.create();
            dialog.getWindow().setBackgroundDrawable(getContext().getResources().getDrawable(R.color.transparente));
            txtTitulo.setText(getResources().getString(R.string.AlertRemoverContadorTitulo));
            txtCorpo.setText(getResources().getString(R.string.AlertRemoverContadorTexto));

            cancelar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });


            ok.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    iContOperations.removerContador(auxFragContador, true);
                }
            });


            dialog.show();
        }
    }


    public void cancelarCronometro(){
        getCronometroDigitandoDano().cancel();
        setCronometroDigitandoDano(null);
    }



    public void iniciarCronometro(){
        setTrBodyContadorShadow(new View(getContext()));
        getTrBodyContadorShadow().setBackgroundColor(getContext().getResources().getColor(R.color.sombra));
        getTrBodyContadorShadow().setLayoutParams(new ViewGroup.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT));
        getTrBodyContador().addView(getTrBodyContadorShadow());
        setCronometroDigitandoDano(new CountDownTimer(ControleConstantes.QTD_TEMPO_DEFINIR_DANO_CONTADORES, 1) {
            @Override
            public void onTick(long millisUntilFinished) {

            }

            @Override
            public void onFinish() {
                setDigitandoDano(false);
                cancelarCronometro();
                setDanoTotalDigitado(0);
                System.out.println("(FragContador2) id: " + getFragId() +" ,cronometroDigitandoDano - onFinish()");
            }
        });

        setDigitandoDano(true);
        getCronometroDigitandoDano().start();
    }

    @Override
    public void onPause() {
        removerFoco();
        super.onPause();
    }

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        setiContOperations((IContOperations) activity);
    }

    @Override
    public void onInflate(Context context, AttributeSet attrs, Bundle savedInstanceState) {
        super.onInflate(context, attrs, savedInstanceState);

    }

    public int getTempoDecorrido(){
        System.out.println(String.format("(FragContador2) - getTempoDecorrido(): " +
                "\nSystemClock.elapsedRealtime = %d" +
                "\ncronoFragContador.getBase = %d" +
                "\ncontTempoJogo = %d"+
                "\ncronoFragContador.getDrawingTime = %d", SystemClock.elapsedRealtime(), cronoFragContador.getBase(), getContTempoJogo(), cronoFragContador.getDrawingTime() ));
        //return (int)((SystemClock.elapsedRealtime() - cronoFragContador.getBase()) / 1000);
        //return (int) ((SystemClock.elapsedRealtime() - getContTempoJogo()) /1000);
        return (int) contTempoJogo / 1000;
    }



    public void refreshInfoJogadores(){
        txtNomeJogador.setText(nomeJogador);
        txtDeckJogador.setText(nomeDeck);
    }

    public String getNomeJogador(){
        return this.nomeJogador;
    }

    public void setNomeJogador(String nomeJogador){
        this.nomeJogador = nomeJogador;
    }

    public String getNomeDeck(){
        return this.nomeDeck;
    }

    public void setNomeDeck(String nomeDeck){
        this.nomeDeck = nomeDeck;
    }


    public View getContainer() {
        return container;
    }

    public void setContainer(View container) {
        this.container = container;
    }

    public IContOperations getiContOperations() {
        return iContOperations;
    }

    public void setiContOperations(IContOperations iContOperations) {
        this.iContOperations = iContOperations;
    }

    public VerticalViewPager getPagerContador() {
        return pagerContador;
    }

    public void setPagerContador(VerticalViewPager pagerContador) {
        this.pagerContador = pagerContador;
    }

    public ImageView getBtnAddVida() {
        return btnAddVida;
    }

    public void setBtnAddVida(ImageView btnAddVida) {
        this.btnAddVida = btnAddVida;
    }

    public ImageView getBtnSubVida() {
        return btnSubVida;
    }

    public void setBtnSubVida(ImageView btnSubVida) {
        this.btnSubVida = btnSubVida;
    }

    public ListView getLvListaDano() {
        return lvListaDano;
    }

    public void setLvListaDano(ListView lvListaDano) {
        this.lvListaDano = lvListaDano;
    }

    public TextView getTxtContador() {
        return txtContador;
    }

    public void setTxtContador(TextView txtContador) {
        this.txtContador = txtContador;
    }

    public FrameLayout getTrBodyContador() {
        return trBodyContador;
    }

    public void setTrBodyContador(FrameLayout trBodyContador) {
        this.trBodyContador = trBodyContador;
    }

    public void setDeck(Deck deck) {
        this.deck = deck;
    }

    public View getTrBodyContadorShadow() {
        return trBodyContadorShadow;
    }

    public void setTrBodyContadorShadow(View trBodyContadorShadow) {
        this.trBodyContadorShadow = trBodyContadorShadow;
    }

    public boolean isMostrandoVeneno() {
        return mostrandoVeneno;
    }

    public void setMostrandoVeneno(boolean mostrandoVeneno) {
        this.mostrandoVeneno = mostrandoVeneno;
    }

    public boolean isDigitandoDano() {
        return digitandoDano;
    }

    public void setDigitandoDano(boolean digitandoDano) {
        this.digitandoDano = digitandoDano;
    }

    public CountDownTimer getCronometroDigitandoDano() {
        return cronometroDigitandoDano;
    }

    public void setCronometroDigitandoDano(CountDownTimer cronometroDigitandoDano) {
        this.cronometroDigitandoDano = cronometroDigitandoDano;
    }

    public int getQtdVida() {
        return qtdVida;
    }

    public void setQtdVida(int qtdVida) {
        this.qtdVida = qtdVida;
    }

    public int getQtdVeneno() {
        return qtdVeneno;
    }

    public void setQtdVeneno(int qtdVeneno) {
        this.qtdVeneno = qtdVeneno;
    }

    public int getDanoTotalDigitado() {
        return danoTotalDigitado;
    }

    public void setDanoTotalDigitado(int danoTotalDigitado) {
        this.danoTotalDigitado = danoTotalDigitado;
    }

    public List<DanoContador> getListaDano() {
        return listaDano;
    }

    public void setListaDano(List<DanoContador> listaDano) {
        this.listaDano = listaDano;
    }

    public AdapterDanoContador getAdapterDanoContador() {
        return adapterDanoContador;
    }

    public void setAdapterDanoContador(AdapterDanoContador adapterDanoContador) {
        this.adapterDanoContador = adapterDanoContador;
    }

    public DanoContador getAuxDano() {
        return auxDano;
    }

    public void setAuxDano(DanoContador auxDano) {
        this.auxDano = auxDano;
    }

    public void setFragId(int fragId){
        this.fragId = fragId;
    }

    public void setRodada(int rodada){
        this.rodada = rodada;
    }

    public int getRodada(){
        return rodada;
    }

    public boolean isTokenTurno() {
        return tokenTurno;
    }

    public void setTokenTurno(boolean tokenTurno) {
        this.tokenTurno = tokenTurno;
    }

    public long getContTempoJogo() {
        return contTempoJogo;
    }

    public void setContTempoJogo(long contTempoJogo) {
        this.contTempoJogo = contTempoJogo;
    }

    public int getFragId() {
        return fragId;
    }

    public int getQtdEnergia() {
        return qtdEnergia;
    }

    public void setQtdEnergia(int qtdEnergia) {
        this.qtdEnergia = qtdEnergia;
    }

    public boolean isTokenJogadorInicial() {
        return tokenJogadorInicial;
    }
    public int getFragIndex() {
        return fragIndex;
    }

    public void setFragIndex(int fragIndex) {
        this.fragIndex = fragIndex;
    }

    public void setTokenJogadorInicial(boolean tokenJogadorInicial) {
        this.tokenJogadorInicial = tokenJogadorInicial;
    }



    public Deck getDeck() {
        return deck;
    }

    public FragContador2 getFragContador(){
        return this;
    }

    public void setJogadorExcluido(boolean jogadorExcluido) {
        this.jogadorExcluido = jogadorExcluido;
    }

    @Nullable
    @Override
    public View getView() {
        return super.getView();
    }

    public boolean isJogadorExcluido() {
        return jogadorExcluido;
    }

    public int getResultadoPartida() {
        return resultadoPartida;
    }

    public void setResultadoPartida(int resultadoPartida) {
        this.resultadoPartida = resultadoPartida;
    }

    public void setInfoDeckSerial(String infoDeckSerial) {
        this.infoDeckSerial = infoDeckSerial;
    }

    public String getInfoDeckSerial() {
        infoDeckSerial = "";

        if(deck != null) {
            Log.d("FragContador2" , "getInfoDeckSerial - O Deck não é nulo!");
            infoDeckSerial = putToken(infoDeckSerial, deck.getNome());
            infoDeckSerial = putToken(infoDeckSerial, String.valueOf(deck.getFormato().getEnumId()));
        }

        Log.d("FragContador2" , "getInfoDeckSerial - infoDeckSerial é: " + infoDeckSerial);
        return infoDeckSerial;
    }

    public String putToken(String serialInfo, String toBeTokenized){
        return (serialInfo + toBeTokenized + ControleConstantes.CHAR_SEPARADOR_PARTIDA_SERIAL);
    }




    public class DeckSetter extends AsyncTask<Void, Void, Void>{

        @Override
        protected Void doInBackground(Void... params) {


            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
        }
    }



}