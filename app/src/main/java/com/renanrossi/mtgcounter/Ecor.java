package com.renanrossi.mtgcounter;

import android.content.Context;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ImageSpan;

public enum Ecor {

    /*
    BRANCO (R.color.manaBranca, R.drawable.ic_mana_branca, "W", "White", 1),
    VERDE (R.color.manaVerde, R.drawable.ic_mana_verde, "G", "Green",2),
    AZUL (R.color.manaAzul, R.drawable.ic_mana_azul, "U", "Blue",3 ),
    VERMELHO (R.color.manaVermelha, R.drawable.ic_mana_vermelha, "R", "Red",4 ),
    PRETO (R.color.manaPreta , R.drawable.ic_mana_preta, "B", "Black",5);

*/

    BRANCO (R.color.manaBranca, R.drawable.ic_mana_branca, "W", "White", 1),
    VERDE (R.color.manaVerde, R.drawable.ic_mana_verde, "G", "Green",2),
    VERMELHO (R.color.manaVermelha, R.drawable.ic_mana_vermelha, "R", "Red",  3),
    PRETO (R.color.manaPreta , R.drawable.ic_mana_preta, "B", "Black", 4 ),
    AZUL (R.color.manaAzul, R.drawable.ic_mana_azul, "U", "Blue", 5);



    int corMana, iconeMana, idMana;
    String nomeCor, nomeAbreviadoCor;

    private Ecor(int corMana, int iconeMana, String nomeAbreviadoCor, String nomeCor, int idMana){
        this.corMana = corMana;
        this.iconeMana = iconeMana;
        this.nomeAbreviadoCor = nomeAbreviadoCor;
        this.nomeCor = nomeCor;
        this.idMana = idMana;
    }

    public static int  retornarCorDeChar(char corMana){
        for(int i  = 0; i < Ecor.values().length; i++){
            if (corMana == String.valueOf(Ecor.values()[i].getIdMana()).charAt(0)) {
                return Ecor.values()[i].getCorMana();
            }
        }
        return 0;
    }

    public static int retornarIconeDeChar(char corMana){
        for(int i  = 0; i < Ecor.values().length; i++){
            if (corMana == String.valueOf(Ecor.values()[i].getIdMana()).charAt(0)) {
                return Ecor.values()[i].getIconeMana();
            }
        }
        return 0;
    }

    public static boolean corExisteEmString(char corMana, String cores){

        for(int i=0; i < cores.length(); i++){
            if(corMana == cores.charAt(i)){
                return true;
            }
        }
        return false;

        /*

        for(int i = 0 ;  i < cores.length() ; i++){
            for(int j = 0; j < Ecor.values().length; j++) {
                if (corMana == String.valueOf(Ecor.values()[i].getIdMana()).charAt(0)) {
                    return true;
                }
            }
        }
        return false;
        */
    }


    public static Ecor retornarCorAbreviada(String nomeAbreviadoCor){
        for(int i=0 ; i < Ecor.values().length ; i ++){
            if(nomeAbreviadoCor.equalsIgnoreCase(Ecor.values()[i].getNomeAbreviadoCor())){
                return Ecor.values()[i];
            }
        }
        return null;
    }

    public static Ecor retornarCorNomeExtenso(String nomeCor){
        for(int i=0 ; i < Ecor.values().length ; i ++){
            if(nomeCor.equalsIgnoreCase(Ecor.values()[i].getNomeCor())){
                return Ecor.values()[i];
            }
        }
        return null;
    }




    public int getIdMana() {
        return idMana;
    }

    public char getIdManaEmChar(){
        return Integer.toString(idMana).charAt(0);
    }

    public String getNomeAbreviadoCor() {
        return nomeAbreviadoCor;
    }

    public String getNomeCor() {
        return nomeCor;
    }

    public int getIndexMana(){
        return this.ordinal();
    }

    public int getCorMana() {
        return corMana;
    }

    public int getIconeMana() {
        return iconeMana;
    }

    public char getCharMana(){
        return String.valueOf(this.getIdMana()).charAt(0);
    }

}

