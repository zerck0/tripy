package com.example.tripy.data.remote.restcountries

import com.google.gson.annotations.SerializedName

// Forme des réponses v5 : { "data": { "objects": [...], "meta": {...} } }. Tout est nullable :
// Gson ne respecte pas la nullabilité Kotlin, on valide au moment du mapping.

data class CountriesResponseDto(val data: CountriesDataDto?)

data class CountriesDataDto(
    val objects: List<CountryDto>?,
    val meta: MetaDto?,
)

data class MetaDto(
    val total: Int?,
    val more: Boolean?,
)

data class CountryDto(
    val names: NamesDto?,
    val codes: CodesDto?,
    val capitals: List<CapitalDto>?,
    val region: String?,
    val languages: List<LanguageDto>?,
    val currencies: List<CurrencyDto>?,
    val flag: FlagDto?,
    val classification: ClassificationDto?,
)

data class NamesDto(
    val common: String?,
    val translations: Map<String, TranslationDto>?,
)

data class TranslationDto(val common: String?)

data class CodesDto(@SerializedName("alpha_3") val alpha3: String?)

data class CapitalDto(val name: String?)

data class LanguageDto(
    /** Code BCP 47 (« ja », « gsw »…), présent même quand il n'y a pas de code ISO 639-1. */
    val bcp47: String?,
    @SerializedName("iso639_1") val iso6391: String?,
    val name: String?,
)

data class CurrencyDto(
    val code: String?,
    val name: String?,
)

data class FlagDto(@SerializedName("url_png") val urlPng: String?)

data class ClassificationDto(val sovereign: Boolean?)
