package com.renanrossi.mtgcounter;


public enum Edados {

    D2(R.drawable.ic_d2, 2),
    D4(R.drawable.ic_d4, 4),
    D6(R.drawable.ic_d6, 6),
    D8(R.drawable.ic_d8, 8),
    D10(R.drawable.ic_d10, 10),
    D12(R.drawable.ic_d12, 12),
    D20(R.drawable.ic_d20, 20);


    private final int icone;
    private final int qtdLados;

    private Edados(int icone, int qtdLados){
        this.icone = icone;
        this.qtdLados = qtdLados;
    }


    public int getIcone(){
        return this.icone;
    }

    public int getQtdLados() {
        return qtdLados;
    }
}
