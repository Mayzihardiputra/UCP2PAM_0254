package com.example.ucp2

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.ucp2.ui.navigation.TernakNavGraph
import com.example.ucp2.ui.theme.Ucp2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Ucp2Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RequestLocalNetworkPermission()
                    TernakNavGraph()
                }
            }
        }
    }
}

private const val PERMISSION_LOCAL_NETWORK = "android.permission.ACCESS_LOCAL_NETWORK"

/**
 * Android 17 (API 37) memblokir akses app ke jaringan lokal (Local Network Protection).
 * Backend berjalan di laptop (10.0.2.2 / IP WiFi), jadi izin ini harus diminta ke user;
 * tanpa izin, request ke backend akan timeout.
 */
@Composable
private fun RequestLocalNetworkPermission() {
    if (Build.VERSION.SDK_INT < 37) return
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(
                context,
                "Izin jaringan lokal ditolak, aplikasi tidak dapat terhubung ke server",
                Toast.LENGTH_LONG
            ).show()
        }
    }
    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(context, PERMISSION_LOCAL_NETWORK) ==
                PackageManager.PERMISSION_GRANTED
        if (!granted) launcher.launch(PERMISSION_LOCAL_NETWORK)
    }
}
