// SPDX-License-Identifier: GPL-3.0-or-later
package com.ichi2.anki.kuma3.privacy

import android.content.Context
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import com.ichi2.anki.R

/** Local reviewer-only presentation preference; never changes card data. */
object ImagePrivacy {
    private const val PREFS = "kuma3_image_privacy"
    private const val KEY = "mode"

    enum class Mode(val label: Int) {
        OFF(R.string.kuma3_privacy_off),
        BLUR(R.string.kuma3_privacy_blur),
        HIDE(R.string.kuma3_privacy_hide),
    }

    fun mode(context: Context): Mode {
        val name = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        return Mode.entries.firstOrNull { it.name == name } ?: Mode.OFF
    }

    fun modeScript(mode: Mode): String =
        "window.kuma3PrivacySetMode && window.kuma3PrivacySetMode('${mode.name.lowercase()}');"

    fun addMenuItem(context: Context, menu: Menu, alwaysShow: Boolean = false, onChanged: (Mode) -> Unit) {
        val item = menu.add(
            Menu.NONE,
            R.id.action_kuma3_image_privacy,
            Menu.NONE,
            context.getString(R.string.kuma3_privacy_title),
        )
        item.setIcon(R.drawable.ic_kuma3_image_privacy)
        item.setShowAsAction(if (alwaysShow) MenuItem.SHOW_AS_ACTION_ALWAYS else MenuItem.SHOW_AS_ACTION_IF_ROOM)
        fun refresh() {
            val current = mode(context)
            item.title = context.getString(R.string.kuma3_privacy_status, context.getString(current.label))
            item.icon?.mutate()?.alpha = if (current == Mode.OFF) 145 else 255
        }
        refresh()
        item.setOnMenuItemClickListener {
            val options = Mode.entries
            AlertDialog.Builder(context)
                .setTitle(R.string.kuma3_privacy_title)
                .setSingleChoiceItems(options.map { context.getString(it.label) }.toTypedArray(), options.indexOf(mode(context))) { dialog, index ->
                    val selected = options[index]
                    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, selected.name).apply()
                    onChanged(selected)
                    refresh()
                    dialog.dismiss()
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
            true
        }
    }

    /** Install before the body is parsed; the same stylesheet survives Kuma3's fast body swaps. */
    fun decorate(html: String, mode: Mode): String {
        if (!html.contains("</head>", ignoreCase = true)) return html
        val index = html.indexOf("</head>", ignoreCase = true)
        return html.substring(0, index) + head(mode) + html.substring(index)
    }

    private fun head(mode: Mode): String = """
        <style id="kuma3-image-privacy">
          html[data-kuma3-privacy="blur"] img:not([data-kuma3-revealed]) {
            filter: blur(28px) !important;
            cursor: pointer !important;
          }
          html[data-kuma3-privacy="hide"] img:not([data-kuma3-revealed]) {
            filter: brightness(0) !important;
            box-shadow: inset 0 0 0 9999px #000 !important;
            background-color: #222 !important;
            cursor: pointer !important;
          }
        </style>
        <script>
        (function() {
          'use strict';
          var root = document.documentElement;
          if (window.kuma3PrivacySetMode) return;
          window.kuma3PrivacySetMode = function(mode) {
            root.setAttribute('data-kuma3-privacy', mode);
            document.querySelectorAll('[data-kuma3-revealed]').forEach(function(img) {
              img.removeAttribute('data-kuma3-revealed');
            });
          };
          window.kuma3PrivacySetMode('${mode.name.lowercase()}');
          document.addEventListener('click', function(event) {
            var target = event.target;
            if (!(target instanceof Element)) return;
            var img = target.closest('img');
            if (!img || root.getAttribute('data-kuma3-privacy') === 'off'
                || img.hasAttribute('data-kuma3-revealed')) return;
            event.preventDefault();
            event.stopImmediatePropagation();
            img.setAttribute('data-kuma3-revealed', '');
          }, true);
        })();
        </script>
        """.trimIndent()
}
