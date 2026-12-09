package com.readnest.app
import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*

class MainActivity : Activity() {
 private lateinit var db: LibraryDb
 private lateinit var list: LinearLayout
 private lateinit var search: EditText
 private lateinit var summary: TextView
 private val keys = arrayOf("WANT","READING","COMPLETED","PAUSED")
 private val labels by lazy { arrayOf(getString(R.string.status_want),getString(R.string.status_reading),getString(R.string.status_completed),getString(R.string.status_paused)) }
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 private fun label(s:String)=labels[keys.indexOf(s).coerceAtLeast(0)]
 private fun line(value:String,size:Float,color:Int=0xff183b35.toInt())=TextView(this).apply { text=value;textSize=size;setTextColor(color) }

 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); db=LibraryDb(this); shell(); refresh() }
 private fun shell() {
  val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL;setPadding(dp(20),dp(24),dp(20),dp(16));setBackgroundColor(0xfff5f2e9.toInt()) }
  root.addView(line("ReadNest",30f).apply { typeface=android.graphics.Typeface.DEFAULT_BOLD })
  root.addView(line(getString(R.string.tagline),14f,0xff6b7770.toInt()).apply { setPadding(0,0,0,dp(14)) })
  summary=line("",14f);root.addView(summary)
  search=EditText(this).apply { hint=getString(R.string.search_hint);setSingleLine(true);setPadding(dp(12),dp(8),dp(12),dp(8));setBackgroundColor(-1) }
  root.addView(search,LinearLayout.LayoutParams(-1,dp(50)).apply { topMargin=dp(12);bottomMargin=dp(12) })
  search.addTextChangedListener(object:TextWatcher {
   override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){}
   override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){refresh()}
   override fun afterTextChanged(s:Editable?){}
  })
  root.addView(Button(this).apply { text=getString(R.string.add_book);setOnClickListener { editBook(null) } },LinearLayout.LayoutParams(-1,dp(48)))
  root.addView(line(getString(R.string.library),20f).apply { typeface=android.graphics.Typeface.DEFAULT_BOLD;setPadding(0,dp(18),0,dp(8)) })
  val scroll=ScrollView(this);list=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL };scroll.addView(list)
  root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f));setContentView(root)
 }
 private fun refresh() {
  if(!::list.isInitialized)return
  list.removeAllViews()
  val books=db.allBooks(search.text?.toString().orEmpty())
  summary.text=getString(R.string.completed_count,db.completedCount())
  if(books.isEmpty()) list.addView(line(if(search.text.isNullOrBlank())getString(R.string.empty_library) else getString(R.string.no_results),15f,0xff68756e.toInt()).apply { setPadding(dp(8),dp(20),dp(8),dp(20)) })
  books.forEach { b ->
   val card=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL;setPadding(dp(14),dp(12),dp(14),dp(12));setBackgroundColor(-1) }
   card.addView(line(b.title,18f).apply { typeface=android.graphics.Typeface.DEFAULT_BOLD })
   if(b.author.isNotBlank())card.addView(line(b.author,14f,0xff6b7770.toInt()))
   val progress=if(b.totalPages>0) " · " + b.currentPage + "/" + b.totalPages + " pages" else ""
   card.addView(line(label(b.status)+progress,13f,0xff356859.toInt()).apply { setPadding(0,dp(6),0,0) })
   card.setOnClickListener { editBook(b) }
   list.addView(card,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(10) })
  }
 }
 private fun editBook(book:Book?) {
  val panel=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL;setPadding(dp(20),dp(8),dp(20),0) }
  fun field(h:String,v:String="",numeric:Boolean=false)=EditText(this).apply { hint=h;setText(v);setSingleLine(true);if(numeric)inputType=android.text.InputType.TYPE_CLASS_NUMBER;panel.addView(this) }
  val title=field(getString(R.string.title),book?.title.orEmpty())
  val author=field(getString(R.string.author),book?.author.orEmpty())
  val total=field(getString(R.string.pages),book?.totalPages?.takeIf{it>0}?.toString().orEmpty(),true)
  val current=field(getString(R.string.current_page),book?.currentPage?.toString()?: "0",true)
  val note=field(getString(R.string.note_hint),book?.note.orEmpty())
  val spinner=Spinner(this);spinner.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,labels);spinner.setSelection(keys.indexOf(book?.status?:"WANT").coerceAtLeast(0));panel.addView(spinner)
  val dialog=AlertDialog.Builder(this).setTitle(book?.title?:getString(R.string.add_book)).setView(panel)
   .setPositiveButton(getString(R.string.save),null).setNegativeButton(getString(R.string.cancel),null)
   .apply { if(book!=null)setNeutralButton(getString(R.string.delete),null) }.create()
  dialog.setOnShowListener {
   dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
    val t=title.text.toString().trim();val p=total.text.toString().toIntOrNull()?:0;val cp=current.text.toString().toIntOrNull()?:0
    if(t.isBlank()||p<0||cp<0||(p>0&&cp>p)){Toast.makeText(this,getString(R.string.invalid_book),Toast.LENGTH_SHORT).show();return@setOnClickListener}
    db.saveBook(book?.id,t,author.text.toString(),p,cp,keys[spinner.selectedItemPosition],note.text.toString())
    dialog.dismiss();refresh();Toast.makeText(this,getString(R.string.book_saved),Toast.LENGTH_SHORT).show()
   }
   if(book!=null)dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener {
    AlertDialog.Builder(this).setMessage(getString(R.string.delete)+"?").setNegativeButton(getString(R.string.cancel),null)
     .setPositiveButton(getString(R.string.delete)){_,_->db.deleteBook(book.id);refresh()}.show();dialog.dismiss()
   }
  }
  dialog.show()
 }
 override fun onDestroy(){db.close();super.onDestroy()}
}
