package com.renanrossi.mtgcounter;

import android.content.Intent;
import android.content.SharedPreferences;
import android.media.Image;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentTransaction;
import android.support.v4.view.ViewPager;
import android.support.v7.app.AlertDialog;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.Chronometer;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TableRow;
import android.widget.TextView;

import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Random;

import static android.content.res.Configuration.ORIENTATION_LANDSCAPE;


public class TelaContador extends FragmentActivity implements IContOperations{

    String LOG = "TelaContador";

    ImageView btnMaisOpcoes;
    LinearLayout fragContainer;
    ScrollView scrollContadores;
    HorizontalScrollView hScrollContadores;
    TextView txtQtdJogadores, txtQtdTurnos;
    Chronometer cronoPartida;

    int orientacaoAtualTela;

    int rodada;
    int idInicioRodada;
    int tokenTurno;
    int jogadores;

    int vidaInicialContadores;

    DatabasePreferencias databasePreferencias;

    ArrayList<FragContador2> listaContadores;
    ArrayList<FragContador2> listaContadoresExcluidos;

    DatabaseDeckHandler databaseDeckHandler;
    DatabaseJogadorHandler databaseJogadorHandler;
    DatabasePartidas databasePartidas;

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        //super.onSaveInstanceState(outState);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contadores2);

        databaseDeckHandler = new DatabaseDeckHandler(getApplicationContext(),null, null, ControleConstantes.V_DB_DECKS);
        databaseJogadorHandler = new DatabaseJogadorHandler(getApplicationContext(), null, null, ControleConstantes.V_DB_JOGADORES);
        databasePartidas = new DatabasePartidas(getApplicationContext(), null, null, ControleConstantes.V_DB_PARTIDAS);
        databaseDeckHandler.addTabelaDecks();
        databaseJogadorHandler.addTabelaJogadores();

        databasePreferencias = new DatabasePreferencias(getApplicationContext());

