package com.carter.gameboosterx

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

data class LaunchableApp(val label: String, val packageName: String)

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("gbx", Context.MODE_PRIVATE) }
    private var apps: List<LaunchableApp> = emptyList()
    private lateinit var selectedText: TextView
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(9, 10, 15)
        window.navigationBarColor = Color.rgb(9, 10, 15)
        buildScreen()
        loadApps()
        requestNotificationPermissionIfNeeded()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun buildScreen() {
        val scroll = ScrollView(this).apply { setBackgroundColor(Color.rgb(8, 9, 13)) }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(24))
        }
        scroll.addView(page)
        setContentView(scroll)

        val title = TextView(this).apply {
            text = "⚡  GAME BOOSTER X"
            textSize = 23f; setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD
        }
        page.addView(title)
        page.addView(label("لوحة تحكم عائمة للألعاب • Android", 12, 0xFFFF6478.toInt()))
        page.addView(space(18))

        statusText = label("الحالة: لم يتم تشغيل اللوحة العائمة", 13, Color.LTGRAY)
        page.addView(statusText)
        page.addView(space(12))

        page.addView(section("1. اختر اللعبة أو التطبيق"))
        selectedText = label("لم يتم اختيار لعبة", 14, Color.WHITE)
        page.addView(selectedText)
        page.addView(button("اختيار لعبة من التطبيقات المثبتة") { showAppPicker() })
        page.addView(space(15))

        page.addView(section("2. نمط الإعدادات المقترح"))
        val presets = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("متوازن", "أداء", "حرارة أقل").forEachIndexed { index, name ->
            val b = Button(this).apply {
                text = name
                textSize = 11f
                setTextColor(Color.WHITE)
                setBackgroundColor(if (index == 1) 0xFF9E1831.toInt() else 0xFF252936.toInt())
                setOnClickListener {
                    prefs.edit().putString("preset", listOf("balanced","performance","cool")[index]).apply()
                    Toast.makeText(this@MainActivity, "تم حفظ النمط: $name", Toast.LENGTH_SHORT).show()
                }
            }
            presets.addView(b, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginEnd = dp(5) })
        }
        page.addView(presets)
        page.addView(space(8))
        page.addView(label("هذه أوضاع توصية تحفظها لكل لعبة، ولا تغيّر إعدادات الرسومات داخل اللعبة تلقائياً.", 11, 0xFF9BA1B2.toInt()))
        page.addView(space(15))

        page.addView(section("3. تشغيل اللوحة داخل اللعبة"))
        page.addView(button("السماح بالظهور فوق التطبيقات") { requestOverlayPermission() })
        page.addView(button("تشغيل الأيقونة العائمة") { startOverlay() })
        page.addView(button("فتح اللعبة المختارة") { launchSelectedGame() })
        page.addView(button("إيقاف GAME BOOSTER X", false) { stopOverlay() })
        page.addView(space(15))

        page.addView(section("معلومات وقيود الجهاز"))
        page.addView(label(
            "• الأيقونة والنافذة العائمة تعملان فوق اللعبة بعد منح صلاحية الظهور.\n" +
            "• أندرويد لا يسمح لتطبيق عادي بفرض 90/120 FPS أو تغيير دقة لعبة أخرى.\n" +
            "• لا يمكن تنظيف ذاكرة لعبة أخرى قسرياً أو رفع تردد CPU/GPU دون صلاحيات خاصة ودعم النظام.\n" +
            "• استخدم إعدادات FPS والجودة الموجودة داخل اللعبة نفسها.",
            12, 0xFFB9BECA.toInt()
        ))
        page.addView(space(10))
        page.addView(label("GAME BOOSTER X  •  إصدار 1.0.0", 10, 0xFF777E90.toInt()))
    }

    private fun label(textValue: String, size: Int, color: Int) = TextView(this).apply {
        text = textValue; textSize = size.toFloat(); setTextColor(color)
        setPadding(0, dp(5), 0, dp(5))
    }
    private fun section(textValue: String) = TextView(this).apply {
        text = textValue; textSize = 16f; setTextColor(0xFFFF526B.toInt())
        typeface = Typeface.DEFAULT_BOLD; setPadding(0, dp(7), 0, dp(7))
    }
    private fun space(h: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(h)) }
    private fun button(textValue: String, primary: Boolean = true, action: () -> Unit): Button {
        return Button(this).apply {
            text = textValue; textSize = 13f; setTextColor(Color.WHITE)
            setBackgroundColor(if (primary) 0xFF9E1831.toInt() else 0xFF252936.toInt())
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(50)).apply {
                topMargin = dp(6); bottomMargin = dp(3)
            }
        }
    }

    private fun loadApps() {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        apps = packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .mapNotNull {
                val ai = it.activityInfo ?: return@mapNotNull null
                if (ai.packageName == packageName) null
                else LaunchableApp(it.loadLabel(packageManager).toString(), ai.packageName)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
        refreshSelected()
    }

    private fun refreshSelected() {
        val name = prefs.getString("game_name", null)
        selectedText.text = if (name == null) "لم يتم اختيار لعبة" else "اللعبة المختارة: $name"
    }

    private fun showAppPicker() {
        if (apps.isEmpty()) loadApps()
        val names = apps.map { it.label }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("اختر اللعبة أو التطبيق")
            .setItems(names) { _, which ->
                val app = apps[which]
                prefs.edit().putString("game_name", app.label).putString("game_package", app.packageName).apply()
                refreshSelected()
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun requestOverlayPermission() {
        if (Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "صلاحية الظهور فوق التطبيقات مفعّلة", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
        startActivity(intent)
    }

    private fun startOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            requestOverlayPermission()
            Toast.makeText(this, "فعّل صلاحية الظهور ثم ارجع واضغط تشغيل", Toast.LENGTH_LONG).show()
            return
        }
        val intent = Intent(this, OverlayService::class.java)
        if (Build.VERSION.SDK_INT >= 26) ContextCompat.startForegroundService(this, intent)
        else startService(intent)
        statusText.text = "الحالة: خدمة اللوحة العائمة قيد التشغيل"
        Toast.makeText(this, "تم طلب تشغيل الأيقونة العائمة", Toast.LENGTH_SHORT).show()
    }

    private fun launchSelectedGame() {
        val pkg = prefs.getString("game_package", null)
        if (pkg == null) {
            Toast.makeText(this, "اختر لعبة أولاً", Toast.LENGTH_SHORT).show()
            return
        }
        val launch = packageManager.getLaunchIntentForPackage(pkg)
        if (launch == null) {
            Toast.makeText(this, "تعذر فتح اللعبة", Toast.LENGTH_SHORT).show()
            return
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(launch)
    }

    private fun stopOverlay() {
        stopService(Intent(this, OverlayService::class.java))
        statusText.text = "الحالة: تم إيقاف اللوحة العائمة"
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 44)
        }
    }

    override fun onResume() {
        super.onResume()
        if (::statusText.isInitialized && Settings.canDrawOverlays(this)) {
            statusText.text = "الحالة: صلاحية الظهور فوق التطبيقات مفعّلة"
        }
    }
}