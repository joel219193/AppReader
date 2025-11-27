package com.example.appreader.data.util

import android.content.Context
import java.io.File
import java.io.FileOutputStream

object FileUtil {
    fun copyTessDataFiles(context: Context, dataPath: String) {
        val tessDir = File(dataPath + "tessdata/")
        if (!tessDir.exists()) tessDir.mkdirs()

        val assetManager = context.assets
        val files = assetManager.list("tessdata") ?: return
        for (filename in files) {
            val outFile = File(tessDir, filename)
            if (!outFile.exists()) {
                assetManager.open("tessdata/$filename").use { input ->
                    FileOutputStream(outFile).use { out ->
                        input.copyTo(out)
                    }
                }
            }
        }
    }
}
