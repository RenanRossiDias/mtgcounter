package com.renanrossi.mtgcounter;


import android.app.Activity;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TableRow;
import android.widget.Toast;


import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;


public class TelaAddDeck extends Activity {

    EditText nomeDeck;
    Spinner formato;
    ImageView btnBranco, btnVerde, btnAzul, btnVermelho, btnPreto, btnSalvarDeck;

    ImageView btnResetarConfig;


    ArrayList<Ecor> cores = new ArrayList<>();
    DatabaseDeckHandler deckHandler;
    DatabaseCardsHandler cardsHandler;
    DatabasePartidas databasePartidas;
    private Deck deck;
    TableRow trCoresContainer;

    private String [] formatos;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deck_edit);

        deckHandler = new DatabaseDeckHandler(getApplication(), null, null, ControleConstantes.V_DB_DECKS);
        cardsHandler = new DatabaseCardsHandler(getApplication(), null, null, ControleConstantes.V_DB_CARDS);
        databasePartidas = new DatabasePartidas(getApplicationContext(), null, null, ControleConstantes.V_DB_PARTIDAS);

        btnSalvarDeck = (ImageView) findViewById(R.id.btn_salvar_deck);

        btnResetarConfig = (ImageView) findViewById(R.id.btn_resetar_edição);

        nomeDeck = (EditText) findViewById(R.id.edt_nome);
        formato = (Spinner) findViewById(R.id.spin_formato);
        btnBranco = (ImageView) findViewById(R.id.btn_mana_branca);
        btnVerde = (ImageView) findViewById(R.id.btn_mana_verde);
        btnAzul = (ImageView) findViewById(R.id.btn_mana_azul);
        btnVermelho = (ImageView) findViewById(R.id.btn_mana_vermelha);
        btnPreto = (ImageView) findViewById(R.id.btn_mana_preta);

        trCoresContainer = (TableRow) findViewById(R.id.tr_cores_container);


        formato.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        btnBranco.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                mudarCorSvg(btnBranco, Ecor.BRANCO);
            }
        });
        btnVerde.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                mudarCorSvg(btnVerde, Ecor.VERDE);
            }
        });
        btnAzul.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                mudarCorSvg(btnAzul, Ecor.AZUL);
            }
        });
        btnVermelho.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                mudarCorSvg(btnVermelho, Ecor.VERMELHO);
            }
        });
        btnPreto.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                mudarCorSvg(btnPreto, Ecor.PRETO);
            }
        });

        btnResetarConfig.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetar();
            }
        });

        btnSalvarDeck.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                if (getIntent().hasExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK))
                    editarDeck();
                else
                    adicionarDeck();
            }
        });

        formatos = new String[EFormato.values().length];
        for(EFormato formato : EFormato.values()){
            formatos[formato.getEnumId()] = getResources().getString(formato.getStringFormatoId());
        }
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<String>(this, R.layout.row_spinner_formato, formatos);
        formato.setAdapter(spinnerAdapter);

        prepararCores();
        checarEdicaoAdiçãoOuPartida();

    }

    public void resetar(){
        if(cores != null) {
            Ecor e;
            while (cores.size() > 0) {
                e = cores.get(0);
                switch (e) {
                    case BRANCO:
                        mudarCorSvg(btnBranco, e);
                        break;
                    case AZUL:
                        mudarCorSvg(btnAzul, e);
                        break;
                    case VERDE:
                        mudarCorSvg(btnVerde, e);
                        break;
                    case VERMELHO:
                        mudarCorSvg(btnVermelho, e);
                        break;
                    case PRETO:
                        mudarCorSvg(btnPreto, e);
                        break;
                }

            }
        }

        checarEdicaoAdiçãoOuPartida();
    }


    void prepararCores(){
        for(int i = 0; i < Ecor.values().length; i++){
            ((ImageView)trCoresContainer.getChildAt(i)).setColorFilter(new PorterDuffColorFilter(getResources().getColor(R.color.manaDesativada), PorterDuff.Mode.SRC_IN));
        }
    }

    public void checarEdicaoAdiçãoOuPartida() {
        if (getIntent().hasExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK)) {
            deck = deckHandler.retornarDeckInfos((int) getIntent().getSerializableExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK));


            nomeDeck.setText(deck.getNome());
            formato.setSelection(deck.getFormato().getEnumId());
            formato.setEnabled(false);
            for (int i = 0; i < deck.getQtdCores(); i++) {
                if (deck.getCores()[i] != '#') {
                    switch (i + 1) {
                        case 1:
                            btnBranco.callOnClick();
                            break;
                        case 2:
                            btnVerde.callOnClick();
                            break;
                        case 3:
                            btnAzul.callOnClick();
                            break;
                        case 4:
                            btnVermelho.callOnClick();
                            break;
                        case 5:
                            btnPreto.callOnClick();
                            break;
                    }
                }
            }
        }else if(getIntent().hasExtra("Sugerido")){
            nomeDeck.setText(getIntent().getStringExtra("Sugerido"));
        }else{
            nomeDeck.setText(null);
            formato.setSelection(0);
        }
    }

    public void adicionarDeck() {
        String mensagem;

        if (nomeDeck.getText().toString().equals("")) {
            mensagem = getResources().getString(R.string.ToastDeckSemNome);
        } else if (deckHandler.hasDeck(nomeDeck.getText().toString().trim(), EFormato.valueOf(formato.getSelectedItemPosition()))) {
            mensagem = getResources().getString(R.string.ToastDeckJaExiste);
        } else {
            deck = new Deck(nomeDeck.getText().toString().trim(), EFormato.valueOf(formato.getSelectedItemPosition()), coresToChar(cores), getDataAtual());
            deck = (deckHandler.encontrarDeck(deckHandler.addDeck(deck).getNome() , deck.getFormato()));
            cardsHandler.criarTabelaCartasDeck(deck);
            databasePartidas.addTabelaPartidasDeck(deck);

            mensagem = String.format(getResources().getString(R.string.ToastDeckAdicionado), nomeDeck.getText().toString());
            finish();
        }
        Toast.makeText(getApplicationContext(), mensagem, Toast.LENGTH_SHORT).show();
    }

    public void editarDeck() {
        String mensagem;

        if (nomeDeck.getText().toString().equals("")) {
            mensagem = getResources().getString(R.string.ToastDeckSemNome);

        } else if (deck.getNome().compareToIgnoreCase(nomeDeck.getText().toString()) !=0
                && deckHandler.hasDeck(nomeDeck.getText().toString().trim(), EFormato.valueOf(formato.getSelectedItemPosition()))) {

            mensagem = getResources().getString(R.string.ToastDeckJaExiste);

        } else {

            mensagem = String.format(getResources().getString(R.string.ToastDeckEditado), nomeDeck.getText().toString());
            deck.setNome(nomeDeck.getText().toString());
           // deck.setFormato(EFormato.valueOf(formato.getSelectedItemPosition()));
            deck.setCores(coresToChar(cores));
            deckHandler.editarDeck(deck);

            voltar();
        }
        Toast.makeText(getApplicationContext(), mensagem, Toast.LENGTH_LONG).show();

    }


    public void voltar() {
        Intent intent = new Intent(this, TelaDeck.class);
        intent.putExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK, deck.getId());
        startActivity(intent);
        finish();
    }

    public char[] coresToChar(ArrayList<Ecor> cores) {

        char[] charCores = new char[cores.size()];
        int i = 0;

        for(Ecor cor : cores){
            charCores[i] = cor.getCharMana();
            i++;
        }

        return charCores;
    }

    public void mudarCorSvg(ImageView btnVet, Ecor mana) {
        if (cores.contains(mana)) {
           // btnVet.setBackground(getResources().getDrawable(R.drawable.bg_btn_cinza_to_azul));
            btnVet.setColorFilter(new PorterDuffColorFilter(getResources().getColor(R.color.manaDesativada), PorterDuff.Mode.SRC_IN));
            cores.remove(mana);
        } else {
         //   btnVet.setBackground(getResources().getDrawable(R.drawable.bg_btn_mana_selected));
            btnVet.setColorFilter(new PorterDuffColorFilter(getResources().getColor(mana.getCorMana()), PorterDuff.Mode.SRC_IN));
            cores.add(mana);
        }
    }

    public String getDataAtual() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat formatoData = new SimpleDateFormat(String.format("y%sMM%sdd", ControleConstantes.CHAR_SEPARADOR_DATA, ControleConstantes.CHAR_SEPARADOR_DATA));
        System.out.println(calendar.getTime());
        return formatoData.format(calendar.getTime());
    }

    @Override
    public void onBackPressed() {
        if (getIntent().hasExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_ID_DECK))
            voltar();
        else
            finish();
    }
}
