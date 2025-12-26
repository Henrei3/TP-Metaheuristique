package org.example;

import java.util.Arrays;

/**
 * Calcul d'heuristiques d'un problème. Dans notre cas l'heuristique steepestHillClimbing peut
 * se généraliser en utilisant les fonctions suivantes:
 * - solutionInitiale
 * - calculValeurSolution
 * - meilleurVoisin
 * Attention : Ces heuristiques sont pertinentes uniquement pour le cas
 * de minimisation d'un problème.
 *
 */
public abstract class Heuristiques {

    protected abstract int[] solutionInitiale();
    protected abstract double calculValeurSolution( int[] s );
    public abstract int[] meilleurVoisin( int[] s );

    /**
     *
     * Algorithme du steepest hill climbing
     * On considère la version ou "meilleur" signifie "strictement meilleur"
     *
     * @param s
     * @param MAX_DEPL
     * @return
     */
    public int[] steepestHillClimbing(int [] s, int MAX_DEPL){
        int nb_depl = 0; boolean STOP = false;
        double valeurS = this.calculValeurSolution(s);
        while(!STOP && nb_depl < MAX_DEPL ){
            int[] s_prime = this.meilleurVoisin(s);
            if (s_prime == null) {
                nb_depl++;
                continue;
            }
            double valeurS_prime = this.calculValeurSolution( s_prime );
            if( valeurS_prime < valeurS){
                valeurS = valeurS_prime;
                s = s_prime;
            }
            else STOP = true;
            nb_depl++;
        }
        //System.out.println("Valeur du point local optimal" + valeurS);
        return s;
    }

    public int[] steepestHillClimbingAvecRedemarrage( int MAX_essais , int max_depl){
        int[] allInAllBetter = this.solutionInitiale();
        double valueSolution = calculValeurSolution(allInAllBetter);
        for( int i = 0; i < MAX_essais; i++ ){
            int [] s = this.solutionInitiale();
            int[] betterLocalSolution = steepestHillClimbing(s, max_depl);
            if ( calculValeurSolution(betterLocalSolution) < valueSolution ){
                allInAllBetter = betterLocalSolution;
                valueSolution = calculValeurSolution( allInAllBetter );
            }
        }
        return allInAllBetter;
    }

}
