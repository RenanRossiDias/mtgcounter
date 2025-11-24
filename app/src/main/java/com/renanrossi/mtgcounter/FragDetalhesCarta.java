package com.renanrossi.mtgcounter;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.widget.NestedScrollView;
import android.support.v7.app.AlertDialog;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.Request;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.bumptech.glide.request.target.ViewTarget;


public class FragDetalhesCarta extends Fragment implements IClick{

    private String TAG = "FragDetahlesCarta";

    private MtgCard mtgCard;
    private boolean cardWished;
    private IFragOperations iFragOperations;

    TextView txtNome;
    TextView txtTipo;
    TextView txtTexto;
    TextView txtPoderResistencia;
    TextView txtCusto;
    TextView txtEdicao;
    TextView txtFlavor;
    TextView txtArtista;
    //TextView txtDesejar;
    TextView txtObservacoes;
    ImageView btnObservacoes;
    ImageView imgRaridade, imgCarta, imgWishCard;
    NestedScrollView scrollCardInfo;
    LinearLayout legalidadesLista;
    TableRow trAddDeck;

    LinearLayout laySingle;
    ImageView btnWishCard, btnCardMaisOpcoes;
    LinearLayout layDeck;
    TextView txtQtdCards;
    //TableRow btnRemoverCard, btnEditarQtdCardDeck, btnEditarQtdCardWish, btnUsarCardCapa;

    AlertDialog auxDialog, deckDialog;
    TextView txtAddDeck;
    RecyclerView rvMiniDecks;

