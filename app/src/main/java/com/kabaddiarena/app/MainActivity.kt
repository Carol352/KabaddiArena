package com.kabaddiarena.app

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.core.content.FileProvider
import com.kabaddiarena.app.ui.KabaddiArenaAppScreen
import com.kabaddiarena.app.ui.KabaddiViewModel
import com.kabaddiarena.app.ui.KabaddiViewModelFactory
import java.io.File
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {
    private val viewModel: KabaddiViewModel by viewModels {
        KabaddiViewModelFactory((application as KabaddiArenaApp).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KabaddiArenaAppScreen(
                viewModel = viewModel,
                onShareCard = { bitmap -> shareBitmap(bitmap) }
            )
        }
    }

    private fun shareBitmap(bitmap: Bitmap) {
        val dir = File(cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, "kabaddi-performance-card.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(shareIntent, "Share Performance Card"))
    }
}
