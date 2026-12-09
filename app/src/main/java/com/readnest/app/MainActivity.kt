package com.readnest.app
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.*
import java.io.ByteArrayOutputStream

class MainActivity:Activity(){
 private lateinit var db:LibraryDb;private lateinit var list:LinearLayout;private lateinit var search:EditText;private lateinit var summary:TextView;private lateinit var shelfFilter:Spinner;private var selectedShelfId:Long?=null
 private val keys=arrayOf("WANT","READING","COMPLETED","PAUSED")
 private val labels by lazy{arrayOf(getString(R.string.status_want),getString(R.string.status_reading),getString(R.string.status_completed),getString(R.string.status_paused))}
 private val year get()=java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 private fun line(s:String,size:Float,color:Int=0xff183b35.toInt())=TextView(this).apply{text=s; textSize=size;setTextColor(color)}
 private fun button(s:String,action:()->Unit)=Button(this).apply{text=s;setOnClickListener{action()}}
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);db=LibraryDb(this);shell();refresh()}
 private fun shell(){
  window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
  val frame=FrameLayout(this).apply{setBackgroundColor(0xfff5f2e9.toInt())}
  val contentWidth=(resources.displayMetrics.widthPixels-dp(32)).coerceAtMost(dp(720))
  val root=LinearLayout(this).apply{orientation=1;setPadding(dp(20),dp(24),dp(20),dp(16))}
  root.addView(line("ReadNest",30f).apply{typeface=android.graphics.Typeface.DEFAULT_BOLD})
  root.addView(line(getString(R.string.tagline),14f,0xff6b7770.toInt()))
  summary=line("",14f);root.addView(summary)
  search=EditText(this).apply{hint=getString(R.string.search_hint);contentDescription=getString(R.string.search_hint);setSingleLine(true);setBackgroundColor(-1)}
  root.addView(search,LinearLayout.LayoutParams(-1,dp(48)).apply{topMargin=dp(8);bottomMargin=dp(4)})
  shelfFilter=Spinner(this).apply{contentDescription=getString(R.string.shelf_filter_accessibility)};root.addView(shelfFilter,LinearLayout.LayoutParams(-1,dp(46)).apply{bottomMargin=dp(6)});refreshShelfFilter()
  search.addTextChangedListener(object:TextWatcher{override fun beforeTextChanged(s:CharSequence?,st:Int,c:Int,a:Int){};override fun onTextChanged(s:CharSequence?,st:Int,b:Int,c:Int){refresh()};override fun afterTextChanged(s:Editable?){}})
  val row=LinearLayout(this).apply{orientation=0}
  row.addView(button(getString(R.string.add_book)){editBook(null)},LinearLayout.LayoutParams(0,dp(46),1f))
  row.addView(button(getString(R.string.shelves)){shelvesDialog()},LinearLayout.LayoutParams(0,dp(46),1f))
  root.addView(row)
  val row2=LinearLayout(this).apply{orientation=0}
  row2.addView(button(getString(R.string.reading_goal)){goalDialog()},LinearLayout.LayoutParams(0,dp(44),1f))
  row2.addView(button(getString(R.string.backup)){backupMenu()},LinearLayout.LayoutParams(0,dp(44),1f))
  root.addView(row2)
  root.addView(line(getString(R.string.library),20f).apply{setPadding(0,dp(14),0,dp(8));typeface=android.graphics.Typeface.DEFAULT_BOLD;if(android.os.Build.VERSION.SDK_INT>=28)isAccessibilityHeading=true})
  list=LinearLayout(this).apply{orientation=1};root.addView(list,LinearLayout.LayoutParams(-1,-2));val scroll=ScrollView(this).apply{isFillViewport=false};scroll.addView(root,FrameLayout.LayoutParams(contentWidth,-2));frame.addView(scroll,FrameLayout.LayoutParams(contentWidth,-1,Gravity.CENTER));setContentView(frame)
 }
 private fun refreshShelfFilter(): Unit {
  if (::shelfFilter.isInitialized) {
   val shelves = db.allShelves()
   if (selectedShelfId != null && shelves.none { it.id == selectedShelfId }) selectedShelfId = null
   val names = listOf(getString(R.string.all_shelves)) + shelves.map { it.name }
   shelfFilter.onItemSelectedListener = null
   shelfFilter.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)
   shelfFilter.setSelection(shelves.indexOfFirst { it.id == selectedShelfId } + 1)
   shelfFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
    override fun onNothingSelected(parent: AdapterView<*>?) {}
    override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
     val next = shelves.getOrNull(position - 1)?.id
     if (next != selectedShelfId) {
      selectedShelfId = next
      refresh()
     }
    }
   }
  }
 }
 private fun refresh(){
  if(!::list.isInitialized)return
  val shelves=db.allShelves();val shelfNames=shelves.associate{it.id to it.name};list.removeAllViews();val books=db.allBooks(search.text?.toString().orEmpty(),selectedShelfId);val done=db.completedCount(year);val target=db.goal(year)
  summary.text=if(target==null)getString(R.string.completed_count,done)else getString(R.string.goal_summary,done,target,ReadingRules.goalPercent(done,target))
  if(books.isEmpty())list.addView(line(if(search.text.isNullOrBlank())getString(R.string.empty_library)else getString(R.string.no_results),15f).apply{setPadding(dp(8),dp(20),0,dp(20))})
  books.forEach{b->
   val card=LinearLayout(this).apply{orientation=1;setPadding(dp(14),dp(12),dp(14),dp(12));setBackgroundColor(-1)}
   card.addView(line(b.title,18f).apply{typeface=android.graphics.Typeface.DEFAULT_BOLD})
   if(b.author.isNotBlank())card.addView(line(b.author,14f,0xff6b7770.toInt()))
   val shelf=db.shelfForBook(b.id)?.let{shelfNames[it]}
   val status=labels[keys.indexOf(b.status).coerceAtLeast(0)]
   val progress=if(b.totalPages>0)" · "+b.currentPage+"/"+b.totalPages+" "+getString(R.string.pages_short)else""
   card.addView(line(status+progress+(shelf?.let{" · "+it}?: ""),13f,0xff356859.toInt()))
   card.isClickable=true;card.isFocusable=true;card.contentDescription=getString(R.string.edit_book)+": "+b.title;card.setOnClickListener{editBook(b)};list.addView(card,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(9)})
  }
 }
 private fun editBook(book:Book?){
  val panel=LinearLayout(this).apply{orientation=1;setPadding(dp(20),dp(8),dp(20),0)}
  fun field(h:String,v:String="",numeric:Boolean=false,multiline:Boolean=false)=EditText(this).apply{hint=h;setText(v);setSingleLine(!multiline);if(multiline){inputType=android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES;gravity=Gravity.TOP or Gravity.START;minLines=3;maxLines=6}else if(numeric)inputType=android.text.InputType.TYPE_CLASS_NUMBER;panel.addView(this)}
  val title=field(getString(R.string.title),book?.title.orEmpty());val author=field(getString(R.string.author),book?.author.orEmpty())
  val total=field(getString(R.string.pages),book?.totalPages?.takeIf{it>0}?.toString().orEmpty(),true)
  val page=field(getString(R.string.current_page),book?.currentPage?.toString()?:"0",true);val note=field(getString(R.string.note_hint),book?.note.orEmpty(),multiline=true)
  val shelves=db.allShelves();val shelfSpinner=Spinner(this);shelfSpinner.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,listOf(getString(R.string.no_shelf))+shelves.map{it.name})
  shelfSpinner.setSelection(shelves.indexOfFirst{it.id==db.shelfForBook(book?.id?:-1)}+1);panel.addView(shelfSpinner)
  val status=Spinner(this);status.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,labels);status.setSelection(keys.indexOf(book?.status?:"WANT").coerceAtLeast(0));panel.addView(status)
  val dialog=AlertDialog.Builder(this).setTitle(book?.title?:getString(R.string.add_book)).setView(panel).setPositiveButton(getString(R.string.save),null).setNegativeButton(getString(R.string.cancel),null).apply{if(book!=null)setNeutralButton(getString(R.string.delete),null)}.create()
  dialog.setOnShowListener{
   dialog.getButton(-1).setOnClickListener{
    val t=title.text.toString().trim();val p=total.text.toString().toIntOrNull()?:0;val cp=page.text.toString().toIntOrNull()?:0
    if(t.isBlank()||!ReadingRules.isValidProgress(p,cp)){Toast.makeText(this,getString(R.string.invalid_book),Toast.LENGTH_SHORT).show();return@setOnClickListener}
    val id=db.saveBook(book?.id,t,author.text.toString(),p,cp,keys[status.selectedItemPosition],note.text.toString())
    db.setBookShelf(id,shelves.getOrNull(shelfSpinner.selectedItemPosition-1)?.id);dialog.dismiss();refresh()
   }
   if(book!=null)dialog.getButton(-3).setOnClickListener{AlertDialog.Builder(this).setMessage(getString(R.string.delete)+"?").setNegativeButton(getString(R.string.cancel),null).setPositiveButton(getString(R.string.delete)){_,_->db.deleteBook(book.id);refresh()}.show();dialog.dismiss()}
  };dialog.show()
 }
 private fun shelvesDialog(){
  val shelves=db.allShelves()
  AlertDialog.Builder(this).setTitle(getString(R.string.shelves)).setItems(shelves.map{it.name}.toTypedArray()){_,i->
   AlertDialog.Builder(this).setMessage(getString(R.string.delete_shelf_question,shelves[i].name)).setNegativeButton(getString(R.string.cancel),null).setPositiveButton(getString(R.string.delete)){_,_->db.deleteShelf(shelves[i].id);refreshShelfFilter();refresh()}.show()
  }.setPositiveButton(getString(R.string.add_shelf)){_,_->addShelf()}.setNegativeButton(getString(R.string.close),null).show()
 }
 private fun addShelf(){val input=EditText(this).apply{hint=getString(R.string.shelf_name);setSingleLine(true)}
  AlertDialog.Builder(this).setTitle(getString(R.string.add_shelf)).setView(input).setNegativeButton(getString(R.string.cancel),null).setPositiveButton(getString(R.string.save)){_,_->try{db.createShelf(input.text.toString());refreshShelfFilter();refresh()}catch(e:Exception){Toast.makeText(this,getString(R.string.shelf_exists),Toast.LENGTH_SHORT).show()}}.show()
 }
 private fun goalDialog(){val input=EditText(this).apply{hint=getString(R.string.books_per_year);inputType=android.text.InputType.TYPE_CLASS_NUMBER;setText(db.goal(year)?.toString().orEmpty())}
  AlertDialog.Builder(this).setTitle(getString(R.string.reading_goal)+" · "+year).setView(input).setNegativeButton(getString(R.string.cancel),null).setPositiveButton(getString(R.string.save)){_,_->val n=input.text.toString().toIntOrNull();if(n==null||n !in 1..10000)Toast.makeText(this,getString(R.string.invalid_goal),Toast.LENGTH_SHORT).show()else{db.setGoal(year,n);refresh()}}.show()
 }
 private fun backupMenu(){AlertDialog.Builder(this).setTitle(getString(R.string.backup)).setItems(arrayOf(getString(R.string.export_backup),getString(R.string.import_backup))){_,i->
  val intent=if(i==0)Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json").putExtra(Intent.EXTRA_TITLE,"ReadNest-backup.json") else Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json")
  startActivityForResult(intent,if(i==0)41 else 42)
 }.setNegativeButton(getString(R.string.cancel),null).show()
 }
 @Deprecated("Document picker compatibility")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data);if(resultCode!=RESULT_OK)return;val uri:Uri=data?.data?:return
  try{
   if(requestCode==41){val output=requireNotNull(contentResolver.openOutputStream(uri)){"Cannot create backup file"};output.bufferedWriter(Charsets.UTF_8).use{it.write(db.exportJson())};Toast.makeText(this,getString(R.string.backup_exported),Toast.LENGTH_LONG).show()}
   else if(requestCode==42){val json=contentResolver.openInputStream(uri)?.use{input->
     val output=ByteArrayOutputStream();val buffer=ByteArray(8192);var totalBytes=0;var count:Int
     while(input.read(buffer).also{count=it}!=-1){totalBytes+=count;require(totalBytes<=10_000_000){"Backup file too large"};output.write(buffer,0,count)}
     String(output.toByteArray(),Charsets.UTF_8)
    }?:error("Cannot read backup")
    AlertDialog.Builder(this).setMessage(getString(R.string.import_replace_warning)).setNegativeButton(getString(R.string.cancel),null).setPositiveButton(getString(R.string.import_backup)){_,_->try{db.restoreJson(json);refresh();Toast.makeText(this,getString(R.string.backup_imported),Toast.LENGTH_LONG).show()}catch(e:Exception){Toast.makeText(this,e.message?:getString(R.string.backup_invalid),Toast.LENGTH_LONG).show()}}.show()
   }
  }catch(e:Exception){Toast.makeText(this,e.message?:getString(R.string.backup_invalid),Toast.LENGTH_LONG).show()}
 }
 override fun onDestroy(){db.close();super.onDestroy()}
}