package common;

/**
 * Interface pour le pattern Observer
 * Permet aux clients de recevoir des notifications du serveur
 */
public interface ClientObserver {
    /**
     * Méthode appelée quand un événement se produit
     * @param event Description de l'événement (ex: "SPOT_RESERVED:L1-S01")
     */
    void update(String event);
}