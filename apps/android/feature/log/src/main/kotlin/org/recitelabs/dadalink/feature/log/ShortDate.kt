package org.recitelabs.dadalink.feature.log

import java.time.format.DateTimeFormatter

/** "20 Oct", in the language of the phone. The entry's details show the year. */
internal val ShortDate: DateTimeFormatter get() = DateTimeFormatter.ofPattern("d MMM")
