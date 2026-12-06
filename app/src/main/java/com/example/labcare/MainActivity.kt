package com.example.labcare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.labcare.ui.navigation.LabCareNavGraph
import com.example.labcare.ui.theme.LabCareTheme
import com.example.labcare.ui.theme.MedicalBackground
import com.example.labcare.ui.viewmodel.AuthViewModel
import com.example.labcare.ui.viewmodel.AuthViewModelFactory
import com.example.labcare.ui.viewmodel.PatientViewModel
import com.example.labcare.ui.viewmodel.PatientViewModelFactory
import com.example.labcare.ui.viewmodel.StaffViewModel
import com.example.labcare.ui.viewmodel.StaffViewModelFactory

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels {
        val app = application as LabCareApplication
        AuthViewModelFactory(app.authRepository)
    }

    private val patientViewModel: PatientViewModel by viewModels {
        val app = application as LabCareApplication
        PatientViewModelFactory(
            app.authRepository,
            app.testRepository,
            app.bookingRepository,
            app.reportRepository
        )
    }

    private val staffViewModel: StaffViewModel by viewModels {
        val app = application as LabCareApplication
        StaffViewModelFactory(
            app.authRepository,
            app.bookingRepository,
            app.reportRepository,
            app.testRepository
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LabCareTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MedicalBackground
                ) {
                    val navController = rememberNavController()
                    LabCareNavGraph(
                        navController = navController,
                        authViewModel = authViewModel,
                        patientViewModel = patientViewModel,
                        staffViewModel = staffViewModel
                    )
                }
            }
        }
    }
}
