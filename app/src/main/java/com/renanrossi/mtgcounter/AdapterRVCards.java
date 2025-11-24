package com.renanrossi.mtgcounter;

import android.content.ClipData;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.AsyncTask;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.util.ArrayList;


public class AdapterRVCards extends RecyclerView.Adapter<AdapterRVCards.MyViewHolder> {


    Context context;
    ArrayList <MtgCard> cards;
    TestCardsOperations cardsOperations;

    RecyclerView cardsHand;


    public AdapterRVCards(Context context, ArrayList <MtgCard> cards, TestCardsOperations cardsOperations){
        this.context = context;
        this.cards = cards;
        this.cardsOperations = cardsOperations;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }
/*
    @Override
    public int getItemViewType(int position) {
        return position;
    }
*/
    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View v = inflater.inflate(R.layout.row_card_playtest, parent, false);

        return new MyViewHolder(v);
    }

    @Override
    public void onViewAttachedToWindow(MyViewHolder holder) {
        System.out.println("(CardImageLoader) onViewAttachedToWindow - A view " + holder.txtTituloCard.getText() + " foi anexada á rv!");
        holder.retrieveCardImageTask = new RetrieveCardImageTask(holder.card, holder);
        holder.retrieveCardImageTask.execute();
    }

    @Override
    public void onViewRecycled(MyViewHolder holder) {
        System.out.println("(AdapterRVCards) onViewDetachedFromWindow - Reciclei a seguinte view: " + holder.txtTituloCard.getText());
        super.onViewRecycled(holder);
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        final MtgCard card = cards.get(position);
        holder.card = card;
        holder.txtTituloCard.setText(card.getName());
        holder.txtTextCard.setText(card.getText());
        if(card.getHeaderType().equals(ECardTypes.Creature))
            holder.txtPTCard.setText(String.format(context.getResources().getString(R.string.ForcaResistencia), card.getPower(), card.getToughness()));
        cardsOperations.setCardTouchOperations(holder);
    }

    @Override
    public int getItemCount() {
        return cards.size();
    }

    @Override
    public void onViewDetachedFromWindow(MyViewHolder holder) {
       // if(holder.retrieveCardImageTask != null)
       //     holder.retrieveCardImageTask.cancel(true);
        System.out.println("(AdapterRVCards) onViewDetachedFromWindow - Desliguei a seguinte view: " + holder.txtTituloCard.getText());
        super.onViewDetachedFromWindow(holder);
    }

    @Override
    public void onAttachedToRecyclerView(RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        cardsHand = recyclerView;
    }

    public ArrayList <MtgCard> getCards(){
        return this.cards;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder{

        TextView txtTituloCard, txtTextCard, txtPTCard;
        ImageView imgCard;
        boolean tapped = false;
        int contadores = 0;
        TextView txtContador;
        RetrieveCardImageTask retrieveCardImageTask;
        MtgCard card;

        private MyViewHolder(View itemView) {
            super(itemView);
            txtTituloCard = (TextView) itemView.findViewById(R.id.txt_card_title);
            txtTextCard = (TextView) itemView.findViewById(R.id.txt_card_text);
            txtPTCard = (TextView) itemView.findViewById(R.id.txt_card_power_tough);
            imgCard = (ImageView) itemView.findViewById(R.id.img_card);
        }
    }


    // ASYNCTASKS =============================================================================================================
    private class RetrieveCardImageTask extends AsyncTask<Void, Void, Void> {

        String cardName, cardEdition, cardUrl;
        ImageView imgCarta;
        Bitmap bitmap;

        public RetrieveCardImageTask(MtgCard card, MyViewHolder holder){
            cardName = card.getName();
            cardEdition = card.getSet();
            cardUrl = card.getImageUrl();
            imgCarta = holder.imgCard;
        }

        @Override
        protected Void doInBackground(Void... params) {

            bitmap = CardImageLoader.carregarImagem(context, (cardName + cardEdition));
            if(bitmap == null)
                this.cancel(true);

            return null;
        }

        @Override
        protected void onPreExecute() {
            //imgLoadingCarta.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_mtgc));
            //imgLoadingCarta.startAnimation(AnimationUtils.loadAnimation(context, R.anim.ic_loading_rotating));
        }

        @Override
        protected void onPostExecute(Void aVoid) {
                //animateCardImage();
                imgCarta.setImageBitmap(bitmap);
                imgCarta.startAnimation(AnimationUtils.loadAnimation(context, R.anim.ic_fadeout));
                //imgLoadingCarta.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.lay_fadein));
                //imgLoadingCarta.setImageDrawable(null);
                //imgLoadingCarta.setVisibility(GONE);
                //cardImagehasLoaded = true;
        }

        @Override
        protected void onCancelled(Void aVoid) {
            System.out.println("(AdapterRVCards) onCancelled - A imagem da carta " +  cardName +" não foi baixada! código ");
            super.onCancelled(aVoid);
        }
    }
}
