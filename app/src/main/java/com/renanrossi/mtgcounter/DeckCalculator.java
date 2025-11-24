package com.renanrossi.mtgcounter;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;

public class DeckCalculator {


    private ArrayList <Partida> listaPartidas;
    private Deck deck;

    private long  turnosPartidaVencida = 0, turnosPartidaPerdida = 0, totalTurnos = 0, totalTempoPartida = 0;
    private int   partidasJogadas = 0, partidasGanhas = 0, partidasEmpatadas = 0, partidasPerdidas = 0;
    private int  pVencidasCC = 0, pVencidasEV = 0, pVencidasDV = 0;
    private long  pPerdidasCC = 0, pPerdidasEV = 0, pPerdidasDV = 0;

    private int colorAssault[]; //Ataque de cores
    private int colorAssaultCont[];
    // private int partidasPorCor[];  //Quantidade de partidas jogadas contra cada cor
    private float vidaPerdida[], vidaGanha[], danoAtibuido[], venenoAtribuido[];

    public DeckCalculator(ArrayList<Partida>listaPartidas, Deck deck, boolean calcularTabelaDano){
        this.listaPartidas = listaPartidas;
        this.deck = deck;

        calcularInfo();
        if(calcularTabelaDano) {
            calcularTabelaDano();
        }
    }

    private void calcularInfo(){

        colorAssault = new int[Ecor.values().length]; //Ataque de cores
        colorAssaultCont = new int [Ecor.values().length]; //Registrador da quantidade de partidas jogadas por cada cor

        //   partidasPorCor = new int[Ecor.values().length]; //Registro de partidas por cada cor

        for(int i = 0; i < colorAssault.length ; i++){      //Inicialização do ataque de cores e da quantidade de partidas jogadas contra cada cor
            colorAssault[i] = 0;
            colorAssaultCont[i] = 0;
            // partidasPorCor[i] = 0;
        }

        partidasJogadas = listaPartidas.size(); //O total de partidas é o total de partidas jogadas, dãããã.

        for(Partida partida : listaPartidas){

            totalTurnos += partida.getRodadas();                //Some o total de turnos. A média de turnos será o total de turnos dividido pela quantidade de partidas jogadas
            totalTempoPartida += partida.getTempoDecorrido();     //Some o total de tempo de partidas, o tempo médio será o tempo total dividido pela quantidade de partidas jogadas.

            switch (partida.getResultado()){                    //Verifique o resultado da partida.
                case ControleConstantes.VITORIA_CC:
                    partidasGanhas++;
                    pVencidasCC++;
                    turnosPartidaVencida += partida.getRodadas();
                    break;
                case ControleConstantes.VITORIA_EV:
                    partidasGanhas++;
                    pVencidasEV++;
                    turnosPartidaVencida += partida.getRodadas();
                    break;
                case ControleConstantes.VITORIA_DV:
                    partidasGanhas++;
                    pVencidasDV++;
                    turnosPartidaVencida += partida.getRodadas();
                    break;
                case ControleConstantes.DERROTA_CC:
                    partidasPerdidas++;
                    pPerdidasCC++;
                    turnosPartidaPerdida += partida.getRodadas();
                    break;
                case ControleConstantes.DERROTA_EV:
                    partidasPerdidas++;
                    pPerdidasEV++;
                    turnosPartidaPerdida += partida.getRodadas();
                    break;
                case ControleConstantes.DERROTA_DV:
                    partidasPerdidas++;
                    pPerdidasDV++;
                    turnosPartidaPerdida += partida.getRodadas();
                    break;
                default:
                    partidasEmpatadas++;
                    break;
            }

            for(int i = 0; i < colorAssault.length ; i++){

                System.out.println("(DeckCalculator) calcularInfo() - idManaEmChar: " + Ecor.values()[i].getIdManaEmChar() + " coresAdversarias = " + partida.getCoresAdversarias());

                if(Ecor.corExisteEmString(Ecor.values()[i].getIdManaEmChar(), partida.getCoresAdversarias())){ //Se a cor atual existe na String
                    colorAssaultCont[i]++;
                    if(partida.getResultado() > ControleConstantes.EMPATE) {                                   //Verifique se a partida foi ganha contra aquela cor.
                        colorAssault[i]++;                                                                           //Se foi, então incremente em um o colorAtaque referente àquela cor
                    }else if(partida.getResultado() < ControleConstantes.EMPATE){                              //Senão, verifique se a partida foi perdida contra aquela cor.
                        colorAssault[i]--;                                                                           //Se foi, então decremente em um o colorAtaque referente àquela cor
                    }

                    System.out.println("(DeckCalculator) calcularInfo() - idManaEmChar: " + Ecor.values()[i].getIdManaEmChar() + " existe em coresAdversarias = " + partida.getCoresAdversarias());


                }
            }
        }

        for(int i = 0; i < colorAssault.length ; i++){
            int partidasJogadasContraCor = colorAssaultCont[i];
            int indiceAssalto = colorAssault[i];

            if(partidasJogadasContraCor > 0) {
                colorAssault[i] = (indiceAssalto * 10) / partidasJogadasContraCor;
            }
        }

        atribuirInfo();
    }

