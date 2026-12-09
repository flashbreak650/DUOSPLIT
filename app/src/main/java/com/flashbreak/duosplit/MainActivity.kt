import android.content.res.ColorStateList
packagee com.flashbreak.duosplit

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.Editable
import android.text.TextWatcher

data class LaunchApp(
    val label: String,
    val packageName: String,
    val icon: android.graphics.drawable.Drawable
)

class MainActivity : Activity() {
    private val allApps = mutableListOf<LaunchApp>()
    private val selected = linkedSetOf<String>()
    private lateinit var listBox: LinearLayout
    private lateinit var search: EditText
    private lateinit var countText: TextView
    private var bangla = false

    private val green = Color.rgb(22, 134, 91)
    private val ink = Color.rgb(28, 39, 35)
    private val muted = Color.rgb(111, 124, 118)
    private val bg = Color.rgb(246, 249, 247)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = Color.WHITE
        @Suppress("DEPRECATION")
        run {
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        }
        loadApps()
        buildUi()
    }

    @Suppress("DEPRECATION")
    private fun loadApps() {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        allApps.clear()
        resolved.mapNotNull { ri ->
            val ai = ri.activityInfo.applicationInfo
            if (ai.packageName == packageName) null else try {
                LaunchApp(
                    ri.loadLabel(packageManager).toString(),
                    ai.packageName,
                                        ri.loadIcon(packageManager)
                )
            } catch (_: Exception) {
                null
            }
        }.distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
            .forEach { allApps.add(it) }
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(18))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val titleWrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }

        titleWrap.addView(TextView(this).apply {
            text = "DUOSPLIT"
            textSize = 23f
            setTextColor(ink)
            typeface = Typeface.DEFAULT_BOLD
        })

        titleWrap.addView(TextView(this).apply {
            text = if (bangla) "একসাথে দুটি অ্যাপ ব্যবহার করুন" else "Use two apps side by side"
            textSize = 12f
            setTextColor(muted)
            setPadding(0, dp(3), 0, 0)
        })

        header.addView(titleWrap)
        header.addView(makeButton("বাংলা / EN", false) {
            bangla = !bangla
            buildUi()
        })
        root.addView(header)

        val info = TextView(this).apply {
            text = if (bangla) {
                "দুটি অ্যাপ নির্বাচন করুন। Android-এর Split Screen সুবিধা চালু করতে পরের ধাপ অনুসরণ করুন।"
            } else {
                "Select two apps, then follow Android's system steps to enter split screen."
            }
            textSize = 13f
            setTextColor(muted)
            background = rounded(Color.WHITE, dp(14), Color.rgb(230, 237, 233))
            setPadding(dp(14))
        }
        val infoParams = LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(18)
        }
        root.addView(info, infoParams)

        search = EditText(this).apply {
            hint = if (bangla) "অ্যাপ খুঁজুন..." else "Search installed apps..."
            textSize = 14f
            isSingleLine = true
            background = rounded(Color.WHITE, dp(14), Color.rgb(230, 237, 233))
            setPadding(dp(14), 0, dp(14), 0)
        }
        val sparams = LinearLayout.LayoutParams(-1, dp(48)).apply {
            topMargin = dp(14)
        }
        root.addView(search, sparams)

        countText = TextView(this).apply {
            textSize = 13f
            setTextColor(green)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(14), 0, dp(8))
        }
        root.addView(countText)

        val scroll = ScrollView(this).apply { isFillViewport = false }
        listBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(listBox)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val bottom = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val go = makeButton(
            if (bangla) "Split Screen শুরু করুন" else "Continue to Split Screen",
            true
        ) {
            continueToSplit()
        }
        bottom.addView(go, LinearLayout.LayoutParams(-1, dp(52)))

        val note = TextView(this).apply {
            text = if (bangla) {
                "নোট: Split Screen সমর্থন ও চালুর পদ্ধতি ফোনের Android সংস্করণ এবং অ্যাপের ওপর নির্ভর করে।"
            } else {
                "Note: Split-screen support and controls depend on your Android version and each app."
            }
            textSize = 11f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(0, dp(9), 0, 0)
        }
        bottom.addView(note)
        root.addView(bottom)

        setContentView(root)

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) 
            {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                renderApps(s?.toString().orEmpty())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        renderApps("")
    }

    private fun renderApps(query: String) {
        if (!::listBox.isInitialized) return
        listBox.removeAllViews()

        val filtered = allApps.filter {
            it.label.contains(query, true) || it.packageName.contains(query, true)
        }

        countText.text =
            (if (bangla) "নির্বাচিত: " else "Selected: ") + "${selected.size}/2  •  " +
            (if (bangla) "ইনস্টল করা অ্যাপ: " else "Installed apps: ") + allApps.size

        if (filtered.isEmpty()) {
            listBox.addView(TextView(this).apply {
                text = if (bangla) "কোনো অ্যাপ পাওয়া যায়নি" else "No apps found"
                setTextColor(muted)
                setPadding(dp(18))
            })
        }

        filtered.forEach { app ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = rounded(Color.WHITE, dp(15), Color.rgb(235, 240, 237))
                setPadding(dp(12))
                isClickable = true
                isFocusable = true
            }

            val iconView = ImageView(this).apply { setImageDrawable(app.icon) }
            row.addView(iconView, LinearLayout.LayoutParams(dp(42), dp(42)))

            val name = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(11), 0, dp(4), 0)
            }

            name.addView(TextView(this).apply {
                text = app.label
                textSize = 14f
                setTextColor(ink)
                typeface = Typeface.DEFAULT_BOLD
            })

            name.addView(TextView(this).apply {
                text = app.packageName
                textSize = 10f
                setTextColor(muted)
            })

            row.addView(name, LinearLayout.LayoutParams(0, -2, 1f))

            val checked = selected.contains(app.packageName)
            val tag = TextView(this).apply {
                text = if (checked) "✓" else "+"
                textSize = 18f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(if (checked) Color.WHITE else green)
                gravity = Gravity.CENTER
                background = rounded(
                    if (checked) green else Color.rgb(235, 246, 240),
                    dp(20)
                )
            }
            row.addView(tag, LinearLayout.LayoutParams(dp(34), dp(34)))

            row.setOnClickListener {
                if (selected.contains(app.packageName)) {
                    selected.remove(app.packageName)
                } else if (selected.size < 2) {
                    selected.add(app.packageName)
                } else {
                    Toast.makeText(
                        this,
                        if (bangla) "সর্বোচ্চ দুটি অ্যাপ নির্বাচন করা যাবে" else "Select only two apps",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                renderApps(search.text.toString())
            }

            val params = LinearLayout.LayoutParams(-1, dp(66)).apply {
                bottomMargin = dp(8)
            }
            listBox.addView(row, params)
        }

        countText.text =
            (if (bangla) "নির্বাচিত: " else "Selected: ") + "${selected.size}/2  •  " +
            (if (bangla) "ইনস্টল করা অ্যাপ: " else "Installed apps: ") + allApps.size
    }

    private fun continueToSplit() {
        if (selected.size != 2) {
            Toast.makeText(
                this,
                if (bangla) "আগে দুটি অ্যাপ নির্বাচন করুন" else "Please select exactly two apps",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val chosen = selected.mapNotNull { pkg ->
            allApps.find { it.packageName == pkg }
        }

        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle(if (bangla) "Split Screen চালু করুন" else "Enter Split Screen")
            .setMessage(
                (if (bangla) "নির্বাচিত অ্যাপ:\n" else "Selected apps:\n") +
                "1. ${chosen.getOrNull(0)?.label}\n2. ${chosen.getOrNull(1)?.label}\n\n" +
                (if (bangla) {
                    "Android নিজেই Split Screen নিয়ন্ত্রণ করে। প্রথম অ্যাপ খুলুন, Recent Apps স্ক্রিনে যান, অ্যাপ আইকনে চাপ দিয়ে Split Screen নির্বাচন করুন। এরপর দ্বিতীয় অ্যাপ খুলুন।"
                } else {
                    "Android controls split screen. Open the first app, open Recents, tap its app icon and choose Split screen. Then open the second app from Recents or the app list. Some apps/devices may not offer this option."
                })
            )
            .setNegativeButton(if (bangla) "বাতিল" else "Cancel", null)
            .setPositiveButton(if (bangla) "প্রথম অ্যাপ খুলুন" else "Open first app") { _, _ ->
                try {
                    val launch = packageManager.getLaunchIntentForPackage(chosen[0].packageName)
                    if (launch != null) {
                        startActivity(launch)
                    } else {
                        Toast.makeText(this, "Unable to launch app", Toast.LENGTH_SHORT).show()
                    }
                } catch (_: Exception) {
                    Toast.makeText(this, "This app could not be opened", Toast.LENGTH_SHORT).show()
                }
            }
            .create()

        dialog.show()
    }

    private fun makeButton(
        label: String,
        primary: Boolean,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 14f
            if (primary) {
                setTextColor(Color.WHITE)
                backgroundTintList = ColorStateList.valueOf(green)
            } else {
                setTextColor(green)
                backgroundTintList = ColorStateList.valueOf(Color.rgb(235, 246, 240))
            }
            setOnClickListener { action() }
        }
    }

    private fun rounded(
        color: Int,
        radius: Int,
        strokeColor: Int? = null
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
            if (strokeColor != null) {
                setStroke(dp(1), strokeColor)
            }
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun View.setPadding(all: Int) {
        setPadding(all, all, all, all)
    }
}
