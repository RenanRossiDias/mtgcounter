package com.renanrossi.mtgcounter;


import android.content.Context;
import android.graphics.drawable.Drawable;


public enum ECardTypes {

    Creature(R.string.TipoCriatura,R.drawable.ic_creatures, R.id.btn_wish_creatures, R.color.corCriatura, 0),
    Artifact(R.string.TipoArtefato,R.drawable.ic_artifacts, R.id.btn_wish_artifacts, R.color.corArtefato, 1),
    Enchantment(R.string.TipoEncantamento,R.drawable.ic_enchantments, R.id.btn_wish_enchantments, R.color.corEncantamento, 2),
    Instant(R.string.TipoInstant,R.drawable.ic_instants, R.id.btn_wish_instants, R.color.corInstant, 3),
    Sorcery(R.string.TipoSorcery,R.drawable.ic_sorceryes, R.id.btn_wish_sorceryes,R.color.corSorcery,4),
    Planeswalker(R.string.TipoPlaneswaker,R.drawable.ic_planeswalkers, R.id.btn_wish_planeswalkers, R.color.corPlaneswalker, 5),
    Land(R.string.TipoLand,R.drawable.ic_lands, R.id.btn_wish_lands, R.color.corTerreno, 6);


    private final int enumId;
    private final int iconId;
    private final int index;
    private final int color;
    private final int btnId;

    private ECardTypes(int enumId, int iconId, int btnId, int color, int index) {
        this.enumId = enumId;
        this.iconId = iconId;
        this.index = index;
        this.color = color;
        this.btnId = btnId;
    }

    public int getColor(){
        return this.color;
    }

    public int getEnumId() {
        return this.enumId;
    }

    public int getIconId(){
        return this.iconId;
    }


    public String getStringType(Context context) {
        return context.getResources().getString(getEnumId());
    }

    public Drawable getDrawableType (Context context){
        return context.getResources().getDrawable(getIconId());
    }

    public static ECardTypes getECardTypeFromString(String type){

        for(ECardTypes eCardTypes : ECardTypes.values()){
            if(eCardTypes.name().toLowerCase().equals(type.toLowerCase())){
                return eCardTypes;
            }
        }

        return Land; //Land é o padrão, MEU FILHO!

    }

    public int size(){
        return ECardTypes.values().length;
    }

    public int getPosition(){
        return this.index;
    }

    public int getBtnId(){
        return this.btnId;
    }


}