    private void atribuirInfo(){

        deck.setMediaTurnos(Math.round(totalTurnos / partidasJogadas));
        deck.setMediaTurnoVitoria(Math.round((float)turnosPartidaVencida / partidasGanhas));
        deck.setMediaTurnoDerrota(Math.round((float)turnosPartidaPerdida / partidasPerdidas));
        deck.setMediaTempoTurno((totalTempoPartida / partidasJogadas) / deck.getMediaTurnos());
        deck.setPartidasGanhas(partidasGanhas);
        deck.setPartidasJogadas(partidasJogadas);
        deck.setPartidasEmpatadas(partidasEmpatadas);
        deck.setVitoriasTipoComboConcede(pVencidasCC);
        deck.setVitoriasTipoLifeLoss(pVencidasDV);
        deck.setVitoriasTipoPoisonCounter(pVencidasEV);

        System.out.println("(DeckCalculator) calcularInfo() - ColorAssault entregue a deck");
        deck.setColorAssault(colorAssault);
    }

    private void calcularTabelaDano(){

        int mediaTurnos = deck.getMediaTurnos();

        //Instanciamento dos vetores
        vidaGanha = new float[mediaTurnos];
        vidaPerdida = new float[mediaTurnos];
        danoAtibuido = new float[mediaTurnos];
        venenoAtribuido = new float[mediaTurnos];

        for(int i = 0 ; i < mediaTurnos ; i++){ //Inicialização dos vetores
            vidaGanha[i] = 0;
            vidaPerdida[i] = 0;
            danoAtibuido[i] = 0;
            venenoAtribuido[i] = 0;
        }

        for(Partida partida : listaPartidas){
            System.out.println("(DeckCalculator) - " + partida.toString());
            for(int i = 0; i < mediaTurnos && i < partida.getRodadas() ; i++){
                vidaGanha[i] += (partida.getListaDano()[i].getVidaGanhaTotal()) ;
                vidaPerdida[i] += (partida.getListaDano()[i].getDanoDigitado()) ;
                danoAtibuido[i] +=(partida.getListaAtaque()[i].getAtaqueTotal()) ;
                venenoAtribuido[i] += (partida.getListaAtaque()[i].getAtaqueVenenoTotal());
            }

        }

        for(int i = 0 ; i < mediaTurnos; i++){
            vidaGanha[i] /= partidasJogadas;
            vidaPerdida[i] /= partidasJogadas;
            danoAtibuido[i] /= partidasJogadas;
            venenoAtribuido[i] /= partidasJogadas;
        }



        deck.setTabelaDano(vidaPerdida,vidaGanha,danoAtibuido,venenoAtribuido);


    }



