package org.example;
import java.io.*;
import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

/**
 * This is the implementation of different metaheuristics used for the UBQP problem
 * (Unconstrained binary quadratic problem). This problem aims to minimize
 * this formulae
 *
 *  <pre>
 *  f(X) = &sum; <sup>n</sup> &sum; <sup>n</sup> Q<sub>ij</sub> &sdot; X[i] &sdot; X[j]
 *         <sup>i=1</sup>           <sup>j=1</sup>
 *  </pre>
 *  Where:
 *  <ul>
 *  <li><b>X</b> is a vector of length n.</li> Having as a value 0 or 1
 *  <li><b>Q</b> is an n x n matrix.</li>
 *  </ul>
 *
 */
public class UBQP extends Heuristiques{

    private final int[][] Q;
    private int n;
    private int p;
    private Random randomObject;

    public UBQP(String namefile) {
        this.Q = readFile(namefile);
        this.randomObject = new Random();
    }

    private int[][] readFile(String namefile) {

        File f = new File(System.getProperty("java.class.path")+"/"+namefile);
        Scanner s = null;
        try {
            s = new Scanner(f);
        } catch (IOException e){
            System.out.println("There was an error reading the file" + e.getMessage());
        }
        assert s != null;
        this.n = Integer.parseInt(s.next());
        this.p = Integer.parseInt(s.next());
        int[][] localQ = new int[n][n];
        for (int i= 0; i < n; i++){
            for(int j=0; j < n; j++){
                if(s.hasNext()) localQ[i][j] = Integer.parseInt(s.next());
                else break;
            }
        }
        return localQ;
    }

    /**
     * On tire un vecteur X au hasard
     */
    public int[] solutionInitiale(){

        int[] X = new int[this.n];
        for(int i = 0; i < this.n; i++){
            double randomNumber = this.randomObject.nextDouble();

            if (randomNumber < 0.5) X[i] = 0;
            else X[i] = 1;
        }
        return X;
    }

    public double calculValeurSolution(int[] X){
        int solution = 0;
        for (int i = 0; i < this.n; i++){
            for (int j = 0; j < this.n; j++){
                solution += this.Q[i][j] * (X[i] * X[j]);
            }
        }
        return solution;
    }

    /**
     *
     * We try to search for the maximal occurrence
     * and if there are multiple we take a random one out of the bunch
     * We will do this in two steps.
     * First we find maximal value
     * Second we filter so that we have an array of maximal repeated elements if existent
     * The algorithm is O(2n).
     *
     * In our context values will be of size n since it's all possible neighbours from
     * an array size n
     *
     * @param values values to compare
     * @return the index of the maximal value
     */
    private int getRandomMinValueIndex(double[] values){

        int minIndex = 0;
        for (int i = 1; i < values.length; i++){
            if(values[minIndex] > values[i]) minIndex = i;
        }
        // We filter
        int[] minIndexValues = new int[this.n];
        int mIVSize = 0;
        for (int i = 0; i < values.length; i++){
            if( values[minIndex] == values[i] && minIndex != i ){
                minIndexValues[mIVSize++] = i;
            }
        }

        return minIndexValues[this.randomObject.nextInt(mIVSize+1)];
    }

    /**
     * Cette méthode est dediée à être utilisée par
     * la méthode steepest hill climbing
     * Une méthode différence à celle de liste taboo.
     * Il s'avère qu'elle est plus efficace dans ces résultats.
     * @param X Element dont on souhaite extraire ces voisins
     * @return le meilleur voisin
     */
    public int[] meilleurVoisin( int[] X ){
        int[][] voisins = new int[this.n][this.n];

        for (int i = 0; i < n; i++){
            int[] voisin = X.clone();
            voisin[i] = 1 - voisin[i];
            voisins[i] = voisin;
        }

        voisins = Arrays.stream(voisins)
                .filter( voisin -> Arrays.stream(voisin).sum() >= this.p )
                .toArray(int[][]::new);

        double[] valeursVoisins = Arrays.stream(voisins)
                .mapToDouble(this::calculValeurSolution)
                .toArray();
        if(voisins.length == 0) return null;

        return voisins[getRandomMinValueIndex(valeursVoisins)];
    }

    /**
     * Méthode Dedié à être utilisée par liste taboo
     * @param X Valeur dont on souhaite extraire ces voisins
     * @param tabooList liste taboo en cours
     * @return meilleur voisin
     */
    public int[] meilleurVoisin(int[]X, int[][] tabooList){
        double[] valeursVoisins = new double[this.n];
        int[][] voisins = new int[this.n][this.n];

        for (int i = 0; i < n; i++){
            int[] voisin = X.clone();
            voisin[i] = 1 - voisin[i];
            for (int[] ints : tabooList) {
                if (Arrays.equals(voisin, ints)) {
                    voisin = null;
                    break;
                }
            }
            if(voisin != null){
                voisins[i] = voisin;
                valeursVoisins[i] = calculValeurSolution(voisin);
            } else {
                valeursVoisins[i] = Integer.MAX_VALUE;
            }
        }

        return voisins[getRandomMinValueIndex(valeursVoisins)];
    }

    public int[] methodeTaboo(int[] s, int NbPas){
        int maxSizeTabooArray = this.n / 3;

        int[] s_star = s.clone();
        double valeurSolution = calculValeurSolution(s_star);
        int [][] taboos = new int[this.n][maxSizeTabooArray];
        int tabooSize = 0;
        for( int i = 0; i < NbPas; i++ ){
            int[] s_prime = meilleurVoisin(s, taboos);
            taboos[(tabooSize++)%maxSizeTabooArray] = s;
            double valeurSolutionSPrime = calculValeurSolution(s_prime);
            s = s_prime;
            if( valeurSolution < valeurSolutionSPrime ) {
                valeurSolution = valeurSolutionSPrime;
                s_star = s_prime;
            }
        }
        return s_star;
    }

    public static void main(String[] args) {

        String[] filenames = {"partition6.txt", "graphe12345.txt", "graphe7.txt"};
        String filename = filenames[1];
        Heuristiques pb = new UBQP(filename);
        int[] X = pb.steepestHillClimbingAvecRedemarrage(90000, 1000);
        System.out.println("Meilleure solution pour " + filename + " " + Arrays.toString(X));
        System.out.println( "Score : " + pb.calculValeurSolution(X) );

    }
}
