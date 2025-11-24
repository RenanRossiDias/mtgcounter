package com.renanrossi.mtgcounter;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.view.ViewPager;
import android.util.AttributeSet;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;


public class TelaIntro extends Activity {


    ViewPager vpIntro;
    HorizontalScrollView hsvIntro;
    ImageView imgIntro;
    CubicDotItemViewer cdvIntro;
    DatabasePreferencias databasePreferencias;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro);


        databasePreferencias = new DatabasePreferencias(getApplicationContext());
        SharedPreferences.Editor editor = databasePreferencias.getSharedPreferences().edit();
        editor.putBoolean(DatabasePreferencias.CH_INTRO_MOSTRADA, true);
        editor.apply();

        vpIntro = (ViewPager) findViewById(R.id.vp_intro);
        imgIntro = (ImageView) findViewById(R.id.img_intro);
        hsvIntro = (HorizontalScrollView) findViewById(R.id.hsv_img_intro);
        cdvIntro = (CubicDotItemViewer) findViewById(R.id.item_indicadores);



        vpIntro.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                int x = (int) ((vpIntro.getWidth() * position + positionOffsetPixels) * computeFactor());
                hsvIntro.scrollTo(x, 0);
            }

            @Override
            public void onPageSelected(int position) {

            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }

            private float computeFactor() {
                return (imgIntro.getWidth() - vpIntro.getWidth()) /
                        (float)(vpIntro.getWidth() * (vpIntro.getAdapter().getCount() - 1));
            }

        });


        vpIntro.setAdapter(new AdapterIntro(getApplicationContext()));
        cdvIntro.setPager(vpIntro);


    }





}
