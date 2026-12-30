package com.readerrabbit.rr1g
import com.readerrabbit.game.R
import android.content.Intent; import android.os.Bundle; import android.widget.*
import androidx.appcompat.app.AppCompatActivity
class SignInActivity : AppCompatActivity() {
 override fun onCreate(s: Bundle?) { super.onCreate(s); setContentView(R.layout.activity_signin)
  val store = PlcStore(this)
  val grades = arrayOf("PRE","KINDER","ONE","TWO"); val sp = findViewById<Spinner>(R.id.grade)
  sp.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, grades)
  sp.setSelection(grades.indexOf(store.grade).coerceAtLeast(0))
  findViewById<Button>(R.id.save).setOnClickListener {
   store.name = findViewById<EditText>(R.id.name).text.toString()
   store.birthday = findViewById<EditText>(R.id.birthday).text.toString()
   store.grade = grades[sp.selectedItemPosition]
   startActivity(Intent(this, HubActivity::class.java)) } }
}
