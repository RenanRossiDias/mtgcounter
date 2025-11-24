package com.renanrossi.mtgcounter;

import android.content.Context;
import android.widget.ScrollView;


public class DetectorScrollView extends ScrollView {

    public DetectorScrollView(Context context) {
        super(context);
    }


    @Override
    public void onScrollChanged(int l, int t, int oldl, int oldt) {
        super.onScrollChanged(l, t, oldl, oldt);
    }
}
