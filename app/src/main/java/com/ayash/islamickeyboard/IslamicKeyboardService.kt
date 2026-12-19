package com.ayash.islamickeyboard

import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout

class IslamicKeyboardService : InputMethodService() {

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            setPadding(12, 12, 12, 16)
        }

        // شريط عبارات إسلامية سريعة
        val quickScroll = HorizontalScrollView(this)
        val quickRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val phrases = listOf(
            "بسم الله الرحمن الرحيم",
            "الحمد لله",
            "سبحان الله",
            "الله أكبر",
            "جزاك الله خيراً",
            "السلام عليكم ورحمة الله وبركاته",
            "اللهم صل وسلم على نبينا محمد"
        )

        for (phrase in phrases) {
            quickRow.addView(makeKey(phrase, bgColor = "#1F3A2E", weight = 0f))
        }
        quickScroll.addView(quickRow)
        root.addView(quickScroll)

        // صفوف الحروف العربية الأساسية
        val rows = listOf(
            listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "د"),
            listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط", "ذ"),
            listOf("ئ", "ء", "ؤ", "ر", "لا", "ى", "ة", "و", "ز", "ظ")
        )

        for (row in rows) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 6, 0, 0)
            }
            for (keyText in row) {
                rowLayout.addView(makeKey(keyText, bgColor = "#242424", weight = 1f))
            }
            root.addView(rowLayout)
        }

        // صف التحكم (حذف، مسافة، إدخال)
        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 8, 0, 0)
        }

        val deleteBtn = makeKey("⌫", bgColor = "#3A2222", weight = 1.2f).apply {
            setOnClickListener {
                currentInputConnection?.deleteSurroundingText(1, 0)
            }
        }

        val spaceBtn = makeKey("مسافة", bgColor = "#2E2E2E", weight = 3f).apply {
            setOnClickListener {
                currentInputConnection?.commitText(" ", 1)
            }
        }

        val enterBtn = makeKey("↵", bgColor = "#1B5E20", weight = 1.2f).apply {
            setOnClickListener {
                val ic = currentInputConnection ?: return@setOnClickListener
                val imeAction = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
                if (imeAction != null && imeAction != EditorInfo.IME_ACTION_NONE && imeAction != EditorInfo.IME_ACTION_UNSPECIFIED) {
                    ic.performEditorAction(imeAction)
                } else {
                    ic.commitText("\n", 1)
                }
            }
        }

        bottomRow.addView(deleteBtn)
        bottomRow.addView(spaceBtn)
        bottomRow.addView(enterBtn)
        root.addView(bottomRow)

        return root
    }

    private fun makeKey(label: String, bgColor: String, weight: Float): Button {
        return Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = if (label.length > 3) 13f else 17f
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor(bgColor))
            val lp = if (weight > 0f) {
                LinearLayout.LayoutParams(0, 125, weight).apply {
                    setMargins(4, 0, 4, 0)
                }
            } else {
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, 105).apply {
                    setMargins(4, 0, 4, 0)
                }
            }
            layoutParams = lp
            if (weight > 0f) {
                setOnClickListener {
                    currentInputConnection?.commitText(label, 1)
                }
            } else {
                setOnClickListener {
                    currentInputConnection?.commitText(label, 1)
                }
            }
        }
    }
}
