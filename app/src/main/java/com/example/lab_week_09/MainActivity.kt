package com.example.lab_week_09 // PASTIKAN INI SESUAI NAMA PACKAGE ANDA

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

// Import untuk Elemen UI Kustom Anda
import com.example.lab_week_09.ui.theme.OnBackgroundItemText
import com.example.lab_week_09.ui.theme.OnBackgroundTitleText
import com.example.lab_week_09.ui.theme.PrimaryTextButton
import com.example.lab_week_09.ui.theme.LAB_WEEK_09Theme

// Import untuk Moshi (JSON)
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

// Import untuk URL Encoding
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LAB_WEEK_09Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Buat NavController
                    val navController = rememberNavController()
                    // Panggil App Composable sebagai root
                    App(navController = navController)
                }
            }
        }
    }
}

// Data class untuk menyimpan data Student
data class Student(
    var name: String
)

// Root Composable baru yang mengatur Navigasi
@Composable
fun App(navController: NavHostController) {
    // NavHost adalah container untuk semua halaman/rute
    NavHost(
        navController = navController,
        startDestination = "home" // Halaman awal
    ) {
        // Rute untuk halaman "home"
        composable("home") {
            // Panggil Home Composable
            // 'it' adalah String JSON yang sudah di-encode
            Home(navigateFromHomeToResult = {
                navController.navigate("resultContent/?listData=$it")
            })
        }

        // Rute untuk halaman "resultContent"
        composable(
            route = "resultContent/?listData={listData}", // Terima argumen listData
            arguments = listOf(navArgument("listData") { // Definisikan tipe argumen
                type = NavType.StringType
            })
        ) {
            // Ambil argumen dan kirim ke ResultContent
            ResultContent(
                it.arguments?.getString("listData").orEmpty()
            )
        }
    }
}

// Composable "Parent" yang mengelola State
@Composable
fun Home(
    navigateFromHomeToResult: (String) -> Unit // Parameter untuk navigasi
) {
    // State untuk list data
    val listData = remember {
        mutableStateListOf(
            Student("Tanu"),
            Student("Tina"),
            Student("Tono")
        )
    }

    // State untuk input field
    var inputField by remember { mutableStateOf(Student("")) }

    // Panggil HomeContent (UI) dengan state dan lambda
    HomeContent(
        listData = listData,
        inputField = inputField,
        // Lambda untuk update 'inputField' state
        onInputValueChange = { newName ->
            inputField = inputField.copy(name = newName)
        },
        // Lambda untuk tombol 'Submit'
        onButtonClick = {
            // VALIDASI: Cek jika input tidak kosong
            if (inputField.name.isNotBlank()) {
                // Tambahkan data baru ke list
                listData.add(inputField)
                // Kosongkan input field
                inputField = Student("")
            }
        },
        // Lambda untuk tombol 'Finish' (Navigasi)
        navigateFromHomeToResult = {
            // 1. Setup Moshi
            val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
            val listType = Types.newParameterizedType(List::class.java, Student::class.java)
            val adapter: JsonAdapter<List<Student>> = moshi.adapter(listType)

            // 2. Konversi list ke JSON
            val jsonString = adapter.toJson(listData.toList())

            // 3. Encode JSON agar aman dikirim via URL
            val encodedJson = URLEncoder.encode(jsonString, StandardCharsets.UTF_8.name())

            // 4. Kirim JSON yang sudah di-encode
            navigateFromHomeToResult(encodedJson)
        }
    )
}

// Composable "Child" yang hanya menampilkan UI
@Composable
fun HomeContent(
    listData: List<Student>,
    inputField: Student,
    onInputValueChange: (String) -> Unit,
    onButtonClick: () -> Unit,
    navigateFromHomeToResult: () -> Unit // Parameter untuk navigasi
) {
    LazyColumn {
        // Header (Input field dan Tombol)
        item {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Elemen UI Kustom
                OnBackgroundTitleText(text = stringResource(id = R.string.enter_item))

                TextField(
                    value = inputField.name,
                    onValueChange = { onInputValueChange(it) },
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Bungkus tombol dalam Row
                Row {
                    // Elemen UI Kustom
                    PrimaryTextButton(
                        text = stringResource(id = R.string.button_click),
                        onClick = { onButtonClick() }
                    )

                    // Tombol "Finish" baru
                    PrimaryTextButton(
                        text = stringResource(id = R.string.button_navigate),
                        onClick = { navigateFromHomeToResult() } // Panggil lambda navigasi
                    )
                }
            }
        }

        // List data
        items(listData) { item ->
            Column(
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Elemen UI Kustom
                OnBackgroundItemText(text = item.name)
            }
        }
    }
}

// Halaman tujuan navigasi (Result)
@Composable
fun ResultContent(listData: String) { // listData adalah JSON string

    // 1. Decode JSON string dari URL
    val decodedJson = try {
        URLDecoder.decode(listData, StandardCharsets.UTF_8.name())
    } catch (e: Exception) {
        "[]" // Default ke list kosong jika error
    }

    // 2. Setup Moshi untuk parsing
    val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    val listType = Types.newParameterizedType(List::class.java, Student::class.java)
    val adapter: JsonAdapter<List<Student>> = moshi.adapter(listType)

    // 3. Parse JSON kembali ke List<Student>
    val studentList = try {
        adapter.fromJson(decodedJson)
    } catch (e: Exception) {
        emptyList<Student>() // Default ke list kosong jika error
    }

    // 4. Tampilkan data menggunakan LazyColumn
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (studentList != null) {
            items(studentList) { student ->
                // Gunakan elemen UI kustom
                OnBackgroundItemText(
                    text = student.name
                )
            }
        }
    }
}

// Fungsi Preview untuk Home
@Preview(showBackground = true)
@Composable
fun PreviewHome() {
    LAB_WEEK_09Theme {
        Home(navigateFromHomeToResult = {})
    }
}

// Fungsi Preview untuk Result
@Preview(showBackground = true)
@Composable
fun PreviewResult() {
    LAB_WEEK_09Theme {
        ResultContent(listData = "[{\"name\":\"Tanu\"},{\"name\":\"Tina\"}]")
    }
}