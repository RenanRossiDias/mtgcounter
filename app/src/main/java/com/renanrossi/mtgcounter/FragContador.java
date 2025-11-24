package com.renanrossi.mtgcounter;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.drawable.TransitionDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.SystemClock;
import android.support.v4.app.Fragment;
import android.text.Spanned;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class FragContador extends Fragment {

/*
###################################### FERRAMENTAS PARA USO NO CÓDIGO ################################################

    Toast.makeText(getContext(), "Texto a ser exibido", Toast.LENGTH_SHORT).show(); //Toast para uso geral



    //Declaração de databases a serem utilizadas
    private DatabaseDeckHandler dataBaseDeck;
    private DatabaseJogadorHandler dataBaseJogador;


    //Declaração de objetos pertencentes e necessários ao jogador;
    private int idJogador;
    private Contador contador;
    private Registro registro;
    private ArrayList<Registro> listaRegistros = new ArrayList<>();
    private Deck deck;

    //Declaração de suprimentos para o contador;
    private boolean registroAtivo = false; //para uso na manipulação de quando o registro acaba e outro inicia-se
    private boolean danoÉVeneno = false; //para uso na manipulação de dano do tipo veneno
    private CountDownTimer cronômetro, cronômetroVeneno; //cronômetro para desligar os registros de cada um dos dois tipos
    private int totalAlterado = 0; //Total alterado no rodada, para uso no registro;
    private final int tempoParaPressionar = 3000; //<<<<<<<<<<<<<<<<<<<< TEMPO CONSTANTE PARA PRESSIONAR ATÉ QUE O TIMER DESLIGUE SOZINHO
    private final int tempoTransiçãoDaAnimação = 400; //<<<<<<<<<<<<<<<<<< TEMPO CONSTANTE DA ANIMAÇÃO DE TRANSIÇÃO DOS BACKGROUNDS


    //Declaração de Botões e Visualizações de informações
    private ListView lv;
    private Button adicionarVida1, adicionarVida5, reduzirVida1, reduzirVida5;
    private LinearLayout bgVeneno, bgVida;
    private TextView contVidaTela, contVenenoTela, nomeJogadorTela, nomeDeckTela, contTurnoTela, textoTurno;
    private LinearLayout cabeçalho, passarTurno;
    private ImageButton resetar, config;
    private Chronometer cronoTurno;


    //On create do fragmento
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.frag_contador, container, false);

        //Atribuir os botões e layouts a elementos da activity
        adicionarVida1 = (Button) view.findViewById(R.id.vida_add1);
        adicionarVida5 = (Button) view.findViewById(R.id.vida_add5);
        reduzirVida1 = (Button) view.findViewById(R.id.vida_dim1);
        reduzirVida5 = (Button) view.findViewById(R.id.vida_dim5);

        contVidaTela = (TextView) view.findViewById(R.id.vida);
        contVenenoTela = (TextView) view.findViewById(R.id.veneno);
        bgVida = (LinearLayout) view.findViewById(R.id.container_vida);
        bgVeneno = (LinearLayout) view.findViewById(R.id.container_veneno);
        nomeJogadorTela = (TextView) view.findViewById(R.id.nome_jogador);
        nomeDeckTela = (TextView) view.findViewById(R.id.nome_deck);
        contTurnoTela = (TextView) view.findViewById(R.id.rodada);
        textoTurno = (TextView) view.findViewById(R.id.texto_turno);

        resetar = (ImageButton) view.findViewById(R.id.resetar_btn);
        config = (ImageButton) view.findViewById(R.id.config_btn);

        cabeçalho = (LinearLayout) view.findViewById(R.id.cabeçalhoJogador);
        cronoTurno = (Chronometer) view.findViewById(R.id.tempoTurno);
        passarTurno = (LinearLayout) view.findViewById(R.id.btn_passar_turno);


        lv = (ListView) view.findViewById(R.id.lista_historico);

        //Setar OnClickListener de botões e visualizações de informações
        cabeçalho.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                alertMudarInformaçõesJogador();
            }
        });

        bgVeneno.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                definirDanoTipoVeneno();
            }
        });

        passarTurno.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                passarTurno();
            }
        });

        adicionarVida1.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                manipularContador(1);
            }
        });

        adicionarVida5.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                manipularContador(5);
            }
        });

        reduzirVida1.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                manipularContador(-1);
            }
        });

        reduzirVida5.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                manipularContador(-5);
            }
        });

        resetar.setOnClickListener(new View.OnClickListener() { //OnClick do botão de resetar a partida.
            public void onClick(View view) {
                ((TelaContadores) getActivity()).alertResetarPartida();
            }
        });

        config.setOnClickListener(new View.OnClickListener() { // OnClick do botão de configurações do jogador na partida.
            public void onClick(View view) {
                configPopUpMenu(view);
            }
        });

        return view;
    }


    @Override
    public void onResume() {
        super.onResume();

        dataBaseDeck = new DatabaseDeckHandler(getActivity(), null, null, ControleConstantes.V_DB_DECKS);
        dataBaseJogador = new DatabaseJogadorHandler(getActivity(), null, null, ControleConstantes.V_DB_JOGADORES); // Referenciar tabelas de informação de jogadores

        idJogador = ((TelaContadores) getActivity()).addJogador(this); //adicionar a instância deste jogador à arraylist de jogadores da classe mãe TELACONTADORES e receber o id deste jogador.
        dataBaseJogador.addTabelasJogador(idJogador); //Verificar se existem tabelas de informação e de dano dos jogadores, e caso não exista, criá-las.

        lv.setTag("lista_" + idJogador);
        lv = (ListView) getView().findViewWithTag("lista_" + idJogador);
        System.out.println(lv.getTag());


        if (dataBaseJogador.encontrarIdJogador(idJogador)) { //Checar se este jogador existe na tabela de informações de jogadores
            contador = dataBaseJogador.restaurarContador(idJogador); //Se ele existe, então restaure o contador salvo previamente deste jogador
            listaRegistros = dataBaseJogador.restaurarRegistros(String.valueOf(idJogador)); //E restaure as informações de registros salvas para este jogador
            atualizarListView();
        } else {                                                // Caso contrário,
            contador = new Contador(getContext(), idJogador); //Crie um novo contador para este jogador
            dataBaseJogador.addInfo(idJogador, contador);
        }

        //Setar os valores do contador graficamente na tela.
        nomeJogadorTela.setText(contador.getNome());

        if (contador.getNomeDeck() == null || dataBaseDeck.encontrarDeck(contador.getNomeDeck()) == null) { //Se não houver um nome de deck armazenado no contador OU se o nome de deck armazenado no contador não existir mais, então crie um novo deck.
            nomeDeckTela.setText(getString(R.string.Deck));
            contador.setNomeDeck(null);
            deck = new Deck();
        } else // Se não, procure na database de Decks o deck contido no contador e resgate suas informações.
        {
            nomeDeckTela.setText(contador.getNomeDeck());
            deck = dataBaseDeck.encontrarDeck(contador.getNomeDeck());
        }


        contVidaTela.setText(String.valueOf(contador.getVida()));
        contTurnoTela.setText(String.valueOf(contador.getTurno()));
        contVenenoTela.setText(String.valueOf(contador.getVeneno()));


        if (contador.getTokenTurno()) {
            ((TelaContadores) getActivity()).setPrimeiroTurno(false);
            receberTurno(0); // Receber o rodada, sem adicionar nenhum rodada à contagem
        }

        cronoTurno.setBase(SystemClock.elapsedRealtime() - contador.getTempo());
        setTextoTurno();

        ((TelaContadores) getActivity()).setRodada(contador.getTurno()); //Após todos os contadores serem devidamente inicializados, setar o número da rodada na classe mãe TELACONTADORES
    }

    @Override
    public void onPause() {
        super.onPause();
        if (contador.getTokenTurno())
            contador.setTempo(SystemClock.elapsedRealtime() - cronoTurno.getBase()); //TESTE DE TEMPO, QUALQUER BUG, RETIRE ESTA LINHA!!!!!!!!!!!!!!!!!

        dataBaseJogador.editInfo(idJogador, contador); //Adicionar informações do contador à tabela de jogadores


        if (cronômetro != null) {
            cancelarTimerRegistro();
            resetarRegistro();
        }
        if (cronômetroVeneno != null) {
            cancelarTimerVeneno();
            definirDanoTipoVeneno();
        }

    }


    //Métodos que manipulam as informações do contador e de vida ############################################################################################################
    public void manipularContador(int valorAlterado) {
        totalAlterado += valorAlterado;
        manipularRegistroListView();
        if (danoÉVeneno) {
            cancelarTimerVeneno();
            contador.setVeneno(valorAlterado); //setar quantidade de veneno, repassando apenas a quantidade alterada (processamento feito na classe contador)
            registro.setVeneno(totalAlterado, contador.getVeneno());
            contVenenoTela.setText(String.valueOf(contador.getVeneno()));
            finalizarVenenoApós(tempoParaPressionar);
        } else {
            cancelarTimerRegistro();
            contador.setVida(valorAlterado);
            contVidaTela.setText(String.valueOf(contador.getVida()));

            registro.setVida(totalAlterado, contador.getVida());
            finalizarRegistroApós(tempoParaPressionar);
        }
        atualizarListView();
    }

    public void manipularRegistroListView() {
        if (!registroAtivo) {   //Se não há registro, crie um novo.
            adicionarNovoRegistro();
        } else { // Se não, apenas olhe. Não curta nem compartilhe. OLHE!

        }
    }

    public void adicionarNovoRegistro() {
        registro = new Registro();
        registro.setRodada(((TelaContadores) getActivity()).getRodada());
        listaRegistros.add(registro);
        registroAtivo = true;
    }

    public void atualizarListView() {
        lv.setAdapter(new HistoryAdapterDano(getContext(), listaRegistros)); //Atualizar informações da listView com a lista de registros.
    }

    public void definirDanoTipoVeneno() { //Ação desencadeada mecanicamente, quando o usuário "clica" no botão de veneno, indicando que o dano é do tipo VENENO
        cancelarTimerVeneno();
        cancelarTimerRegistro();

        if (listaRegistros.size() > 0) {
            resetarRegistro();
        }
        if (danoÉVeneno) {
            danoÉVeneno = false;
            animacaoRemoverVeneno();
        } else {
            registroAtivo = false;
            finalizarVenenoApós(tempoParaPressionar); //inicia a contagem para desligar o marcador de veneno automaticamente após tempo de inatividade
            danoÉVeneno = true;
            animacaoDefinirVeneno();
        }

    }

    public void resetarContadores(boolean resetarNomeJogador, boolean resetarDeckJogador) { //Método chamado pela classe mãe TELAJOGADORES, que chama um a um, este método de TODOS os contadores sob sua supervisão.

        Contador aux = new Contador(getActivity(), idJogador); //Novo Contador, preparado no decorrer do método para ser então, o novo contador principal.

        dataBaseJogador.deletarTodosOsRegistros(String.valueOf(idJogador)); //Deletar todos os registros salvos para este jogador.
        listaRegistros = new ArrayList<>(); //Novo arraylist de registros vazio.
        atualizarListView(); //Atualizar a lista que exibe registros.

        if (!resetarNomeJogador) //Manter o nome do jogador atual na nova partida;
            aux.setNome(contador.getNome());

        if (!resetarDeckJogador) //Manter o nome do deck do jogador atual na nova partida;
            aux.setNomeDeck(contador.getNomeDeck());

        contador = aux; // O contador agora recebe o conteúdo do auxiliar, preparado no decorrer deste método;

        //Setar os valores do contador graficamente na tela.
        nomeJogadorTela.setText(contador.getNome());

        if (contador.getNomeDeck() == null) { //Se não houver um nome de deck armazenado no contador, então crie um novo deck
            nomeDeckTela.setText(getString(R.string.Deck));
            deck = new Deck();
        } else // Se não, procure na database de Decks o deck contido no contador e resgate suas informações.
        {
            nomeDeckTela.setText(contador.getNomeDeck());
            deck = dataBaseDeck.encontrarDeck(contador.getNomeDeck());
        }


        cronoTurno.setBase(SystemClock.elapsedRealtime() - contador.getTempo());
        cronoTurno.stop();
        contVidaTela.setText(String.valueOf(contador.getVida()));
        contTurnoTela.setText(String.valueOf(contador.getTurno()));
        contVenenoTela.setText(String.valueOf(contador.getVeneno()));
        setTextoTurno();
    }

    public void configPopUpMenu(View v) {
        PopupMenu config = new PopupMenu(getContext(), v);
        MenuInflater inflater = config.getMenuInflater();
        inflater.inflate(R.menu.popup_contador_opcoes, config.getMenu());

        registerForContextMenu(v);// TRABALHAR NESSA FUNÇÃO!!!!

        config.show();
    }


    //Métodos de manipulação dos turnos dos jogadores ############################################################################################################

    public void broadcastPrimeiroTurno() { // Método invocado pela activity "mãe" TELACONTADORES, que faz um "broadcast" em TODOS OS FRAGMENTOS FILHOS neste método, setando todos ao mesmo tempo para que a mensagem "Aguarde" seja exibida no lugar da mensagem de início de jogo no botão de rodada.
        //Animação do botão (Esmaecer)
        textoTurno.setText(R.string.AguardePróximoTurno);
        textoTurno.setTextColor(getResources().getColor(R.color.cinzaClaro));
        cronoTurno.setTextColor(getResources().getColor(R.color.cinzaClaro));
    }


    public void passarTurno() {

        if (contador.getTokenTurno()) { // Passar o rodada se o token rodada estiver comigo, chamando a tela TELACONTADORES para gerenciar a troca de turnos
            ((TelaContadores) getActivity()).passarTurnoPróximoJogador(this);
            contador.setTokenTurno(false);

            //Set do cronômetro de tempo do rodada, no botão. (PAUSAR TEMPO)
            cronoTurno.stop();
            contador.setTempo(SystemClock.elapsedRealtime() - cronoTurno.getBase());

            //Animação do botão (Encolher)
            passarTurno.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.btn_down_sling));
            //Animação do botão (Esmaecer)
            textoTurno.setText(R.string.AguardePróximoTurno);
            textoTurno.setTextColor(getResources().getColor(R.color.cinzaClaro));
            cronoTurno.setTextColor(getResources().getColor(R.color.cinzaClaro));
            //Animação do cabeçalho (Esmaecer)
            nomeJogadorTela.setTextColor(getResources().getColor(R.color.cinzaClaro));
            TransitionDrawable transition = (TransitionDrawable) cabeçalho.getBackground();
            transition.resetTransition();

        } else if (((TelaContadores) getActivity()).getPrimeroTurno()) { //Checa se este é o primeiro rodada, ou seja, se a activity tela-mãe TELACONTADORES está com flag de que os turnos ainda não começaram a ser contados.
            contador.setTokenTurno(true);
            ((TelaContadores) getActivity()).setPrimeiroTurno(false); //Chama a activity tela-mãe TELACONTADORES e seta o primeiro rodada, desligando a variável de controle booleana.
            ((TelaContadores) getActivity()).setTokenJogadorFinalRodada(this); //Chama a activity tela-mãe TELACONTADORES e seta este jogador como o jogador que "vira" a rodada.
            receberTurno(1); //Receber um rodada;

        } else {
            passarTurno.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.btn_buzzer));
        }
    }

    public void receberTurno(int turnosRecebidos) { //Aqui, o fragmento recebe o rodada. Este método sempre é chamado pela activity "mãe" TELACONTADORES, que gerencia as trocas de turnos por lá.
        contador.setTokenTurno(true);
        contador.setTurno(turnosRecebidos);
        contTurnoTela.setText(String.valueOf(contador.getTurno()));

        //Set do cronômetro de tempo do rodada, no botão. (RESUMIR TEMPO)
        cronoTurno.setBase(SystemClock.elapsedRealtime() - contador.getTempo());
        cronoTurno.start();

        //Animação do botão (Ativar)
        textoTurno.setText(R.string.PassarTurno);
        textoTurno.setTextColor(getResources().getColor(R.color.branco));
        cronoTurno.setTextColor(getResources().getColor(R.color.branco));
        //Animação do cabeçalho (Ativar)
        nomeJogadorTela.setTextColor(getResources().getColor(R.color.branco));
        TransitionDrawable transition = (TransitionDrawable) cabeçalho.getBackground();
        transition.startTransition(tempoTransiçãoDaAnimação);
    }

    public void setTextoTurno() {
        if (((TelaContadores) getActivity()).getPrimeroTurno()) {
            textoTurno.setText(getString(R.string.ComeçarPorMim));
            textoTurno.setTextColor(getResources().getColor(R.color.branco));
            cronoTurno.setTextColor(getResources().getColor(R.color.cinzaClaro));
        } else if (contador.getTokenTurno()) {
            textoTurno.setText(getString(R.string.PassarTurno));
            textoTurno.setTextColor(getResources().getColor(R.color.branco));
            cronoTurno.setTextColor(getResources().getColor(R.color.branco));
        } else {
            textoTurno.setText(getString(R.string.AguardePróximoTurno));
            textoTurno.setTextColor(getResources().getColor(R.color.cinzaClaro));
            cronoTurno.setTextColor(getResources().getColor(R.color.cinzaClaro));
        }


    }


    //Método que chama um alerta customizado para modificar as informações do jogador. ############################################################################################################
    public void alertMudarInformaçõesJogador() {

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = getActivity().getLayoutInflater().inflate(R.layout.dialog_configurar_jogador, null);
        final EditText nomeJogador = (EditText) view.findViewById(R.id.edit_nome_jogador);
        final AutoCompleteTextView nomeDeck = (AutoCompleteTextView) view.findViewById(R.id.edit_deck_jogador);
        ImageView addDeck = (ImageView) view.findViewById(R.id.btn_add_deck_alert);
        Button cancelar = (Button) view.findViewById(R.id.btn_cancelar);
        Button ok = (Button) view.findViewById(R.id.btn_ok);
        ImageView clear = (ImageView) view.findViewById(R.id.btn_clear_data_alert);

        builder.setView(view);
        final AlertDialog auxDialog = builder.create();

        dataBaseDeck = new DatabaseDeckHandler(getContext(), null, null, ControleConstantes.V_DB_DECKS);
        dataBaseDeck.addTabelaDecks();

        if (!contador.getNome().equals(""))
            nomeJogador.setText(contador.getNome());
        if (contador.getNomeDeck() != null)
            nomeDeck.setText(contador.getNomeDeck());



        clear.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                nomeJogador.setText("");
                nomeDeck.setText("");
            }
        });

        addDeck.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {

                String nomeDeckSugerido;

                    nomeDeckSugerido = nomeDeck.getText().toString();
                    Intent intent = new Intent(getContext(), TelaAddDeck.class);
                    intent.putExtra("Sugerido", nomeDeckSugerido);
                    intent.putExtra("id", idJogador - 1);
                    startActivity(intent);




                nomeDeck.clearFocus();
            }
        });

        // Atualizar o adapter de Strings que mostra a lista de decks para a função autocompletar, toda vez que a edição de texto ganhar ou perder foco.
        nomeDeck.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View v, boolean hasFocus) {
                ArrayAdapter<Spanned> adapter = new ArrayAdapter<Spanned>(getContext(), R.layout.row_autotext_deck_nome, dataBaseDeck.retornarCompactDecks());
                nomeDeck.setAdapter(adapter);
            }
        });

        ok.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {

                //Checagem do nome do jogador
                if (nomeJogador.getText().toString().equals("")) {
                    contador.setNome(String.format(getString(R.string.Jogador_num), idJogador));
                    nomeJogadorTela.setText(contador.getNome());
                } else {
                    contador.setNome(nomeJogador.getText().toString().trim());
                    nomeJogadorTela.setText(contador.getNome());
                }

                //Checagem do deck do jogador
                if (nomeDeck.getText().toString().equals("")) {
                    contador.setNomeDeck(null);
                    deck = new Deck();
                    nomeDeckTela.setText(getString(R.string.Deck));
                    auxDialog.dismiss();
                } else if (nomeDeck.getText().toString().equals(contador.getNomeDeck())) {
                    auxDialog.dismiss();
                } else {
                    if (dataBaseDeck.encontrarDeck(nomeDeck.getText().toString().trim()) == null)
                        Toast.makeText(getContext(), String.format(getString(R.string.AlertDeckNãoEncontrado), nomeDeck.getText().toString().trim()), Toast.LENGTH_SHORT).show();
                    else {
                        deck = dataBaseDeck.encontrarDeck(nomeDeck.getText().toString().trim());
                        contador.setNomeDeck(nomeDeck.getText().toString().trim());
                        nomeDeckTela.setText(contador.getNomeDeck());
                        auxDialog.dismiss();
                    }
                }
            }
        });


        cancelar.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                auxDialog.dismiss();
            }
        });
        auxDialog.show();
    }


    //CountDown timer para executar métodos após um determinado período de tempo ############################################################################################################
    public void finalizarRegistroApós(int milissegundos) {
        cronômetro = new CountDownTimer(milissegundos, 1) {
            @Override
            public void onTick(long millisUntilFinished) {
            }

            @Override
            public void onFinish() {
                resetarRegistro();
            }
        }.start();
    }

    public void finalizarVenenoApós(int milissegundos) {
        cronômetroVeneno = new CountDownTimer(milissegundos, 1) {
            @Override
            public void onTick(long millisUntilFinished) {
            }

            @Override
            public void onFinish() {
                definirDanoTipoVeneno();
            }
        }.start();
    }

    public void cancelarTimerRegistro() {
        if (cronômetro != null) {
            cronômetro.cancel();
            cronômetro = null;
        }
    }

    public void cancelarTimerVeneno() {
        if (cronômetroVeneno != null) {
            cronômetroVeneno.cancel();
            cronômetroVeneno = null;
        }
    }


    //Deploy de informações para a tabela de decks e registros dos jogadores. ############################################################################################################

    public void resetarRegistro() {
        if (listaRegistros.size() > 0 && listaRegistros.get(listaRegistros.size() - 1).getDanoSofrido() == 0 && listaRegistros.get(listaRegistros.size() - 1).getVenenoSofrido() == 0) {
            listaRegistros.remove(registro);
            atualizarListView();
        } else if (registroAtivo) {
            dataBaseJogador.addRegistro(registro, String.valueOf(idJogador));

        }
        registroAtivo = false;
        totalAlterado = 0;

        cronômetroVeneno = null;
        cronômetro = null;
        Toast.makeText(getContext(), "Registro finalizado", Toast.LENGTH_SHORT).show();
    }

    public Deck getDeck() {
        return deck;
    }

    public Contador getContador() {
        return contador;
    }

    public ArrayList<Registro> getListaRegistros() {
        return listaRegistros;
    }


    /////////////////////////// UI ///////////////////////////////////////////////////////


    private void animacaoDefinirVeneno() {
        //Animação do botão

        //bgVeneno.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.btn_downscale));
        Animation animation = AnimationUtils.loadAnimation(getContext(), R.anim.txt_venenoup);
        contVenenoTela.startAnimation(animation);
        TransitionDrawable transition = (TransitionDrawable) bgVeneno.getBackground();
        transition.startTransition(tempoTransiçãoDaAnimação);
        //Animação do contador de vida
        contVidaTela.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.ic_fadein));
    }


    private void animacaoRemoverVeneno() {
        //Animação do botão
        //contVenenoTela.setTextColor(getResources().getColor(R.color.poison));
        TransitionDrawable transition = (TransitionDrawable) bgVeneno.getBackground();
        transition.reverseTransition(tempoTransiçãoDaAnimação);
        //Animação do contador de vida

        contVenenoTela.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.txt_venenodown));
        contVidaTela.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.ic_fadeout));
    }
*/
}
