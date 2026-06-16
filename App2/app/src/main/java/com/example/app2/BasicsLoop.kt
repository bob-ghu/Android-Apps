package com.example.app2

fun main() {
    var x:Int = 1
    while (x <= 10) {
        print("$x")
        x++
    }
    println("\nEnd of while loop")

    var y:Int = 1
    do {
        print("$y")
        y++
    } while (y <= 10)
    println("\nEnd of do..while loop")

    for (z in 1..10) {
        print("$z")
    }
    println("\nEnd of for loop")

    val myword = "Hello"
    for (w in myword.uppercase()) {
        print("$w, ")
    }
}