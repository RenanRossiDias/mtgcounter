package com.renanrossi.mtgcounter;


import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.ClipData;
import android.content.Context;
import android.media.Image;
import android.support.v4.app.FragmentTransaction;
import android.support.v7.widget.RecyclerView;
import android.view.DragEvent;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;


public class TestCardsOperations{

    RecyclerView viewCardsHand;
    RelativeLayout viewCardsField;
    RelativeLayout viewDeckBackground;
    RecyclerView viewCardsDeck;

    ImageView imgDeckOptionsBtn;

    Context context;
    AnimatorSet drawAnim;

    ArrayList<MtgCard> cardsDeck;
    ArrayList<MtgCard> cardDeck;
    ArrayList<MtgCard> cardsHand;
    ArrayList<MtgCard> cardsField;
    ArrayList<AdapterRVCards.MyViewHolder> cardsFieldHolder;

    TextView txtQtdCardsHand, txtQtdCardsDeck, txtQtdCardsField;
    ImageView imgCardBack;

    MtgCard LAST_DRAGED_CARD;
    View LAST_PARENT_VIEW;
    View ACTUAL_DRAGGING_VIEW;
    AdapterRVCards.MyViewHolder ACTUAL_VIEW_HOLDER;
    int LAST_DECK_LAYOUT_WIDTH;


    int larguraTela, alturaTela;
    boolean deckIsDisplayed = false;
    boolean deckIsSearching = false;
    boolean processingOCEvent = false;


    IPlayTest iPlayTest;

    public TestCardsOperations(Context context,
                               int larguraTela,
                               int alturaTela,
                               ImageView imgDeckOptionsBtn,
                               RecyclerView viewCardsHand,
                               RelativeLayout viewCardsField,
                               RecyclerView viewCardsDeck,
                               ArrayList<MtgCard> cardsDeck,
                               ArrayList<MtgCard> cardDeck,
                               ArrayList<MtgCard> cardsHand,
                               ArrayList<MtgCard> cardsField,
                               ArrayList<AdapterRVCards.MyViewHolder> cardsFieldHolder,
                               RelativeLayout viewDeckBackground,
                               TextView txtQtdCardsHand,
                               TextView txtQtdCardsDeck,
                               TextView txtQtdCardsField,
                               ImageView imgCardBack
    ){
        this.context = context;
        this.larguraTela = larguraTela;
        this.alturaTela = alturaTela;
        this.imgDeckOptionsBtn = imgDeckOptionsBtn;
        this.viewCardsHand = viewCardsHand;
        this.viewCardsField = viewCardsField;
        this.viewCardsDeck = viewCardsDeck;
        this.cardsDeck = cardsDeck;
        this.cardDeck = cardDeck;
        this.cardsHand = cardsHand;
        this.cardsField = cardsField;
        this.cardsFieldHolder = cardsFieldHolder;
        this.viewDeckBackground = viewDeckBackground;
        this.txtQtdCardsDeck = txtQtdCardsDeck;
        this.txtQtdCardsHand = txtQtdCardsHand;
        this.txtQtdCardsField = txtQtdCardsField;
        this.imgCardBack = imgCardBack;

        iPlayTest = (IPlayTest) viewCardsField.getContext();

    }



