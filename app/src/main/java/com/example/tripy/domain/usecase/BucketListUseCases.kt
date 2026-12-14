package com.example.tripy.domain.usecase

import com.example.tripy.domain.model.CountryItem
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.model.Priority
import com.example.tripy.domain.repository.CountryStatusRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.Collator
import java.util.Locale
import javax.inject.Inject

/** Pays « à visiter » de l'utilisateur, triés pour la bucket list. */
class ObserveBucketListUseCase @Inject constructor(private val observeCountryItems: ObserveCountryItemsUseCase) {
    operator fun invoke(): Flow<List<CountryItem>> = observeCountryItems().map(BucketListOrder::apply)
}

/** Statut posé tel quel (sans bascule) : « Marquer comme visité » et son annulation. */
class SetCountryStatusUseCase @Inject constructor(private val repository: CountryStatusRepository) {
    suspend operator fun invoke(code: String, status: CountryStatus) = repository.setStatus(code, status)
}

class SetCountryPriorityUseCase @Inject constructor(private val repository: CountryStatusRepository) {
    suspend operator fun invoke(code: String, priority: Priority) = repository.setPriority(code, priority)
}

/** Garde les pays « à visiter », du plus prioritaire au moins prioritaire, puis par nom. */
object BucketListOrder {
    // Collator français : « Égypte » se range avec les E, pas après le Z.
    private val collator = Collator.getInstance(Locale.FRENCH)

    fun apply(items: List<CountryItem>): List<CountryItem> = items
        .filter { it.mark?.status == CountryStatus.WISHLIST }
        .sortedWith(
            compareBy<CountryItem> { it.mark?.priority?.ordinal ?: Priority.MEDIUM.ordinal }
                .thenBy(collator) { it.country.name },
        )
}