    public static ArrayList<MtgCard> calcularMaoMedia(int qtdTipos[], int qtdCardsDeck){


        int qtdMaoInicial = qtdCardsDeck < ControleConstantes.QTD_INICIAL_CARDS ? qtdCardsDeck : ControleConstantes.QTD_INICIAL_CARDS;

        System.out.println("(DeckCalculator)calcularMaoMedia - qtdMaoInicial: " + qtdMaoInicial + " qtdCardsDeck: " + qtdCardsDeck );

        float maiorProbabilidade;
        MtgCard auxCard;
        ArrayList<MtgCard> cardList = new ArrayList<>();



        while(qtdMaoInicial > 0){

            auxCard = new MtgCard();    //A cada verificação, um novo card é instanciado
            auxCard.setProbabilidade(0); //A probabilidade da atual checagem na tabela


            for(int i = 0; i < qtdTipos.length ; i++){  //Verificar cada coluna primeiro

                maiorProbabilidade = 0;

                if(qtdTipos[i] > 0){                    //Apenas se a quantidade daquele tipo for maior que zero

                    for(int j = 1; j <= qtdMaoInicial && j <= qtdTipos[i]; j++){    //Para cada quantidade possível até o máximo da mão de cartas


                        System.out.println("(DeckCalculator)calcularMaoMedia - qtdTipos[i] " + qtdTipos[i] + " j " + j);

                        float probabilidade = calcularDistribuicaoHipergeometrica(qtdCardsDeck, qtdTipos[i], qtdMaoInicial, j);

                        System.out.println("(DeckCalculator)calcularMaoMedia - Calculando " + j + " x " + ECardTypes.values()[i].name() + " = " + probabilidade);

                        if(probabilidade > maiorProbabilidade){

                            maiorProbabilidade = probabilidade;

                            if(probabilidade > auxCard.getProbabilidade()) {
                                auxCard.setHeaderType(ECardTypes.values()[i]);
                                auxCard.setProbabilidade(probabilidade);
                                auxCard.setQuantity(j);
                            }
                        }else if(probabilidade < maiorProbabilidade){
                            break;
                        }
                    }

                }
            }

            System.out.println("(DeckCalculator)calcularMaoMedia - Selecionado o tipo " + auxCard.getQuantity() + " x " + auxCard.getHeaderType().name() + " com a probabilidade de: "  + auxCard.getProbabilidade() + ". qtdMaoInicial: " + qtdMaoInicial + " qtdCardsDeck: " + qtdCardsDeck );

            qtdMaoInicial -= auxCard.getQuantity();
            qtdCardsDeck -= qtdTipos[auxCard.getHeaderType().getPosition()];
            qtdTipos[auxCard.getHeaderType().getPosition()] = 0;


            cardList.add(auxCard);

        }

        return cardList;

    }

    private static float calcularDistribuicaoHipergeometrica(int tamanhoPopulacao, int sucessosPossiveis, int tamanhoAmostra, int sucessosDesejados){

        if(tamanhoPopulacao == sucessosPossiveis){
            if(sucessosDesejados <= tamanhoPopulacao){
                return sucessosDesejados;
            }
        }

        BigDecimal ff1 = fatorial(sucessosPossiveis).divide(fatorial(sucessosDesejados).multiply(fatorial(sucessosPossiveis - sucessosDesejados)) , BigDecimal.ROUND_FLOOR);
       System.out.println("(DeckCalculator)calcularDistribuicaoHipergeometrica - ff1: " +  ff1);
        BigDecimal ff2 = fatorial(tamanhoPopulacao - sucessosPossiveis).divide(fatorial(tamanhoAmostra - sucessosDesejados).multiply(fatorial ((tamanhoPopulacao - sucessosPossiveis)-(tamanhoAmostra - sucessosDesejados))), BigDecimal.ROUND_FLOOR);
       System.out.println("(DeckCalculator)calcularDistribuicaoHipergeometrica - ff2: " +  ff2);
        BigDecimal ff3 = fatorial(tamanhoPopulacao).divide(fatorial(tamanhoAmostra).multiply(fatorial(tamanhoPopulacao - tamanhoAmostra)), BigDecimal.ROUND_FLOOR);
       System.out.println("(DeckCalculator)calcularDistribuicaoHipergeometrica - ff3: " +  ff3);
        BigDecimal ret = (ff1.multiply(ff2)).divide(ff3, 5, RoundingMode.HALF_UP);
       System.out.println("(DeckCalculator)calcularDistribuicaoHipergeometrica - ret: " +  ret);
       System.out.println("(DeckCalculator)calcularDistribuicaoHipergeometrica - float: " +  ret.floatValue());
        return ret.floatValue();
    }

    private static BigDecimal fatorial(int N)
    {
        BigDecimal multi = new BigDecimal (1);

        for (int i = 1; i <= N; i++) {
            multi = multi.multiply(new BigDecimal(i));
        }
        return multi;
    }







}
