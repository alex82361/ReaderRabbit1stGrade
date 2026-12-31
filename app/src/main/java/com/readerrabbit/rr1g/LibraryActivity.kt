package com.readerrabbit.rr1g
import android.media.MediaPlayer
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class LibraryActivity : AppCompatActivity() {
    private var player: MediaPlayer? = null
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 32, 32, 32) }
        val title = TextView(this).apply { textSize = 18f }
        val list = ListView(this)
        root.addView(title); root.addView(list)
        setContentView(root)
        try {
            val json = JSONObject(assets.open("rsc_manifest.json").bufferedReader().readText())
            val counts = json.getJSONObject("counts")
            title.text = "Decoded .RSC resources: ${counts.getInt("wav")} WAV, ${counts.getInt("nc1")} NC1 (undecoded), ${counts.getInt("record")} records, ${counts.getInt("text")} text"
            val files = json.getJSONObject("files")
            val wavs = mutableListOf<Pair<String, String>>()
            val keys = files.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = files.getJSONObject(k)
                if (v.getString("kind") == "wav") wavs.add(v.getString("asset") to k)
            }
            wavs.sortBy { it.second }
            list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, wavs.map { it.second })
            list.setOnItemClickListener { _, _, pos, _ ->
                player?.release()
                val afd = assets.openFd(wavs[pos].first)
                player = MediaPlayer().apply {
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    prepare(); start()
                }
                afd.close()
            }
        } catch (e: Exception) {
            title.text = "Manifest error: ${e.message}"
        }
    }
    override fun onDestroy() { player?.release(); super.onDestroy() }
}
