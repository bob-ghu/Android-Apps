package com.example.app9_fileio

import java.io.File

fun main() {
//    print("Write here: ")
//    val input = readLine()
//    println("You typed:  $input")

//    File("C:\\Users\\(Username)\\AndroidStudioProjects\\App9_FileIO\\app\\src\\main\\res\\raw\\input.txt")
//        .forEachLine {
//            println(it)
//        }

//    val list = File("C:\\Users\\(Username)\\AndroidStudioProjects\\App9_FileIO\\app\\src\\main\\res\\raw\\input.txt")
//        .readLines()
//    for (i in list){
//        println(i)
//    }

//    val list = mutableListOf<MyWord>()
//    File("C:\\Users\\(Username)\\AndroidStudioProjects\\App9_FileIO\\app\\src\\main\\res\\raw\\input.txt")
//        .forEachLine {
//            list.add(MyWord(it))
//        }
//    for (i in list){
//        println(i.word)
//    }

    val list = mutableListOf<MyWord>()
    File("C:\\Users\\(Username)\\AndroidStudioProjects\\App9_FileIO\\app\\src\\main\\res\\raw\\input.txt")
        .forEachLine {
            val temp = it.split(",","!", " ", "@")
            println(temp)
            list.add(MyWord(temp[0], temp[1].toInt()))
        }
    println(list)
    for (i in list){
        println(i)
        println("${i.word}, ${i.num}")
    }
}

data class MyWord(val word:String, val num:Int)