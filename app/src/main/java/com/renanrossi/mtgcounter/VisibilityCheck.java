package com.renanrossi.mtgcounter;

import android.graphics.Rect;
import android.support.v4.widget.NestedScrollView;
import android.view.View;
import android.widget.ScrollView;

/**
 * Created by Renan Rossi on 25/06/2017.
 */

public class VisibilityCheck {


    public static boolean isVisibleInsideScrollView(ScrollView scrollView, View view) {
        Rect scrollBounds = new Rect();
        scrollView.getHitRect(scrollBounds);
        return view.getLocalVisibleRect(scrollBounds);
    }

}
