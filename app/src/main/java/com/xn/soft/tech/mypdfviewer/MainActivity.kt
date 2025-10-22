package com.xn.soft.tech.mypdfviewer

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.github.barteksc.pdfviewer.PDFView
import com.github.barteksc.pdfviewer.scroll.DefaultScrollHandle
import com.shockwave.pdfium.PdfDocument
import com.shockwave.pdfium.PdfiumCore
import com.xn.soft.tech.mypdfviewer.databinding.ActivityMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MainActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityMainBinding.inflate(layoutInflater)

    }

    private  val pdfiumCore by lazy {
        PdfiumCore(this@MainActivity)
    }

    val pdfPicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ){
        spitPdf(it)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.openPdf.setOnClickListener {
            pdfPicker.launch("application/pdf")
        }
        val pdfview = PDFView(this@MainActivity, null)
        val outputFile = File(cacheDir, "temp_split.pdf")
        pdfview
            .fromFile(outputFile)
            .scrollHandle(DefaultScrollHandle(this))
            .onLoad {

            }
            .onError {

            }
            .load()
        binding.apply {
            frameLayout.removeAllViews()
            frameLayout.addView(pdfview)
        }
    }


    fun spitPdf(uri: Uri?) {
        lifecycleScope.launch {
            uri?.let {pdfUri ->

                withContext(Dispatchers.IO){
                    Log.d("PDF_SPLIT", "Split start at ${System.currentTimeMillis()}")

                    try {
                        val tempInputFile = copyContentUriToCache(this@MainActivity, pdfUri)
                        val outputFile = File(cacheDir, "split_output.pdf")

                        val success = pdfiumCore.splitPdf(
                            tempInputFile.absolutePath,
                            outputFile.absolutePath,
                            intArrayOf(1,21,23,24,25,26,27,28,29)
                        )

                        if (success) {
                            Log.d("PDF_SPLIT", "Split end at ${System.currentTimeMillis()}")

                            Log.d("PDF_SPLIT", "Split success: ${outputFile.path}")
                        } else {
                            Log.d("PDF_SPLIT", "Split failed at ${System.currentTimeMillis()}")
                            Log.e("PDF_SPLIT", "Split failed")
                        }
                    } catch (e: Exception) {
                        Log.e("PDF_SPLIT", "Split failed ${e.cause}")

                    }
                }

            }
        }
    }

    suspend fun copyContentUriToCache(context: Context, uri: Uri): File {
        return withContext(Dispatchers.IO){
            val input = context.contentResolver.openInputStream(uri)!!
            val file = File(context.cacheDir, "temp_split.pdf")
            file.outputStream().use { output ->
                input.copyTo(output)
            }
            input.close()
            file
        }
    }


}