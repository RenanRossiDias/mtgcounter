package com.renanrossi.mtgcounter;


import java.util.ArrayList;
import java.util.List;


public class DeckAnalisador {


    private static final int QTD_CARDS_REPETIDOS_MODERN = 4;
    private static final int QTD_CARDS_REPETIDOS_COMMANDER = 1;

    private static final int QTD_CARDS_MINIMA_MODERN = 60;
    private static final int QTD_CARDS_MINIMA_COMMANDER = 100;



    public DeckAnalisador(){
    }







    public static EDeckErros analisarValidadeDeck(Deck deck, DatabaseCardsHandler databaseCardsHandler){

        return null;
    }

    public static List <EDeckErros> analisarValidadeInclusãoCarta(Deck deck, DatabaseCardsHandler cardsHandler, MtgCard mtgCard){

        List<EDeckErros> erros = new ArrayList<>();

        EFormato formato = deck.getFormato();
        MtgCard card = cardsHandler.retornarCartaDeck(mtgCard, deck);

        switch (formato){

            case Modern:

                if(mtgCard.getQuantity() > QTD_CARDS_REPETIDOS_MODERN || (card != null && card.getQuantity() + mtgCard.getQuantity() > QTD_CARDS_REPETIDOS_MODERN)){
                    erros.add(EDeckErros.CARTA_ILEGAL_QUANTIDADE);
                }

                if(analisarValidadeFormatoCartaÉIlegal(deck, mtgCard))
                    erros.add(EDeckErros.CARTA_ILEGAL_FORMATO);


                break;

        }


        return erros;
    }


    public static boolean analisarValidadeFormatoCartaÉIlegal(Deck deck, MtgCard mtgCard){


        for(Legality legality : mtgCard.getLegalities()){
            if(legality.getFormat().equalsIgnoreCase(deck.getFormato().name()))
                return false;
        }

        return true;
    }







}
