package com.renanrossi.mtgcounter;


import android.content.Intent;
import android.support.v4.app.FragmentActivity;


public class TelaContadores extends FragmentActivity {
/*
    private int numJogadores = 0;
    private ArrayList<FragContador> listaJogadores = new ArrayList<FragContador>();
    private boolean primeiroTurno = true;
    private DatabaseDeckHandler dataBaseDeck;
    private static int rodada = 1;
    private int IdJogadorFinalRodada;

    private boolean partidaEmpatada = false;
    boolean compartilharPartida;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contadores);

        //Apenas esta linha de código impede que a tela "durma".
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        //E esta faz com que a barra de ícones seja oculta
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);

        dataBaseDeck = new DatabaseDeckHandler(getApplication(), null, null, ControleConstantes.V_DB_DECKS);
    }

    @Override
    public void onBackPressed() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    public void setRodada(int turno) {
        if (turno > rodada)
            rodada = turno;
    }

    public int getRodada() {
        return rodada;
    }

    public boolean getPrimeroTurno() {
        return primeiroTurno;
    }

    public void setPrimeiroTurno(boolean primeiroTurno) {

        this.primeiroTurno = primeiroTurno;
        rodada = 1;                                                         //O jogo é sempre iniciado pela primeira rodada.

        for (FragContador t : listaJogadores) {
            t.broadcastPrimeiroTurno();
        }

    }

    public void setTokenJogadorFinalRodada(FragContador jogadorFinalRodada){

        IdJogadorFinalRodada = listaJogadores.indexOf(jogadorFinalRodada);
        jogadorFinalRodada.getContador().setIdJogador(IdJogadorFinalRodada);
        jogadorFinalRodada.getContador().setTokenPrimeiroJogadorDaPartida(true);

    }


    public void passarTurnoPróximoJogador(FragContador jogadorAtual) {

        FragContador proximoJogador;

        if (numJogadores == listaJogadores.indexOf(jogadorAtual) + 1) { //Se a quantidade de jogadores for igual à posição do jogador que chamou o próximo jogador, então este é o último jogador.
            listaJogadores.get(0).receberTurno(1);                      //Logo, passe o rodada para o primeiro jogador.
            proximoJogador = listaJogadores.get(0);

        } else {                                                        // senão, este é o próximo jogador, por isso, passe o rodada ao próximo jogador.
            listaJogadores.get(listaJogadores.indexOf(jogadorAtual) + 1).receberTurno(1);
            proximoJogador = listaJogadores.get(listaJogadores.indexOf(jogadorAtual) + 1);

        }

        passarRodada(proximoJogador);

        Toast.makeText(getApplication(), "Turno passado com sucesso do Jogador " + listaJogadores.indexOf(jogadorAtual) + " para o Jogador " + (listaJogadores.indexOf(jogadorAtual) + 1), Toast.LENGTH_SHORT).show();

    }

    private void passarRodada(FragContador proximoJogador){

        if(proximoJogador.getContador().getTokenPrimeiroJogadorDaPartida()) {
            setRodada(proximoJogador.getContador().getTurno());       //Chame a função para setar a rodada global, caso o este jogador tenha disparado o primeiro rodada.
            Toast.makeText(getApplication(), "Rodada número " + rodada, Toast.LENGTH_SHORT).show();
        }
    }


    public int addJogador(FragContador jogador) {
        if (!listaJogadores.contains(jogador)) {
            numJogadores++;
            listaJogadores.add(jogador);
        }
        return listaJogadores.indexOf(jogador) + 1;
    }

    public FragContador getTelaContadorId(int id){
        return listaJogadores.get(id);
    }


    //Método que chama um alerta personalizado para resetar o jogo e guardar informações da partida. #####################################
    public void alertResetarPartida() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_resetar_partida, null);

        final TextView textoDeckVencedor;
        final Spinner spinnerDeckVencedor;
        final CheckBox checkSalvarDecks, checkCompartilhar, checkApagarJogadores, checkApagarDecks;
        Button cancelar, ok;


        cancelar = (Button) view.findViewById(R.id.btn_cancelar);
        ok = (Button) view.findViewById(R.id.btn_ok);
        textoDeckVencedor = (TextView) view.findViewById(R.id.texto_deck_vencedor);
        spinnerDeckVencedor = (Spinner) view.findViewById(R.id.spinner_deck_vencedor);
        checkCompartilhar = (CheckBox) view.findViewById(R.id.check_compartilhar_dados_partida);
        checkSalvarDecks = (CheckBox) view.findViewById(R.id.check_guardar_dados_deck);
        checkApagarJogadores = (CheckBox) view.findViewById(R.id.check_resetar_nomes);
        checkApagarDecks = (CheckBox) view.findViewById(R.id.check_resetar_decks);


        builder.setView(view);
        final AlertDialog auxDialog = builder.create();


        if (checarPartidaRanqueada()) {
            final ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, R.layout.row_spinner_reset_deck, listaDecksJogadores());
            spinnerDeckVencedor.setAdapter(spinnerAdapter);

            checkCompartilhar.setVisibility(View.VISIBLE);

            checkSalvarDecks.setOnClickListener(new View.OnClickListener() {
                public void onClick(View view) {
                    if (checkSalvarDecks.isChecked()) {
                        textoDeckVencedor.setVisibility(View.VISIBLE);
                        spinnerDeckVencedor.setVisibility(View.VISIBLE);
                        checkCompartilhar.setVisibility(View.VISIBLE);

                    } else {
                        textoDeckVencedor.setVisibility(View.GONE);
                        spinnerDeckVencedor.setVisibility(View.GONE);
                        checkCompartilhar.setVisibility(View.GONE);
                    }
                }
            });
        } else {
            checkCompartilhar.setChecked(false);
            checkCompartilhar.setVisibility(View.GONE);

            checkSalvarDecks.setChecked(false);
            checkSalvarDecks.setVisibility(View.GONE);

            textoDeckVencedor.setVisibility(View.GONE);
            spinnerDeckVencedor.setVisibility(View.GONE);
        }

        checkCompartilhar.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                compartilharPartida = checkCompartilhar.isChecked();

            }
        });

        cancelar.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                auxDialog.dismiss();
            }
        });



       spinnerDeckVencedor.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
           @Override
           public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
               Toast.makeText(getApplication(), "A Spinner foi tocada", Toast.LENGTH_SHORT).show();
           }

           @Override
           public void onNothingSelected(AdapterView<?> parent) {

           }
       });

        ok.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                if (checkSalvarDecks.isChecked()) {
                    if (spinnerDeckVencedor.getSelectedItem().toString().equals(getString(R.string.Empate))) { //Se for EMPATE
                            partidaEmpatada = true;
                            setResultadoDaPartidaEmDecks(null, true); //Todos os decks estão empatados, chame este método sem um vencedor.
                            deployDeckInfosEmDATABASE(); //Envie as informações aos respectivos decks.

                    }
                    else {
                        setResultadoDaPartidaEmDecks(spinnerDeckVencedor.getSelectedItem().toString(), false); //Há um vencedor e um derrotado, chame este método com o nome do vencedor
                        deployDeckInfosEmDATABASE(); //Envie as informações aos respectivos decks.
                    }

                }

                    resetarPartida(checkApagarJogadores.isChecked(), checkApagarDecks.isChecked());
                    partidaEmpatada = false;

                    auxDialog.dismiss();

            }
        });

        auxDialog.show();
    }

    public void resetarPartida(boolean resetarNomeJogador, boolean resetarDeckJogador) {

        primeiroTurno = true;

        for (FragContador t : listaJogadores)
            t.resetarContadores(resetarNomeJogador, resetarDeckJogador);
    }

    public boolean checarPartidaRanqueada() {

        String formatoAnterior = listaJogadores.get(0).getDeck().getFormato();

        for (FragContador t : listaJogadores) {

            if (       t.getContador().getTurno() == 0                      //A partida é considerada ranqueada quando os turnos são diferentes de zero,
                    || t.getContador().getNomeDeck() == null                //os jogadores possuírem deck.
                    || !(t.getDeck().getFormato().equals(formatoAnterior))  //os formatos condizerem entre si.
                    || listaJogadores.size() != 2) {                        //e o número de jogadores for igual a 2.
                return false;
            }
            formatoAnterior = t.getDeck().getFormato();

        }

        return true;
    }




    public String[] listaDecksJogadores() {

        String[] listaDecksJogadores = new String[numJogadores + 1]; //Retorna um array com o nome de todos os decks, e mais um espaço, para a opção de EMPATE
        int i = 0;
        listaDecksJogadores[i] = getString(R.string.Empate);

        for (FragContador t : listaJogadores) {
            i++;
            listaDecksJogadores[i] = t.getContador().getNomeDeck();
        }

        return listaDecksJogadores;
    }


    public void setResultadoDaPartidaEmDecks(String nomeDeckVencedor, boolean partidaEmpatada) {

        for (FragContador t : listaJogadores) {
            if (partidaEmpatada)
                t.getDeck().setResultadoPartida(0);
            else if (nomeDeckVencedor.equals(t.getContador().getNomeDeck()))
                t.getDeck().setResultadoPartida(1);
            else
                t.getDeck().setResultadoPartida(2);
        }


    }


    public void deployDeckInfosEmDATABASE() {

        Deck deck;
        Deck deckVencedor = new Deck();
        Contador contador;

        int vitTipoDV = 0;
        int vitTipoEV = 0;

        for (FragContador t : listaJogadores) {

            deck = t.getDeck();
            contador = t.getContador();

            deck.setPartidasJogadas(1);
            deck.setPartidaRegistradaPor(1); // 1 - PARTIDA HOSPEDADA NO DISPOSITIVO
            deck.setMediaTurnos(getRodada());
            deck.setMediaTempoTurno((contador.getTempo() / 1000) / contador.getTurno());

            Calendar calendar = Calendar.getInstance();
            SimpleDateFormat formatoData = new SimpleDateFormat("yyyyMMddHHmm");

            deck.setDataHoraPartida(formatoData.format(calendar.getTime()));
            deck.setIdPartida(Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID));

            setRegistrosEmDECKS(t.getListaRegistros(), deck);

            switch (deck.getResultadoPartida()) {
                case 1: // Este deck é o vencedor da partida
                    deckVencedor = deck;
                    deckVencedor.setPartidasGanhas(1);
                    deckVencedor.setMediaTurnoVitoria(getRodada());
                    break;

                case 2: //Este deck é o derrotado da partida
                    deck.setMediaTurnoDerrota(getRodada());

                    if (contador.getVida() <= 0) {
                        vitTipoDV++;
                        deck.setResultadoPartida(-1);
                    } else if (contador.getVeneno() >= 10) {
                        vitTipoEV++;
                        deck.setResultadoPartida(-3);
                    } else {
                        deck.setResultadoPartida(-2);
                    }

                    dataBaseDeck.atualizarInformaçõesDeck(deck);
                    break;

                case 0: //Este deck empatou
                    deck.setPartidasEmpatadas(1);
                    dataBaseDeck.atualizarInformaçõesDeck(deck);
            }

        }


        if (!partidaEmpatada) {   //Setar informações coletadas da vitória no deck vencedor, se a partida não estiver empatada
            if (vitTipoDV > 0) {
                deckVencedor.setVitoriasTipoLifeLoss(1);
                deckVencedor.setResultadoPartida(1); // (-3 -2 -1 0 1 2 3 :: R>0 = este deck é o vencedor;  R<0 = este deck é o perdedor)
            } else if (vitTipoEV > 0) {
                deckVencedor.setVitoriasTipoPoisonCounter(1);
                deckVencedor.setResultadoPartida(3); // (-3 -2 -1 0 1 2 3 :: R>0 = este deck é o vencedor;  R<0 = este deck é o perdedor)
            } else {
                deckVencedor.setVitoriasTipoComboConcede(1);
                deckVencedor.setResultadoPartida(2); // (-3 -2 -1 0 1 2 3 :: R>0 = este deck é o vencedor;  R<0 = este deck é o perdedor)
            }

            dataBaseDeck.atualizarInformaçõesDeck(deckVencedor);
        }

        deployRegistrosEmDATABASE(listaJogadores);

    }


    public void setRegistrosEmDECKS(ArrayList<Registro> registros, Deck deck) { //CONVERTE e organiza os registros em turnos


        float[] vidaGanha = new float[rodada];
        float[] venenoAdquirido = new float[rodada];
        float[] vidaPerdida = new float[rodada];

        for (Registro r : registros) {
            if (r.getDanoSofrido() > 0 && !r.getDanoÉVeneno())
                vidaGanha[r.getRodada() - 1] += r.getDanoSofrido();
            else if (r.getDanoSofrido() < 0)
                vidaPerdida[r.getRodada() - 1] += r.getDanoSofrido();
            else
                venenoAdquirido[r.getRodada() - 1] += r.getVenenoSofrido();
        }

        deck.setVidaPerdida(vidaPerdida);
        deck.setVidaGanha(vidaGanha);
        deck.setVenenoSofrido(venenoAdquirido);
    }


    public void deployRegistrosEmDATABASE(ArrayList<FragContador> contadores) {

        Deck[] arrayDecks = new Deck[2];
        int i = 0;
        for (FragContador t : contadores) {
            arrayDecks[i] = t.getDeck();
            i++;
        }

        arrayDecks[0].setDanoAtribuído(arrayDecks[1].getVidaPerdida());
        arrayDecks[1].setDanoAtribuído(arrayDecks[0].getVidaPerdida());
        arrayDecks[0].setVenenoAtribuído(arrayDecks[1].getVenenoSofrido());
        arrayDecks[1].setVenenoAtribuído(arrayDecks[0].getVenenoSofrido());
        arrayDecks[0].setNomeAdversario(arrayDecks[1].getNome());
        arrayDecks[1].setNomeAdversario(arrayDecks[0].getNome());
        arrayDecks[0].setFormatoAdversario(arrayDecks[1].getFormato());
        arrayDecks[1].setFormatoAdversario(arrayDecks[0].getFormato());

        dataBaseDeck.atualizarInformaçõesDanoDeck(arrayDecks[0]);
        dataBaseDeck.atualizarInformaçõesDanoDeck(arrayDecks[1]);

        if (compartilharPartida) {
            compartilharDadosPartida(arrayDecks);
        }


    }

    /*
    public boolean hasDeckInGame(String nomeFormato){
        for(FragContador t: listaContadores){
            if(t.getDeck() != null && t.getDeck().getNomeFormato().equals(nomeFormato))
                return true;
        }

        return false;
    }

*/
    //Compartilhar informações da partida através de um QRCODE em uma nova intent

    void compartilharDadosPartida(Deck[] arrayDecks) {

        String[] arraySerialDecks = new String[2];

        for (int i = 0; i < arrayDecks.length; i++) {
            arraySerialDecks[i] = arrayDecks[i].getSerialRegistrosPartida();
        }

        Intent intent = new Intent(getApplication(), TelaQRC.class);
        intent.putExtra("SERIALDECKS", arraySerialDecks);
        startActivity(intent);
    }

}
