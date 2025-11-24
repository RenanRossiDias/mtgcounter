package com.renanrossi.mtgcounter;

import android.app.Activity;
import android.os.Bundle;
import android.support.v4.app.FragmentActivity;
import android.support.v4.view.ViewPager;
import android.widget.TextView;



/*
============================= CODIFICAÇÃO DECK PARA QRCODE ==========================================================


*/

public class TelaQRC extends FragmentActivity {


    ViewPager pagerQRC;
    AdapterQRC adapterQRC;
    String stringPartidas[];
    CubicDotItemViewer cubicDotItemViewer;
    TextView elementosTotais, elementoAtual;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qrc);


        elementoAtual = (TextView) findViewById(R.id.txt_contador_atual);
        elementosTotais = (TextView) findViewById(R.id.txt_contador_total);

        cubicDotItemViewer = (CubicDotItemViewer) findViewById(R.id.item_indicadores);
        pagerQRC = (ViewPager) findViewById(R.id.pager_qrc);


        stringPartidas = getIntent().getStringArrayExtra(ControleConstantes.ACT_LABEL_SERIALIZAVEL_VETOR_PARTIDAS);

        adapterQRC = new AdapterQRC(getSupportFragmentManager(), stringPartidas);
        pagerQRC.setAdapter(adapterQRC);

        cubicDotItemViewer.setPager(pagerQRC);
        cubicDotItemViewer.setTotalElementsTextView(elementosTotais);
        cubicDotItemViewer.setActualPositionTextView(elementoAtual);
    }

    @Override
    protected void onResume() {
        super.onResume();
    }


    @Override
    public void onBackPressed() {
        finish();
    }








/*
    public void proximoQRC(){
        if(arraySerialDecks.length > 1){
            serialDeckID++;
            if(serialDeckID >= arraySerialDecks.length)
                serialDeckID = 0;

            setarQRC();
            setarElementosUI();
        }
    }


    public void setarQRC(){
        arraySerialDecks = ((String[]) getIntent().getSerializableExtra("SERIALDECKS"));

        txtQRC.setText(arraySerialDecks[serialDeckID]); //MUDAR MAIS TARDE PARA O NOME DO DECK, AO INVÉS DA MENSAGEM ENCODADA
        MultiFormatWriter writer = new MultiFormatWriter();
        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M); // Seta a Correção de erro no MÉDIO (15%)

        hints.put(EncodeHintType.MARGIN, 1); /* default = 4
        try {

            Point size = new Point();
            getWindowManager().getDefaultDisplay().getSize(size);
            int width = size.x;

            BitMatrix bitMatrix = writer.encode(arraySerialDecks[serialDeckID], BarcodeFormat.QR_CODE, width, width, hints);

            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.createBitmap(bitMatrix);
            txtData.setText(dataFormatada);
            imgQRC.setImageBitmap(bitmap);
        } catch (WriterException e) {
            e.printStackTrace();
        }
    }

    void setarElementosUI(){
        if(arraySerialDecks.length > 1){
            deckQtdInfo.setText(String.format("%d/%d", (serialDeckID + 1), arraySerialDecks.length));
        }

        //APÓS CRIAR A CLASSE QUE DECODIFICA A STRING E A TRANSFORMA NUM OBJETO DO TIPO DECK, COLETAR AS INFORMAÇÕES EM DECK
        //txtInfo.setText(String.format("t:%.0f/s:%d/v:%d", arraySerialDecks[0].getMediaTurnos(),arrayDecks[0].getMediaTempoTurno(),arrayDecks[0].getResultadoPartida()));

    }

    void salvarQRC(){
        try {
            // image naming and path  to include sd card  appending name you choose for file
            SimpleDateFormat formatoDataArquivo = new SimpleDateFormat("yyyy-MM-dd_hh-mm-ss");
            String dataFormatadaArquivo = formatoDataArquivo.format(calendar.getTime());

            //Criar diretório
            File cacheDir = new File(Environment.getExternalStorageDirectory().toString(), "MTGCounter");
            if (!cacheDir.exists())
                cacheDir.mkdir();

            String mPath = Environment.getExternalStorageDirectory().toString() + "/MTGCounter/" + dataFormatadaArquivo + ".jpg";

            // create bitmap screen capture
            telaQRC.setDrawingCacheEnabled(true);
            telaQRC.buildDrawingCache();
            Bitmap bitmap = Bitmap.createBitmap(telaQRC.getDrawingCache());
            telaQRC.setDrawingCacheEnabled(false);

            File snapshotQRC = new File(mPath);

            FileOutputStream outputStream = new FileOutputStream(snapshotQRC);
            int quality = 100;
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream);
            outputStream.flush();
            outputStream.close();
            Toast.makeText(getApplication(),String.format(getString(R.string.QRCodeCapturaComSucesso), txtQRC.getText().toString()), Toast.LENGTH_SHORT).show();

        } catch (Throwable e) {
            // Several error may come out with file handling or OOM
            e.printStackTrace();
        }
    }

    */
}
