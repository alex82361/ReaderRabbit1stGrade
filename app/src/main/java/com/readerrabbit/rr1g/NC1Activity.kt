package com.readerrabbit.rr1g

import android.graphics.Bitmap
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

class NC1Activity : AppCompatActivity() {
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val title = TextView(this).apply { textSize = 18f }
        val img = ImageView(this)
        val detail = TextView(this).apply { setPadding(16, 8, 16, 16) }
        val list = ListView(this)
        root.addView(title); root.addView(img); root.addView(detail); root.addView(list)
        setContentView(root)

        val json = BufferedReader(InputStreamReader(assets.open("rsc_nc1.json"))).readText()
        val entries = JSONObject(json).getJSONArray("entries")
        val labels = ArrayList<String>()
        for (i in 0 until entries.length()) {
            val e = entries.getJSONObject(i)
            labels.add("${e.getString("room")} / ${e.getString("file")}  [fam ${e.getString("family")}, unc=${e.getInt("unc")}]")
        }
        title.text = "Decoded NC1 Payloads (${entries.length()} files)"
        list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, labels)
        list.setOnItemClickListener { _, _, pos, _ ->
            val e = entries.getJSONObject(pos)
            val bytes = assets.open(e.getString("asset")).readBytes()
            if (e.getString("family") == "A" && bytes.size == 1536) {
                // Heuristic: 48x32 8-bit grayscale (unc=1536); layout not yet ground-truthed.
                val bmp = Bitmap.createBitmap(48, 32, Bitmap.Config.ARGB_8888)
                for (px in bytes.indices) {
                    val v = bytes[px].toInt() and 0xFF
                    bmp.setPixel(px % 48, px / 48, android.graphics.Color.rgb(v, v, v))
                }
                img.setImageBitmap(bmp)
                detail.text = "${e.getString("file")}\nFamily A, unc=${bytes.size} (48x32 grayscale heuristic)\ncomp=${e.getInt("comp")}"
            } else if (e.getString("family") == "B") {
                // Structural parse: header [9, records, 8|30, 15, 1, 0, 0] + u32 offset table.
                val h = (0 until 7).map { java.nio.ByteBuffer.wrap(bytes, 2 * it, 2).order(java.nio.ByteOrder.LITTLE_ENDIAN).short.toInt() and 0xFFFF }
                val detailTxt = buildString {
                    appendLine("${e.getString("file")}")
                    appendLine("Family B, unc=${e.getInt("unc")} comp=${e.getInt("comp")}")
                    appendLine("header: magic=${h[0]} records=${h[1]} variant=${h[2]} (depth=${h[3]}, ver=${h[4]})")
                    if (h[1] >= 2) {
                        val offs = (0 until h[1] - 1).map { java.nio.ByteBuffer.wrap(bytes, 14 + 4 * it, 4).order(java.nio.ByteOrder.LITTLE_ENDIAN).int }
                        appendLine("record offsets (${h[1] - 1}): ${offs.joinToString(", ")}")
                        appendLine("record bodies split at table end; pixel semantics unresolved")
                    } else {
                        appendLine("single-record layout unresolved (body begins after 14-byte header)")
                    }
                }
                detail.text = detailTxt
            } else {
                img.setImageBitmap(null)
                val hex = bytes.take(128).joinToString(" ") { "%02x".format(it) }
                detail.text = "${e.getString("file")}\nFamily ${e.getString("family")}, unc=${e.getInt("unc")} comp=${e.getInt("comp")}\nfirst 128 bytes:\n$hex"
            }
        }
    }
}
