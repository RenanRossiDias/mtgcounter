package com.renanrossi.mtgcounter;


import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TableRow;

import java.util.ArrayList;
import java.util.List;

import static com.renanrossi.mtgcounter.R.layout.row_spinner_busca_cartas;
import static com.renanrossi.mtgcounter.R.layout.row_spinner_formato;


public class FragBuscaCartas extends Fragment {

    ArrayList<String> filtros;
    ArrayList<Ecor> cores;

    ImageView btnLimparBusca;
    EditText nomeCarta, tipoCarta, subTipoCarta, regrasCarta;
    EditText cmc, forca, resistencia;

    CheckBox checkRarComum, checkRarIncomum, checkRarRara, checkRarMitica, checkRarSpecial;

    ScrollView scrollView;

    Spinner tipoMana;

    ImageView btnBranco, btnVerde, btnAzul, btnVermelho, btnPreto, btnSalvarDeck;
    TableRow trCoresContainer;

    String[] operadores;
    String[] tipoBuscaMana;
    Spinner sCmc, sForca, sResistencia;

    IFragOperations iFragOperations;

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        return inflater.inflate(R.layout.frag_busca_cartas, container, false);
    }

    public void onViewCreated(View view, Bundle savedInstanceState) {

        nomeCarta = (EditText) view.findViewById(R.id.edt_nome_carta);
        tipoCarta = (EditText) view.findViewById(R.id.edit_tipo_carta);
        subTipoCarta = (EditText) view.findViewById(R.id.edit_subtipo_carta);
        regrasCarta = (EditText) view.findViewById(R.id.edit_regras_carta);

        scrollView = (ScrollView) view.findViewById(R.id.scroll_busca_cartas);

        cmc = (EditText) view.findViewById(R.id.edit_cmc);
        forca = (EditText) view.findViewById(R.id.edit_força);
        resistencia = (EditText) view.findViewById(R.id.edit_resistencia);

        sCmc = (Spinner) view.findViewById(R.id.spinner_cmc);
        sForca = (Spinner) view.findViewById(R.id.spinner_força);
        sResistencia = (Spinner) view.findViewById(R.id.spinner_resistencia);

        checkRarComum = (CheckBox) view.findViewById(R.id.check_comum);
        checkRarIncomum = (CheckBox) view.findViewById(R.id.check_incomum);
        checkRarRara = (CheckBox) view.findViewById(R.id.check_rara);
        checkRarMitica = (CheckBox) view.findViewById(R.id.check_lendaria);
        checkRarSpecial = (CheckBox) view.findViewById(R.id.check_special);

        trCoresContainer = (TableRow) view.findViewById(R.id.tr_cores_container);

        btnBranco = (ImageView) view.findViewById(R.id.btn_mana_branca);
        btnVerde = (ImageView) view.findViewById(R.id.btn_mana_verde);
        btnAzul = (ImageView) view.findViewById(R.id.btn_mana_azul);
        btnVermelho = (ImageView) view.findViewById(R.id.btn_mana_vermelha);
        btnPreto = (ImageView) view.findViewById(R.id.btn_mana_preta);



        tipoMana = (Spinner) view.findViewById(R.id.spinner_mana_tipo);

        btnLimparBusca = (ImageView) view.findViewById(R.id.btn_resetar_pesquisa);

        tipoBuscaMana = getResources().getStringArray(R.array.TiposBuscaPorCores);
        operadores = getResources().getStringArray(R.array.OperadoresBusca);




        final ArrayAdapter<String> operatorsAdapter = new ArrayAdapter<>(getActivity(), row_spinner_formato, operadores);
        sCmc.setAdapter(operatorsAdapter);
        sForca.setAdapter(operatorsAdapter);
        sResistencia.setAdapter(operatorsAdapter);

        final ArrayAdapter<String> manaCostAdapter = new ArrayAdapter<>(getActivity(), row_spinner_busca_cartas, tipoBuscaMana);
        tipoMana.setAdapter(manaCostAdapter);
        tipoMana.setPopupBackgroundResource(R.color.cinzaEscuro);


        btnLimparBusca.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetarCampos();
            }
        });


        btnBranco.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                mudarCorSvg(btnBranco, Ecor.BRANCO, Ecor.BRANCO.getCorMana());
            }
        });
        btnVerde.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                mudarCorSvg(btnVerde, Ecor.VERDE,Ecor.VERDE.getCorMana());
            }
        });
        btnAzul.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                mudarCorSvg(btnAzul, Ecor.AZUL,  Ecor.AZUL.getCorMana());
            }
        });
        btnVermelho.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                mudarCorSvg(btnVermelho, Ecor.VERMELHO,Ecor.VERMELHO.getCorMana());
            }
        });
        btnPreto.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                mudarCorSvg(btnPreto, Ecor.PRETO, Ecor.PRETO.getCorMana());
            }
        });

        prepararCores();
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        iFragOperations = (IFragOperations) context;
    }

    @Override
    public void onResume() {
        if(cores != null)
            repopularBotoesCores();
        super.onResume();
    }

    public static FragBuscaCartas newInstance() {
        return new FragBuscaCartas();
    }

    public void mudarCorSvg(ImageView btnVet, Ecor mana, int color) {

        if(cores == null)
            cores = new ArrayList<>();

        if (cores.contains(mana)) {
            btnVet.setBackground(getResources().getDrawable(R.drawable.bg_btn_cinza_to_azul));
            btnVet.setColorFilter(new PorterDuffColorFilter(getResources().getColor(R.color.manaDesativada), PorterDuff.Mode.SRC_IN));


            cores.remove(mana);
        } else {
            btnVet.setBackground(getResources().getDrawable(R.drawable.bg_btn_mana_selected));
            btnVet.setColorFilter(new PorterDuffColorFilter(getResources().getColor(color), PorterDuff.Mode.SRC_IN));

            cores.add(mana);
        }
        if(cores.size() > 0){
            tipoMana.setBackgroundResource(R.color.azulEscuro);
        }else{
            tipoMana.setBackgroundResource(R.color.transparente);
        }
    }


    void prepararCores(){
        for(int i = 0; i < Ecor.values().length; i++){
            ((ImageView)trCoresContainer.getChildAt(i)).setColorFilter(new PorterDuffColorFilter(getResources().getColor(R.color.manaDesativada), PorterDuff.Mode.SRC_IN));
        }
    }

    public void repopularBotoesCores() {

        for (Ecor e : cores) {
            switch (e) {
                case BRANCO:
                    btnBranco.setBackground(getResources().getDrawable(R.drawable.bg_btn_mana_selected));
                    btnBranco.setColorFilter(new PorterDuffColorFilter(getResources().getColor(Ecor.BRANCO.getCorMana()), PorterDuff.Mode.SRC_IN));
                    break;
                case AZUL:

                    btnAzul.setBackground(getResources().getDrawable(R.drawable.bg_btn_mana_selected));
                    btnAzul.setColorFilter(new PorterDuffColorFilter(getResources().getColor(Ecor.AZUL.getCorMana()), PorterDuff.Mode.SRC_IN));
                    break;
                case VERDE:

                    btnVerde.setBackground(getResources().getDrawable(R.drawable.bg_btn_mana_selected));
                    btnVerde.setColorFilter(new PorterDuffColorFilter(getResources().getColor(Ecor.VERDE.getCorMana()), PorterDuff.Mode.SRC_IN));
                    break;
                case VERMELHO:

                    btnVermelho.setBackground(getResources().getDrawable(R.drawable.bg_btn_mana_selected));
                    btnVermelho.setColorFilter(new PorterDuffColorFilter(getResources().getColor(Ecor.VERMELHO.getCorMana()), PorterDuff.Mode.SRC_IN));
                    break;
                case PRETO:

                    btnPreto.setBackground(getResources().getDrawable(R.drawable.bg_btn_mana_selected));
                    btnPreto.setColorFilter(new PorterDuffColorFilter(getResources().getColor(Ecor.PRETO.getCorMana()), PorterDuff.Mode.SRC_IN));

                    break;
            }
        }
        if(cores.size() > 0){
            tipoMana.setBackgroundResource(R.color.azulEscuro);
        }else{
            tipoMana.setBackgroundResource(R.color.transparente);
        }
    }



    public void resetarCampos(){

        new ScrollingTask().execute();

        if(filtros != null && filtros.size() > 0) {
            filtros.clear();
        }

        nomeCarta.setText("");
        tipoCarta.setText("");
        subTipoCarta.setText("");
        regrasCarta.setText("");

        cmc.setText("");
        forca.setText("");
        resistencia.setText("");

        sCmc.setSelection(0);
        sForca.setSelection(0);
        sResistencia.setSelection(0);
        tipoMana.setSelection(0);

        checkRarComum.setChecked(true);
        checkRarIncomum.setChecked(true);
        checkRarRara.setChecked(true);
        checkRarMitica.setChecked(true);
        checkRarSpecial.setChecked(true);

        if(cores != null) {
            Ecor e;
            while (cores.size() > 0) {
                e = cores.get(0);
                switch (e) {
                    case BRANCO:
                        mudarCorSvg(btnBranco, e, Ecor.BRANCO.getCorMana());
                        break;
                    case AZUL:
                        mudarCorSvg(btnAzul, e, Ecor.AZUL.getCorMana());
                        break;
                    case VERDE:
                        mudarCorSvg(btnVerde, e, Ecor.VERDE.getCorMana());
                        break;
                    case VERMELHO:
                        mudarCorSvg(btnVermelho, e, Ecor.VERMELHO.getCorMana());
                        break;
                    case PRETO:
                        mudarCorSvg(btnPreto, e, Ecor.PRETO.getCorMana());
                        break;
                }

            }
            tipoMana.setBackgroundResource(R.color.transparente);
        }
    }









    //=============   MTGAPI   ==============================================================================


    public ArrayList<String> capturarFiltrosMTGAPI() {

        filtros = new ArrayList<>();

        filtros.add("orderBy=name");

        if(nomeCarta.getText().toString().trim().length() > 0)
            filtros.add("name=" + nomeCarta.getText().toString().trim());
        if(tipoCarta.getText().toString().trim().length() > 0)
            filtros.add("types=" + resolverMultiplosFiltros(tipoCarta));
        if(subTipoCarta.getText().toString().trim().length() > 0)
            filtros.add("subtypes=" + resolverMultiplosFiltros(subTipoCarta));
        if(regrasCarta.getText().toString().trim().length() > 0)
            filtros.add("text=" + resolverMultiplosFiltros(regrasCarta));
        if(cmc.getText().toString().trim().length() > 0)
            filtros.add("cmc=" + resolverOperadoresLogicos(sCmc, cmc));
        if(forca.getText().toString().trim().length() > 0)
            filtros.add("power=" + resolverOperadoresLogicos(sForca, forca));
        if(resistencia.getText().toString().trim().length() > 0)
            filtros.add("toughness" + resolverOperadoresLogicos(sResistencia, resistencia));
        if(checarFiltroRaridade())
            filtros.add(resolverRaridade());
        if(cores!= null && cores.size() > 0)
            filtros.add("colors=" + resolverCoresMTGAPI());

       return filtros;
    }

    public String resolverCoresMTGAPI() {
        String coresResolvidas = "";
        String operador;

        switch (tipoMana.getSelectedItemPosition()) {
            case 0:
                operador = ",";
                break;
            case 1:
                operador = "|";
                break;
            default:
                operador = "|";
        }
        for (Ecor c : cores) {
            switch (c) {
                case BRANCO:
                    coresResolvidas += ("white" + operador);
                    break;
                case VERDE:
                    coresResolvidas += ("green" + operador);
                    break;
                case VERMELHO:
                    coresResolvidas += ("red" + operador);
                    break;
                case AZUL:
                    coresResolvidas += ("blue" + operador);
                    break;
                case PRETO:
                    coresResolvidas += ("black" + operador);
            }
        }
        return coresResolvidas;
    }


    public boolean checarFiltroRaridade() {
        return checkRarComum.isChecked() || checkRarIncomum.isChecked() || checkRarRara.isChecked() || checkRarMitica.isChecked() || checkRarSpecial.isChecked();
    }

    public String resolverRaridade(){

        String filtros;

            filtros = "rarity=";

            if(checkRarComum.isChecked())
                filtros += "common,";
            if(checkRarIncomum.isChecked())
                filtros += "uncommon,";
            if(checkRarRara.isChecked())
                filtros += "rare,";
            if(checkRarMitica.isChecked())
                filtros +=  "mythic rare,";
        if(checkRarSpecial.isChecked())
            filtros += "special,";

        return filtros;
    }



    public String resolverMultiplosFiltros(EditText campo) {

        String filtros = campo.getText().toString().trim();

        if (filtros.contains(" ")) {
            filtros = filtros.replaceAll(" ", ",");
        }

        return filtros;

    }

    public String resolverOperadoresLogicos(Spinner operador, EditText campoValor) {
        switch (operador.getSelectedItemPosition()) {
            case 0:
                return campoValor.getText().toString().trim();
            case 1:
                return "gt" + (campoValor.getText().toString().trim());
            case 2:
                return "lt" + (campoValor.getText().toString().trim());
            case 3:
                return "gte" + (campoValor.getText().toString().trim());
            case 4:
                return "lte" + (campoValor.getText().toString().trim());
            default:
                return campoValor.getText().toString().trim();
        }
    }

    public ArrayList<String> getFiltros() {
        return filtros;
    }


    //ASYNCTASKS ============================================================================================

    public class ScrollingTask extends AsyncTask <Void, Void, Void>{
        @Override
        protected Void doInBackground(Void... params) {
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            scrollView.smoothScrollTo(0, 0);
        }
    }


}
