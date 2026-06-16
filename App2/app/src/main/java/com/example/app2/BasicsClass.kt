package com.example.app2

fun main() {
    val aClass = BasicsClass()
    val aStudent = Student("Siew")
    println("Name: ${aStudent.name} || Age: ${aStudent.getAge()}")

    val firstDice = Dice()
    println("${firstDice.sides}")
}

class BasicsClass {
    init {
        println("Object created")
    }
}

open class Student(_name:String) {
    var name = _name
    private var age = 21

    fun getAge():Int {
        return age
    }
}

class InterStudent:Student() {

}