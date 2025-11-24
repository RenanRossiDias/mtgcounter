package com.renanrossi.mtgcounter;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import io.magicthegathering.javasdk.resource.Card;


class CardSorter {


    static void ordenarAlfa(List<? extends Card> cardsList) {

        Collections.sort(cardsList, new Comparator<Card>() {
            @Override
            public int compare(Card c1, Card c2) { // ORDENA OS CARDS POR NOME
                return c1.getName().compareTo(c2.getName());
            }
        });

    }

    static void ordenarCMC(List<? extends Card> cardsList){
        Collections.sort(cardsList, new Comparator<Card>() {
            @Override
            public int compare(Card o1, Card o2) {
                if(o1.getCmc() > o2.getCmc())
                    return 1;
                else if (o1.getCmc() < o2.getCmc())
                    return -1;
                else
                    return 0;
            }
        });
    }

    static int retornarQuantidadeHeaders(List <MtgCard> cardsList){
        int cardsQtd = 0;
        for(MtgCard card : cardsList){
            if(card.getAuxiliarHeader() != null)
                cardsQtd++;
        }
        return cardsQtd;
    }

    static void ordenarCMCCounter(ArrayList <CardCMCCounter> cmcList){

        Collections.sort(cmcList, new Comparator<CardCMCCounter>() {
            @Override
            public int compare(CardCMCCounter c1, CardCMCCounter c2) {
                if(c1.getValorCMC() > c2.getValorCMC())
                    return 1;
                else
                    return -1;
            }
        });

    }


    static ArrayList<MtgCard> retornarListaTipos(ArrayList<MtgCard> cardsList) {

        Collections.sort(cardsList, new Comparator<MtgCard>() {
            @Override
            public int compare(MtgCard o1, MtgCard o2) {
                if (o1.getHeaderType().getPosition() > o2.getHeaderType().getPosition())
                    return 1;
                else if (o1.getHeaderType().getPosition() < o2.getHeaderType().getPosition())
                    return -1;
                else
                    return o1.getName().compareTo(o2.getName());
            }
        });

        return cardsList;


    }

    public static int retornarTotalCards(ArrayList <MtgCard> cards){
        int qtd = 0;
        for(MtgCard card : cards){
            qtd += card.getQuantity();
        }

        return qtd;
    }




}
