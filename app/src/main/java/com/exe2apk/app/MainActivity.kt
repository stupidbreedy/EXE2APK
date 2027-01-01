package com.exe2apk.app

import android.app.Activity
import android.content.Intent
import android.database.Cursor
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.Gravity
import android.view.View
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
    private var dark = false
    private lateinit var root: LinearLayout
    private lateinit var fileInfo: TextView
    private lateinit var inspect: TextView
    private lateinit var status: TextView
    private val requestFile = 4102
    private val blue = Color.rgb(69, 108, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mode = runCatching { ThemeMode.valueOf(getPreferences(0).getString("theme_mode", "AUTO") ?: "AUTO") }.getOrDefault(ThemeMode.AUTO)
        render()
    }

    private fun c(hex: String) = Color.parseColor(hex)
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun bg(fill: Int, radius: Int, stroke: Int? = null) = GradientDrawable().apply {
        setColor(fill); cornerRadius = dp(radius).toFloat()
        if (stroke != null) setStroke(dp(1), stroke)
    }
    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color)
        if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
        setLineSpacing(dp(2).toFloat(), 1f)
    }

    private fun render() {
        dark = when (mode) {
            ThemeMode.AUTO -> (resources.configuration.uiMode and 0x30) == 0x20
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
        }
        val page = c(if (dark) "#0B1020" else "#F4F6FC")
        val card = c(if (dark) "#141C2F" else "#FFFFFF")
        val ink = c(if (dark) "#F5F7FF" else "#17213A")
        val sub = c(if (dark) "#A5B0C7" else "#68748D")
        val line = c(if (dark) "#293650" else "#E2E8F4")
        window.statusBarColor = page
        window.navigationBarColor = page
        window.decorView.systemUiVisibility = if (dark) 0 else
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(18), dp(22), dp(26))
            setBackgroundColor(page)
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(page)
            addView(root, ScrollView.LayoutParams(-1, -2))
        }
        root.setOnApplyWindowInsetsListener { v, i ->
            val top = if (Build.VERSION.SDK_INT >= 30) i.getInsets(WindowInsets.Type.statusBars()).top else i.systemWindowInsetTop
            val bottom = if (Build.VERSION.SDK_INT >= 30) i.getInsets(WindowInsets.Type.navigationBars()).bottom else i.systemWindowInsetBottom
            v.setPadding(dp(22), dp(18) + top, dp(22), dp(26) + bottom)
            i
        }

        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val logo = text("EX", 14f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER; background = bg(blue, 12)
        }
        header.addView(logo, LinearLayout.LayoutParams(dp(42), dp(42)))
        header.addView(text("EXE2APK", 19f, ink, true).apply { setPadding(dp(11), 0, 0, 0) },
            LinearLayout.LayoutParams(0, -2, 1f))
        val theme = text(mode.name, 11f, ink, true).apply {
            gravity = Gravity.CENTER; background = bg(card, 18, line)
            setPadding(dp(15), dp(11), dp(15), dp(11))
            setOnClickListener {
                mode = when (mode) { ThemeMode.AUTO -> ThemeMode.DARK; ThemeMode.DARK -> ThemeMode.LIGHT; ThemeMode.LIGHT -> ThemeMode.AUTO }
                getPreferences(0).edit().putString("theme_mode", mode.name).apply()
                render()
            }
        }
        header.addView(theme)
        root.addView(header, LinearLayout.LayoutParams(-1, dp(48)))

        root.addView(text("WINDOWS ON ANDROID", 10f, blue, true), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(30); bottomMargin = dp(10) })
        root.addView(text("Your Windows apps.\nOn your Android device.", 30f, ink, true))
        root.addView(text("Choose an .exe file to inspect it on this device.", 15f, sub), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10); bottomMargin = dp(25) })

        val fileCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = bg(card, 17, line)
            setPadding(dp(18), dp(19), dp(18), dp(18))
        }
        fileCard.addView(text("APPLICATION FILE", 10f, sub, true))
        val choose = text("＋   Choose EXE file", 15f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER; background = bg(blue, 13)
            setOnClickListener { openPicker() }
        }
        fileCard.addView(choose, LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(16) })
        fileInfo = text("No file selected", 13f, sub).apply { setPadding(dp(2), dp(15), dp(2), 0) }
        fileCard.addView(fileInfo)
        root.addView(fileCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) })

        inspect = text("Inspect selected file", 15f, c(if (dark) "#64718C" else "#9AA5BA"), true).apply {
            gravity = Gravity.CENTER; background = bg(if (dark) c("#202B42") else c("#E3E8F2"), 13)
            isEnabled = false; setOnClickListener { inspectFile() }
        }
        root.addView(inspect, LinearLayout.LayoutParams(-1, dp(54)).apply { bottomMargin = dp(22) })

        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = bg(card, 17, line)
            setPadding(dp(17), dp(17), dp(17), dp(17))
        }
        statusCard.addView(text("●  ENGINE STATUS", 10f, c("#F0A43A"), true))
        status = text("Conversion engine not connected", 16f, ink, true).apply { setPadding(0, dp(11), 0, dp(5)) }
        statusCard.addView(status)
        statusCard.addView(text("This build can select and inspect an EXE file. The Windows compatibility runtime and APK packaging system are still being developed.", 13f, sub))
        root.addView(statusCard)
        root.addView(text("EXE2APK  •  ANDROID EDITION", 10f, sub, true).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(25), 0, 0)
        })
        setContentView(scroll)
        scroll.requestApplyInsets()
        updateFile()
    }

    private fun openPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "*/*" }
        startActivityForResult(intent, requestFile)
    }

    @Deprecated("Platform document picker callback")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != requestFile || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        var cursor: Cursor? = null
        try {
            cursor = contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
            if (cursor != null && cursor.moveToFirst()) {
                selectedName = cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
                val index = cursor.getColumnIndex(OpenableColumns.SIZE)
                selectedSize = if (index >= 0 && !cursor.isNull(index)) cursor.getLong(index) else null
            }
        } catch (_: Exception) {
            selectedName = uri.lastPathSegment?.substringAfterLast('/') ?: "Selected file"
            selectedSize = null
        } finally { cursor?.close() }
        updateFile()
    }

    private fun updateFile() {
        val name = selectedName
        if (name == null) {
            fileInfo.text = "No file selected"
            inspect.isEnabled = false
            inspect.setTextColor(c(if (dark) "#64718C" else "#9AA5BA"))
            inspect.background = bg(c(if (dark) "#202B42" else "#E3E8F2"), 13)
        } else {
            val size = selectedSize?.let { String.format(Locale.US, "%.2f MB", it / 1048576.0) } ?: "Size unavailable"
            fileInfo.text = "$name  •  $size"
            inspect.isEnabled = true
            inspect.setTextColor(Color.WHITE)
            inspect.background = bg(blue, 13)
        }
    }

    private fun inspectFile() {
        val name = selectedName ?: return
        val valid = name.lowercase(Locale.ROOT).endsWith(".exe")
        status.text = if (valid) "EXE file detected — ready for compatibility checks" else "This file does not have an .exe extension."
        Toast.makeText(this, if (valid) "EXE file inspected" else "Please select an .exe file", Toast.LENGTH_SHORT).show()
    }
}
