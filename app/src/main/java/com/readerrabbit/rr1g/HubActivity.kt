package com.readerrabbit.rr1g
import com.readerrabbit.game.R
import android.content.Intent; import android.os.Bundle; import android.widget.*
import androidx.appcompat.app.AppCompatActivity
class HubActivity : AppCompatActivity() {
 override fun onCreate(s: Bundle?) { super.onCreate(s); setContentView(R.layout.activity_hub)
  val store = PlcStore(this)
  findViewById<TextView>(R.id.status).text = "${store.name} - Grade ${store.grade} - Rewards ${store.rewards}"
  // Only ffprobe-verified converted media is playable. RSC rooms are UNPORTED (parity_report.md).
  val items = listOf("Decoded Audio Library (2,224 WAVs)","Decoded Data (1,780 records, 91 texts)","Decoded NC1 Payloads (1,281 files)","Opening (openerf)","Opening (openers)","Adapt In","Adapt Out","Titles (rr1stttl)","Music: me","Music: animal","Music: waltz") +
   listOf("Calendar","Clubhouse","Freeform","Music Composer","Rhythm","Scenes","Sign-In Speech") // unported
  findViewById<ListView>(R.id.list).adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items)
  findViewById<ListView>(R.id.list).setOnItemClickListener { _, _, pos, _ ->
   if (pos == 0) { startActivity(Intent(this, LibraryActivity::class.java)); return@setOnItemClickListener }
   if (pos == 1) { startActivity(Intent(this, DataActivity::class.java)); return@setOnItemClickListener }
   if (pos == 2) { startActivity(Intent(this, NC1Activity::class.java)); return@setOnItemClickListener }
   val playable = mapOf(3 to "video_data1g_movies_opening_openerf",4 to "video_data1g_movies_opening_openers",5 to "video_data1g_movies_opening_adaptin",6 to "video_data1g_movies_opening_adaptout",7 to "video_sgrsc_rr1stttl",8 to "music_me",9 to "music_animal",10 to "music_waltz")
   val raw = playable[pos]; if (raw != null) startActivity(Intent(this, VideoPlayerActivity::class.java).putExtra("raw", raw).putExtra("audio", raw.startsWith("music")))
   else Toast.makeText(this, R.string.unported, Toast.LENGTH_SHORT).show() } }
}
