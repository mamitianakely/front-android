package com.example.fronttsanta

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fronttsanta.model.Employee
import com.fronttsanta.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EmployeeListActivity : ComponentActivity() {

    private var employees by mutableStateOf<List<Employee>>(emptyList())
    private var isLoading by mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EmployeeListScreen()
        }
    }

    override fun onResume() {
        super.onResume()
        loadEmployees()
    }

    private fun loadEmployees() {
        isLoading = true
        RetrofitClient.instance.getEmployees().enqueue(object : Callback<List<Employee>> {
            override fun onResponse(call: Call<List<Employee>>, response: Response<List<Employee>>) {
                if (response.isSuccessful) {
                    employees = response.body() ?: emptyList()
                    Log.d("EMPLOYES", "Reçus : $employees")
                } else {
                    Toast.makeText(this@EmployeeListActivity, "Erreur chargement", Toast.LENGTH_SHORT).show()
                }
                isLoading = false
            }

            override fun onFailure(call: Call<List<Employee>>, t: Throwable) {
                Toast.makeText(this@EmployeeListActivity, "Erreur réseau : ${t.message}", Toast.LENGTH_LONG).show()
                isLoading = false
            }
        })
    }

    private fun deleteEmployee(id: Int) {
        RetrofitClient.instance.deleteEmployee(id).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                Toast.makeText(this@EmployeeListActivity, "Employé supprimé", Toast.LENGTH_SHORT).show()
                loadEmployees()
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(this@EmployeeListActivity, "Erreur suppression : ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    @Composable
    fun EmployeeListScreen() {
        val salaires = employees.map { it.nbjour * it.tauxjour }
        val salaireMax = salaires.maxOrNull() ?: 0
        val salaireMin = salaires.minOrNull() ?: 0
        val salaireTotal = salaires.sum()

        Scaffold(
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        val intent = Intent(this@EmployeeListActivity, EmployeeFormActivity::class.java)
                        startActivity(intent)
                    },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Text("+", color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Liste des employés",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (isLoading) {
                    CircularProgressIndicator()
                } else if (employees.isEmpty()) {
                    Text("Aucun employé trouvé.")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(employees) { emp ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                elevation = CardDefaults.cardElevation(6.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Numéro : ${emp.numEmp}", style = MaterialTheme.typography.titleMedium)
                                    Text("Nom : ${emp.nom}")
                                    Text("Jours : ${emp.nbjour}, Taux : ${emp.tauxjour}")
                                    Text("Salaire = ${emp.nbjour * emp.tauxjour} Ar")

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        IconButton(onClick = {
                                            val intent = Intent(this@EmployeeListActivity, EmployeeFormActivity::class.java)
                                            intent.putExtra("employee", emp)
                                            startActivity(intent)
                                        }) {
                                            Icon(
                                                imageVector = Icons.Filled.Edit,
                                                contentDescription = "Modifier",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(onClick = {
                                            deleteEmployee(emp.id ?: 0)
                                        }) {
                                            Icon(
                                                imageVector = Icons.Filled.Delete,
                                                contentDescription = "Supprimer",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 👉 Ajout en bas de la liste
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                StatCard("Salaire max", salaireMax, MaterialTheme.colorScheme.secondary)
                                StatCard("Salaire min", salaireMin, MaterialTheme.colorScheme.tertiary)
                                StatCard("Total salaires", salaireTotal, MaterialTheme.colorScheme.primary)
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            SalaryPieChart(
                                salaireTotal = salaireTotal,
                                salaireMax = salaireMax,
                                salaireMin = salaireMin
                            )
                        }
                    }
                }
            }
        }
    }


    @Composable
    fun StatCard(label: String, value: Int, color: Color) {
        Card(
            modifier = Modifier
                .padding(4.dp)
                .width(110.dp),
            colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(label, style = MaterialTheme.typography.labelMedium)
                Text(
                    "$value Ar",
                    style = MaterialTheme.typography.titleMedium,
                    color = color
                )
            }
        }
    }


    // Composable pour le graphique en camembert
    @Composable
    fun SalaryPieChart(salaireTotal: Int, salaireMax: Int, salaireMin: Int) {
        val entries = listOf(
            PieEntry(salaireTotal.toFloat(), "Total"),
            PieEntry(salaireMax.toFloat(), "Max"),
            PieEntry(salaireMin.toFloat(), "Min")
        )

        key(salaireTotal, salaireMax, salaireMin) {
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                factory = { context ->
                    PieChart(context).apply {
                        val dataSet = PieDataSet(entries, "Salaires")
                        dataSet.setColors(
                            android.graphics.Color.BLUE,
                            android.graphics.Color.GREEN,
                            android.graphics.Color.RED
                        )
                        dataSet.valueTextSize = 16f
                        dataSet.sliceSpace = 4f

                        this.data = PieData(dataSet)
                        description = Description().apply { text = "Salaires" }
                        isRotationEnabled = true
                        animateY(1000)
                    }
                }
            )
        }
    }
}
