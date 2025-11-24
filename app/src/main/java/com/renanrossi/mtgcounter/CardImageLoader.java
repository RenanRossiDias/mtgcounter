package com.renanrossi.mtgcounter;

import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;


public class CardImageLoader {

    private static final int CROPPED_WIDTH_PERCENT = 90;
    private static final int CROPPED_HEIGHT_PERCENT = 44;

    private static final int CROPPED_START_WIDTH_PERCENT = 10;
    private static final int CROPPED_START_HEIGHT_PERCENT = 13;


    public static void limparImagemDoCache(Context context, String cardName, String cache) {

        File file;
        File directory;
        ContextWrapper cw;

        cw = new ContextWrapper(context);

        directory = cw.getDir(cache, Context.MODE_PRIVATE);
        file = new File(directory.getAbsolutePath(), String.format("%s.png", cardName));
        file.delete();

    }



    public static Bitmap carregarImagem(Context context, String cardName) {
        Bitmap bitmap;

        bitmap = carregarImagemCache(context, cardName);
        if(bitmap == null) bitmap = carregarImagemSalva(context, cardName);

        return bitmap;
    }



    private static Bitmap carregarImagemCache(Context context, String cardName){
        File dirCache, fileCache;
        ContextWrapper cw;
        Bitmap bitmap = null;
        cw = new ContextWrapper(context);

        dirCache = cw.getDir(ControleConstantes.DIR_IMAGENS_CARTA_CACHE, Context.MODE_PRIVATE);
        fileCache = new File(dirCache.getAbsolutePath(), String.format("%s.png", cardName));

        if(fileCache.exists()){
            try {
                bitmap = BitmapFactory.decodeStream(new FileInputStream(fileCache));
                System.out.println("(CardImageLoader) carregarImagem - Encontrada a imagem na pasta de cache, carta: " + cardName);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
        }

        return bitmap;
    }

    private static Bitmap carregarImagemSalva(Context context, String cardName){
        File fileSalvas, dirSalvas;
        ContextWrapper cw;
        Bitmap bitmap = null;

        cw = new ContextWrapper(context);
        dirSalvas = cw.getDir(ControleConstantes.DIR_IMAGENS_CARTA, Context.MODE_PRIVATE);
        fileSalvas = new File(dirSalvas.getAbsolutePath(), String.format("%s.png", cardName));

        if(fileSalvas.exists()){
            try {
                bitmap = BitmapFactory.decodeStream(new FileInputStream(fileSalvas));
                System.out.println("(CardImageLoader) carregarImagem - Encontrada a imagem na pasta de imagens, carta: " + cardName);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }

        }

        return bitmap;
    }



    public static boolean salvarCartaImagem(Context context, Bitmap bitmap, String cardName, String diretorioDestino) {

        boolean sucesso = false;

        ContextWrapper cw = new ContextWrapper(context);
        // caminho para /data/data/yourapp/app_data/(...)
        File directory = cw.getDir(diretorioDestino, Context.MODE_PRIVATE);
        // criar diretório
        File mypath = new File(directory, String.format("%s.png", cardName ));

        File f = new File(directory.getAbsolutePath(), String.format("%s.png", cardName ));

        try {
            new FileInputStream(f);
            return sucesso;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }


        FileOutputStream fos = null;

        try {
            fos = new FileOutputStream(mypath);
            // Use the compress method on the BitMap object to write image to the OutputStream
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            sucesso = true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                fos.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        System.out.println("(CardImageLoader) salvarCartaImagem - A carta foi salva no diretório indicado, diretório / carta: " + diretorioDestino + " / " + cardName);
        return sucesso;
    }





    public static boolean findCard (Context context, String cardName){

        ContextWrapper cw = new ContextWrapper(context);
        File directory = cw.getDir(ControleConstantes.DIR_IMAGENS_CARTA_CACHE, Context.MODE_PRIVATE);
        File f = new File(directory.getAbsolutePath(), String.format("%s.png", cardName ));

        try {
            new FileInputStream(f);
        } catch (FileNotFoundException e) {
            directory = cw.getDir(ControleConstantes.DIR_IMAGENS_CARTA, Context.MODE_PRIVATE);
            f = new File(directory.getAbsolutePath(), String.format("%s.png", cardName ));
            try {
                new FileInputStream(f);
            } catch (FileNotFoundException fnf) {
                fnf.printStackTrace();
                return false;
            }
        }
        return true;
    }




    public static Bitmap cropCard(Bitmap bitmap){

        int width = (bitmap.getWidth() / 100) * CROPPED_WIDTH_PERCENT;
        int height = (bitmap.getHeight() / 100) * CROPPED_HEIGHT_PERCENT;

        int startWidth = (bitmap.getWidth() / 100) * CROPPED_START_WIDTH_PERCENT;
        int startHeigth = (bitmap.getHeight()  /100) * CROPPED_START_HEIGHT_PERCENT;

        Bitmap croppedB = Bitmap.createBitmap( bitmap , startWidth , startHeigth , width , height );

        System.out.println("(CardImageLoader) Recortei a imagem, e estas são as dimensões após o recorte: " + croppedB.getWidth() + "w " + croppedB.getHeight() + "h.");

        return croppedB;
    }


}
