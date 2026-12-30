package com.readerrabbit.rr1g
import android.content.Context
/** PLC persistence: name, birthday, grade pack, rewards, completed activities.
    Mirrors Plc/Personalization.txt, Rewards.txt, readersPlace.txt semantics.
    No PERSONAL.TXT/READERSP.TXT exist on the ISO (verified in inventory). */
class PlcStore(ctx: Context) {
 private val p = ctx.getSharedPreferences("plc", Context.MODE_PRIVATE)
 var name: String get() = p.getString("name","") ?: ""; set(v) = p.edit().putString("name", v).apply()
 var birthday: String get() = p.getString("birthday","") ?: ""; set(v) = p.edit().putString("birthday", v).apply()
 var grade: String get() = p.getString("grade","ONE") ?: "ONE"; set(v) = p.edit().putString("grade", v).apply()
 var rewards: Int get() = p.getInt("rewards",0); set(v) = p.edit().putInt("rewards", v).apply()
 fun completed(id: String): Boolean = p.getBoolean("done_$id", false)
 fun markCompleted(id: String) { p.edit().putBoolean("done_$id", true).apply() }
}
