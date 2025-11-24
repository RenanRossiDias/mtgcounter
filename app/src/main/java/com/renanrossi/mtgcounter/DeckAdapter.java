package com.renanrossi.mtgcounter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;


public class DeckAdapter extends RecyclerView.Adapter<DeckAdapter.MyViewHolder> {

    private static ArrayList<Deck> decks;
    private Context context;

    public DeckAdapter(Context context, ArrayList<Deck> decks) {
        DeckAdapter.decks = decks;
        this.context = context;

    }

    @Override
    public DeckAdapter.MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        LayoutInflater inflater = LayoutInflater.from(parent.getContext());

        View v = inflater.inflate(R.layout.frag_deck, parent, false);

        return new DeckAdapter.MyViewHolder(v);
    }


    @Override
    public void onBindViewHolder(DeckAdapter.MyViewHolder holder, int position) {

        Deck aux = decks.get(position);

        if(position == 0){

        }

        holder.txtNome.setText(aux.getNome());
        holder.txtFormato.setText(context.getResources().getString(aux.getFormato().getStringFormatoId()));
        holder.txtPartidas.setText(String.format(context.getResources().getString(R.string.DeUmtotalDe),
                aux.getPartidasGanhas(),
                aux.getPartidasJogadas()));
        holder.txtDataCria.setText(aux.getDataCriaçãoDeck());
        holder.imgDeckFavorito.setImageDrawable((aux.isDeckFavorito() ? context.getResources().getDrawable(R.drawable.ic_star_whte) : context.getResources().getDrawable(R.drawable.ic_hollow_star_cinza)));

        char[] coresDeck = decks.get(position).getCores();

        for (byte i = 0, c = 0; i < aux.getQtdCores(); i++) {
            if (!(coresDeck[i] == '#')) {
                switch (++c) {
                    case 1:
                        holder.cor1.setVisibility(View.VISIBLE);
                        holder.cor1.setBackgroundColor(context.getResources().getColor(getCor((byte) coresDeck[i])));
                        break;
                    case 2:
                        holder.cor2.setVisibility(View.VISIBLE);
                        holder.cor2.setBackgroundColor(context.getResources().getColor(getCor((byte) coresDeck[i])));
                        break;
                    case 3:
                        holder.cor3.setVisibility(View.VISIBLE);
                        holder.cor3.setBackgroundColor(context.getResources().getColor(getCor((byte) coresDeck[i])));
                        break;
                    case 4:
                        holder.cor4.setVisibility(View.VISIBLE);
                        holder.cor4.setBackgroundColor(context.getResources().getColor(getCor((byte) coresDeck[i])));
                        break;
                    case 5:
                        holder.cor5.setVisibility(View.VISIBLE);
                        holder.cor5.setBackgroundColor(context.getResources().getColor(getCor((byte) coresDeck[i])));
                        break;
                }
            }
        }


    }

    public int getCor(byte cor) {
        switch (cor) {
            case 1:
                return R.color.branco;
            case 2:
                return R.color.verde;
            case 3:
                return R.color.azul;
            case 4:
                return R.color.vermelho;
            case 5:
                return R.color.preto;
            default:
                return R.color.vermelho;
        }

    }

    @Override
    public long getItemId(int position) {
        return super.getItemId(position);
    }

    public Object getItem(int position){
        return decks.get(position);
    }

    @Override
    public int getItemCount() {
        return decks.size();
    }

    /*
    @Override
    public void onClick(View v) {
        Deck deckDetalhado = decks.get(position);

        Intent intent = new Intent(getApplication(), TelaDeck.class);
        intent.putExtra("Deck", deckDetalhado);
        startActivity(intent);

        finish();
    }
*/

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView txtNome;
        TextView txtFormato;
        TextView txtPartidas;
        TextView txtDataCria;
        FrameLayout cor1, cor2, cor3, cor4, cor5;
        ImageView imgDeckFavorito;

        public MyViewHolder(View itemView) {
            super(itemView);
            txtNome = (TextView) itemView.findViewById(R.id.deck_edit_row_nome);
            txtFormato = (TextView) itemView.findViewById(R.id.deck_edit_row_formato);
            txtPartidas = (TextView) itemView.findViewById(R.id.deck_edit_row_partidas);
            txtDataCria = (TextView) itemView.findViewById(R.id.deck_edit_row_data_cria);
            cor1 = (FrameLayout) itemView.findViewById(R.id.cor1);
            cor2 = (FrameLayout) itemView.findViewById(R.id.cor2);
            cor3 = (FrameLayout) itemView.findViewById(R.id.cor3);
            cor4 = (FrameLayout) itemView.findViewById(R.id.cor4);
            cor5 = (FrameLayout) itemView.findViewById(R.id.cor5);
            imgDeckFavorito = (ImageView) itemView.findViewById(R.id.deck_favorito);



        }

    }
}

