package com.renanrossi.mtgcounter;


public interface IClick {

    void onItemClicked(Object item);
    void onItemRemoved(Object item);
    void onItemSelected();
    void onItemCalledActivity(Object item);
    void onItemLongClicked(Object item);
    void onMultipleOptionsActivated();

}
