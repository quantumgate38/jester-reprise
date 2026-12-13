package com.wakgoxo7.sezhuh.domain.model

fun formatScore(value: Int): String {
    val digits = value.toString()
    if (digits.length <= 3) return digits
    val builder = StringBuilder()
    var counter = 0
    for (index in digits.lastIndex downTo 0) {
        builder.append(digits[index])
        counter += 1
        if (counter % 3 == 0 && index > 0) builder.append(',')
    }
    return builder.reverse().toString()
}
