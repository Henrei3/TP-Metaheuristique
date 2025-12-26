package org.example;

import java.util.Arrays;

public class TwoSwap implements VoisinStrategy {

    /**
     * Compléxité : un swap par paire i,j dans 0 <= i < j <= n
     * Donc O( n^2 / 2 )
     * Pour un tableau de taille 18. On fera 18 swaps pour i = 0
     * 17 pour i = 1. Ainsi de suite jusqu'a arriver à 1 swap pour i = 18.
     * Ce qui vient donc à faire (18^2)/2
     *
     * @param s element dont on souhaite extraire ces voisins.
     */
    @Override
    public int[][] voisins(int[] s) {
        int[][] voisins = new int[(int)Math.pow(s.length,2)/2][s.length];
        int voisinsSize = 0;
        for(int i = 0; i < s.length-1; i++){
            System.out.println("i "+i);
            for(int j = i+1; j > i && j < s.length; j++){
                int [] s_copy = s.clone();
                s_copy[i] += s_copy[j];
                s_copy[j] = s_copy[i] - s_copy[j];
                s_copy[i] -= s_copy[j];
                voisins[voisinsSize++] = s_copy;
            }
        }
        return voisins;
    }
}
