package com.example.app2

fun main() {
    var result:Int = toAdd(3,3)
    println("$result")

    print("Enter grade: ")
    var grade = readln().toInt()
    if (grade != null) {
        try { println(gradePassFail(grade)) }
        catch (e: NumberFormatException) { println("Error") }
    }
    else {
        println("No input received")
    }

    val randNum = (1..6).random()
    println("$randNum")
}

fun toAdd(c:Int, d:Int):Int {
    return (c+d)
}

fun gradePassFail(grade:Int):String {
    if (grade in 1..100) {
        if (grade >= 50) return "Pass"
        else return "Failed"
    }
    else return "Invalid score"
}