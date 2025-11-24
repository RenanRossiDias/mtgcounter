package com.renanrossi.mtgcounter;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ImageSpan;
import android.text.style.RelativeSizeSpan;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;


public class MtgcAnimator {



    public static void zoomCard(View imagem, int finalX, int finalY, float scaleW, float scaleH, int duration){

        ObjectAnimator translationY = ObjectAnimator.ofFloat(imagem, "translationY", finalY);
        translationY.setInterpolator(new AccelerateDecelerateInterpolator());

        ObjectAnimator translationX = ObjectAnimator.ofFloat(imagem, "translationX", finalX);
        translationX.setInterpolator(new AccelerateDecelerateInterpolator());

        ObjectAnimator scaleY = ObjectAnimator.ofFloat(imagem, "scaleY", scaleH);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(imagem, "scaleX", scaleW);

        AnimatorSet as = new AnimatorSet();
        as.playTogether(translationX, translationY, scaleX, scaleY);
        as.setDuration(duration);
        as.start();
    }

    public static void unZoomCard (View imagem, int duration){
        ObjectAnimator translationY = ObjectAnimator.ofFloat(imagem, "translationY", 0);
        translationY.setInterpolator(new AccelerateDecelerateInterpolator());

        ObjectAnimator translationX = ObjectAnimator.ofFloat(imagem, "translationX", 0);
        translationX.setInterpolator(new AccelerateDecelerateInterpolator());

        ObjectAnimator scaleY = ObjectAnimator.ofFloat(imagem, "scaleY", 1);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(imagem, "scaleX", 1);

        AnimatorSet as = new AnimatorSet();
        as.playTogether(translationX, translationY, scaleX, scaleY);
        as.setDuration(duration);
        as.start();
    }

    public static void showDeck(View view, int bottomAt){

        ObjectAnimator translationY = ObjectAnimator.ofFloat(view, "translationY", -((bottomAt/100)* 70));
        translationY.setInterpolator(new AccelerateDecelerateInterpolator());

        translationY.setDuration(600);
        translationY.start();
    }

    public static void hideDeck(View view){

        ObjectAnimator translationY = ObjectAnimator.ofFloat(view, "translationY", 0);
        translationY.setInterpolator(new AccelerateDecelerateInterpolator());

        translationY.setDuration(600);
        translationY.start();
    }

    public static void tapCard (View view){

        ObjectAnimator rotation = ObjectAnimator.ofFloat(view, "rotation", -90);

        rotation.setInterpolator(new AccelerateDecelerateInterpolator());

        rotation.setDuration(200);
        rotation.start();
    }

    public static void untapCard (View view){

        ObjectAnimator rotation = ObjectAnimator.ofFloat(view, "rotation", 0);

        rotation.setInterpolator(new AccelerateDecelerateInterpolator());

        rotation.setDuration(200);
        rotation.start();
    }


    public static void displayHeader (View view){

    }

    public static void hideHeader (View view){

        ObjectAnimator translationY = ObjectAnimator.ofFloat(view, "translationX", 0);

        translationY.setInterpolator(new DecelerateInterpolator());
        translationY.setDuration(400);
        translationY.start();

    }

    public static AnimatorSet rotateFlipCard(View view, int from, int to, int duration, Interpolator interpolator){

        ObjectAnimator flipY = ObjectAnimator.ofFloat(view, "rotationY", from, to);
        flipY.setDuration(duration);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(flipY);
        animatorSet.setInterpolator(interpolator);
        return animatorSet;

    }


    public static void displaySlideMoreOptions(View anchorView, View animatedView){


    }

    public static void hideSlideMoreOptions(){

    }


    public static void extendDeck(View view, int toX, int toY, float scaleW, float scaleH){

        ObjectAnimator translationY = ObjectAnimator.ofFloat(view, "translationY", toY);
        translationY.setInterpolator(new AccelerateDecelerateInterpolator());

        ObjectAnimator translationX = ObjectAnimator.ofFloat(view, "translationX", toX);
        translationX.setInterpolator(new AccelerateDecelerateInterpolator());

        //ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", scaleH);
        //ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", scaleW);

        AnimatorSet as = new AnimatorSet();
        as.playTogether(translationX, translationY);
        as.setDuration(700);
        as.start();
    }