    public void setCardTouchOperations(final AdapterRVCards.MyViewHolder holder) {
        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                drag(v, holder.getAdapterPosition(), holder.card, holder);
                return true;
            }
        });

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                System.out.println("(OnTouchListener) - singletap detectado!");
                cardPopupMenu(v, holder);
            }
        });

        holder.itemView.setOnTouchListener(new MyGestureListener(holder.itemView, holder, context));
    }


    public void refreshQtdInfos(){
        txtQtdCardsDeck.setText(String.valueOf(cardsDeck.size()));
        txtQtdCardsHand.setText(String.valueOf(cardsHand.size()));
        txtQtdCardsField.setText(String.valueOf(cardsField.size()));
    }

    public void cardPopupMenu(final View view, final AdapterRVCards.MyViewHolder holder){

        if(holder.itemView.getParent() == viewCardsDeck) {
            if(cardDeck.size() > 0 && !deckIsSearching) {
                quickDraw(processingOCEvent);
                refreshQtdInfos();
            }else{
                PopupMenu config = new PopupMenu(context,view);
                MenuInflater inflater = config.getMenuInflater();
                inflater.inflate(R.menu.popup_tela_teste_card_mao_opcoes, config.getMenu());
                config.show();
                config.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem item) {
                        switch (item.getItemId()){
                            case R.id.card_zoom:
                                zoomCard(holder.card);
                                break;
                        }
                        return false;
                    }
                });
            }
        }

        else if(holder.itemView.getParent() == viewCardsField){
            holder.itemView.bringToFront();
            PopupMenu config = new PopupMenu(context,view);
            MenuInflater inflater = config.getMenuInflater();

            inflater.inflate(R.menu.popup_tela_teste_card_campo_opcoes, config.getMenu());
            config.show();

            config.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem item) {

                    switch (item.getItemId()){
                        case R.id.card_virar:
                            tap(view, holder);
                            break;
                        case R.id.card_zoom:
                            if(holder.tapped)
                                MtgcAnimator.untapCard(view);
                            zoomCard(holder.card);
                            break;
                        case R.id.card_addcontador:
                            addMarcador(holder);
                            break;
                        case R.id.card_rmvcontador:
                            removerMarcador(holder);
                            break;
                    }

                    return false;
                }
            });
        }

        else if(holder.itemView.getParent() == viewCardsHand){

            PopupMenu config = new PopupMenu(context,view);
            MenuInflater inflater = config.getMenuInflater();
            inflater.inflate(R.menu.popup_tela_teste_card_mao_opcoes, config.getMenu());
            config.show();
            config.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem item) {
                    switch (item.getItemId()){
                        case R.id.card_zoom:
                            zoomCard(holder.card);
                            break;
                    }
                    return false;
                }
            });
        }

    }


    public void zoomCard(MtgCard card){
        iPlayTest.mostrarDetalhesCard(card);

    }



    public void tap(View cardView, AdapterRVCards.MyViewHolder holder){
        if(cardView.getParent() == viewCardsField) {
            if (holder.tapped) {
                MtgcAnimator.untapCard(cardView);
                holder.tapped = false;
            } else {
                MtgcAnimator.tapCard(cardView);
                holder.tapped = true;
            }
        }
    }

    public void scry(boolean animateScry){



        if(animateScry){
            if (!processingOCEvent && !deckIsSearching && cardDeck != null && cardDeck.size() == 0 && cardsDeck.size() > 0) {
                System.out.println("(TelaPlayTest) OnTouchListener, itemView ACTION DOWN - Evento capturado!");

                processingOCEvent = true;
                displayDeck();
                checkImgCardBack();
                viewCardsDeck.setBackgroundDrawable(context.getResources().getDrawable(R.drawable.ic_cardback));

                drawAnim = MtgcAnimator.rotateFlipCard(viewCardsDeck, 180, 90, 200, new AccelerateInterpolator());

                drawAnim.addListener(new Animator.AnimatorListener() {
                    @Override
                    public void onAnimationStart(Animator animation) {

                    }

                    @Override
                    public void onAnimationEnd(Animator animation) {
                        cardDeck.add(0, cardsDeck.get(0));
                        viewCardsDeck.getAdapter().notifyItemInserted(0);
                        //MtgcAnimator.unZoomCard(viewCardsDeck, 400);
                       MtgcAnimator.rotateFlipCard(viewCardsDeck, 90, 0, 200, new DecelerateInterpolator()).start();
                        viewCardsDeck.setBackgroundDrawable(null);
                        processingOCEvent = false;
                        drawAnim.removeAllListeners();
                    }

                    @Override
                    public void onAnimationCancel(Animator animation) {
                        processingOCEvent = false;
                    }

                    @Override
                    public void onAnimationRepeat(Animator animation) {

                    }
                });

                //MtgcAnimator.zoomCard(viewCardsDeck, 0 , 0, 1.5f, 1.5f, 400);
                drawAnim.start();

            }
        }else {
            cardDeck.add(0, cardsDeck.get(0));
            viewCardsDeck.getAdapter().notifyItemInserted(0);
        }
    }

    public void quickDraw(boolean processingOCEvent){

        if(processingOCEvent){
            if( drawAnim != null )
                drawAnim.cancel();

            cardsHand.add(0, cardsDeck.remove(0));

            if(cardDeck.size() > 0){
                cardDeck.remove(0);
                viewCardsDeck.getAdapter().notifyItemRemoved(0);
            }

        }else {
            cardsDeck.remove(0);
            cardsHand.add(0, cardDeck.remove(0));
            viewCardsDeck.getAdapter().notifyItemRemoved(0);
        }

        viewCardsHand.getAdapter().notifyItemInserted(0);
        viewCardsHand.smoothScrollToPosition(0);

        checkImgCardBack();

    }

    public void restart(){

        cardsDeck.clear();
        cardDeck.clear();
        cardsHand.clear();
        cardsField.clear();
        cardsFieldHolder.clear();

        viewCardsDeck.removeAllViews();
        viewCardsHand.removeAllViews();
        viewCardsField.removeAllViews();

        if(deckIsSearching)
            minimizeDeck();

    }

    public void addMarcador(AdapterRVCards.MyViewHolder holder){
        if(holder.contadores == -1 && holder.txtContador != null){
            ((FrameLayout)holder.itemView).removeView(holder.txtContador);
            holder.txtContador = null;
        }
        else if(holder.txtContador == null){
            holder.txtContador = (TextView) LayoutInflater.from(context).inflate(R.layout.txt_marcador, (FrameLayout)holder.itemView, false);
            ((FrameLayout)holder.itemView).addView(holder.txtContador);
            holder.txtContador.setText(String.valueOf(++holder.contadores));
        }
        else{
            holder.txtContador.setText(String.valueOf(++holder.contadores));
        }
    }

    public void removerMarcador(AdapterRVCards.MyViewHolder holder){
        if(holder.contadores == 1 && holder.txtContador != null){
            ((FrameLayout)holder.itemView).removeView(holder.txtContador);
            holder.txtContador = null;
        }
        else if(holder.txtContador == null){
            holder.txtContador = (TextView) LayoutInflater.from(context).inflate(R.layout.txt_marcador, (FrameLayout)holder.itemView, false);
            ((FrameLayout)holder.itemView).addView(holder.txtContador);
            holder.txtContador.setText(String.valueOf(--holder.contadores));
        }
        else{
            holder.txtContador.setText(String.valueOf(--holder.contadores));
        }

    }

    public void turn(){

    }


    public void drag(View v, int cardPos, MtgCard card, AdapterRVCards.MyViewHolder holder){

        ClipData data = null;
        View.DragShadowBuilder shadowBuilder = new View.DragShadowBuilder(v);

        ACTUAL_DRAGGING_VIEW = v;
        ACTUAL_VIEW_HOLDER = holder;

        if(v.getParent() == viewCardsHand) {

            LAST_DRAGED_CARD = card;
            LAST_PARENT_VIEW = viewCardsHand;
            data= ClipData.newPlainText("", "");
            v.startDrag(data,shadowBuilder,v,0);
            System.out.println("(TestCardsOperations) O DRAG card tem este valor: " + LAST_DRAGED_CARD.getName());

            viewCardsHand.removeView(v);
            cardsHand.remove(cardPos);
            viewCardsHand.getAdapter().notifyItemRemoved(cardPos);

            hideDeck();

        }else if(v.getParent() == viewCardsField){

            LAST_DRAGED_CARD = card;
            LAST_PARENT_VIEW = viewCardsField;
            data= ClipData.newPlainText("", "");
            v.startDrag(data,shadowBuilder,v,0);
            System.out.println("(TestCardsOperations) O DRAG card tem este valor: " + LAST_DRAGED_CARD.getName());

            cardsField.remove(card);
            cardsFieldHolder.remove(ACTUAL_VIEW_HOLDER);
            viewCardsField.removeView(v);

            hideDeck();


        }else if(v.getParent() == viewCardsDeck){

            LAST_DRAGED_CARD = card;
            LAST_PARENT_VIEW = viewCardsDeck;
            data= ClipData.newPlainText("", "");
            v.startDrag(data,shadowBuilder,v,0);
            System.out.println("(TestCardsOperations) O DRAG card tem este valor: " + LAST_DRAGED_CARD.getName());


            cardsDeck.remove(cardPos);
            if(deckIsSearching) {   //Se eu estiver procurando cartas no deck, logo a viewCardsDeck estará exibindo todas as minhas cartas.

                viewCardsDeck.removeView(v);
                viewCardsDeck.getAdapter().notifyItemRemoved(cardPos);
                minimizeDeck();
            }
            else {
                cardDeck.remove(0);
                viewCardsDeck.removeView(v);
                viewCardsDeck.getAdapter().notifyItemRemoved(cardPos);
            }
            checkImgCardBack();
        }

        refreshQtdInfos();

    }


    public boolean drop(View viewParent, DragEvent event) {

        View view = (View) event.getLocalState();


        if (viewParent == viewCardsField) {
            int acao = event.getAction();


            switch (acao) {
                case DragEvent.ACTION_DRAG_STARTED:
                    return true;
                case DragEvent.ACTION_DRAG_ENTERED:
                    return true;
                case DragEvent.ACTION_DROP:

                    int x = (int) event.getX() - (view.getWidth() / 2);
                    int y = (int) event.getY() - (view.getHeight() / 2);

                    RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(view.getLayoutParams());
                    params.setMargins(x, y, 0, 0);

                    System.out.println("(TestCardsOperations) O DROP card tem este valor: " + LAST_DRAGED_CARD.getName());

                    cardsField.add(LAST_DRAGED_CARD);
                    cardsFieldHolder.add(ACTUAL_VIEW_HOLDER);
                    viewCardsField.addView(view, params);

                    hideDeck();
                    refreshQtdInfos();
                    return true;

                case DragEvent.ACTION_DRAG_ENDED:

                    if( !event.getResult()) {
                        System.out.println("(TestCardsOperations) O DROP card tem este valor: " + LAST_DRAGED_CARD.getName() + " e o resultado É FALSO!!!!!!!!!!!!!!!!!");
                        undoDrop();
                    }
                    return true;

            }


        }else if(viewParent == viewCardsHand){
            int acao = event.getAction();


            switch (acao) {
                case DragEvent.ACTION_DRAG_STARTED:
                    return true;
                case DragEvent.ACTION_DRAG_ENTERED:

                    return true;
                case DragEvent.ACTION_DROP:
                    System.out.println("(TestCardsOperations) O DROP card tem este valor: " + LAST_DRAGED_CARD.getName());
                    cardsHand.add(0,LAST_DRAGED_CARD);
                    viewCardsHand.getAdapter().notifyItemInserted(0);
                    viewCardsHand.smoothScrollToPosition(0);

                    hideDeck();
                    refreshQtdInfos();
                    return true;

            }

        }else if (viewParent == viewCardsDeck){
            int acao = event.getAction();

            switch (acao) {
                case DragEvent.ACTION_DRAG_STARTED:
                    return true;

                case DragEvent.ACTION_DRAG_ENTERED:

                    displayDeck();
                    System.out.println("(TestCardsOperations) Acessado o local de drop para o Deck!");
                    return true;

                case DragEvent.ACTION_DROP:
                    System.out.println("(TestCardsOperations) O DROP card tem este valor: " + LAST_DRAGED_CARD.getName());
                    view.invalidate();
                    System.out.println("(TestCardsOperations) Tentando adicionar uma carta de volta para o deck!");
                    if(deckIsSearching){
                        System.out.println("(TestCardsOperations) DeckIsDisplayed");
                        cardsDeck.add(0, LAST_DRAGED_CARD);
                        viewCardsDeck.getAdapter().notifyItemInserted(0);
                        viewCardsDeck.smoothScrollToPosition(0);
                    }else {
                        System.out.println("(TestCardsOperations) !DeckIsDisplayed");
                        cardsDeck.add(0, LAST_DRAGED_CARD);
                        //cardsDeck.add((cardDeck.size() == 1 ? 1 : 0), LAST_DRAGED_CARD);
                    }

                    checkImgCardBack();
                    refreshQtdInfos();
                    return true;

            }

        }

        return false;
    }



    public void undoDrop(){
        if(LAST_PARENT_VIEW == viewCardsHand){
            cardsHand.add(LAST_DRAGED_CARD);
            viewCardsHand.getAdapter().notifyItemInserted(0);
            viewCardsHand.smoothScrollToPosition(0);
        }else if(LAST_PARENT_VIEW == viewCardsField){
            viewCardsField.addView(ACTUAL_DRAGGING_VIEW);
            cardsFieldHolder.add(ACTUAL_VIEW_HOLDER);
            cardsField.add(LAST_DRAGED_CARD);
        }else if(LAST_PARENT_VIEW == viewCardsDeck){
            cardsDeck.add(0, LAST_DRAGED_CARD);
            cardDeck.add(0, LAST_DRAGED_CARD);
            viewCardsDeck.getAdapter().notifyItemInserted(0);
        }

        checkImgCardBack();
        refreshQtdInfos();
    }

    public void buscar(){
        if(cardsDeck.size()>0) {
            maximizeDeck();
        }
    }

    public void embaralhar(ArrayList <MtgCard> mtgCard){
        Collections.shuffle(mtgCard);
    }

    public void minimizeDeck(){

        imgDeckOptionsBtn.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_dots_vert_branco));

        viewCardsDeck.setAdapter(new AdapterRVCards(viewCardsDeck.getContext(), cardDeck, this));

        viewCardsDeck.getLayoutParams().width = LAST_DECK_LAYOUT_WIDTH;
        viewCardsDeck.requestLayout();
        // viewCardsDeck.setOverScrollMode(RecyclerView.OVER_SCROLL_NEVER);
        hideDeck();

        deckIsSearching = false;
    }


    public void maximizeDeck(){


        if(cardDeck.size() > 0) {  //E se eu tiver uma carta em modo scry, então remova ela do modo scry.
            cardDeck.remove(0);
        }

        imgDeckOptionsBtn.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_versus));

        viewCardsDeck.setAdapter(new AdapterRVCards(viewCardsDeck.getContext(), cardsDeck, this));

        LAST_DECK_LAYOUT_WIDTH = viewCardsDeck.getLayoutParams().width;
        viewCardsDeck.getLayoutParams().width = RecyclerView.LayoutParams.MATCH_PARENT;
        viewCardsDeck.requestLayout();
        // viewCardsDeck.setOverScrollMode(RecyclerView.OVER_SCROLL_ALWAYS);
        displayDeck();

        deckIsSearching = true;
    }


    public void displayDeck(){
        if(!deckIsDisplayed) {
            MtgcAnimator.showDeck(viewCardsDeck, viewCardsDeck.getHeight());
            MtgcAnimator.showDeck(viewDeckBackground, viewCardsDeck.getHeight());
            deckIsDisplayed = true;
        }
    }

    public void hideDeck(){
        if(deckIsDisplayed) {
            MtgcAnimator.hideDeck(viewCardsDeck);
            MtgcAnimator.hideDeck(viewDeckBackground);
            deckIsDisplayed = false;
        }
    }

    public void checkImgCardBack(){
        if(cardsDeck.size() == 0 || (cardsDeck.size() == 1 && processingOCEvent)){
            imgCardBack.setImageDrawable(null);
        }else if (cardsDeck.size() > 0 && cardDeck.size() == 0){
            imgCardBack.setImageDrawable(viewCardsDeck.getContext().getResources().getDrawable(R.drawable.ic_cardback));
        }
    }


    class MyGestureListener extends GestureDetector.SimpleOnGestureListener implements View.OnTouchListener
    {
        Context context;
        View view;
        AdapterRVCards.MyViewHolder holder;
        GestureDetector gDetector;

        public MyGestureListener()
        {
            super();
        }

        public MyGestureListener(View view, AdapterRVCards.MyViewHolder holder, Context context) {
            this(view, holder, context, null);
        }

        public MyGestureListener(View view, AdapterRVCards.MyViewHolder holder, Context context, GestureDetector gDetector) {

            if(gDetector == null)
                gDetector = new GestureDetector(context, this);


            this.view = view;
            this.holder = holder;
            this.context = context;
            this.gDetector = gDetector;
        }


        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            System.out.println("(OnTouchListener) - fling detectado!");

            tap(view, holder);
            //return true;
            return super.onFling(e1, e2, velocityX, velocityY);
        }


        public boolean onTouch(View v, MotionEvent event) {

            // Within the MyGestureListener class you can now manage the event.getAction() codes.

            // Note that we are now calling the gesture Detectors onTouchEvent. And given we've set this class as the GestureDetectors listener
            // the onFling, onSingleTap etc methods will be executed.
            return gDetector.onTouchEvent(event);
        }


        public GestureDetector getDetector()
        {
            return gDetector;
        }
    }
}
