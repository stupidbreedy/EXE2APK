package com.exe2apk.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.database.Cursor
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.provider.MediaStore
import android.content.ContentValues
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity() {
    private enum class ThemeMode { AUTO, DARK, LIGHT }
    private var mode = ThemeMode.AUTO
    private var selectedName: String? = null
    private var selectedSize: Long? = null
    private var selectedUri: Uri? = null
    private var dark = false
    private lateinit var fileInfo: TextView
    private lateinit var inspect: TextView
    private lateinit var runWithRuntime: TextView
    private lateinit var statusTitle: TextView
    private lateinit var statusDetail: TextView
    private val requestFile = 4102
    private val accent = Color.rgb(72, 112, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mode = runCatching { ThemeMode.valueOf(getPreferences(0).getString("theme_mode", "AUTO") ?: "AUTO") }.getOrDefault(ThemeMode.AUTO)
        render()
    }

    private fun color(value: String) = Color.parseColor(value)
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun shape(fill: Int, radius: Int, stroke: Int? = null) = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = dp(radius).toFloat()
        if (stroke != null) setStroke(dp(1), stroke)
    }
    private fun label(value: String, tint: Int) = TextView(this).apply {
        text = value
        textSize = 10f
        letterSpacing = 0.11f
        setTextColor(tint)
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private fun txt(value: String, size: Float, tint: Int, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(tint)
        if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
        setLineSpacing(dp(2).toFloat(), 1f)
    }

    private fun render() {
        dark = when (mode) {
            ThemeMode.AUTO -> (resources.configuration.uiMode and 0x30) == 0x20
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
        }
        val page = color(if (dark) "#0B1020" else "#F5F7FC")
        val panel = color(if (dark) "#121B2D" else "#FFFFFF")
        val panelAlt = color(if (dark) "#1A2740" else "#EEF2FF")
        val ink = color(if (dark) "#F4F6FC" else "#182238")
        val secondary = color(if (dark) "#A0ADC4" else "#69758B")
        val muted = color(if (dark) "#74829C" else "#8A95A8")
        val outline = color(if (dark) "#273650" else "#E3E8F1")

        window.statusBarColor = page
        window.navigationBarColor = page
        window.decorView.systemUiVisibility = if (dark) 0 else
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(14), dp(20), dp(18))
            setBackgroundColor(page)
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            setBackgroundColor(page)
            addView(root, ViewGroup.LayoutParams(-1, -2))
        }
        root.setOnApplyWindowInsetsListener { view, insets ->
            val top = if (Build.VERSION.SDK_INT >= 30) insets.getInsets(WindowInsets.Type.statusBars()).top else insets.systemWindowInsetTop
            val bottom = if (Build.VERSION.SDK_INT >= 30) insets.getInsets(WindowInsets.Type.navigationBars()).bottom else insets.systemWindowInsetBottom
            view.setPadding(dp(20), dp(14) + top, dp(20), dp(18) + bottom)
            insets
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val logo = txt("E", 19f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
            background = shape(accent, 11)
        }
        header.addView(logo, LinearLayout.LayoutParams(dp(38), dp(38)))
        header.addView(txt("EXE2APK", 17f, ink, true).apply {
            letterSpacing = 0.015f
            setPadding(dp(10), 0, 0, 0)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        val theme = txt(mode.name, 10f, secondary, true).apply {
            gravity = Gravity.CENTER
            background = shape(panelAlt, 20, outline)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            minHeight = dp(40)
            setOnClickListener {
                mode = when (mode) {
                    ThemeMode.AUTO -> ThemeMode.DARK
                    ThemeMode.DARK -> ThemeMode.LIGHT
                    ThemeMode.LIGHT -> ThemeMode.AUTO
                }
                getPreferences(0).edit().putString("theme_mode", mode.name).apply()
                render()
            }
        }
        header.addView(theme)
        root.addView(header, LinearLayout.LayoutParams(-1, dp(46)))

        root.addView(label("WINDOWS APP COMPATIBILITY", accent), LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(34)
            bottomMargin = dp(8)
        })
        root.addView(txt("Run Windows apps\non Android.", 27f, ink, true))
        root.addView(txt("Select an executable to check its file details.", 14f, secondary), LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(9)
            bottomMargin = dp(24)
        })

        val fileCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = shape(panel, 16, outline)
            setPadding(dp(17), dp(17), dp(17), dp(17))
        }
        val fileHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        fileHeader.addView(label("01", accent))
        fileHeader.addView(label("   SOURCE FILE", secondary))
        fileCard.addView(fileHeader)
        val chooseRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = shape(panelAlt, 12, outline)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setOnClickListener { openPicker() }
        }
        val fileIcon = txt("EXE", 11f, accent, true).apply {
            gravity = Gravity.CENTER
            background = shape(if (dark) color("#263B70") else color("#DDE6FF"), 9)
        }
        chooseRow.addView(fileIcon, LinearLayout.LayoutParams(dp(42), dp(42)))
        val chooseText = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(11), 0, 0, 0)
        }
        chooseText.addView(txt("Choose a file", 14f, ink, true))
        chooseText.addView(txt("Windows executable  ·  .exe", 11f, secondary), LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(3)
        })
        chooseRow.addView(chooseText, LinearLayout.LayoutParams(0, -2, 1f))
        chooseRow.addView(txt("›", 27f, secondary))
        fileCard.addView(chooseRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(15) })
        fileInfo = txt("No file selected", 12f, muted).apply {
            setPadding(dp(2), dp(13), dp(2), 0)
        }
        fileCard.addView(fileInfo)
        root.addView(fileCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(13) })

        inspect = txt("Analyze EXE", 14f, color(if (dark) "#65738E" else "#9AA5B7"), true).apply {
            gravity = Gravity.CENTER
            background = shape(if (dark) color("#1B2941") else color("#E7EBF3"), 12)
            minHeight = dp(52)
            isEnabled = false
            setOnClickListener { inspectFile() }
        }
        root.addView(inspect, LinearLayout.LayoutParams(-1, dp(52)).apply { bottomMargin = dp(10) })

        runWithRuntime = txt("Prepare file & open runtime", 14f, color(if (dark) "#DCE6FF" else "#315FEA"), true).apply {
            gravity = Gravity.CENTER
            background = shape(panelAlt, 12, outline)
            minHeight = dp(50)
            isEnabled = false
            setOnClickListener { prepareAndOpenRuntime() }
        }
        root.addView(runWithRuntime, LinearLayout.LayoutParams(-1, dp(50)).apply { bottomMargin = dp(20) })

        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = shape(panel, 16, outline)
            setPadding(dp(16), dp(15), dp(16), dp(15))
        }
        val statusHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val dot = txt("●", 9f, color("#E6A23C"))
        statusHeader.addView(dot)
        statusHeader.addView(label("   ENGINE STATUS", secondary))
        statusCard.addView(statusHeader)
        statusTitle = txt("Runtime in development", 14f, ink, true).apply {
            setPadding(0, dp(10), 0, dp(4))
        }
        statusCard.addView(statusTitle)
        statusDetail = txt("The current build can select and inspect files. EXE conversion and Windows-app runtime are not available yet.", 12f, secondary)
        statusCard.addView(statusDetail)
        root.addView(statusCard)

        root.addView(txt("EXE2APK  /  ANDROID", 10f, muted, true).apply {
            gravity = Gravity.CENTER
            letterSpacing = 0.08f
            setPadding(0, dp(24), 0, dp(4))
        })
        setContentView(scroll)
        scroll.requestApplyInsets()
        updateFile()
    }

    private fun openPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        startActivityForResult(intent, requestFile)
    }

    @Deprecated("Platform document picker callback")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != requestFile || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        selectedUri = uri
        var cursor: Cursor? = null
        try {
            cursor = contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
            if (cursor != null && cursor.moveToFirst()) {
                selectedName = cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                selectedSize = if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) cursor.getLong(sizeIndex) else null
            }
        } catch (_: Exception) {
            selectedName = uri.lastPathSegment?.substringAfterLast('/') ?: "Selected file"
            selectedSize = null
        } finally {
            cursor?.close()
        }
        updateFile()
    }

    private fun updateFile() {
        val name = selectedName
        if (name == null) {
            fileInfo.text = "No file selected"
            inspect.isEnabled = false
            runWithRuntime.isEnabled = false
            runWithRuntime.alpha = 0.45f
            inspect.setTextColor(color(if (dark) "#65738E" else "#9AA5B7"))
            inspect.background = shape(color(if (dark) "#1B2941" else "#E7EBF3"), 12)
        } else {
            val size = selectedSize?.let { String.format(Locale.US, "%.2f MB", it / 1048576.0) } ?: "Size unavailable"
            fileInfo.text = "$name  ·  $size"
            inspect.isEnabled = true
            runWithRuntime.isEnabled = true
            runWithRuntime.alpha = 1f
            inspect.setTextColor(Color.WHITE)
            inspect.background = shape(accent, 12)
        }
    }

    private fun prepareAndOpenRuntime() {
        val uri = selectedUri ?: return
        val name = selectedName ?: "application.exe"
        if (!name.lowercase(Locale.ROOT).endsWith(".exe")) {
            statusTitle.text = "Unsupported file type"
            statusDetail.text = "Choose a Windows executable ending in .exe."
            return
        }
        val launchIntent = packageManager.getLaunchIntentForPackage("com.winlator")
        if (launchIntent == null) {
            statusTitle.text = "Runtime app not installed"
            statusDetail.text = "Winlator is built and tested, but Android installs it as a separate app at this stage. Install Winlator first, then return here. EXE2APK can prepare the selected file in Downloads."
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/brunodev85/winlator/releases")))
            return
        }
        statusTitle.text = "Preparing executable…"
        statusDetail.text = "Copying the selected file to Downloads/EXE2APK."
        Thread {
            val result = runCatching {
                if (Build.VERSION.SDK_INT < 29) throw IllegalStateException("Shared Downloads export requires Android 10 or newer.")
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, "EXE2APK_" + System.currentTimeMillis() + "_" + name)
                    put(MediaStore.Downloads.MIME_TYPE, "application/octet-stream")
                    put(MediaStore.Downloads.RELATIVE_PATH, "Download/EXE2APK")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val outputUri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: throw IllegalStateException("Android could not create the Downloads file.")
                try {
                    contentResolver.openInputStream(uri).use { input ->
                        if (input == null) throw IllegalStateException("Could not read the selected EXE.")
                        contentResolver.openOutputStream(outputUri).use { output ->
                            if (output == null) throw IllegalStateException("Could not write the EXE to Downloads.")
                            input.copyTo(output)
                        }
                    }
                    val ready = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
                    contentResolver.update(outputUri, ready, null, null)
                } catch (error: Exception) {
                    contentResolver.delete(outputUri, null, null)
                    throw error
                }
            }
            runOnUiThread {
                result.onSuccess {
                    statusTitle.text = "EXE copied to Downloads"
                    statusDetail.text = "In Winlator, open a compatible container and browse to Downloads/EXE2APK. Select the copied EXE there. This hand-off does not convert the EXE into an APK."
                    startActivity(launchIntent)
                }.onFailure { error ->
                    statusTitle.text = "Could not prepare EXE"
                    statusDetail.text = error.message ?: "Android could not copy the selected file."
                }
            }
        }.start()
    }

    private fun inspectFile() {
        val name = selectedName ?: return
        val uri = selectedUri ?: return
        if (!name.lowercase(Locale.ROOT).endsWith(".exe")) {
            statusTitle.text = "Unsupported file type"
            statusDetail.text = "Choose a Windows executable ending in .exe."
            return
        }
        statusTitle.text = "Analyzing executable…"
        statusDetail.text = "Reading the Windows PE header and checking its CPU architecture."
        Thread {
            val result = runCatching {
                contentResolver.openInputStream(uri)?.use { PeAnalyzer.analyze(it) }
                    ?: throw IllegalStateException("Android could not open this file.")
            }
            runOnUiThread {
                result.onSuccess { info ->
                    val compatibility = ArchitectureSupport.assess(info.architecture)
                    statusTitle.text = "Executable architecture checked"
                    statusDetail.text = "Windows: ${info.architecture} · ${info.bits}-bit\nAndroid ABIs: ${compatibility.hostAbis.joinToString()}\nCPU match: ${compatibility.cpuMatch}\nTranslation: ${compatibility.translation}\nSubsystem: ${info.subsystem} · Sections: ${info.sections}\n\n${compatibility.readiness}"
                    Toast.makeText(this, "Architecture check complete", Toast.LENGTH_SHORT).show()
                }.onFailure { error ->
                    statusTitle.text = "Could not analyze EXE"
                    statusDetail.text = error.message ?: "The file is not a supported Windows PE executable."
                    Toast.makeText(this, "EXE analysis failed", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }
}
