package com.renanrossi.mtgcounter;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Point;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.util.EnumMap;
import java.util.Map;


public class FragQRC extends Fragment {



    private TextView txtNomeDeck, txtData, txtVersus, txtTurnos, txtTempo, txtResultado, txtMatchId, txtAssinado;
    private ImageView imgResultado, imgQRC;
    private FrameLayout flQRC;

    private Bitmap bmpQRC;

    private Partida partida;
    private String stringPartida;
    private ContentLoader contentLoader;

    public FragQRC (String stringPartida){
        this.stringPartida = stringPartida;
    }


    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.frag_qrc, container, false);
    }


    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        txtNomeDeck = (TextView) view.findViewById(R.id.txt_nome_deck);
        txtData = (TextView) view.findViewById(R.id.txt_data);
        txtVersus = (TextView) view.findViewById(R.id.txt_versus);
        txtTurnos = (TextView) view.findViewById(R.id.txt_turnos);
        txtTempo = (TextView) view.findViewById(R.id.txt_tempo);
        txtResultado = (TextView) view.findViewById(R.id.txt_resultado);
        txtMatchId = (TextView) view.findViewById(R.id.txt_matchid);
        txtAssinado = (TextView) view.findViewById(R.id.txt_assinado_digitalmente);

        flQRC = (FrameLayout) view.findViewById(R.id.fl_qrcontainer);

        imgResultado = (ImageView) view.findViewById(R.id.img_resultado);
        imgQRC = (ImageView) view.findViewById(R.id.img_qrc);


        partida = new Partida(stringPartida);
        preencherInformacoes();


       contentLoader = new ContentLoader();
       contentLoader.execute();

    }



    void preencherInformacoes(){


        int drawableIdResultado;
        int stringIdResultado;


        switch (partida.getResultado()){

            case ControleConstantes.VITORIA_CC:
                drawableIdResultado = R.drawable.ic_flag_haste_verde;
                stringIdResultado = R.string.VitoriaCC;
                break;
            case ControleConstantes.VITORIA_DV:
                drawableIdResultado = R.drawable.ic_flag_haste_verde;
                stringIdResultado = R.string.VitoriaDV;
                break;
            case ControleConstantes.VITORIA_EV:
                drawableIdResultado = R.drawable.ic_flag_haste_verde;
                stringIdResultado = R.string.VitoriaEV;
                break;
            case ControleConstantes.DERROTA_CC:
                drawableIdResultado = R.drawable.ic_flag_haste_vermelha;
                stringIdResultado = R.string.DerrotaCC;
                break;
            case ControleConstantes.DERROTA_DV:
                drawableIdResultado = R.drawable.ic_flag_haste_vermelha;
                stringIdResultado = R.string.DerrotaDV;
                break;
            case ControleConstantes.DERROTA_EV:
                drawableIdResultado = R.drawable.ic_flag_haste_vermelha;
                stringIdResultado = R.string.DerrotaEV;
                break;
            default:
                drawableIdResultado = R.drawable.ic_flag_haste_amarela;
                stringIdResultado = R.string.Empate;
                break;

        }




        txtNomeDeck.setText(partida.getNomeDeck());
        imgResultado.setImageDrawable(getResources().getDrawable(drawableIdResultado));
        txtResultado.setText(getResources().getString(stringIdResultado));
        txtData.setText(String.format(getResources().getString(R.string.FormatoDataHoraCompleta), partida.getDia(), partida.getMes(), partida.getAno(), partida.getHora(), partida.getMinuto()));
        txtVersus.setText(String.format(getResources().getString(R.string.QRCodeVersus), partida.getContAdversarios()));
        txtTurnos.setText(String.format(getResources().getString(R.string.QRCodeTurnos), partida.getRodadas()));
        txtTempo.setText(String.format(getResources().getString(R.string.QRCodeTempo), partida.getTempoDecorrido()/60, partida.getTempoDecorrido() % 60));
        txtMatchId.setText(String.format(getResources().getString(R.string.QRCMatchId), partida.getIdPartida()));

    }



    void gerarQRC(){

        MultiFormatWriter writer = new MultiFormatWriter();
        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.L); // Seta a Correção de erro no M: 15% , L : 7%


        hints.put(EncodeHintType.MARGIN, 1); // default = 4
        try {

            Point size = new Point();
            getActivity().getWindowManager().getDefaultDisplay().getSize(size);
            int width = size.x / 2;

            BitMatrix bitMatrix = writer.encode(stringPartida, BarcodeFormat.QR_CODE, width, width, hints);

            BarcodeEncoder barcodeEncoder = new BarcodeEncoder(getContext().getResources().getColor(R.color.azulLeve), getContext().getResources().getColor(R.color.branco));
            bmpQRC = barcodeEncoder.createBitmap(bitMatrix);

          //  bmpQRC = toBitmap(bitMatrix, getContext().getResources().getColor(R.color.azulLeve), getContext().getResources().getColor(R.color.branco));




        } catch (WriterException e) {
            e.printStackTrace();
        }
    }


    @Override
    public void onDestroy() {
        super.onDestroy();

        if(contentLoader != null)
            contentLoader.cancel(true);

    }












    public class ContentLoader extends AsyncTask<Void, Void, Void>{

        @Override
        protected Void doInBackground(Void... params) {

            gerarQRC();
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            imgQRC.setImageBitmap(bmpQRC);
            flQRC.startAnimation(AnimationUtils.loadAnimation(getContext(),R.anim.ic_fadeout));
        }

        @Override
        protected void onCancelled() {
            super.onCancelled();
        }

        @Override
        protected void onCancelled(Void aVoid) {
            super.onCancelled(aVoid);
        }
    }

}
