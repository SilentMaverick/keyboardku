package id.keyboardku.ui

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import id.keyboardku.Prefs

/**
 * One-time checklist for OEM battery killers (Xiaomi/HyperOS, ColorOS, Vivo, Realme). Shown again
 * after an OS update because MIUI resets these switches. See docs/OEM.md.
 */
class OnboardingActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Prefs(this)
        val dp = resources.displayMetrics.density
        val scroll = ScrollView(this)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((20 * dp).toInt(), (20 * dp).toInt(), (20 * dp).toInt(), (32 * dp).toInt())
        }
        scroll.addView(col)
        scroll.setOnApplyWindowInsetsListener { v, insets ->
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                val i = insets.getInsets(android.view.WindowInsets.Type.systemBars() or android.view.WindowInsets.Type.displayCutout())
                v.setPadding(i.left, i.top, i.right, i.bottom)
            }
            insets
        }
        setContentView(scroll)

        fun text(s: String, size: Float = 14f, color: Int = Color.WHITE) {
            col.addView(TextView(this).apply { text = s; textSize = size; setTextColor(color); setPadding(0, (8 * dp).toInt(), 0, (8 * dp).toInt()) })
        }
        fun button(label: String, onClick: () -> Unit) {
            col.addView(Button(this).apply { text = label; setOnClickListener { onClick() } },
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }

        val brand = Build.MANUFACTURER.lowercase()
        text("Keep the connection from being stopped by the system", 20f, 0xFF64B5F6.toInt())
        text("Your ${Build.MANUFACTURER} ${Build.MODEL} (${Build.DISPLAY}) aggressively limits background apps. KeyboardKu runs as a foreground service, but this ROM may still stop it shortly after the screen turns off unless you change these settings:")

        text("1. Allow the app to start automatically", 15f)
        button("Open Autostart settings") { openAutostart(brand) }

        text("2. Battery: choose \"No restrictions\" for KeyboardKu", 15f)
        button("Open app info (Battery)") {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        }
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        if (!pm.isIgnoringBatteryOptimizations(packageName)) {
            button("Exclude from Android battery optimization") {
                try {
                    startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$packageName")))
                } catch (e: Exception) {
                    startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                }
            }
        }

        text("3. In Recent Apps, lock KeyboardKu so it is not cleared.", 15f)
        if (brand.contains("xiaomi") || brand.contains("redmi") || brand.contains("poco")) {
            text("HyperOS 2: Settings > Apps > Manage apps > KeyboardKu > Battery saver > No restrictions; turn off \"Restrict background activity\".", 13f, 0xFF9E9E9E.toInt())
        }
        if (brand.contains("oppo") || brand.contains("realme") || brand.contains("oneplus")) {
            text("ColorOS/Realme UI: Settings > Battery > More > Allow background activity; also check Startup Manager.", 13f, 0xFF9E9E9E.toInt())
        }
        if (brand.contains("vivo") || brand.contains("iqoo")) {
            text("Vivo: i Manager > App manager > Autostart; Battery > High background power use > Allow.", 13f, 0xFF9E9E9E.toInt())
        }

        text("4. Bluetooth HID: if pairing fails, pair from your phone (Pair menu), not Windows. For Wi-Fi, run keyboardku-server on your laptop and allow it through Windows Firewall on Private networks.", 13f, 0xFF9E9E9E.toInt())

        button("Done") {
            prefs.onboardingDone = true
            prefs.onboardingOsVersion = Build.DISPLAY
            finish()
        }
    }

    private fun openAutostart(brand: String) {
        val candidates = ArrayList<Intent>()
        when {
            brand.contains("xiaomi") || brand.contains("redmi") || brand.contains("poco") -> {
                candidates.add(Intent().setComponent(ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")))
            }
            brand.contains("oppo") || brand.contains("realme") || brand.contains("oneplus") -> {
                candidates.add(Intent().setComponent(ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity")))
                candidates.add(Intent().setComponent(ComponentName("com.coloros.safecenter", "com.coloros.safecenter.startupapp.StartupAppListActivity")))
                candidates.add(Intent().setComponent(ComponentName("com.oppo.safe", "com.oppo.safe.permission.startup.StartupAppListActivity")))
            }
            brand.contains("vivo") || brand.contains("iqoo") -> {
                candidates.add(Intent().setComponent(ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity")))
                candidates.add(Intent().setComponent(ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager")))
            }
        }
        candidates.add(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        for (i in candidates) {
            try { startActivity(i); return } catch (_: Exception) {}
        }
        Toast.makeText(this, "Open Autostart settings manually", Toast.LENGTH_LONG).show()
    }
}