    static public SpannableString putSpannableIcon(Context context, String texto){

        int indexInicio = 0 ;
        SpannableString spannableString = new SpannableString(texto);

        for(int i = 0; i < texto.length() ; i++){
            if(texto.charAt(i) == ControleConstantes.CHAR_MTGDEVELOPERSAPI_START_SPANNABLE_ICON) {
                indexInicio = i;
            }
            else if(texto.charAt(i) == ControleConstantes.CHAR_MTGDEVELOPERSAPI_END_SPANNABLE_ICON){
                spannableString.setSpan(findSpannableIcon(context, texto.substring(indexInicio + 1, i)), indexInicio, i + 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            }
        }

        return spannableString;

    }

    static private ImageSpan tratarSpannableIcon(Context context , int drawableId){

        Drawable drawable;
        drawable = context.getResources().getDrawable(drawableId);
        //drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
        drawable.setBounds(0, 0, 50, 50);
        return new ImageSpan(drawable, ImageSpan.ALIGN_BOTTOM);

    }




    static private ImageSpan findSpannableIcon(Context context, String subString){

        switch (subString){
            case "U":
                   return tratarSpannableIcon(context, R.drawable.ic_mana_azul_completa);
            case "B":
                return tratarSpannableIcon(context, R.drawable.ic_mana_preta_completa);
            case "W":
                return tratarSpannableIcon(context, R.drawable.ic_mana_branca_completa);
            case "R":
                return tratarSpannableIcon(context, R.drawable.ic_mana_vermelha_completa);
            case "G":
                return tratarSpannableIcon(context, R.drawable.ic_mana_verde_completa);
            case "T":
                return tratarSpannableIcon(context, R.drawable.ic_tap_completo);
            case "1":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_1_completa);
            case "2":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_2_completa);
            case "3":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_3_completa);
            case "0":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_0_completa);
            case "4":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_4_completa);
            case "G/U":
                return tratarSpannableIcon(context, R.drawable.ic_mana_verde_azul_completa);
            case "G/W":
                return tratarSpannableIcon(context, R.drawable.ic_mana_verde_branca_completa);
            case "W/B":
                return tratarSpannableIcon(context, R.drawable.ic_mana_azul_preta_completa);
            case "W/U":
                return tratarSpannableIcon(context, R.drawable.ic_mana_branca_azul_completa);
            case "U/R":
                return tratarSpannableIcon(context, R.drawable.ic_mana_azul_vermelha_completa);
            case "U/B":
                return tratarSpannableIcon(context, R.drawable.ic_mana_azul_preta_completa);
            case "R/W":
                return tratarSpannableIcon(context, R.drawable.ic_mana_vermelha_branca_completa);
            case "R/G":
                return tratarSpannableIcon(context, R.drawable.ic_mana_vermelha_verde_completa);
            case "B/R":
                return tratarSpannableIcon(context, R.drawable.ic_mana_preta_vermelha_completa);
            case "B/G":
                return tratarSpannableIcon(context, R.drawable.ic_mana_preta_verde_completa);
            case "2/U":
                return tratarSpannableIcon(context, R.drawable.ic_mana_azul_2_completa);
            case "2/B":
                return tratarSpannableIcon(context, R.drawable.ic_mana_preta_2_completa);
            case "2/G":
                return tratarSpannableIcon(context, R.drawable.ic_mana_verde_2_completa);
            case "2/R":
                return tratarSpannableIcon(context, R.drawable.ic_mana_vermelha_2_completa);
            case "2/W":
                return tratarSpannableIcon(context, R.drawable.ic_mana_branca_2_completa);
            case "X":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_x_completa);
            case "U/P":
                return tratarSpannableIcon(context, R.drawable.ic_mana_azul_p_completa);
            case "B/P":
                return tratarSpannableIcon(context, R.drawable.ic_mana_preta_p_completa);
            case "W/P":
                return tratarSpannableIcon(context, R.drawable.ic_mana_branca_p_completa);
            case "R/P":
                return tratarSpannableIcon(context, R.drawable.ic_mana_vermelha_p_completa);
            case "G/P":
                return tratarSpannableIcon(context, R.drawable.ic_mana_verde_p_completa);
            case "5":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_5_completa);
            case "Q":
                return tratarSpannableIcon(context, R.drawable.ic_untap_completo);
            case "E":
                return tratarSpannableIcon(context, R.drawable.ic_energia);
            case "C":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_completa);
            case "6":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_6_completa);
            case "7":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_7_completa);
            case "8":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_8_completa);
            case "9":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_9_completa);
            case "Y":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_y_completa);
            case "Z":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_z_completa);
            case "10":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_10_completa);
            case "11":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_11_completa);
            case "12":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_12_completa);
            case "13":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_13_completa);
            case "S":
                return tratarSpannableIcon(context, R.drawable.ic_mana_snow_completa);
            case "14":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_14_completa);
            case "15":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_15_completa);
            case "16":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_16_completa);
            case "17":
                return tratarSpannableIcon(context, R.drawable.ic_mana_incolor_17_completa);
            default:
                return tratarSpannableIcon(context, R.drawable.ic_span_padrao);

        }
    }

}
