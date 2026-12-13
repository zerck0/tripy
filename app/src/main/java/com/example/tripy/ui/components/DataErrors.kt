package com.example.tripy.ui.components

import com.example.tripy.domain.model.DataError

fun DataError.message(): String = when (this) {
    DataError.NETWORK -> "Pas de connexion. Les données déjà enregistrées restent consultables."
    DataError.UNAUTHORIZED -> "Clé REST Countries manquante ou refusée (voir le README)."
    DataError.SERVER -> "Le serveur a renvoyé une réponse inattendue."
}
