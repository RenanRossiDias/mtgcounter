package com.renanrossi.mtgcounter;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ScrollView;


public class MainActivity extends Activity {

    private FrameLayout btnContadorDeVida, btnBuscaCartas, btnEditarDecks, btnWishList, btnMainPartidas, btnConfiguracoes;
    private ImageView btnMaisOpcoes;
    private ScrollView mainScroll;

    DatabasePreferencias databasePreferencias;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_menu);


        databasePreferencias = new DatabasePreferencias(getApplicationContext());

        if(!databasePreferencias.getSharedPreferences().getBoolean(DatabasePreferencias.CH_INTRO_MOSTRADA, false)){
            Intent intent = new Intent(getApplicationContext(), TelaIntro.class);
            startActivity(intent);
        }


        btnContadorDeVida = (FrameLayout) findViewById(R.id.btn_main_contador);
        btnWishList = (FrameLayout) findViewById(R.id.btn_main_wishlist);
        btnEditarDecks = (FrameLayout) findViewById(R.id.btn_main_edit_decks);
        btnBuscaCartas = (FrameLayout) findViewById(R.id.btn_main_search_cards);
        btnConfiguracoes = (FrameLayout) findViewById(R.id.btn_main_config);
        btnMainPartidas = (FrameLayout) findViewById(R.id.btn_main_partidas);

        btnMaisOpcoes = (ImageView) findViewById(R.id.btn_config);
        mainScroll = (ScrollView) findViewById(R.id.scroll_main_menu);




        btnContadorDeVida.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Intent intent = new Intent(view.getContext(), TelaContador.class);
                startActivity(intent);
                finish();
            }
        });

        btnWishList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(view.getContext(), TelaCardsWish.class);
                startActivity(intent);
                finish();
            }
        });

        btnBuscaCartas.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Intent intent = new Intent(view.getContext(), TelaBuscaCartas.class);
                startActivity(intent);
                finish();
            }
        });

        btnEditarDecks.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Intent intent = new Intent(view.getContext(), TelaDecks.class);
                startActivity(intent);
                finish();
            }
        });

//        btnMainPartidas.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(v.getContext(), TelaPartidas.class);
//                startActivity(intent);
//                finish();
//            }
//        });

//        btnConfiguracoes.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent intent = new Intent(view.getContext() , TelaConfiguracoes.class);
//                startActivity(intent);
//                finish();
//            }
//        });

//        btnMaisOpcoes.setOnClickListener(new View.OnClickListener() {
//            public void onClick(View view) {
//
//                Intent intent = new Intent(view.getContext(), TelaIntro.class);
//                startActivity(intent);
//
//            }
//        });


    }


}








