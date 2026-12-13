package com.example.tripy.domain.model

/** Erreurs de chargement des données distantes, affichées à l'utilisateur. */
enum class DataError {
    /** Pas de réseau ou serveur injoignable. */
    NETWORK,
    /** Clé d'API absente ou refusée. */
    UNAUTHORIZED,
    /** Réponse inattendue du serveur. */
    SERVER,
}
