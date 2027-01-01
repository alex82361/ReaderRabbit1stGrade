package com.readerrabbit.rr1g
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class DataActivity : AppCompatActivity() {
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 32, 32, 32) }
        val title = TextView(this).apply { textSize = 18f }
        val list = ListView(this)
        val detail = TextView(this).apply { setPadding(0, 24, 0, 0) }
        root.addView(title); root.addView(list); root.addView(detail)
        setContentView(root)
        try {
            val json = JSONObject(assets.open("rsc_data.json").bufferedReader().readText())
            val counts = json.getJSONObject("counts")
            title.text = "Decoded data: ${counts.getInt("record")} record tables, ${counts.getInt("text")} text strings"
            val items = mutableListOf<Pair<String, String>>()
            val recs = json.getJSONArray("records")
            for (i in 0 until recs.length()) {
                val r = recs.getJSONObject(i)
                val entries = r.getJSONArray("entries")
                val sb = StringBuilder("RECORD ${r.getString("name")}\nversion=${r.optInt("version")} len=${r.optInt("len")}\n")
                for (j in 0 until entries.length()) {
                    val p = entries.getJSONArray(j)
                    sb.append("  ${p.getInt(0)} -> ${p.getInt(1)}\n")
                }
                items.add("RECORD ${r.getString("name")} (${entries.length()} entries)" to sb.toString())
            }
            val texts = json.getJSONArray("texts")
            for (i in 0 until texts.length()) {
                val t = texts.getJSONObject(i)
                items.add("TEXT ${t.getString("name")}" to "${t.getString("name")}\n${t.getString("text")}")
            }
            list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items.map { it.first })
            list.setOnItemClickListener { _, _, pos, _ -> detail.text = items[pos].second }
        } catch (e: Exception) {
            title.text = "Data error: ${e.message}"
        }
    }
}
