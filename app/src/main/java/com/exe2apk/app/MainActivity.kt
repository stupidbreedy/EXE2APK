package com.exe2apk.app

import android.app.Activity
import android.content.Intent
import android.database.Cursor
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity() {
    private enum class ThemeMode { AUTO, DARK, LIGHT }

    private var themeMode = ThemeMode.AUTO
    private var selectedUri: Uri? = null
    private var selectedName: String? = null
    private var selectedSize: Long? = null

    private lateinit var root: LinearLayout
    private lateinit var themeButton: Button
    private lateinit var fileDetails: TextView
    private lateinit var inspectButton: Button
    private lateinit var statusText: TextView
    private var dark = false

    private val blue = Color.rgb(49, 95, 234)
    private val requestFile = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        themeMode = runCatching {
            ThemeMode.valueOf(getPreferences(MODE_PRIVATE).getString("theme_mode", "AUTO") ?: "AUTO")
        }.getOrDefault(ThemeMode.AUTO)
        render()
    }

    private fun resolveDarkMode(): Boolean = when (themeMode) {
        ThemeMode.AUTO -> (resources.configuration.uiMode and 0x30) == 0x20
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    private fun render() {
        dark = resolveDarkMode()
        val bg = if (dark) Color.rgb(15, 19, 28) else Color.rgb(246, 248, 252)
        val surface = if (dark) Color.rgb(25, 31, 43) else Color.WHITE
        val primary = if (dark) Color.rgb(241, 244, 250) else Color.rgb(24, 31, 45)
        val secondary = if (dark) Color.rgb(164, 174, 192) else Color.rgb(102, 113, 132)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = if (dark) 0 else
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(18), dp(22), dp(20))
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this).apply { addView(root) }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "EXE2APK"
            textSize = 22f
            setTextColor(primary)
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        }
        header.addView(brand, LinearLayout.LayoutParams(0, dp(48), 1f))
        themeButton = Button(this).apply {
            text = when (themeMode) {
                ThemeMode.AUTO -> "AUTO"
                ThemeMode.DARK -> "DARK"
                ThemeMode.LIGHT -> "LIGHT"
            }
            textSize = 11f
            setOnClickListener {
                themeMode = when (themeMode) {
                    ThemeMode.AUTO -> ThemeMode.DARK
                    ThemeMode.DARK -> ThemeMode.LIGHT
                    ThemeMode.LIGHT -> ThemeMode.AUTO
                }
                getPreferences(MODE_PRIVATE).edit().putString("theme_mode", themeMode.name).apply()
                render()
            }
        }
        header.addView(themeButton)
        root.addView(header)

        addText("Windows apps on Android", 25f, primary, true, 0, 5)
        addText("Select an EXE file to inspect it on this device.", 14f, secondary, false, 0, 22)

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(18))
            setBackgroundColor(surface)
        }
        val panelTitle = TextView(this).apply {
            text = "APPLICATION FILE"
            textSize = 11f
            letterSpacing = 0.08f
            setTextColor(secondary)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        panel.addView(panelTitle)
        val choose = Button(this).apply {
            text = "Choose EXE file"
            isAllCaps = false
            setOnClickListener { openFilePicker() }
        }
        val chooseParams = LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(14) }
        panel.addView(choose, chooseParams)
        fileDetails = TextView(this).apply {
            text = "No file selected"
            textSize = 14f
            setTextColor(secondary)
            setPadding(0, dp(14), 0, dp(8))
        }
        panel.addView(fileDetails)
        root.addView(panel, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(18) })

        inspectButton = Button(this).apply {
            text = "Inspect file"
            isAllCaps = false
            isEnabled = false
            setOnClickListener { inspectSelectedFile() }
        }
        root.addView(inspectButton, LinearLayout.LayoutParams(-1, dp(52)))

        statusText = TextView(this).apply {
            text = "The compatibility runtime and APK packaging engine are not connected yet."
            textSize = 13f
            setTextColor(secondary)
            setPadding(dp(2), dp(16), dp(2), dp(12))
        }
        root.addView(statusText)
        addText("DEVELOPMENT STATUS", 11f, secondary, true, 0, 6)
        addText("This build can select and inspect a file. It cannot convert or run Windows applications yet.", 13f, secondary, false, 0, 0)

        setContentView(scroll)
        updateFileState()
    }

    private fun addText(value: String, size: Float, color: Int, bold: Boolean, top: Int, bottom: Int) {
        val view = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        }
        root.addView(view, LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(top)
            bottomMargin = dp(bottom)
        })
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        startActivityForResult(intent, requestFile)
    }

    @Deprecated("Required for the platform document picker in this dependency-free starter.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != requestFile || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        val name = queryName(uri) ?: uri.lastPathSegment?.substringAfterLast('/') ?: "Selected file"
        selectedUri = uri
        selectedName = name
        selectedSize = querySize(uri)
        updateFileState()
    }

    private fun queryName(uri: Uri): String? = queryColumn(uri, OpenableColumns.DISPLAY_NAME)
        ?.toString()

    private fun querySize(uri: Uri): Long? = queryColumn(uri, OpenableColumns.SIZE) as? Long

    private fun queryColumn(uri: Uri, column: String): Any? {
        var cursor: Cursor? = null
        return try {
            cursor = contentResolver.query(uri, arrayOf(column), null, null, null)
            if (cursor != null && cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(column)
                if (index >= 0 && !cursor.isNull(index)) {
                    if (column == OpenableColumns.SIZE) cursor.getLong(index) else cursor.getString(index)
                } else null
            } else null
        } catch (_: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }

    private fun updateFileState() {
        val name = selectedName
        if (name == null) {
            fileDetails.text = "No file selected"
            inspectButton.isEnabled = false
            return
        }
        val size = selectedSize?.let { String.format(Locale.US, "%.2f MB", it / 1_048_576.0) } ?: "Size unavailable"
        fileDetails.text = "$name\n$size"
        inspectButton.isEnabled = true
    }

    private fun inspectSelectedFile() {
        val name = selectedName ?: return
        val isExe = name.lowercase(Locale.ROOT).endsWith(".exe")
        statusText.text = if (isExe) {
            "EXE file detected. Metadata is available, but conversion is not available in this build because the compatibility runtime and APK packaging engine are not implemented."
        } else {
            "The selected file does not have an .exe extension. Choose a Windows executable to inspect it."
        }
        Toast.makeText(this, if (isExe) "EXE file inspected" else "Please select an .exe file", Toast.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
