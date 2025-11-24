package com.renanrossi.mtgcounter;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Created by Renan Rossi on 03/07/2017.
 */

public class DeckSorter {


    public static void ordenarAlfa(){

    }


    public static void ordenarFavoritos(List<Deck> decks){


        Collections.sort(decks, new Comparator<Deck>() {
            @Override
            public int compare(Deck o1, Deck o2) {
                if(o1.isDeckFavorito() && (!o2.isDeckFavorito()))
                    return -1;
                else if (o2.isDeckFavorito() && (!o1.isDeckFavorito()))
                    return 1;
                else{
                    return o1.getNome().compareToIgnoreCase(o2.getNome());

                }

            }
        });



    }

}
