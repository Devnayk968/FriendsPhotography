package com.friendsphotography

import android.app.*
import android.os.Bundle
import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("entries", Context.MODE_PRIVATE) }
    private lateinit var list: LinearLayout

    override fun onCreate(b: Bundle?) { super.onCreate(b); home() }

    private fun home() {
        val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(28,28,28,28) }
        val title = TextView(this).apply { text="📸 Friends Photography"; textSize=26f; setTextColor(Color.BLACK); gravity=Gravity.CENTER; setPadding(0,15,0,30) }
        root.addView(title)
        button("➕ New Entry") { entryForm() }.also { root.addView(it) }
        button("📋 All Entries") { allEntries() }.also { root.addView(it) }
        button("ℹ️ About") { AlertDialog.Builder(this).setTitle("Friends Photography").setMessage("Photography • Videography • Wedding • Events").setPositiveButton("OK",null).show() }.also { root.addView(it) }
        setContentView(root)
    }

    private fun button(t:String, action:()->Unit)=Button(this).apply { text=t; textSize=17f; setOnClickListener{action()}; layoutParams=LinearLayout.LayoutParams(-1,60).apply{setMargins(0,8,0,8)} }

    private fun entryForm() {
        val scroll=ScrollView(this); val box=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(25,20,25,20)}
        box.addView(TextView(this).apply{text="New Photography Entry";textSize=24f})
        val fields=listOf("Customer Name","Mobile Number","Date","Venue / Location","Function Type","Photography Work","Videography Work","Total Amount","Advance Received","Remaining Amount","Notes")
        val es=fields.associateWith { EditText(this).apply{hint=it; setPadding(10,18,10,18)} }
        es.values.forEach{box.addView(it)}
        es["Function Type"]!!.hint="Wedding / Pre-Wedding / Birthday / Event"
        box.addView(button("💾 Save Entry") {
            val a=JSONArray(prefs.getString("data","[]"))
            val o=JSONObject(); fields.forEach{f->o.put(f,es[f]!!.text.toString())}; a.put(o)
            prefs.edit().putString("data",a.toString()).apply()
            Toast.makeText(this,"Entry saved",Toast.LENGTH_SHORT).show(); home()
        })
        box.addView(button("← Back"){home()}); scroll.addView(box); setContentView(scroll)
    }

    private fun allEntries() {
        val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(20,20,20,20)}
        root.addView(TextView(this).apply{text="All Entries";textSize=24f})
        list=root; val a=JSONArray(prefs.getString("data","[]"))
        if(a.length()==0) root.addView(TextView(this).apply{text="No entries yet.";textSize=18f;padding=20})
        for(i in 0 until a.length()) {
            val o=a.getJSONObject(i)
            root.addView(button("${i+1}. ${o.optString("Customer Name")} • ${o.optString("Date")}") {
                AlertDialog.Builder(this).setTitle(o.optString("Customer Name"))
                    .setMessage(o.toString(2)).setPositiveButton("OK",null)
                    .setNegativeButton("Delete"){_,_-> deleteEntry(i)}.show()
            })
        }
        root.addView(button("← Back"){home()}); setContentView(root)
    }
    private fun deleteEntry(i:Int){ val a=JSONArray(prefs.getString("data","[]")); val n=JSONArray(); for(x in 0 until a.length())if(x!=i)n.put(a.get(x));prefs.edit().putString("data",n.toString()).apply();allEntries() }
}
