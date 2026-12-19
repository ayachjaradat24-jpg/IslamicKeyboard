package com.ayash.islamickeyboard

import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONArray

class IslamicKeyboardService : InputMethodService() {

    private var isEnglish = false
    private var isSymbols = false
    private var currentEditorInfo: EditorInfo? = null
    private var resultsScroll: HorizontalScrollView? = null
    private var resultsContainer: LinearLayout? = null

    private val arabicNumbers = listOf("٠", "١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩")

    private val arabicRows = listOf(
        listOf("ج", "ح", "خ", "ه", "ع", "غ", "ف", "ق", "ث", "ص", "ض"),
        listOf("ط", "ك", "م", "ن", "ت", "ا", "ل", "ب", "ي", "س", "ش"),
        listOf("⌫", "د", "ظ", "ز", "و", "ة", "ى", "ر", "ؤ", "ء", "ذ")
    )

    private val englishRows = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("⌫", "z", "x", "c", "v", "b", "n", "m", "؟", "!")
    )

    private val symbolRows = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        listOf("@", "#", "$", "%", "&", "*", "-", "+", "(", ")"),
        listOf("⌫", "/", ":", ";", "'", "\"", ",", "?", "!", "_")
    )

    private val adhkarList = listOf(
        "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
        "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
        "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
        "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ"
    )

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        currentEditorInfo = info
    }

    override fun onCreateInputView(): View {
        val view = layoutInflater.inflate(R.layout.keyboard_view, null)

        resultsScroll = view.findViewById(R.id.resultsScroll)
        resultsContainer = view.findViewById(R.id.resultsContainer)

        val rowNumbers = view.findViewById<LinearLayout>(R.id.rowNumbers)
        val row2 = view.findViewById<LinearLayout>(R.id.row2)
        val row3 = view.findViewById<LinearLayout>(R.id.row3)
        val row4 = view.findViewById<LinearLayout>(R.id.row4)

        populateRow(rowNumbers, arabicNumbers, isNumberRow = true)
        renderLetterRows(row2, row3, row4)

        view.findViewById<Button>(R.id.btnAdhkar).setOnClickListener {
            showChips(adhkarList.map { it to it })
        }

        view.findViewById<Button>(R.id.btnQuran).setOnClickListener {
            val items = loadQuranFromAssets().map { (label, text) -> "📖 $label" to text }
            showChips(items)
        }

        view.findViewById<Button>(R.id.btnHadith).setOnClickListener {
            val items = loadHadithFromAssets().map { (label, text) -> "📜 $label" to text }
            showChips(items)
        }

        view.findViewById<Button>(R.id.btnPaste).setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clipText = clipboard.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()
            if (!clipText.isNullOrEmpty()) {
                currentInputConnection?.commitText(clipText, 1)
            }
        }

        view.findViewById<Button>(R.id.btnSym).setOnClickListener {
            isSymbols = !isSymbols
            renderLetterRows(row2, row3, row4)
        }

        val btnSpace = view.findViewById<Button>(R.id.btnSpace)
        view.findViewById<Button>(R.id.btnLang).setOnClickListener {
            isSymbols = false
            isEnglish = !isEnglish
            btnSpace.text = if (isEnglish) "English" else "العربية"
            renderLetterRows(row2, row3, row4)
        }

        btnSpace.setOnClickListener {
            currentInputConnection?.commitText(" ", 1)
        }

        view.findViewById<Button>(R.id.btnDot).setOnClickListener {
            currentInputConnection?.commitText(".", 1)
        }

        view.findViewById<Button>(R.id.btnEnter).setOnClickListener {
            val ic = currentInputConnection ?: return@setOnClickListener
            val action = currentEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: 0
            if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
                ic.performEditorAction(action)
            } else {
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
            }
        }

        return view
    }

    private fun renderLetterRows(row2: LinearLayout, row3: LinearLayout, row4: LinearLayout) {
        val rows = when {
            isSymbols -> symbolRows
            isEnglish -> englishRows
            else -> arabicRows
        }
        populateRow(row2, rows[0])
        populateRow(row3, rows[1])
        populateRow(row4, rows[2])
    }

    private fun populateRow(container: LinearLayout, keys: List<String>, isNumberRow: Boolean = false) {
        container.removeAllViews()
        keys.forEachIndexed { index, key ->
            val btn = Button(this).apply {
                text = key
                setTextColor(Color.parseColor("#E6EDF3"))
                textSize = if (isNumberRow) 14f else 16f
                setBackgroundResource(R.drawable.key_bg)
                setPadding(0, 0, 0, 0)
                val params = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                if (index < keys.lastIndex) params.marginEnd = 5
                layoutParams = params
                setOnClickListener { handleKey(key) }
            }
            container.addView(btn)
        }
    }

    private fun handleKey(key: String) {
        val ic = currentInputConnection ?: return
        if (key == "⌫") {
            ic.deleteSurroundingText(1, 0)
        } else {
            ic.commitText(key, 1)
        }
    }

    private fun showChips(items: List<Pair<String, String>>) {
        val container = resultsContainer ?: return
        val scroll = resultsScroll ?: return
        container.removeAllViews()

        if (items.isEmpty()) {
            scroll.visibility = View.GONE
            return
        }

        items.forEach { (label, fullText) ->
            val chip = TextView(this).apply {
                text = label
                setTextColor(Color.parseColor("#E6EDF3"))
                textSize = 12sp
                gravity = Gravity.CENTER
                setBackgroundResource(R.drawable.key_bg)
                setPadding(24, 14, 24, 14)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.marginEnd = 10
                layoutParams = params
                setOnClickListener {
                    currentInputConnection?.commitText(fullText, 1)
                    scroll.visibility = View.GONE
                }
            }
            container.addView(chip)
        }

        scroll.visibility = View.VISIBLE
    }

    private fun loadQuranFromAssets(): List<Pair<String, String>> {
        return try {
            val json = assets.open("quran_sample.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                val surah = obj.optString("surah")
                val ayah = obj.optInt("ayah")
                val text = obj.optString("text")
                "$surah:$ayah" to "$text [$surah:$ayah]"
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun loadHadithFromAssets(): List<Pair<String, String>> {
        return try {
            val json = assets.open("hadith_sample.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                val book = obj.optString("book")
                val number = obj.optInt("number")
                val text = obj.optString("text")
                "$book $number" to "\"$text\" ($book $number)"
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
