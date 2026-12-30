package com.readerrabbit.rr1g
import com.readerrabbit.game.R
import android.os.Bundle; import android.widget.VideoView; import androidx.appcompat.app.AppCompatActivity
class VideoPlayerActivity : AppCompatActivity() {
 override fun onCreate(s: Bundle?) { super.onCreate(s); setContentView(R.layout.activity_video)
  val id = resources.getIdentifier(intent.getStringExtra("raw") ?: "", "raw", packageName)
  if (id == 0) return
  if (intent.getBooleanExtra("audio", false)) { android.media.MediaPlayer.create(this, id)?.start() }
  else { val vv = findViewById<VideoView>(R.id.video); vv.setVideoURI(android.net.Uri.parse("android.resource://$packageName/$id")); vv.start() } }
}
