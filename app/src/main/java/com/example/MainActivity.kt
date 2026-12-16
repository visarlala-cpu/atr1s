package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.configureAppCheck
import com.example.data.StudentPrefsStore
import com.example.data.StudentProgressRepository
import com.example.ui.AuthenticatedKuizeShell
import com.example.ui.KuizeViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.theme.KuizeKlasa4Theme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            KuizeKlasa4Theme {
                KuizeApp()
            }
        }
    }
}

@Composable
private fun KuizeApp() {
    val auth = Firebase.auth
    var currentUser by remember { mutableStateOf(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = auth.currentUser })
    } else {
        val appContext = LocalContext.current.applicationContext
        key(user.uid) {
            val viewModel: KuizeViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val dbId = appContext.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        val repo = StudentProgressRepository(db = db, auth = auth)
                        val prefsStore = StudentPrefsStore(appContext)
                        val defaultName = user.displayName
                            ?.trim()
                            ?.substringBefore(' ')
                            ?.ifBlank { "Atris" }
                            ?: "Atris"
                        KuizeViewModel(
                            repository = repo,
                            prefsStore = prefsStore,
                            currentUserId = user.uid,
                            defaultStudentName = defaultName
                        )
                    }
                }
            )
            AuthenticatedKuizeShell(viewModel = viewModel)
        }
    }
}
