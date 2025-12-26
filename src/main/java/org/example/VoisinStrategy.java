package org.example;

/**
 * Cette interface permet d'implémenter plusieurs stratégies de calcul des voisins d'un element
 * s. Les stratégies de calcul sont spécifiques pour le problème de Voyageur de commerce
 *
 * Il aurait été possible d'implémenter des stratégies de calcul de voisins pour le problème
 * UBQP, hors cela aurait sacrifié une partie de la performance du programme. Un choix à du être fait.
 */
public interface VoisinStrategy {
    /**
     *
     * @param s element dont on souhaite extraire ces voisins.
     * @return liste contenant tous les voisins.
     */
    int[][] voisins(int[] s);
}
