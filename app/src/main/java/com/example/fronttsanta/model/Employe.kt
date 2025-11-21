package com.fronttsanta.model
import java.io.Serializable

data class Employee(
    val id: Int? = null,
    val numEmp: String,
    val nom: String,
    val nbjour: Int,
    val tauxjour: Int
) : Serializable

