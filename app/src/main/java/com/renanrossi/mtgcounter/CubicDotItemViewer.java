package com.renanrossi.mtgcounter;

import android.content.Context;
import android.database.DataSetObserver;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.view.PagerAdapter;
import android.support.v4.view.ViewPager;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TableRow;
import android.widget.TextView;

import java.util.ArrayList;


public class CubicDotItemViewer extends HorizontalScrollView {

    private int actualPosition;
    private int lastPosition;
    private int totalElements;

    private int dotSize;
    private int totalSize;

    private ArrayList<ImageView> indicadores;
    private TableRow trIndicadores;
    private CubicDotItemViewer scrollableItemViewer;
    private ViewPager viewPager;
    private Context context;
    private LayoutInflater layoutInflater;
    private ViewPager.OnAdapterChangeListener adapterChangeListener;

    private TextView txtActualPos;
    private TextView txtTotalElem;


    public CubicDotItemViewer(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.context = context;
    }

    public CubicDotItemViewer(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.context = context;
    }

    public CubicDotItemViewer(Context context) {
        super(context);
        this.context = context;
    }




    public void setPager(final ViewPager viewPager){

        scrollableItemViewer = this;
        this.viewPager = viewPager;
        this.setHorizontalScrollBarEnabled(false);
        actualPosition = 0;
        lastPosition = 0;
        scrollableItemViewer.removeAllViews();


        if(adapterChangeListener == null) {
            adapterChangeListener = new ViewPager.OnAdapterChangeListener() {
                @Override
                public void onAdapterChanged(@NonNull ViewPager viewPager, @Nullable PagerAdapter oldAdapter, @Nullable PagerAdapter newAdapter) {
                        System.out.println("(CubicDotItemViewer)onAdapterChangeListener -> onChanged: o número de elementos foi modificado. Chamando o notify");
                        notifyDataSetChanged();
                }
            };
            this.viewPager.addOnAdapterChangeListener(adapterChangeListener);
        }



        if(viewPager.getAdapter() != null) {

            this.totalElements = viewPager.getAdapter().getCount();

            if (totalElements > 0) {

                trIndicadores = new TableRow(context);
                layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

                scrollableItemViewer.addView(trIndicadores);

                actualPosition = viewPager.getCurrentItem();

  /*
        this.viewPager.getAdapter().registerDataSetObserver(new DataSetObserver() {
            @Override
            public void onChanged() {
                super.onChanged();
                System.out.println("(CubicDotItemViewer)DatasetObserver -> onChanged: o número de elementos foi modificado. Chamando o notify");
                notifyDataSetChanged();
            }
        });
        */

                this.viewPager.setOnPageChangeListener(new ViewPager.OnPageChangeListener() {
                    @Override
                    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

                    }

                    @Override
                    public void onPageSelected(int position) {
                        System.out.println(String.format("(CubicDotItemViewer) OnPageSelected: pos: %d / tot: %d / vpt: %d", position, totalElements, viewPager.getAdapter().getCount()));


                        lastPosition = actualPosition;
                        actualPosition = position;

                        atualizarCont();
                        atualizarTextViews();
                        centralizarSelecionado();
                    }


                    @Override
                    public void onPageScrollStateChanged(int state) {

                    }
                });


                criarIndicadores();
                atualizarCont();
                centralizarSelecionado();
            }

            atualizarTextViews();
        }
    }


    public void notifyDataSetChanged(){
        setPager(viewPager);
    }

    public void criarIndicadores(){

        indicadores = new ArrayList<>();
        trIndicadores.removeAllViews();

        ImageView indicador = null;

        for(int i = 0; i < totalElements; i++){
            indicador = (ImageView) layoutInflater.inflate(R.layout.item_indicador_neutro,trIndicadores,false);
            indicadores.add(indicador);
            trIndicadores.addView(indicador);
        }

        if(totalElements > 0){
            dotSize = indicador.getLayoutParams().width;
            totalSize = scrollableItemViewer.getLayoutParams().width;

            //trIndicadores.setBackground(context.getResources().getDrawable(R.color.azul));

            trIndicadores.setPadding((totalSize/2) - (dotSize/2), 0 , (totalSize/2) - (dotSize/2) , 0);

            System.out.println("(CubicDotItemViewer) O tamanho total da tr é: " + totalSize + ", e o tamanho de cada dot é: " + dotSize);
            //scrollableItemViewer.setLayoutParams(new RelativeLayout.LayoutParams(totalSize, scrollableItemViewer.getLayoutParams().height));
        }
    }


    public void atualizarCont(){
        if(lastPosition != actualPosition) {
            trIndicadores.removeViewAt(lastPosition);
            trIndicadores.addView(layoutInflater.inflate(R.layout.item_indicador_neutro, trIndicadores, false), lastPosition);
        }

        trIndicadores.removeViewAt(actualPosition);
        trIndicadores.addView(layoutInflater.inflate(R.layout.item_indicador_selecionado, trIndicadores, false), actualPosition);



        // indicadores.get(lastPosition).setBackground(getResources().getDrawable(R.drawable.ic_mtgc_base_indicator));
        /// indicadores.get(actualPosition).setBackground(getResources().getDrawable(R.drawable.ic_mtgc_base));
    }

    public void atualizarTextViews(){
        if(txtTotalElem != null){
            txtTotalElem.setText(String.valueOf(totalElements));
        }
        if(txtActualPos != null){
            txtActualPos.setText(String.valueOf(totalElements > 0 ? actualPosition + 1 : actualPosition));
        }
    }


    public void centralizarSelecionado(){
        scrollableItemViewer.smoothScrollTo( actualPosition * dotSize, 0);
        System.out.println("(CubicDotItemViewer) Tentando SCrollar");
    }

    public void setActualPositionTextView(TextView textView){
        this.txtActualPos = textView;
        if(viewPager != null)
            atualizarTextViews();
    }

    public void setTotalElementsTextView(TextView textView){
        this.txtTotalElem = textView;
        if(viewPager != null)
            atualizarTextViews();
    }

    public int getActualPosition(){
        return this.actualPosition;
    }

    public int getTotalElements(){
        return this.totalElements;
    }

}
