package com.verityapps.cryptowalletapp.data.local

import androidx.room.TypeConverter
import java.math.BigDecimal

/** Money is stored as text so no precision is lost to floating point. */
class Converters {
    @TypeConverter
    fun fromBigDecimal(value: BigDecimal?): String? = value?.toPlainString()

    @TypeConverter
    fun toBigDecimal(value: String?): BigDecimal? = value?.let(::BigDecimal)
}
