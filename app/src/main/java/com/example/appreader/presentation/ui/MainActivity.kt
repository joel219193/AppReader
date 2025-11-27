package com.example.appreader.presentation.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appreader.R
import com.example.appreader.presentation.viewmodel.MainViewModel
import com.example.appreader.presentation.viewmodel.MainViewModelFactory
import android.speech.tts.TextToSpeech
import java.io.File
import java.util.*

class MainActivity : AppCompatActivity() {

    private val SELECT_IMAGE = 100
    private val REQUEST_CAMERA = 200
    private val PERMISSIONS_REQUEST = 300

    private lateinit var photoUri: Uri

    private lateinit var imageView: ImageView
    private lateinit var resultText: TextView
    private lateinit var recycler: RecyclerView
    private lateinit var btnSelect: Button
    private lateinit var btnClear: Button

    private lateinit var tts: TextToSpeech

    private val viewModel: MainViewModel by viewModels { MainViewModelFactory(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        imageView = findViewById(R.id.imageView)
        resultText = findViewById(R.id.resultText)
        recycler = findViewById(R.id.historyRecycler)
        btnSelect = findViewById(R.id.btnSelect)
        btnClear = findViewById(R.id.btnClearHistory)

        recycler.layoutManager = LinearLayoutManager(this)

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) tts.language = Locale("pt","BR")
        }

        // Observers
        viewModel.resultText.observe(this) { text ->
            resultText.text = text
            if (!text.isNullOrBlank()) {
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
            }
        }

        viewModel.history.observe(this) { list ->
            val adapter = HistoryAdapter(list) { leitura ->
                tts.speak(leitura.texto, TextToSpeech.QUEUE_FLUSH, null, null)
            }
            recycler.adapter = adapter
        }

        btnSelect.setOnClickListener {
            if (hasCameraAndStoragePermissions()) {
                showImageOptions()
            } else {
                requestCameraAndStoragePermissions()
            }
        }

        btnClear.setOnClickListener { viewModel.clearHistory() }
    }

    private fun hasCameraAndStoragePermissions(): Boolean {
        val cam = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
        val read = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        return cam == PackageManager.PERMISSION_GRANTED && read == PackageManager.PERMISSION_GRANTED
    }

    private fun requestCameraAndStoragePermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.CAMERA, Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            arrayOf(Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        ActivityCompat.requestPermissions(this, permissions, PERMISSIONS_REQUEST)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSIONS_REQUEST) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                showImageOptions()
            } else {
                Toast.makeText(this, "Permissões não concedidas", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showImageOptions() {
        val options = arrayOf("Câmera", "Galeria")
        AlertDialog.Builder(this)
            .setTitle("Selecionar imagem")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openCameraSafe()
                    1 -> openGallery()
                }
            }.show()
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, SELECT_IMAGE)
    }

    private fun openCameraSafe() {
        val photoFile = File.createTempFile("captured_", ".jpg", externalCacheDir)
        photoUri = FileProvider.getUriForFile(this, "$packageName.provider", photoFile)
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        startActivityForResult(intent, REQUEST_CAMERA)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK) return

        val uri: Uri? = when (requestCode) {
            SELECT_IMAGE -> data?.data
            REQUEST_CAMERA -> photoUri
            else -> null
        }

        uri?.let {
            imageView.setImageURI(it)
            val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, it)

            // Agora sempre usa ML Kit
            viewModel.processImage(bitmap)
        }
    }

    override fun onDestroy() {
        tts.shutdown()
        super.onDestroy()
    }
}
