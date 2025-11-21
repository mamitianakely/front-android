package com.example.fronttsanta

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fronttsanta.model.Employee
import com.fronttsanta.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.Serializable

class EmployeeFormActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Récupération de l'employé à modifier (si présent)
        val employeeToEdit = intent.getSerializableExtra("employee") as? Employee

        setContent {
            EmployeeForm(employeeToEdit)
        }
    }

    @Composable
    fun EmployeeForm(employee: Employee?) {
        var numEmp by remember { mutableStateOf(employee?.numEmp ?: "") }
        var nom by remember { mutableStateOf(employee?.nom ?: "") }
        var nbJour by remember { mutableStateOf(employee?.nbjour?.toString() ?: "") }
        var tauxjour by remember { mutableStateOf(employee?.tauxjour?.toString() ?: "") }

        val isEditMode = employee != null

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isEditMode) "Modifier l'employé" else "Ajouter un employé",
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = numEmp,
                onValueChange = { numEmp = it },
                label = { Text("Numéro Employé") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = nom,
                onValueChange = { nom = it },
                label = { Text("Nom") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = nbJour,
                onValueChange = { nbJour = it },
                label = { Text("Nombre de jours") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = tauxjour,
                onValueChange = { tauxjour = it },
                label = { Text("Taux journalier") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (numEmp.isNotBlank() && nom.isNotBlank() && nbJour.isNotBlank() && tauxjour.isNotBlank()) {
                        val emp = Employee(
                            id = employee?.id,
                            numEmp = numEmp,
                            nom = nom,
                            nbjour = nbJour.toIntOrNull() ?: 0,
                            tauxjour = tauxjour.toIntOrNull() ?: 0
                        )

                        if (isEditMode && emp.id != null) {
                            // 🔁 Modification
                            RetrofitClient.instance.updateEmployee(emp.id, emp)
                                .enqueue(object : Callback<Employee> {
                                    override fun onResponse(call: Call<Employee>, response: Response<Employee>) {
                                        Toast.makeText(this@EmployeeFormActivity, "Employé modifié", Toast.LENGTH_SHORT).show()
                                        finish()
                                    }

                                    override fun onFailure(call: Call<Employee>, t: Throwable) {
                                        Toast.makeText(this@EmployeeFormActivity, "Erreur : ${t.message}", Toast.LENGTH_LONG).show()
                                    }
                                })
                        } else {
                            // ➕ Création
                            RetrofitClient.instance.createEmployee(emp)
                                .enqueue(object : Callback<Employee> {
                                    override fun onResponse(call: Call<Employee>, response: Response<Employee>) {
                                        Toast.makeText(this@EmployeeFormActivity, "Employé ajouté", Toast.LENGTH_SHORT).show()
                                        finish()
                                    }

                                    override fun onFailure(call: Call<Employee>, t: Throwable) {
                                        Toast.makeText(this@EmployeeFormActivity, "Erreur : ${t.message}", Toast.LENGTH_LONG).show()
                                    }
                                })
                        }
                    } else {
                        Toast.makeText(this@EmployeeFormActivity, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEditMode) "Modifier" else "Enregistrer")
            }
            // ❌ Bouton Annuler
            OutlinedButton(
                onClick = { finish() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Annuler")
            }
        }
    }
}
