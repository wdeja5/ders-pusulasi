package com.finalproject.derspusulasi

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.min

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("ders_pusulasi_data", Context.MODE_PRIVATE) }
    private val tasks = mutableListOf<StudyTask>()
    private val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale("tr", "TR"))

    private lateinit var root: LinearLayout
    private lateinit var ownerSpinner: Spinner
    private lateinit var listArea: LinearLayout
    private lateinit var totalCard: TextView
    private lateinit var todayCard: TextView
    private lateinit var riskCard: TextView
    private lateinit var doneCard: TextView

    private var selectedOwner = "Hepsi"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = COLOR_BACKGROUND
        window.navigationBarColor = COLOR_BACKGROUND
        loadTasks()
        buildScreen()
        refreshScreen()
    }

    private fun buildScreen() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(COLOR_BACKGROUND)
            setPadding(dp(18), dp(18), dp(18), 0)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(
            TextView(this).apply {
                text = "Ders Pusulası"
                textSize = 28f
                setTextColor(COLOR_INK)
                typeface = Typeface.DEFAULT_BOLD
            },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        header.addView(
            Button(this).apply {
                text = "+"
                textSize = 24f
                setTextColor(Color.WHITE)
                setBackgroundColor(COLOR_BLUE)
                setOnClickListener { showAddDialog() }
            },
            LinearLayout.LayoutParams(dp(58), dp(50))
        )
        root.addView(header)

        root.addView(
            TextView(this).apply {
                text = "Görevleri takip et, sorumluları kontrol et."
                textSize = 14f
                setTextColor(COLOR_MUTED)
                setPadding(0, dp(6), 0, dp(14))
            }
        )

        val statsRowOne = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val statsRowTwo = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        totalCard = statCard("0", "Toplam")
        todayCard = statCard("0", "Bugün")
        riskCard = statCard("0", "Riskli")
        doneCard = statCard("0", "Biten")
        statsRowOne.addView(totalCard, rowWeightParams())
        statsRowOne.addView(todayCard, rowWeightParams(left = 8))
        statsRowTwo.addView(riskCard, rowWeightParams())
        statsRowTwo.addView(doneCard, rowWeightParams(left = 8))
        root.addView(statsRowOne)
        root.addView(statsRowTwo)

        val filterLabel = TextView(this).apply {
            text = "Sorumlu kişi"
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(COLOR_INK)
            setPadding(0, dp(14), 0, dp(7))
        }
        root.addView(filterLabel)

        ownerSpinner = Spinner(this).apply {
            setPadding(dp(10), 0, dp(10), 0)
            background = roundedStroke(COLOR_CARD, COLOR_BLUE, dp(12).toFloat(), dp(1))
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    selectedOwner = parent?.getItemAtPosition(position).toString()
                    refreshList()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            }
        }
        root.addView(ownerSpinner, LinearLayout.LayoutParams.MATCH_PARENT, dp(54))

        val scrollView = ScrollView(this).apply {
            isFillViewport = false
            setPadding(0, dp(12), 0, dp(16))
        }
        listArea = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scrollView.addView(listArea)
        root.addView(scrollView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))

        // Android 15+ draws apps under the system bars; the frame keeps the content clear of them.
        setContentView(FrameLayout(this).apply {
            setBackgroundColor(COLOR_BACKGROUND)
            fitsSystemWindows = true
            addView(root)
        })
    }

    private fun refreshScreen() {
        updateStats()
        updateOwnerSpinner()
        refreshList()
    }

    private fun updateStats() {
        val active = tasks.filterNot { it.done }
        val today = active.count { it.daysLeft() <= 0 }
        val risky = active.count { it.riskScore() >= 70 }
        totalCard.text = "${tasks.size}\nToplam"
        todayCard.text = "$today\nBugün"
        riskCard.text = "$risky\nRiskli"
        doneCard.text = "${tasks.count { it.done }}\nBiten"
    }

    private fun updateOwnerSpinner() {
        val owners = listOf("Hepsi") + tasks.map { it.owner }.distinct().sorted()
        if (selectedOwner !in owners) selectedOwner = "Hepsi"
        ownerSpinner.adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, owners) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent) as TextView
                view.textSize = 16f
                view.typeface = Typeface.DEFAULT_BOLD
                view.setTextColor(COLOR_INK)
                view.gravity = Gravity.CENTER_VERTICAL
                view.setPadding(dp(12), 0, dp(12), 0)
                return view
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getDropDownView(position, convertView, parent) as TextView
                view.textSize = 16f
                view.setTextColor(COLOR_INK)
                view.setBackgroundColor(COLOR_CARD)
                view.setPadding(dp(18), dp(14), dp(18), dp(14))
                return view
            }
        }.apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        ownerSpinner.setSelection(owners.indexOf(selectedOwner))
    }

    private fun refreshList() {
        if (!::listArea.isInitialized) return
        listArea.removeAllViews()
        val visibleTasks = tasks
            .filter { selectedOwner == "Hepsi" || it.owner == selectedOwner }
            .sortedWith(compareByDescending<StudyTask> { !it.done }.thenByDescending { it.riskScore() })

        if (visibleTasks.isEmpty()) {
            listArea.addView(emptyState())
            return
        }

        visibleTasks.forEach { task ->
            listArea.addView(taskCard(task))
        }
    }

    private fun taskCard(task: StudyTask): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(COLOR_CARD, dp(12).toFloat())
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        top.addView(
            TextView(this).apply {
                text = task.title
                textSize = 18f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(if (task.done) COLOR_MUTED else COLOR_INK)
            },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        top.addView(
            TextView(this).apply {
                text = task.riskLabel()
                textSize = 12f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                background = rounded(task.riskColor(), dp(16).toFloat())
                setPadding(dp(10), dp(5), dp(10), dp(5))
            }
        )
        card.addView(top)

        card.addView(
            TextView(this).apply {
                text = "${task.course} | ${task.owner} | Son: ${task.deadlineText()} | Öncelik: ${task.priorityText()}"
                textSize = 13f
                setTextColor(COLOR_MUTED)
                setPadding(0, dp(6), 0, dp(8))
            }
        )

        val progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = task.progress
        }
        card.addView(progress, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(10)))

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(10), 0, 0)
        }
        actions.addView(
            CheckBox(this).apply {
                text = if (task.done) "Tamamlandı" else "Tamamla"
                isChecked = task.done
                setTextColor(COLOR_INK)
                setOnCheckedChangeListener { _, checked ->
                    task.done = checked
                    if (checked) task.progress = 100
                    saveTasks()
                    refreshScreen()
                }
            },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        actions.addView(
            Button(this).apply {
                text = "+10"
                setOnClickListener {
                    task.progress = min(100, task.progress + 10)
                    if (task.progress == 100) task.done = true
                    saveTasks()
                    refreshScreen()
                }
            },
            LinearLayout.LayoutParams(dp(72), dp(44))
        )
        actions.addView(
            Button(this).apply {
                text = "Sil"
                setTextColor(Color.WHITE)
                setBackgroundColor(COLOR_RED)
                setOnClickListener {
                    tasks.remove(task)
                    saveTasks()
                    refreshScreen()
                }
            },
            LinearLayout.LayoutParams(dp(72), dp(44)).apply { leftMargin = dp(8) }
        )
        card.addView(actions)

        return FrameLayout(this).apply {
            setPadding(0, 0, 0, dp(10))
            addView(card)
        }
    }

    private fun showAddDialog() {
        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        val title = input("Görev adı", "Sunum slaytlarını hazırla")
        val course = input("Ders / proje", "Mobil Programlama")
        val owner = input("Sorumlu kişi", "Ayşe")
        val days = input("Kaç gün kaldı?", "3", InputType.TYPE_CLASS_NUMBER)
        val priority = input("Öncelik 1-5", "4", InputType.TYPE_CLASS_NUMBER)
        val progressLabel = TextView(this).apply {
            text = "İlerleme: 0%"
            setTextColor(COLOR_INK)
            setPadding(0, dp(10), 0, 0)
        }
        val progress = SeekBar(this).apply {
            max = 100
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, value: Int, fromUser: Boolean) {
                    progressLabel.text = "İlerleme: $value%"
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            })
        }

        listOf(title, course, owner, days, priority).forEach { form.addView(it) }
        form.addView(progressLabel)
        form.addView(progress)

        AlertDialog.Builder(this)
            .setTitle("Yeni görev")
            .setView(form)
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Ekle") { _, _ ->
                val daysLeft = days.text.toString().toIntOrNull() ?: 3
                val task = StudyTask(
                    id = System.currentTimeMillis(),
                    title = title.text.toString().ifBlank { "İsimsiz görev" },
                    course = course.text.toString().ifBlank { "Genel" },
                    owner = owner.text.toString().ifBlank { "Ekip" },
                    deadlineMillis = Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_YEAR, daysLeft)
                    }.timeInMillis,
                    priority = (priority.text.toString().toIntOrNull() ?: 3).coerceIn(1, 5),
                    progress = progress.progress,
                    done = progress.progress == 100
                )
                tasks.add(task)
                saveTasks()
                refreshScreen()
            }
            .show()
    }

    private fun input(hint: String, value: String, type: Int = InputType.TYPE_CLASS_TEXT): EditText {
        return EditText(this).apply {
            this.hint = hint
            setText(value)
            inputType = type
            setSingleLine()
        }
    }

    private fun emptyState(): View {
        return TextView(this).apply {
            text = "Bu kişiye ait görev yok."
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(COLOR_MUTED)
            setPadding(dp(24), dp(42), dp(24), dp(42))
            background = rounded(COLOR_CARD, dp(12).toFloat())
        }
    }

    private fun statCard(value: String, label: String): TextView {
        return TextView(this).apply {
            text = "$value\n$label"
            gravity = Gravity.CENTER
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(COLOR_INK)
            setPadding(0, dp(14), 0, dp(14))
            background = rounded(COLOR_CARD, dp(12).toFloat())
        }
    }

    private fun rowWeightParams(left: Int = 0): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            leftMargin = dp(left)
            bottomMargin = dp(8)
        }
    }

    private fun loadTasks() {
        val raw = prefs.getString("tasks", null)
        if (raw.isNullOrBlank()) {
            tasks.addAll(sampleTasks())
            saveTasks()
            return
        }
        val array = JSONArray(raw)
        repeat(array.length()) { index ->
            tasks.add(StudyTask.fromJson(array.getJSONObject(index)))
        }
    }

    private fun saveTasks() {
        val array = JSONArray()
        tasks.forEach { array.put(it.toJson()) }
        prefs.edit().putString("tasks", array.toString()).apply()
    }

    private fun sampleTasks(): List<StudyTask> {
        val now = Calendar.getInstance()
        fun day(offset: Int): Long = (now.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, offset)
        }.timeInMillis

        return listOf(
            StudyTask(1, "Proje fikrini netleştir", "Mobil Programlama", "Can", day(0), 5, 80, false),
            StudyTask(2, "Kotlin ekran tasarımı", "Mobil Programlama", "Ece", day(2), 4, 45, false),
            StudyTask(3, "Veri kayıt testleri", "Mobil Programlama", "Mert", day(4), 3, 20, false),
            StudyTask(4, "Sunum ve rapor", "Mobil Programlama", "Deniz", day(6), 4, 15, false)
        )
    }

    private fun StudyTask.deadlineText(): String {
        val left = daysLeft()
        return when {
            left < 0 -> "${-left} gün gecikti"
            left == 0 -> "bugün"
            else -> "${dateFormat.format(Date(deadlineMillis))} ($left gün)"
        }
    }

    private fun StudyTask.riskLabel(): String {
        val risk = riskScore()
        return when {
            done -> "Bitti"
            risk >= 80 -> "Kritik $risk"
            risk >= 60 -> "Risk $risk"
            else -> "Normal $risk"
        }
    }

    private fun StudyTask.riskColor(): Int {
        val risk = riskScore()
        return when {
            done -> COLOR_GREEN
            risk >= 80 -> COLOR_RED
            risk >= 60 -> COLOR_ORANGE
            else -> COLOR_BLUE
        }
    }

    private fun StudyTask.priorityText(): String = when (priority) {
        1 -> "Çok düşük"
        2 -> "Düşük"
        3 -> "Orta"
        4 -> "Yüksek"
        else -> "Çok yüksek"
    }

    private fun rounded(color: Int, radius: Float): android.graphics.drawable.GradientDrawable {
        return android.graphics.drawable.GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
        }
    }

    private fun roundedStroke(color: Int, strokeColor: Int, radius: Float, strokeWidth: Int): android.graphics.drawable.GradientDrawable {
        return android.graphics.drawable.GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
            setStroke(strokeWidth, strokeColor)
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private val COLOR_BACKGROUND = Color.rgb(244, 247, 251)
        private val COLOR_CARD = Color.WHITE
        private val COLOR_INK = Color.rgb(24, 32, 43)
        private val COLOR_MUTED = Color.rgb(101, 116, 137)
        private val COLOR_BLUE = Color.rgb(47, 128, 237)
        private val COLOR_GREEN = Color.rgb(39, 174, 96)
        private val COLOR_ORANGE = Color.rgb(242, 153, 74)
        private val COLOR_RED = Color.rgb(235, 87, 87)
    }
}
