package com.echo.tv

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class MainActivity : Activity() {
    private val bg = Color.rgb(10, 15, 24)
    private val panel = Color.rgb(22, 31, 45)
    private val accent = Color.rgb(91, 176, 255)
    private lateinit var root: LinearLayout
    private lateinit var serverField: EditText
    private lateinit var usernameField: EditText
    private lateinit var passwordField: EditText
    private lateinit var codeField: EditText
    private var categoryBackAction: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        showLogin()
    }

    @Deprecated("Deprecated in Android 13; kept for compatibility with the current Activity API")
    override fun onBackPressed() {
        val backAction = categoryBackAction
        if (backAction != null) {
            categoryBackAction = null
            backAction()
        } else {
            super.onBackPressed()
        }
    }

    private fun showLogin() {
        categoryBackAction = null
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 24, 48, 24)
            setBackgroundColor(bg)
        }
        root.addView(text("ECHO", 44, Color.WHITE, true).apply { letterSpacing = 0.2f })
        root.addView(text("مساحتك الترفيهية", 17, Color.LTGRAY).apply { setPadding(0, 6, 0, 24) })

        val width = (resources.displayMetrics.widthPixels * 0.48f).toInt().coerceAtLeast(420)
        serverField = field("رابط السيرفر", android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI)
        usernameField = field("اسم المستخدم", android.text.InputType.TYPE_CLASS_TEXT)
        passwordField = field("الرقم السري", android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD)
        codeField = field("الكود الإجباري", android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD)
        listOf(serverField, usernameField, passwordField, codeField).forEach { f ->
            root.addView(f, LinearLayout.LayoutParams(width, 58).apply { bottomMargin = 10 })
        }
        val login = button("تسجيل الدخول")
        login.setOnClickListener { authenticate() }
        root.addView(login, LinearLayout.LayoutParams(260, 58).apply { topMargin = 8 })
        root.addView(text("أدخل بيانات اشتراك Xtream Codes والكود 92-92", 13, Color.GRAY).apply {
            setPadding(0, 18, 0, 0)
        })
        setContentView(root)
        serverField.requestFocus()
    }

    private fun field(hintText: String, input: Int) = EditText(this).apply {
        hint = hintText
        textSize = 17f
        setSingleLine(true)
        inputType = input
        setTextColor(Color.WHITE)
        setHintTextColor(Color.LTGRAY)
        setPadding(20, 10, 20, 10)
        background = rounded(panel, 13)
        isFocusableInTouchMode = true
    }

    private fun authenticate() {
        val server = serverField.text.toString().trim().trimEnd('/')
        val user = usernameField.text.toString().trim()
        val pass = passwordField.text.toString()
        val code = codeField.text.toString()
        if (server.isBlank() || user.isBlank() || pass.isBlank() || code.isBlank()) {
            Toast.makeText(this, "فضلاً عبّئ الخانات الأربع", Toast.LENGTH_LONG).show(); return
        }
        if (code != "92-92") {
            codeField.error = "الكود غير صحيح"
            Toast.makeText(this, "كود الدخول غير صحيح", Toast.LENGTH_LONG).show(); return
        }
        if (!server.startsWith("http://") && !server.startsWith("https://")) {
            serverField.error = "أدخل الرابط مع http:// أو https://"; return
        }
        val login = button("جارٍ التحقق...")
        login.isEnabled = false
        Thread {
            val result = try { checkXtream(server, user, pass) } catch (e: Exception) { false }
            runOnUiThread {
                if (result) showHome(user, server, user, pass)
                else {
                    Toast.makeText(this, "تعذر تسجيل الدخول. تحقق من الرابط والبيانات واتصال الإنترنت", Toast.LENGTH_LONG).show()
                    showLogin()
                    serverField.setText(server); usernameField.setText(user); passwordField.setText(pass); codeField.setText("92-92")
                }
            }
        }.start()
    }

    private fun checkXtream(server: String, user: String, pass: String): Boolean {
        val u = URLEncoder.encode(user, "UTF-8")
        val p = URLEncoder.encode(pass, "UTF-8")
        val url = URL("$server/player_api.php?username=$u&password=$p")
        val c = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"; connectTimeout = 12000; readTimeout = 12000
            setRequestProperty("User-Agent", "EchoAndroidTV/1.0")
        }
        return try {
            if (c.responseCode !in 200..299) return false
            val body = c.inputStream.bufferedReader().use { it.readText() }
            val info = JSONObject(body).optJSONObject("user_info") ?: return false
            info.optString("auth") == "1" && info.optString("status").lowercase() in listOf("active", "enabled", "")
        } finally { c.disconnect() }
    }

    private fun showHome(user: String, server: String, loginUser: String, pass: String) {
        categoryBackAction = null
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(54, 34, 54, 34)
            setBackgroundColor(bg)
        }
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        header.addView(text("ECHO", 34, Color.WHITE, true), LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(text("مرحباً، $user", 16, Color.LTGRAY))
        root.addView(header)
        root.addView(text("اختر ما تريد مشاهدته", 23, Color.WHITE, true).apply {
            gravity = Gravity.RIGHT; setPadding(0, 32, 0, 24)
        })
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("البث المباشر", "الأفلام", "المسلسلات", "المفضلة").forEach { label ->
            val b = button(label)
            b.textSize = 17f
            row.addView(b, LinearLayout.LayoutParams(0, 150, 1f).apply { marginEnd = 14 })
            b.setOnClickListener {
                val action = when (label) {
                    "البث المباشر" -> "get_live_categories"
                    "الأفلام" -> "get_vod_categories"
                    "المسلسلات" -> "get_series_categories"
                    else -> null
                }
                if (action == null) Toast.makeText(this, "المفضلة ستتوفر ضمن تطوير الواجهة", Toast.LENGTH_SHORT).show()
                else loadCategories(server, loginUser, pass, action, label)
            }
        }
        root.addView(row)
        root.addView(text("تم التحقق من اشتراك Xtream Codes بنجاح", 14, Color.LTGRAY).apply {
            gravity = Gravity.RIGHT; setPadding(0, 26, 0, 0)
        })
        val logout = button("تسجيل الخروج")
        logout.setOnClickListener { showLogin() }
        root.addView(logout, LinearLayout.LayoutParams(220, 54).apply { topMargin = 28 })
        setContentView(root)
        row.getChildAt(0).requestFocus()
    }

    private fun loadCategories(server: String, user: String, pass: String, action: String, title: String) {
        Toast.makeText(this, "جارٍ تحميل $title...", Toast.LENGTH_SHORT).show()
        Thread {
            val names = try {
                val url = URL("$server/player_api.php?username=${URLEncoder.encode(user, "UTF-8")}&password=${URLEncoder.encode(pass, "UTF-8")}&action=$action")
                val c = (url.openConnection() as HttpURLConnection).apply { connectTimeout = 12000; readTimeout = 12000 }
                try {
                    c.inputStream.bufferedReader().use { it.readText() }.let { body ->
                        val arr = org.json.JSONArray(body)
                        (0 until arr.length()).mapNotNull { i -> arr.optJSONObject(i)?.optString("category_name")?.takeIf { it.isNotBlank() } }
                    }
                } finally { c.disconnect() }
            } catch (_: Exception) { emptyList<String>() }
            runOnUiThread {
                categoryBackAction = { showHome(user, server, user, pass) }
                root.removeAllViews()
                root.addView(text(title, 30, Color.WHITE, true).apply { gravity = Gravity.RIGHT; setPadding(0, 0, 0, 24) })
                if (names.isEmpty()) root.addView(text("لا توجد تصنيفات أو تعذر جلبها من السيرفر", 18, Color.LTGRAY))
                else names.forEach { name ->
                    val b = button(name)
                    root.addView(b, LinearLayout.LayoutParams(-1, 58).apply { bottomMargin = 8 })
                }
                val back = button("رجوع")
                back.setOnClickListener { showHome(user, server, user, pass) }
                root.addView(back, LinearLayout.LayoutParams(200, 54).apply { topMargin = 20 })
            }
        }.start()
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value; textSize = size.toFloat(); setTextColor(color); gravity = Gravity.CENTER
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun button(value: String) = Button(this).apply {
        text = value; textSize = 18f; isAllCaps = false; setTextColor(Color.WHITE)
        background = rounded(Color.rgb(28, 48, 70), 16); isFocusable = true; isFocusableInTouchMode = true
        setOnFocusChangeListener { v, focused ->
            v.background = rounded(if (focused) accent else Color.rgb(28, 48, 70), 16)
            (v as Button).setTextColor(if (focused) bg else Color.WHITE)
            v.scaleX = if (focused) 1.035f else 1f; v.scaleY = if (focused) 1.035f else 1f
        }
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = radius.toFloat()
    }
}
