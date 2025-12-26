package org.example;

public class TwoOpt implements VoisinStrategy {

    /**
     * On inverse un segment de la séquence S ;
     * plus précisément, pour toute paire i, j, avec 1 ≤ i < j ≤ n,
     * ′
     * un voisin S de S est défini en inversant les villes du segment S[i] . . . S[j]
     * Cela revient à échanger S[i] et S[j], mais aussi S[i+1] et S[j −1], S[i+2] et S[j −2].
     * Donc pour i = 1 et j = 2 on fera 2 échanges. Mais pour i = 1 et j = n, on fera j-1/2 échanges.
     *Compléxité : (j-1)/2 swaps par couple i,j dans 0 <= i < j <= n
     * Donc : O( (n^2/2) * (j-1)/2). Ce qui le rend en pratique
     * couteux en temps de calcul.
     */
    @Override
    public int[][] voisins(int[] s) {

        int[][] voisins = new int[(int)Math.pow(s.length,2)/2][s.length];
        int voisinsSize = 0;
        for(int i = 0; i < s.length-1; i++){
            for(int j = i+1; j > i && j < s.length; j++){
                voisins[voisinsSize++] = swapSegment(i,j,s.clone());
            }
        }

        return voisins;
    }

    private int[] swapSegment(int i, int j, int[] solution){
        int swapSegmentSize = (j-i)/2 %2 == 0 ? (j-i)/2 : ((j-i)/2)-1;
        for(int count = 0; count < swapSegmentSize; count++){
            solution[i+count] += solution[j-count];
            solution[j-count] = solution[i+count] - solution[j-count];
            solution[i+count] -= solution[j-count];
            if(solution[i+count] == 0) {

                System.out.println("i "+ i +" j " + j + " segment size "+swapSegmentSize);
            }
        }
        return solution;
    }
}