    boolean cardShown = false;
    boolean cardImagehasLoaded = false;
    boolean cardDeveSerSalvo = false;



    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.frag_card_detalhes, container, false);
    }

    public void onViewCreated(View view, Bundle savedInstanceState) {

        txtNome = (TextView) view.findViewById(R.id.card_row_nome);
        txtTipo = (TextView) view.findViewById(R.id.card_row_tipo);
        txtTexto = (TextView) view.findViewById(R.id.txt_card_text);
        txtPoderResistencia = (TextView) view.findViewById(R.id.card_row_poder_resistencia);
        txtCusto = (TextView) view.findViewById(R.id.card_row_custo);
        txtEdicao = (TextView) view.findViewById(R.id.card_row_edicao);
        imgRaridade = (ImageView) view.findViewById(R.id.card_row_raridade);
        scrollCardInfo = (NestedScrollView) view.findViewById(R.id.scroll_card_info);
        txtFlavor = (TextView) view.findViewById(R.id.card_detalhes_flavor);
        txtArtista = (TextView) view.findViewById(R.id.card_detalhes_artista);
        legalidadesLista = (LinearLayout) view.findViewById(R.id.ll_legalities_container);
        btnWishCard = (ImageView) view.findViewById(R.id.btn_wish_card);
        btnCardMaisOpcoes = (ImageView) view.findViewById(R.id.btn_card_mais_opcoes);
        imgCarta = (ImageView) view.findViewById(R.id.card_img);
        txtObservacoes = (TextView) view.findViewById(R.id.txt_card_detalhes_obs);
        btnObservacoes = (ImageView) view.findViewById(R.id.btn_card_detalhes_obs_edit);
        txtQtdCards = (TextView) view.findViewById(R.id.txt_qtd_cards);



        //================== ONCLICKS E EVENTOS ==========================/

        btnWishCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                desejarCarta();
            }
        });

        btnCardMaisOpcoes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                popupMaisOpcoes();
            }
        });
        imgCarta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCard();
            }
        });


        //==================== CHAMADA DE MÉTODOS ==========================================/

        setFragCardInfo();

        System.out.println("(FragDetalhesCarta) onViewCreated - O card é : " + (mtgCard.isMainBoard()? "Mainboard" : "Sideboard"));

    }

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        iFragOperations = (IFragOperations) activity;
        System.out.println("(FragDetalhesCarta) Fui anexado à seguinte activity: " + activity.getLocalClassName());

    }


    public void showCard() {

        System.out.println("Card clicado!");
        if (!cardShown) {
            Display display = getActivity().getWindowManager().getDefaultDisplay();
            Point point = new Point();
            display.getSize(point);

            float alturaTela = point.y;
            float larguraTela = point.x;

            int x = (int)(larguraTela/2 - (imgCarta.getX() + imgCarta.getWidth()/2));
            int y = (int) (alturaTela/2 - (imgCarta.getY() + imgCarta.getHeight()/2));

            MtgcAnimator.zoomCard(imgCarta, x, y, 2.2f, 2.2f, 500);

            cardShown = true;

        } else {
            MtgcAnimator.unZoomCard(imgCarta, 500);
            cardShown = false;
        }

    }

    public void desejarCarta(){
        if (!cardWished) {
            alertAdicionarCartaWishList();
        } else {
            iFragOperations.requisitarDatabaseCards().removerCardWishlistGlobal(mtgCard);
            Toast.makeText(getContext(), String.format(getResources().getString(R.string.RemoverCardDesejos), mtgCard.getName()), Toast.LENGTH_LONG).show();
            notWishedCard();
            cardDeveSerSalvo = false;
        }
    }

    public boolean isCardShown() {
        return cardShown;
    }



    public void setFragCardInfo() {

        MtgcSpanner mtgcSpanner = new MtgcSpanner(getContext());

        try{txtNome.setText(mtgCard.getName()); }catch (NullPointerException e){e.printStackTrace(); txtNome.setText(null);}
        try{txtTipo.setText(mtgCard.getType());}catch (NullPointerException e){e.printStackTrace(); txtTipo.setText(null);}
        try{txtTexto.setText(mtgcSpanner.putSpannableIcon(mtgCard.getText()));}catch (NullPointerException e){e.printStackTrace(); txtTexto.setText(null);}
        try{txtPoderResistencia.setText(mtgCard.getToughness() == null? null: String.format(getString(R.string.ForcaResistencia), mtgCard.getPower(), mtgCard.getToughness()));}catch (NullPointerException e){e.printStackTrace(); txtPoderResistencia.setText(null);}
        try{txtCusto.setText(mtgcSpanner.putSpannableIcon(mtgCard.getManaCost()));}catch (NullPointerException e){e.printStackTrace(); txtCusto.setText(null);}
        try{txtEdicao.setText(mtgCard.getSetName());}catch (NullPointerException e){e.printStackTrace(); txtEdicao.setText(null);}
        try{txtFlavor.setText(mtgCard.getFlavor());}catch (NullPointerException e){e.printStackTrace(); txtFlavor.setText(null);}
        try{txtArtista.setText(mtgCard.getArtist());}catch (NullPointerException e){e.printStackTrace(); txtArtista.setText(null);}
        try{txtObservacoes.setText(mtgCard.getObservations());}catch (NullPointerException e){e.printStackTrace(); txtObservacoes.setText(null);}
        try{txtQtdCards.setText(String.valueOf(mtgCard.getQuantity()));}catch (NullPointerException e){e.printStackTrace(); txtQtdCards.setText(null);}

        setLegalidades();

        setImagemCarta();


        switch (mtgCard.getRarity()) {

            case "Common":
                imgRaridade.setImageDrawable(getResources().getDrawable(R.drawable.ic_rarity_common));
                break;
            case "Uncommon":
                imgRaridade.setImageDrawable(getResources().getDrawable(R.drawable.ic_rarity_uncommon));
                break;
            case "Rare":
                imgRaridade.setImageDrawable(getResources().getDrawable(R.drawable.ic_rarity_rare));
                break;
            case "Mythic Rare":
                imgRaridade.setImageDrawable(getResources().getDrawable(R.drawable.ic_rarity_mythic));

        }
/*
        if(iFragOperations.getDeck() != null && cardsHandler.cardExistsInDeck(mtgCard, iFragOperations.getDeck())){ //Se o card estiver sendo mostrado dentro do deck, não é necessário verificar se ele existe na wishlist!
            layDeck.setVisibility(View.VISIBLE);
            laySingle.setVisibility(View.GONE);
            txtQtdCards.setText(String.valueOf(mtgCard.getQuantity()));
        }else{
        */
        if (iFragOperations.requisitarDatabaseCards().cardExistsInWishList(mtgCard)) {
            wishCard();
        } else {
            notWishedCard();
        }
        // }



    }


    public void setImagemCarta(){

        ViewTarget<ImageView, Drawable> into = Glide
                .with(getContext())
                .load(CardImageLoader.carregarImagem(getContext(), mtgCard.getName()))
                .load(mtgCard.getImageUrl())
                .addListener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                        System.out.println("TENTANDO CARREGAR A DRAWABLE");
                        System.out.println("    O RESOURCE É INVÁLIDO");
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                        System.out.println("TENTANDO CARREGAR A DRAWABLE");
                        if(resource != null){
                            System.out.println("    O RESOURCE É VÁLIDO");
                            CardImageLoader.salvarCartaImagem(getActivity(),((BitmapDrawable)resource).getBitmap(),(mtgCard.getName() + mtgCard.getSet()), ControleConstantes.DIR_IMAGENS_CARTA_CACHE);
                        }
                        return false;
                    }
                })
                .into(imgCarta);
    }

    public void setLegalidades(){
        if (mtgCard.getLegalities() != null) {
            //legalidadesLista.setAdapter(new LegalityAdapter(getContext(), mtgCard.getLegalities()));
            LayoutInflater inflater = LayoutInflater.from(getContext());
            View legalidadeLinha;
            TextView txtLegalidade;
            ImageView imgLegalidade;


            for(Legality legality : mtgCard.getLegalities()){
                legalidadeLinha = inflater.inflate(R.layout.row_legality, null);

                legalidadesLista.addView(legalidadeLinha);

                txtLegalidade = (TextView) legalidadeLinha.findViewById(R.id.txt_legalidade);
                imgLegalidade = (ImageView) legalidadeLinha.findViewById(R.id.img_legalidade);

                txtLegalidade.setText(legality.getFormat());

                switch (legality.getLegality()){
                    case "Legal":
                        imgLegalidade.setImageDrawable(getContext().getResources().getDrawable(R.drawable.ic_ok_verde));
                        break;
                    case "Banned":
                        imgLegalidade.setImageDrawable(getContext().getResources().getDrawable(R.drawable.ic_partidas_lose));
                        break;
                    case "Restricted":
                        imgLegalidade.setImageDrawable(getContext().getResources().getDrawable(R.drawable.ic_restrict));
                }
            }
        }
    }


    public void definirComoCapa(){
        iFragOperations.setThumbDeck(mtgCard);
    }



    public void popupMaisOpcoes(){
        PopupMenu config = new PopupMenu(getContext(),btnCardMaisOpcoes);
        final boolean cardJaECapa;

        MenuInflater inflater = config.getMenuInflater();

        if(iFragOperations.getActivityId() == ControleConstantes.ACT_ID_LISTA_DESEJOS || iFragOperations.getActivityId() == ControleConstantes.ACT_ID_BUSCA_CARTAS) {
            inflater.inflate(R.menu.popup_card_no_deck, config.getMenu());
            config.show();

            config.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem item) {
                    switch (item.getItemId()) {
                        case R.id.popup_adicionar_deck:
                            alertAdicionarCartaDeckMainBoard();
                            break;
                        case R.id.popup_editar_qtd:
                            alertEditarQuantidade(null);
                    }
                    return false;
                }
            });
        }else if (iFragOperations.getActivityId() == ControleConstantes.ACT_ID_DECK){


            inflater.inflate(R.menu.popup_card_deck, config.getMenu());
            config.show();


            cardJaECapa = (mtgCard.getName() + mtgCard.getSet()).equals(iFragOperations.requisitarDatabasedeck().retornarThumb(iFragOperations.getDeck()));

            if(cardJaECapa){  //Se o nome da thumb que eu estiver tentando inserir for o mesmo nome já armazenado, então pare imediatamente. Estou reconfigurando a mesma thumb porquê?
               MenuItem menuItem = config.getMenu().findItem(R.id.popup_usar_como_capa);
                SpannableString s = new SpannableString(menuItem.getTitle());
                s.setSpan(new ForegroundColorSpan(getContext().getResources().getColor(R.color.cinzaClaro)), 0, s.length(), 0);
                menuItem.setTitle(s);
            }


                config.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem item) {
                    switch(item.getItemId()){
                        case R.id.popup_editar_qtd:
                            alertEditarQuantidade(iFragOperations.getDeck());
                            break;
                        case R.id.popup_side_main:
                            alertEditarCardSideMain();
                            break;
                        case R.id.popup_usar_como_capa:
                            if(!cardJaECapa){
                                definirComoCapa();
                            }

                            break;
                        case R.id.popup_remover_deck:
                            alertExcluirCarta();
                            break;

                    }
                    return false;
                }
            });

        }
    }


    public void wishCard() {

        cardWished = true;
        btnWishCard.setImageDrawable(getResources().getDrawable(R.drawable.ic_presente_branco));
    }

    public void notWishedCard() {
        cardWished = false;
        btnWishCard.setImageDrawable(getResources().getDrawable(R.drawable.ic_main_presente));
    }






    public void alertExcluirCarta(){

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = getActivity().getLayoutInflater().inflate(R.layout.dialog_simples_padrao, null);

        TextView título = (TextView) view.findViewById(R.id.txt_alert_padrao_titulo);
        TextView corpoMensagem = (TextView) view.findViewById(R.id.txt_alert_padrao_texto);

        ImageView cancelar = (ImageView) view.findViewById(R.id.img_btn_voltar);
        ImageView ok = (ImageView) view.findViewById(R.id.img_btn_ok);

        builder.setView(view);
        auxDialog = builder.create();
        auxDialog.getWindow().setBackgroundDrawable(getContext().getResources().getDrawable(R.color.transparente));

        título.setText(getString(R.string.AlertPadrãoConfirmaExcluirCartaTítulo));
        corpoMensagem.setText(String.format(getString(R.string.AlertPadrãoConfirmaExcluirCartaCorpo), mtgCard.getName(), iFragOperations.getDeck().getNome()));
        //auxDialog.getWindow().setBackgroundDrawable(getContext().getResources().getDrawable(R.color.transparente));

        cancelar.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                auxDialog.dismiss();
            }
        });

        ok.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {

                cardDeveSerSalvo = false;
                CardImageLoader.limparImagemDoCache(getContext(), (mtgCard.getName() + mtgCard.getSet()), ControleConstantes.DIR_IMAGENS_CARTA);

                String mensagem = String.format(getResources().getString(R.string.ToastCardRemovido), mtgCard.getName(), iFragOperations.getDeck().getNome());
                Toast.makeText(getContext(), mensagem, Toast.LENGTH_SHORT).show();

                iFragOperations.removeCardFromList(mtgCard);



                auxDialog.dismiss();
            }
        });

        auxDialog.show();
    }



    public void alertEditarQuantidade(@Nullable final Deck deck){

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        View view = getActivity().getLayoutInflater().inflate(R.layout.dialog_card_editar_qtd, null);
        builder.setView(view);
        auxDialog = builder.create();

        final TextView txtNomeCard, txtQtdCard, txtSetCard;
        final ImageView btnAdd, btnSub;
        final ImageView btnCancelar, btnOk;

        txtNomeCard = (TextView) view.findViewById(R.id.txt_add_card_titulo_carta);
        txtQtdCard = (TextView) view.findViewById(R.id.txt_add_card_qtd_carta);
        txtSetCard = (TextView) view.findViewById(R.id.txt_card_set);
        btnAdd = (ImageView) view.findViewById(R.id.img_mais);
        btnSub = (ImageView) view.findViewById(R.id.img_menos);
        btnOk = (ImageView) view.findViewById(R.id.img_btn_ok);
        btnCancelar = (ImageView) view.findViewById(R.id.img_btn_voltar);

        txtQtdCard.setText(String.valueOf(mtgCard.getQuantity()));
        txtNomeCard.setText(mtgCard.getName());
        txtSetCard.setText(mtgCard.getSetName());
        final int qtd[] = new int[1];
        qtd[0] = mtgCard.getQuantity();

        auxDialog.getWindow().setBackgroundDrawable(getContext().getResources().getDrawable(R.color.transparente));


        if(mtgCard.getQuantity() < 1)
            mtgCard.setQuantity(1);
        btnSub.setVisibility(View.VISIBLE);

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                qtd[0] ++;
                txtQtdCard.setText(String.valueOf(qtd[0]));
                if(qtd[0] == 2)
                    btnSub.setVisibility(View.VISIBLE);
            }
        });

        btnSub.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(qtd[0] > 1)
                    qtd[0]--;
                if(qtd[0] == 1){
                    btnSub.setVisibility(View.INVISIBLE);
                }

                txtQtdCard.setText(String.valueOf(qtd[0]));
            }
        });

        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mtgCard.setQuantity(qtd[0]);
                txtQtdCards.setText(String.valueOf(mtgCard.getQuantity()));

                if(deck == null){
                    iFragOperations.requisitarDatabaseCards().editCardWishListGlobal(mtgCard);
                    Toast.makeText(getActivity(), String.format(getResources().getString(R.string.EditarQtdDeckSucesso), mtgCard.getName()), Toast.LENGTH_LONG).show();
                }else {

                    iFragOperations.requisitarDatabaseCards().editCardDeck(mtgCard, deck.getDeck());

                    iFragOperations.refreshPagerCards();
                    Toast.makeText(getActivity(), String.format(getResources().getString(R.string.EditarQtdDeckSucesso), mtgCard.getName()), Toast.LENGTH_LONG).show();
                }
                auxDialog.dismiss();
            }
        });

        btnCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                auxDialog.dismiss();
            }
        });

        auxDialog.show();

    }





    public void alertEditarCardSideMain(){

        final AlertDialog dialog;
        final int[] qtdSide = new int[1];
        final int[] qtdMain = new int[1];

        final MtgCard auxCard = mtgCard;

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = getActivity().getLayoutInflater().inflate(R.layout.dialog_main_side, null);

        builder.setView(view);
        dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(getContext().getResources().getDrawable(R.color.transparente));


        TextView txtCardName, txtCardSet;
        ImageView imgBtnOk, imgBtnCancelar;
        ImageView imgBtnMais, imgBtnMenos;
        final TextView txtQtdMain, txtQtdSide;


        imgBtnOk = (ImageView) view.findViewById(R.id.img_btn_ok);
        imgBtnCancelar = (ImageView) view.findViewById(R.id.img_btn_voltar);
        txtQtdMain = (TextView) view.findViewById(R.id.txt_card_mainboard_qtd);
        txtQtdSide = (TextView) view.findViewById(R.id.txt_card_sideboard_qtd);
        imgBtnMais = (ImageView) view.findViewById(R.id.img_btn_mais);
        imgBtnMenos = (ImageView) view.findViewById(R.id.img_btn_menos);
        txtCardName = (TextView) view.findViewById(R.id.txt_card_name);
        txtCardSet = (TextView) view.findViewById(R.id.txt_card_set);


        imgBtnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                boolean necessarioExcluirCarta = false;

                auxCard.setSideBoard(true);
                auxCard.setMainBoard(false);
                auxCard.setMaybeboard(false);
                auxCard.setQuantity(qtdSide[0]);
                if(qtdSide[0] == 0){
                    iFragOperations.requisitarDatabaseCards().removeCardDeck(auxCard, iFragOperations.getDeck());
                    if(mtgCard.isSideBoard())
                        necessarioExcluirCarta = true;
                }else{
                    if(iFragOperations.requisitarDatabaseCards().cardExistsInDeck(auxCard, iFragOperations.getDeck())) {
                        iFragOperations.requisitarDatabaseCards().editCardDeck(auxCard, iFragOperations.getDeck());
                    }
                    else {
                        iFragOperations.requisitarDatabaseCards().addCardDeck(auxCard, iFragOperations.getDeck());
                    }

                    if(mtgCard.isSideBoard()) {
                        mtgCard.setQuantity(auxCard.getQuantity());
                        txtQtdCards.setText(String.valueOf(mtgCard.getQuantity()));
                    }

                }


                auxCard.setSideBoard(false);
                auxCard.setMainBoard(true);
                auxCard.setMaybeboard(false);
                auxCard.setQuantity(qtdMain[0]);
                if(qtdMain[0] == 0){
                    iFragOperations.requisitarDatabaseCards().removeCardDeck(auxCard, iFragOperations.getDeck());
                    if(mtgCard.isMainBoard())
                        necessarioExcluirCarta = true;
                } else{
                    if(iFragOperations.requisitarDatabaseCards().cardExistsInDeck(auxCard, iFragOperations.getDeck())) {
                        iFragOperations.requisitarDatabaseCards().editCardDeck(auxCard, iFragOperations.getDeck());
                    }
                    else {
                        iFragOperations.requisitarDatabaseCards().addCardDeck(auxCard, iFragOperations.getDeck());
                    }

                    if(mtgCard.isMainBoard()) {
                        mtgCard.setQuantity(auxCard.getQuantity());
                        txtQtdCards.setText(String.valueOf(mtgCard.getQuantity()));
                    }
                }

                Toast.makeText(getActivity(), String.format(getResources().getString(R.string.ToastDeckEditado), auxCard.getName()), Toast.LENGTH_SHORT).show();

                if(necessarioExcluirCarta) {
                    // iFragOperations.removeCardFromList(mtgCard);
                }

                iFragOperations.refreshPagerCards();

                dialog.dismiss();

            }
        });

        imgBtnCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        imgBtnMais.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(qtdSide[0] > 0){
                    qtdSide[0]--;
                    qtdMain[0]++;
                    txtQtdMain.setText(String.valueOf(qtdMain[0]));
                    txtQtdSide.setText(String.valueOf(qtdSide[0]));
                }
            }
        });

        imgBtnMenos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(qtdMain[0] > 0){
                    qtdSide[0]++;
                    qtdMain[0]--;
                    txtQtdMain.setText(String.valueOf(qtdMain[0]));
                    txtQtdSide.setText(String.valueOf(qtdSide[0]));
                }
            }
        });


        qtdMain[0] = iFragOperations.requisitarDatabaseCards().retornarQuantidadeCartasMain(iFragOperations.getDeck(), mtgCard);
        qtdSide[0] = iFragOperations.requisitarDatabaseCards().retornarQuantidadeCartasSide(iFragOperations.getDeck(), mtgCard);

        txtCardName.setText(mtgCard.getName());
        txtCardSet.setText(mtgCard.getSetName());

        txtQtdMain.setText(String.valueOf(qtdMain[0]));
        txtQtdSide.setText(String.valueOf(qtdSide[0]));

        dialog.show();



    }




    public void alertAdicionarCartaWishList(){
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        View view = getActivity().getLayoutInflater().inflate(R.layout.dialog_add_card_wishlist, null);
        builder.setView(view);
        auxDialog = builder.create();
        auxDialog.getWindow().setBackgroundDrawable(getContext().getResources().getDrawable(R.color.transparente));


        final TextView txtNomeCard, txtQtdCard, txtSetCard;
        final ImageView btnAdd, btnSub;
        final ImageView btnCancelar, btnOk;


        txtNomeCard = (TextView) view.findViewById(R.id.txt_add_card_titulo_carta);
        txtSetCard = (TextView) view.findViewById(R.id.txt_card_set);
        txtQtdCard = (TextView) view.findViewById(R.id.txt_add_card_qtd_carta);
        btnAdd = (ImageView) view.findViewById(R.id.img_mais);
        btnSub = (ImageView) view.findViewById(R.id.img_menos);
        btnOk = (ImageView) view.findViewById(R.id.alert_btn_ok);
        btnCancelar = (ImageView) view.findViewById(R.id.alert_btn_cancelar);


        txtQtdCard.setText(String.valueOf(mtgCard.getQuantity()));
        txtNomeCard.setText(mtgCard.getName());
        txtSetCard.setText(mtgCard.getSetName());

        if(mtgCard.getQuantity() < 1)
            mtgCard.setQuantity(1);
        btnSub.setVisibility(View.VISIBLE);

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(mtgCard.getQuantity() == 1)
                    btnSub.setVisibility(View.VISIBLE);
                mtgCard.setQuantity(mtgCard.getQuantity() + 1);
                txtQtdCard.setText(String.valueOf(mtgCard.getQuantity()));

            }
        });

        btnSub.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mtgCard.setQuantity(mtgCard.getQuantity() == 1 ? 1 : mtgCard.getQuantity() - 1 );
                if(mtgCard.getQuantity() == 1){
                    btnSub.setVisibility(View.INVISIBLE);
                }

                txtQtdCard.setText(String.valueOf(mtgCard.getQuantity()));
            }
        });

        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                iFragOperations.requisitarDatabaseCards().addCardWishlistGlobal(mtgCard);
                Toast.makeText(getContext(), String.format(getResources().getString(R.string.AdicionarCardDesejos),String.valueOf(mtgCard.getQuantity()), mtgCard.getName()), Toast.LENGTH_LONG).show();
                wishCard();
                auxDialog.dismiss();
            }
        });

        btnCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                auxDialog.dismiss();
            }
        });


        auxDialog.show();
    }








    public void alertEditarObservacoes(){
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        View view = getActivity().getLayoutInflater().inflate(R.layout.dialog_card_obs_editar, null);
        builder.setView(view);
        auxDialog = builder.create();
        Button btnOk, btnCancelar;
        final EditText edtObservacoes;

        /*btnOk = (Button) view.findViewById(R.id.btn_ok);
        btnCancelar = (Button) view.findViewById(R.id.btn_cancelar);
        edtObservacoes = (EditText) view.findViewById(R.id.edit_dialog_card_obs);

        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mtgCard.setObservations(edtObservacoes.getText().toString());
                txtObservacoes.setText(mtgCard.getObservations());
                auxDialog.dismiss();
            }
        });

        btnCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                auxDialog.dismiss();
            }
        });

        edtObservacoes.setText(mtgCard.getObservations());
        */
        auxDialog.show();
    }









    public void alertAdicionarCartaDeckMainBoard(){

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        View view = getActivity().getLayoutInflater().inflate(R.layout.dialog_add_card_deck, null);
        builder.setView(view);
        deckDialog = builder.create();
        deckDialog.getWindow().setBackgroundDrawable(getContext().getResources().getDrawable(R.color.transparente));

        final TextView txtCardName, txtCardSet;
        ImageView btnOk, btnCancelar;
        final CompactDeck[] compactDecks;


        txtCardName = (TextView) view.findViewById(R.id.txt_card_name);
        txtCardSet = (TextView) view.findViewById(R.id.txt_card_set);

        rvMiniDecks = (RecyclerView) view.findViewById(R.id.rv_mini_decks);

        //txtAddDeck = (TextView) view.findViewById(R.id.txt_add_deck_mini_deck);

        btnOk = (ImageView) view.findViewById(R.id.img_btn_ok);
        btnCancelar = (ImageView) view.findViewById(R.id.img_btn_voltar);


        compactDecks = iFragOperations.requisitarDatabasedeck().retornarCompactDecks();
        for(CompactDeck compactDeck : compactDecks){
            iFragOperations.requisitarDatabaseCards().retornarCompactDecksComQuantidadeDeCarta(compactDeck, mtgCard);
        }

        rvMiniDecks.setAdapter(new RVAdapterMiniDeck(getContext(), compactDecks));
        rvMiniDecks.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));


        txtCardName.setText(mtgCard.getName());
        txtCardSet.setText(mtgCard.getSetName());

        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                boolean incrementarDeckSelecionado = false;
                final String nomeDeckSele[] = new String[2];

                int decksSelecionados = 0;

                for(CompactDeck compactDeck : compactDecks){

                        if(compactDeck.getAltMain() > 0){
                            mtgCard.setMainBoard(true);
                            mtgCard.setSideBoard(false);
                            mtgCard.setMaybeboard(false);
                            mtgCard.setQuantity(compactDeck.getAltMain());
                            iFragOperations.requisitarDatabaseCards().addCardDeck(mtgCard , compactDeck);
                            incrementarDeckSelecionado = true;
                        }
                        if(compactDeck.getAltSide() > 0){
                            mtgCard.setMainBoard(false);
                            mtgCard.setSideBoard(true);
                            mtgCard.setMaybeboard(false);
                            mtgCard.setQuantity(compactDeck.getAltSide());
                            iFragOperations.requisitarDatabaseCards().addCardDeck(mtgCard , compactDeck);
                            incrementarDeckSelecionado = true;
                        }
                        if (incrementarDeckSelecionado){
                            if(decksSelecionados < nomeDeckSele.length) {
                                nomeDeckSele[decksSelecionados] = compactDeck.getNome();
                            }
                            decksSelecionados++;
                            iFragOperations.requisitarDatabasedeck().atualizarContagemCartas(compactDeck, compactDeck.getAltMain(), compactDeck.getAltSide(), 0); //////// ALTERAR PARA RECEBER O VALOR EM DINHEIRO DAS CARTAS ENTRANDO!
                        }
                    incrementarDeckSelecionado = false;
                }

                String mensagem = getResources().getString(R.string.AdicionarCardDecksFalha);

                if(decksSelecionados == 1)
                    mensagem =  String.format(getResources().getString(R.string.AdicionarCardDeckSucesso), mtgCard.getName(), nomeDeckSele[0]);
                else if(decksSelecionados == 2)
                    mensagem = String.format(getResources().getString(R.string.AdicionarCardDoisDecksSucesso), mtgCard.getName(), nomeDeckSele[0], nomeDeckSele[1]);
                else if(decksSelecionados> 2)
                    mensagem = String.format(getResources().getString(R.string.AdicionarCardMuitosDecksSucesso), mtgCard.getName(), nomeDeckSele[0], String.valueOf(decksSelecionados - 1));

                Toast.makeText(getContext(), mensagem , Toast.LENGTH_LONG).show();

                deckDialog.dismiss();
            }
        });


        btnCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deckDialog.dismiss();
            }
        });

        deckDialog.show();
    }




    public void setFragMtgCard(MtgCard mtgCard) {
        this.mtgCard = mtgCard;
        Log.d(TAG, String.format("Carregada %s (%s) - Artista: %s",  mtgCard.getName(), mtgCard.getSetName(), mtgCard.getArtist()));
    }



    public static FragDetalhesCarta newInstance() {
        return new FragDetalhesCarta();
    }




    @Override
    public void onItemClicked(Object item) {

    }

    @Override
    public void onItemRemoved(Object item) {

    }

    @Override
    public void onItemSelected() {

    }

    @Override
    public void onItemCalledActivity(Object item) {

    }

    @Override
    public void onItemLongClicked(Object item) {

    }

    @Override
    public void onMultipleOptionsActivated() {

    }


    // ASYNC TASKS ---------------------------------------------------------------------------------







}
