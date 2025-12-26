package org.example;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

/**
 * Cette classe implémente une série d'heuristiques du problème
 * du voyageur de commerce. Deux pour être exact : * Steepest Hill Climbing * et * Liste Taboo *.
 * Variables:
 * int n : Nombre de villes a parcourir
 * int[][] villes : tableau de villes avec leur id et coordonnées correspondantes
 *
 */
public class VoyageurCommerce extends Heuristiques {

    private final int ID = 0;
    private final int X = 1;
    private final int Y = 2;

    private VoisinStrategy voisinStrategy;
    private int n;
    private int[][] villes;
    private Random random;
    public VoyageurCommerce(String filename, VoisinStrategy strategy){
        this.random = new Random();
        this.villes = readFile(filename);
        this.voisinStrategy = strategy;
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

        int[][] localVilles = new int[this.n][3];
        for (int i= 0; i < n; i++){
            for(int j = 0; j < 3; j++){
                if(s.hasNext()) localVilles[i][j] = Integer.parseInt(s.next());
                else break;
            }
        }
        return localVilles;
    }

    public int[] solutionInitiale(){
        // Initialisation
        int[] solution = new int[this.n];
        for(int i = 0; i < this.n; i++){
            solution[i] = i+1;
        }
        // swap
        for(int i = 0; i < this.n; i++){
            int j = this.random.nextInt(this.n);
            if(j == i) continue;
            solution[i] = solution[i] + solution[j];
            solution[j] = solution[i] - solution[j];
            solution[i] = solution[i] - solution[j];
        }
        return solution;
    }

    public double calculValeurSolution(int[] solution){
        int posUn = solution[0]-1;
        double distanceEucilidienne = Math.sqrt( Math.pow( villes[0][X] - villes[posUn][X],2 ) + Math.pow( villes[0][Y] - villes[posUn][Y], 2 ) );
        for(int i = 1; i < solution.length-1; i++){
            int idxVille1 = solution[i]-1;
            int idxVille2 = solution[i+1]-1;
            distanceEucilidienne += Math.sqrt( Math.pow( villes[ idxVille1 ][X] - villes[ idxVille2 ][X],2 ) + Math.pow( villes[idxVille1][Y] - villes[idxVille2][Y], 2 ) );
        }

        return Math.round(distanceEucilidienne);
    }

    public int[] meilleurVoisin(int[] solution ){
        int[][] voisins =  this.voisinStrategy.voisins(solution);
        int[] meilleurVoisin = new int[this.n];
        double valeurMeilleurVoisin = Double.MAX_VALUE;
        for(int i = 0; i < this.n; i++){
            if(voisins[i][0] == 0) continue;
            if(valeurMeilleurVoisin > calculValeurSolution(voisins[i])){
                valeurMeilleurVoisin = calculValeurSolution(voisins[i]);
                meilleurVoisin = voisins[i];
            }
        }
        return meilleurVoisin;
    }

    public int[] methodeTaboo(int[] solution, int MAX_depl){
        return null;
    }

    public static void main(String[] args){
        String[] filenames = { "town19.txt", "tsp5.txt", "tsp25.txt", "tsp50.txt", "tsp101.txt" };
        String filename = filenames[3];

        Heuristiques pb = new VoyageurCommerce( filename, new TwoOpt());
        int[] s = pb.solutionInitiale();
        // On fait MAX_essais redemarragges, pour chaque steepesHillClimbing
        int [] meilleurSolution = pb.steepestHillClimbingAvecRedemarrage(1000, 1000);
        System.out.println("meilleure solution" + Arrays.toString(meilleurSolution));
        System.out.println("valeur : " + pb.calculValeurSolution(meilleurSolution));
    }

}