        //Apenas esta linha de código impede que a tela "durma".
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        //E esta faz com que a barra de ícones seja oculta
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);

        btnMaisOpcoes = (ImageView) findViewById(R.id.img_mais_opcoes);
        scrollContadores = (ScrollView) findViewById(R.id.scroll_contadores);
        hScrollContadores = (HorizontalScrollView) findViewById(R.id.h_scroll_contadores);
        fragContainer = (LinearLayout)findViewById(R.id.frag_container);
        txtQtdJogadores = (TextView) findViewById(R.id.txt_qtd_jogadores);
        txtQtdTurnos = (TextView) findViewById(R.id.txt_qtd_turnos);

        cronoPartida = (Chronometer) findViewById(R.id.crono_tela_contador_partida);

        btnMaisOpcoes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                popupMenu();
            }
        });

        orientacaoAtualTela = getResources().getConfiguration().orientation;

    }

    void popupMenu(){

        PopupMenu menu = new PopupMenu(this, btnMaisOpcoes);
        menu.getMenuInflater().inflate(R.menu.popup_contador_opcoes, menu.getMenu());
        menu.show();

        menu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                switch (item.getItemId()){
                    case R.id.menu_adicionar_jogador:
                        adicionarContador();
                        break;
                    case R.id.menu_reiniciar:
                        alertNovoJogo();
                        break;
                    case R.id.menu_dice_roll:
                        alertRolarDados();
                        break;
                    case R.id.menu_ajuda:

                        break;
                }
                return false;
            }
        });

    }



    void adicionarContador(){
        System.out.println("(TelaContador) Adicionando novo contador...");

        FragContador2 auxFrag = new FragContador2();
        auxFrag.newContent(this);

        listaContadores.add(auxFrag);
        auxFrag.setFragId(++jogadores);
        auxFrag.setFragIndex(listaContadores.size() - 1);

        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.add(fragContainer.getId(), auxFrag);
        fragmentTransaction.commit();

        fragContainer.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom) {
                //  int height = getFragmentContainer().getHeight() + view.getLayoutParams().height;
                System.out.println("(fragContador2) - onAttach - oldheight = " + oldBottom + "; Fragment height = " + bottom);
                if(orientacaoAtualTela == ORIENTATION_LANDSCAPE){
                    scrollParentTo(right);
                }else{
                    scrollParentTo(bottom);
                }

                fragContainer.removeOnLayoutChangeListener(this);
            }
        });

        refreshContadores();

    }

    void resetarPartida(boolean salvarDecks){

        System.out.println("(TelaContador) - resetarPartida()");

        if(verificarDecks() && verificarRodadas()){
            System.out.println("(TelaContador) - resetarPartida() - verificarDecks()");
            for(FragContador2 contador : listaContadores){
                salvarDadosDeck(contador, salvarDecks);
            }
        }


        while(listaContadores.size() > 0){
            removerContador(listaContadores.get(listaContadores.size() - 1), false);
        }

        while(listaContadoresExcluidos.size() > 0){
            excluirContador(listaContadoresExcluidos.get(listaContadoresExcluidos.size() - 1));
        }


        loadNewContent();

    }


    boolean verificarDecks(){

        for(FragContador2 contador : listaContadores){
            if(contador.getDeck() == null){
                return false;
            }
        }

        if(listaContadoresExcluidos != null) {
            for (FragContador2 contador : listaContadoresExcluidos) {
                if (contador.getDeck() == null) {
                    return false;
                }
            }

        }
        return true;
    }

    boolean verificarRodadas(){
        return rodada > 0;
    }





    void salvarDadosDeck(FragContador2 contador, boolean salvarTambemEmDecks){

        AtaqueContador listaAtaque [] = new AtaqueContador[rodada];
        DanoContador listaDano [] = new DanoContador[rodada];

        String coresAdversarias = getCoresAdversarias(contador);

        contador.removerFoco();

        for(int i = 0; i < rodada;  i++){
            listaAtaque[i] = new AtaqueContador();              //Instanciar novo AtaqueContador
            listaDano[i] = new DanoContador();                  //Instanciar novo DanoContador
            listaAtaque[i].setRodada(i + 1);                    //Set da rodada
            listaDano[i].setRodada(i + 1);                      //Set da rodada
        }


        atribuirAtaque(contador, listaAtaque, listaContadores);
        if(listaContadoresExcluidos != null)
            atribuirAtaque(contador, listaAtaque, listaContadoresExcluidos);

        atribuirDano(contador, listaDano);


        Partida partida = new Partida(
                getActyId(),
                contador.getDeck().getNome(),
                String.valueOf(contador.getDeck().getCores()),
                contador.getDeck().getFormato(),
                contador.getFragId(),
                getData(),
                jogadores - 1,
                coresAdversarias,
                rodada,
                contador.getTempoDecorrido(),
                contador.getResultadoPartida(),
                listaDano,
                listaAtaque
        );


        databasePartidas.adicionarPartida(partida, null);
        if(salvarTambemEmDecks){
            databasePartidas.adicionarPartida(partida, contador.getDeck());
        }
        System.out.println(partida.getSerialRegistros());

    }





    void atribuirDano (FragContador2 contadorAtual, DanoContador [] listaDanoContadorAtual){

        DanoContador auxDanoContador;

        for(DanoContador registroDano : contadorAtual.getListaDano()){
            auxDanoContador = listaDanoContadorAtual[registroDano.getRodada() - 1];

            if(registroDano.isDanoTipoVeneno())
                auxDanoContador.addVeneno(registroDano.getDanoDigitado());
            else if(registroDano.getDanoDigitado() < 0)
                auxDanoContador.addDano(registroDano.getDanoDigitado());
            else if(registroDano.getDanoDigitado() > 0)
                auxDanoContador.addVidaGanha(registroDano.getDanoDigitado());

        }

    }

    void atribuirAtaque(FragContador2 contadorAtual, AtaqueContador[] listaAtaqueContadorAtual, ArrayList<FragContador2> listaContadores){

        AtaqueContador auxAtaqueContador;

        for(FragContador2 auxContador : listaContadores){ //Para cada contador

            if(auxContador.getFragId() != contadorAtual.getFragId()){ //Considere outros contadores que não sejam o contador sendo salvo

                for(DanoContador registroDano : auxContador.getListaDano()){ //Lista de danos de cada outro contador.

                    auxAtaqueContador = listaAtaqueContadorAtual[registroDano.getRodada() - 1];

                    System.out.println("(TelaContador) atribuirAtaque - Atribuindo ataque. Rodada: " + auxAtaqueContador.getRodada() + " Dano encontrado: " + registroDano.getDanoDigitado());
                    if(contadorAtual.getFragId() == registroDano.getJogadorCausador()){ //No outro contador, se o causador do dano for o contador a ser salvo.

                        if(registroDano.isDanoTipoVeneno()) {
                            auxAtaqueContador.addAtaqueVenenoTotal(registroDano.getDanoDigitado());
                        }
                        else if(registroDano.getDanoDigitado() < 0) {
                            auxAtaqueContador.addAtaqueTotal(registroDano.getDanoDigitado());
                        }

                    }else if(auxContador.getFragId() == registroDano.getJogadorCausador() && registroDano.getDanoDigitado() < 0){ //Se o causador do dano tiver causado dano em si mesmo, e o dano for dano, invés de vida.
                        int ataque = registroDano.getDanoDigitado() / (listaContadores.size() - 1);
                        System.out.println("(TelaContador) atribuirAtaque - O jogador causou dano em si mesmo! Agora dividindo o dano pela quantidade de jogadores e atribuindo-o como ataque à este jogador: +" + auxContador.getFragId()+
                                "\nO dano dividido é: " + ataque);

                        if(registroDano.isDanoTipoVeneno()) {
                            auxAtaqueContador.addAtaqueVenenoTotal(ataque);
                        }
                        else {
                            auxAtaqueContador.addAtaqueTotal(ataque);
                        }

                        /*

                        Eu capto a minha parcela do dano, dividindo aquele dano pela quantidade de jogadores atuais.

                        P.E.:
                        Em uma partida 1x1, o jogador A conjura a mágica Raio no jogador B durante o turno do jogador B.
                        No final da partida, ao ser contabilizado o dano para o jogador B, este algoritmo identifica que o jogador A possui dano atribuído a sí mesmo.
                        Acontece então, que o dano atribuído pelo jogador B em "si mesmo", é dividido pela quantidade de jogadores menos um ((A + B) = 2) - 1 = 1
                        E atribuído ao jogador A.
                        */

                    }
                }

            }

        }
    }

    private String getData(){
        DateTime dateTime = new DateTime();
       return dateTime.toString(DateTimeFormat.forPattern(ControleConstantes.STRING_FORMATO_DATA));

    }

    private String getCoresAdversarias(FragContador2 contadorAtual){

        char corMana;
        String coresAdversarias = "";

        for(FragContador2 contador : listaContadores){
            if(contador.getFragId() != contadorAtual.getFragId()) {
                for (int i = 0; i < contador.getDeck().getCores().length; i++) {
                    corMana = contador.getDeck().getCores()[i];
                    if (!Ecor.corExisteEmString(corMana, coresAdversarias)) {
                        coresAdversarias += corMana;
                    }
                }
            }
        }
        return coresAdversarias;
    }





    public void loadNewContent (){
        tokenTurno = -1;
        idInicioRodada = -1;
        jogadores = 0;
        rodada = 0;
        listaContadores = new ArrayList<>();
        listaContadoresExcluidos = new ArrayList<>();
        if(vidaInicialContadores == 0)
            vidaInicialContadores = databasePreferencias.getSharedPreferences().getInt(DatabasePreferencias.CH_VIDA_INICIAL, ControleConstantes.QTD_VIDA_INICIAL);

        for(int i = 0; i < ControleConstantes.QTD_INICIAL_JOGADORES; i++){
            adicionarContador();
        }

    }

    public void loadPreviousContent(){

        vidaInicialContadores = databasePreferencias.getSharedPreferences().getInt(DatabasePreferencias.CH_VIDA_INICIAL, ControleConstantes.QTD_VIDA_INICIAL);
        jogadores = 0;
        int i = 0;

        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();


        for(FragContador2 auxFrag : listaContadores){

            fragmentTransaction.add(fragContainer.getId(), auxFrag);

            auxFrag.setFragIndex(i++);

            if(auxFrag.isTokenJogadorInicial()){
                idInicioRodada = auxFrag.getFragId();
                rodada = auxFrag.getRodada();
            }

            if(auxFrag.isTokenTurno()) {
                tokenTurno = auxFrag.getFragIndex();

            }

            //Configura o valor mais alto como o total de jogadores apenas para referência ao adicionar novos jogadores, à fim de evitar que TelaContador crie tabelas em conflito.
            if(auxFrag.getFragId() > jogadores)
                jogadores = auxFrag.getFragId();
        }

        fragmentTransaction.commit();
        refreshContadores();
    }


    @Override
    protected void onPause() {
        FragContador2 auxFrag;
        for(int i = 0; i < listaContadores.size(); i++){
            auxFrag = listaContadores.get(i);

            auxFrag.removerFoco();

            if(databaseJogadorHandler.existeContadorSalvo(auxFrag)) {
                databaseJogadorHandler.atualizarContador(auxFrag);
            }
            else {
                databaseJogadorHandler.salvarContador(auxFrag);
                if(tokenTurno > -1){
                    databaseJogadorHandler.salvarContadorIniciante(listaContadores.get(idInicioRodada));
                }
            }
        }

        listaContadores.clear();
        fragContainer.removeAllViews();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();

        listaContadores = databaseJogadorHandler.carregarContadores();
        listaContadoresExcluidos = databaseJogadorHandler.carregarContadoresExcluidos();

        if(listaContadores.size() > 0){
            loadPreviousContent();
        }else{
            loadNewContent();
        }

        System.out.println("(TelaContador) onResume - listacontadores.size() = " + listaContadores.size() + " listaContadoresExcluidos.size() = " + listaContadoresExcluidos.size());;



    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    public void removerContador(FragContador2 fragContador , boolean serializarPartida) {

        fragContador.removerFoco();

        if(serializarPartida){
            if (verificarDecks() && verificarRodadas()) {
                salvarDadosDeck(fragContador, false);          //Deve ser feito antes de remover o jogador. Para que o total de oponentes não seja afetado
            }
        }




        if(listaContadores.size() >= ControleConstantes.QTD_INICIAL_JOGADORES){

            int proximoJogador = listaContadores.size() == fragContador.getFragIndex() + 1 ? 0 : fragContador.getFragIndex() + 1;

            if(tokenTurno == fragContador.getFragIndex()){
                tokenTurno = proximoJogador;
                passarTurno(fragContador);
                listaContadores.get(proximoJogador).receberTurno();
            }

            if(idInicioRodada == fragContador.getFragId()){

                if(fragContador.getFragIndex() + 1 < listaContadores.size())
                    idInicioRodada = listaContadores.get(fragContador.getFragIndex() + 1).getFragId();
                else if (fragContador.getFragIndex() - 1 > - 1)
                    idInicioRodada = listaContadores.get(fragContador.getFragIndex() - 1).getFragId();

                databaseJogadorHandler.salvarContadorIniciante(fragContador);

            }
        }

        synchronized (fragContainer){
            getSupportFragmentManager().beginTransaction()
                    .remove(fragContador)
                    .commit();
            listaContadores.remove(fragContador);
        }

        FragContador2 auxFrag;
        for(int i=0; i < listaContadores.size(); i++){
            auxFrag = listaContadores.get(i);
            auxFrag.setFragIndex(i);
        }



        refreshContadores();


        fragContador.setJogadorExcluido(true);
        listaContadoresExcluidos.add(fragContador);

        if(databaseJogadorHandler.existeContadorSalvo(fragContador))
            databaseJogadorHandler.atualizarContador(fragContador);
        else
            databaseJogadorHandler.salvarContador(fragContador);
    }

    void computarResultadoPartidaEmDecks(@Nullable FragContador2 contadorVencedor){
        if(contadorVencedor != null) {
            for (FragContador2 fragContador2 : listaContadores) {
                computarResultadoPartidaemDeck(fragContador2);
                System.out.println("(FragContador) - computarResultadoPartidaEmDecks() - O resultado computado para o contador " + fragContador2.getDeck().getNome() + " foi: " + fragContador2.getResultadoPartida() + " vida/veneno/energia: " + fragContador2.getQtdVida() + " " + fragContador2.getQtdVeneno() +" " + fragContador2.getQtdEnergia());

            }
            int resultadoPartida = ControleConstantes.EMPATE;
            for(FragContador2 fragContador2 : listaContadores){
                if(fragContador2.getFragId() != contadorVencedor.getFragId()){
                    if(fragContador2.getResultadoPartida() < resultadoPartida){
                        resultadoPartida = fragContador2.getResultadoPartida();
                    }
                }
            }
            contadorVencedor.setResultadoPartida(-1* resultadoPartida);
        }else{
            for(FragContador2 fragContador2 : listaContadores){
                fragContador2.setResultadoPartida(ControleConstantes.EMPATE);
            }
        }
    }

    void computarResultadoPartidaemDeck(FragContador2 fragContador2){
        if (fragContador2.getQtdVeneno() >= ControleConstantes.QTD_VENENO_NECESSARIO_PERDER) {
            fragContador2.setResultadoPartida(ControleConstantes.DERROTA_EV);
        } else if (fragContador2.getQtdVida() <= ControleConstantes.QTD_VIDA_NECESSARIA_PERDER) {
            fragContador2.setResultadoPartida(ControleConstantes.DERROTA_DV);
        } else {
            fragContador2.setResultadoPartida(ControleConstantes.DERROTA_CC);
        }
    }


    void excluirContador(FragContador2 fragContador){

        listaContadoresExcluidos.remove(fragContador);
        databaseJogadorHandler.removerContador(fragContador);

    }


    public String[] listaDecksJogadores() {
        int i = 0;
        String[] listaDecksJogadores = new String[listaContadores.size() + 1]; //Retorna um array com o nome de todos os decks, e mais um espaço, para a opção de EMPATE
        listaDecksJogadores[i] = getString(R.string.Empate);
        i++;
        for (FragContador2 fragContador2: listaContadores) {
            listaDecksJogadores[i] = String.format(getResources().getString(R.string.JogadorDeck), fragContador2.getFragId(), fragContador2.getNomeJogador() , fragContador2.getNomeDeck());
            i++;
        }
        return listaDecksJogadores;
    }


    public void alertNovoJogo(){

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_nova_partida, null);


        final int vidaInicial[] = new int[]{ControleConstantes.QTD_VIDA_INICIAL};

        final TextView txtVidaInicial = (TextView) view.findViewById(R.id.txt_vida_inicial_total);
        ImageView imgAdd = (ImageView) view.findViewById(R.id.img_mais);
        ImageView imgRmv = (ImageView) view.findViewById(R.id.img_menos);

        final Spinner spinnerDeckVencedor = (Spinner) view.findViewById(R.id.spinner_deck_vencedor);
        //feature lista partidas final CheckBox checkCompartilhar = (CheckBox) view.findViewById(R.id.check_compartilhar_dados_partida);
        final CheckBox checkSalvarDecks = (CheckBox) view.findViewById(R.id.check_guardar_dados_deck);
        final CheckBox checkResetarInfoJogadores = (CheckBox) view.findViewById(R.id.check_resetar_infos);
       //feature lista partidas final TextView txtTituloDeckVencedor = (TextView) view.findViewById(R.id.txt_titulo_deck_vencedor);

        ImageView cancelar = (ImageView) view.findViewById(R.id.img_btn_voltar);
        ImageView ok = (ImageView) view.findViewById(R.id.img_btn_ok);

        TableRow trAtalhoModern = (TableRow) view.findViewById(R.id.tr_vida_inicial_modern);
        TableRow trAtalhoGigante = (TableRow) view.findViewById(R.id.tr_vida_inicial_gigante);
        TableRow trAtalhoCommander = (TableRow) view.findViewById(R.id.tr_vida_inicial_commander);



        ((TextView)trAtalhoModern.getChildAt(0)).setText(String.valueOf(ControleConstantes.QTD_VIDA_INICIAL));
        ((TextView)trAtalhoGigante.getChildAt(0)).setText(String.valueOf(ControleConstantes.QTD_VIDA_INICIAL_GIGANTE));
        ((TextView)trAtalhoCommander.getChildAt(0)).setText(String.valueOf(ControleConstantes.QTD_VIDA_INICIAL_COMMANDER));

        builder.setView(view);

        final AlertDialog dialog = builder.create();

        dialog.getWindow().setBackgroundDrawable(getResources().getDrawable(R.color.transparente));

        txtVidaInicial.setText(String.valueOf(vidaInicial[0]));

        if (verificarDecks() && verificarRodadas()) {
            final ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, R.layout.row_spinner_reset_deck, listaDecksJogadores());
            spinnerDeckVencedor.setAdapter(spinnerAdapter);

            //  checkCompartilhar.setVisibility(View.VISIBLE);

           /* checkSalvarDecks.setOnClickListener(new View.OnClickListener() {
                public void onClick(View view) {
                    if (checkSalvarDecks.isChecked()) {
                        txtTituloDeckVencedor.setVisibility(View.VISIBLE);
                        spinnerDeckVencedor.setVisibility(View.VISIBLE);
                        //     checkCompartilhar.setVisibility(View.VISIBLE);

                    } else {
                        txtTituloDeckVencedor.setVisibility(View.GONE);
                        spinnerDeckVencedor.setVisibility(View.GONE);
                        //   checkCompartilhar.setVisibility(View.GONE);
                    }
                }
            });
                */
        }else{
            checkSalvarDecks.setChecked(false);
            checkSalvarDecks.setVisibility(View.GONE);
            spinnerDeckVencedor.setVisibility(View.GONE);
           // txtTituloDeckVencedor.setVisibility(View.GONE);
        }

        imgAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                txtVidaInicial.setText(String.valueOf(++vidaInicial[0]));
            }
        });

        imgRmv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                txtVidaInicial.setText(String.valueOf(--vidaInicial[0]));
            }
        });

        trAtalhoModern.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vidaInicial[0] = ControleConstantes.QTD_VIDA_INICIAL;
                txtVidaInicial.setText(String.valueOf(vidaInicial[0]));
                Animation animation  = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.ic_fatdown);
                txtVidaInicial.startAnimation(animation);
            }
        });

        trAtalhoGigante.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vidaInicial[0] = ControleConstantes.QTD_VIDA_INICIAL_GIGANTE;
                txtVidaInicial.setText(String.valueOf(vidaInicial[0]));
                Animation animation  = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.ic_fatdown);
                txtVidaInicial.startAnimation(animation);
            }
        });

        trAtalhoCommander.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vidaInicial[0] = ControleConstantes.QTD_VIDA_INICIAL_COMMANDER;
                txtVidaInicial.setText(String.valueOf(vidaInicial[0]));
                Animation animation  = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.ic_fatdown);
                txtVidaInicial.startAnimation(animation);
            }
        });

        cancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });


        ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vidaInicialContadores = vidaInicial[0];
                String contadorVencedor;
                FragContador2 fragContadorVencedor = null;

                SharedPreferences.Editor editor = databasePreferencias.getSharedPreferences().edit();
                editor.putInt(DatabasePreferencias.CH_VIDA_INICIAL, vidaInicialContadores);
                editor.apply();

                if(checkSalvarDecks.isChecked()){
                    contadorVencedor = (String) spinnerDeckVencedor.getSelectedItem();
                    for(FragContador2 fragContador2 : listaContadores){
                        if(contadorVencedor.equals(String.format(getResources().getString(R.string.JogadorDeck), fragContador2.getFragId(), fragContador2.getNomeJogador() , fragContador2.getNomeDeck()))) {
                            fragContadorVencedor = fragContador2;
                            break;
                        }
                    }
                    computarResultadoPartidaEmDecks(fragContadorVencedor);
                }

                resetarPartida(checkSalvarDecks.isChecked());
                dialog.dismiss();
            }
        });

        dialog.show();
    }


    private void alertRolarDados(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_dados, null);
        builder.setView(view);
        final AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(getResources().getDrawable(R.color.transparente));


        final VerticalViewPager vVPDados = (VerticalViewPager) view.findViewById(R.id.vpager_dados);
        AdapterDados adapterDados = new AdapterDados(getApplicationContext());

        ImageView imgBtnMais = (ImageView) view.findViewById(R.id.img_mais);
        ImageView imgBtnMenos = (ImageView) view.findViewById(R.id.img_menos);
        final TextView txtDadoRolado = (TextView) view.findViewById(R.id.txt_dado_rolado);

        ImageView cancelar = (ImageView) view.findViewById(R.id.img_btn_voltar);
        ImageView ok = (ImageView) view.findViewById(R.id.img_btn_ok);


        imgBtnMais.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(vVPDados.getCurrentItem() > 0){
                    vVPDados.setCurrentItem(vVPDados.getCurrentItem() - 1, true);
                }
            }
        });

        imgBtnMenos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(vVPDados.getCurrentItem() < vVPDados.getAdapter().getCount()){
                    vVPDados.setCurrentItem(vVPDados.getCurrentItem() + 1, true);
                }
            }
        });

        cancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                txtDadoRolado.setText(String.valueOf(((int) (Math.random() * Edados.values()[vVPDados.getCurrentItem()].getQtdLados())) + 1));
            }
        });

        vVPDados.setAdapter(adapterDados);



        dialog.show();

    }


    @Override
    public void passarTurno(FragContador2 auxFrag) {


        if(rodada == 0){
            idInicioRodada = auxFrag.getFragId();
            auxFrag.setTokenJogadorInicial(true);

            tokenTurno = auxFrag.getFragIndex();
            auxFrag.receberTurno();

            auxFrag.setRodada(++rodada);


            //cronoPartida.setBase(SystemClock.elapsedRealtime());
            //cronoPartida.start();

        }else if(auxFrag.isTokenTurno()){                                           //O turno está comigo
            auxFrag.passarTurno();

            int proximoJogador = (listaContadores.size() == auxFrag.getFragIndex() + 1? 0 : auxFrag.getFragIndex() + 1);
            tokenTurno = proximoJogador;
            listaContadores.get(proximoJogador).receberTurno();

            if(listaContadores.get(proximoJogador).getFragId() == idInicioRodada){  //Se o próximo jogador for o que iniciou a rodada
                listaContadores.get(proximoJogador).setRodada(++rodada);                            //A rodada dele é acrescida de um
            }
            auxFrag.setRodada(rodada);                                              //Configure a rodada no fragmento passando o turno. Este trecho deve ficar aqui pois, deve ser primeiro feita a verificação se esta é uma nova rodada.
        }

        System.out.println("(TelaContador) - passarTurno - A rodada registrada neste fragmento é: " + rodada);

        refreshContadores();


/*
        if(rodada ==0){       //Se o tokenTurno for -1, então ele nunca foi alterado, e logo não está sendo contado.
            idInicioRodada = auxFrag.getFragId();    //Guarda o id do contador que acionou este evento, e iniciou o jogo.
            tokenTurno = auxFrag.getFragId();
            auxFrag.setTokenJogadorInicial(true);
            auxFrag.receberTurno();
            txtQtdTurnos.setText(String.valueOf(++rodada));             //A rodada é zero, e é incrementada, pois o jogo começa na primeira rodada.
            cronoPartida.setBase(SystemClock.elapsedRealtime());
            cronoPartida.start();

        }else if (auxFrag.isTokenTurno()){ //Então se o contador que acionou este evento for o mesmo que está com o turno, então ele está passando o turno.
            //tokenTurno = tokenTurno >= listaContadores.size() - 1 ? 0 : tokenTurno + 1;  //Se este contador for o último da lista, então retorne o turno para o primeiro.
            //tokenTurno = listaContadores.size() == auxFrag.getFragIndex() + 1 ? listaContadores.get(0).getFragId() : listaContadores.get(auxFrag.getFragIndex() + 1).getFragId();

            int tokenTurnoIndex = listaContadores.size() == auxFrag.getFragIndex() + 1? 0 : auxFrag.getFragIndex() + 1;
            tokenTurno = listaContadores.get(tokenTurnoIndex).getFragId();

            auxFrag.passarTurno();
            listaContadores.get(tokenTurnoIndex).receberTurno();

            if(tokenTurno == idInicioRodada) { //Se o contador que recebeu o turno foi o mesmo que iniciou o jogo, então mais uma rodada foi completa. Incremente o número de rodadas.
                txtQtdTurnos.setText(String.valueOf(++rodada));
            }
        }
        */
    }

    @Override
    public void scrollParentTo(int y) {
        if(orientacaoAtualTela == ORIENTATION_LANDSCAPE){
            hScrollContadores.smoothScrollTo(y, 0);
        }else{
            scrollContadores.smoothScrollTo(0 , y);
        }
    }

    @Override
    public void setInfoJogadoresEmFrag(int fragId, String nomeJogador, Deck deck) {

        for(FragContador2 fragContador2: listaContadores){
            if(fragContador2.getFragId() == fragId){
                fragContador2.setDeck(deck);
                fragContador2.setNomeJogador(nomeJogador);
                fragContador2.setNomeDeck(deck.toString(getApplicationContext()));
                fragContador2.setInfoDeckSerial(fragContador2.getInfoDeckSerial());
                fragContador2.refreshInfoJogadores();
                break;
            }
        }

    }

    @Override
    public int getRodada() {
        return this.rodada;
    }

    @Override
    public int getVidaInicial() {
        return vidaInicialContadores;
    }

    @Override
    public int getQtdContadores() {
        return listaContadores.size();
    }

    @Override
    public int getActyId() {
        return ControleConstantes.ACT_ID_CONTADORES;
    }

    @Override
    public int getIdContadorTokenTurno(int indexContador) {
        return listaContadores.get(indexContador).getFragId();
    }

    @Override
    public int getIndexContadorTokenTurno() {
        return tokenTurno;
    }

    @Override
    public View getFragmentContainer() {
        return fragContainer;
    }

    @Override
    public DatabaseDeckHandler requisitarDatabaseDeck() {
        return databaseDeckHandler;
    }

    @Override
    public DatabaseJogadorHandler requisitarDatabaseJogador() {
        return databaseJogadorHandler;
    }

    public void refreshContadores(){
        txtQtdJogadores.setText(String.valueOf(listaContadores.size()));
        txtQtdTurnos.setText(String.valueOf(rodada));
    }

    public int getJogadores() {
        return jogadores;
    }
}
