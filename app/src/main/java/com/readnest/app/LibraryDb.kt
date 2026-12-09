package com.readnest.app
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray
import org.json.JSONObject

data class Shelf(val id: Long, val name: String)
class LibraryDb(context: Context) : SQLiteOpenHelper(context, "readnest.db", null, 3) {
 override fun onConfigure(db: SQLiteDatabase) { db.setForeignKeyConstraintsEnabled(true) }
 override fun onCreate(db: SQLiteDatabase) {
  db.execSQL("CREATE TABLE books (id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,author TEXT NOT NULL DEFAULT '',total_pages INTEGER NOT NULL DEFAULT 0,current_page INTEGER NOT NULL DEFAULT 0,status TEXT NOT NULL DEFAULT 'WANT',note TEXT NOT NULL DEFAULT '',created_at INTEGER NOT NULL,completed_at INTEGER)")
  db.execSQL("CREATE INDEX idx_books_title ON books(title COLLATE NOCASE)")
  db.execSQL("CREATE INDEX idx_books_completed_at ON books(completed_at)")
  createV2(db)
 }
 private fun createV2(db: SQLiteDatabase) {
  db.execSQL("CREATE TABLE IF NOT EXISTS shelves (id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL COLLATE NOCASE UNIQUE,created_at INTEGER NOT NULL)")
  db.execSQL("CREATE TABLE IF NOT EXISTS book_shelves (book_id INTEGER NOT NULL REFERENCES books(id) ON DELETE CASCADE,shelf_id INTEGER NOT NULL REFERENCES shelves(id) ON DELETE CASCADE,PRIMARY KEY(book_id,shelf_id))")
  db.execSQL("CREATE TABLE IF NOT EXISTS reading_goals (year INTEGER PRIMARY KEY,target INTEGER NOT NULL CHECK(target>0),updated_at INTEGER NOT NULL)")
 }
 override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
  if(oldVersion<2) createV2(db)
  if(oldVersion<3) {
   db.execSQL("ALTER TABLE books ADD COLUMN completed_at INTEGER")
   db.execSQL("CREATE INDEX IF NOT EXISTS idx_books_completed_at ON books(completed_at)")
  }
 }
 fun allBooks(query:String="",shelfId:Long?=null):List<Book> {
  val out=mutableListOf<Book>(); val clauses=mutableListOf<String>();val args=mutableListOf<String>()
  if(query.isNotBlank()){clauses+="(title LIKE ? OR author LIKE ? OR note LIKE ?)";repeat(3){args+="%"+query+"%"}}
  if(shelfId!=null){clauses+="EXISTS (SELECT 1 FROM book_shelves bs WHERE bs.book_id=books.id AND bs.shelf_id=?)";args+=shelfId.toString()}
  val selection=clauses.takeIf{it.isNotEmpty()}?.joinToString(" AND ")
  readableDatabase.query("books",null,selection,args.takeIf{it.isNotEmpty()}?.toTypedArray(),null,null,"title COLLATE NOCASE").use { c ->
   while(c.moveToNext()) out+=Book(c.getLong(0),c.getString(1),c.getString(2),c.getInt(3),c.getInt(4),c.getString(5),c.getString(6))
  }; return out
 }
 fun saveBook(id:Long?,title:String,author:String,total:Int,current:Int,status:String,note:String):Long {
  val d=writableDatabase
  val now=System.currentTimeMillis()
  val effective=ReadingRules.effectiveStatus(total,current,status)
  val priorCompletedAt=if(id==null)null else d.rawQuery("SELECT completed_at FROM books WHERE id=?",arrayOf(id.toString())).use{c->if(c.moveToFirst()&&!c.isNull(0))c.getLong(0) else null}
  val v=ContentValues().apply {
   put("title",title.trim());put("author",author.trim());put("total_pages",total);put("current_page",current)
   put("status",effective);put("note",note.trim())
   if(effective=="COMPLETED")put("completed_at",priorCompletedAt?:now) else putNull("completed_at")
  }
  if(id==null){v.put("created_at",now);return d.insertOrThrow("books",null,v)}
  d.update("books",v,"id=?",arrayOf(id.toString()));return id
 }
 fun deleteBook(id:Long){writableDatabase.delete("books","id=?",arrayOf(id.toString()))}
 fun completedCount(year:Int):Int {
  val bounds=ReadingRules.yearBounds(year)
  return readableDatabase.rawQuery("SELECT COUNT(*) FROM books WHERE status='COMPLETED' AND completed_at>=? AND completed_at<?",arrayOf(bounds[0].toString(),bounds[1].toString())).use{if(it.moveToFirst())it.getInt(0) else 0}
}
 fun allShelves():List<Shelf>{val out=mutableListOf<Shelf>();readableDatabase.query("shelves",null,null,null,null,null,"name COLLATE NOCASE").use{c->while(c.moveToNext())out+=Shelf(c.getLong(0),c.getString(1))};return out}
 fun createShelf(name:String):Long { require(name.isNotBlank());val v=ContentValues().apply{put("name",name.trim());put("created_at",System.currentTimeMillis())};return writableDatabase.insertOrThrow("shelves",null,v) }
 fun deleteShelf(id:Long){writableDatabase.delete("shelves","id=?",arrayOf(id.toString()))}
 fun shelfForBook(id:Long):Long?=readableDatabase.rawQuery("SELECT shelf_id FROM book_shelves WHERE book_id=? LIMIT 1",arrayOf(id.toString())).use{if(it.moveToFirst())it.getLong(0) else null}
 fun setBookShelf(bookId:Long,shelfId:Long?){val d=writableDatabase;d.beginTransaction();try{d.delete("book_shelves","book_id=?",arrayOf(bookId.toString()));if(shelfId!=null){val v=ContentValues().apply{put("book_id",bookId);put("shelf_id",shelfId)};d.insertOrThrow("book_shelves",null,v)};d.setTransactionSuccessful()}finally{d.endTransaction()}}
 fun goal(year:Int):Int?=readableDatabase.rawQuery("SELECT target FROM reading_goals WHERE year=?",arrayOf(year.toString())).use{if(it.moveToFirst())it.getInt(0) else null}
 fun setGoal(year:Int,target:Int){require(target>0);val v=ContentValues().apply{put("year",year);put("target",target);put("updated_at",System.currentTimeMillis())};writableDatabase.insertWithOnConflict("reading_goals",null,v,SQLiteDatabase.CONFLICT_REPLACE)}
 fun exportJson():String {
  val root=JSONObject().put("format","ReadNestBackup").put("schemaVersion",1).put("exportedAt",System.currentTimeMillis())
  val books=JSONArray();readableDatabase.query("books",null,null,null,null,null,"id").use{c->while(c.moveToNext())books.put(JSONObject().put("id",c.getLong(0)).put("title",c.getString(1)).put("author",c.getString(2)).put("totalPages",c.getInt(3)).put("currentPage",c.getInt(4)).put("status",c.getString(5)).put("note",c.getString(6)).put("createdAt",c.getLong(7)).put("completedAt",if(c.isNull(8))JSONObject.NULL else c.getLong(8)))}
  val shelves=JSONArray();allShelves().forEach{shelves.put(JSONObject().put("id",it.id).put("name",it.name))}
  val links=JSONArray();readableDatabase.query("book_shelves",null,null,null,null,null,null).use{c->while(c.moveToNext())links.put(JSONObject().put("bookId",c.getLong(0)).put("shelfId",c.getLong(1)))}
  val goals=JSONArray();readableDatabase.query("reading_goals",null,null,null,null,null,null).use{c->while(c.moveToNext())goals.put(JSONObject().put("year",c.getInt(0)).put("target",c.getInt(1)))}
  return root.put("books",books).put("shelves",shelves).put("bookShelves",links).put("goals",goals).toString(2)
 }
 fun restoreJson(json:String) {
  val root=JSONObject(json);require(root.optString("format")=="ReadNestBackup"&&root.optInt("schemaVersion")==1){"Unsupported backup format or version."}
  val books=root.getJSONArray("books");val shelves=root.optJSONArray("shelves")?:JSONArray();val links=root.optJSONArray("bookShelves")?:JSONArray();val goals=root.optJSONArray("goals")?:JSONArray()
  require(json.toByteArray(Charsets.UTF_8).size<=10_000_000){"Backup file too large."};require(books.length()<=10000&&shelves.length()<=1000&&links.length()<=20000&&goals.length()<=101){"Backup exceeds supported limits."}
  val bookIds=mutableSetOf<Long>();val shelfIds=mutableSetOf<Long>();val shelfNames=mutableSetOf<String>();val linkKeys=mutableSetOf<String>();val goalYears=mutableSetOf<Int>();val statuses=setOf("WANT","READING","COMPLETED","PAUSED")
  for(i in 0 until books.length()){val b=books.getJSONObject(i);val id=b.getLong("id");val title=b.getString("title");val total=b.optInt("totalPages");val page=b.optInt("currentPage");require(id>0&&bookIds.add(id)&&title.isNotBlank()){"Invalid or duplicate book."};require(ReadingRules.isValidProgress(total,page)&&total<=1_000_000&&statuses.contains(b.optString("status","WANT"))){"Invalid book progress or status."};require(b.optString("author","").length<=300&&b.optString("note","").length<=20000){"Book metadata is too long."};require(b.optLong("createdAt",1L)>0L){"Invalid book creation date."}
   if(b.has("completedAt")&&!b.isNull("completedAt"))require(b.optString("status","WANT")=="COMPLETED"&&b.getLong("completedAt")>0L){"Invalid completion timestamp."}}
  for(i in 0 until shelves.length()){val s=shelves.getJSONObject(i);val id=s.getLong("id");val name=s.getString("name").trim();require(id>0&&shelfIds.add(id)&&name.isNotBlank()&&name.length<=80&&shelfNames.add(name.lowercase(java.util.Locale.ROOT))){"Invalid or duplicate shelf."}}
  for(i in 0 until links.length()){val l=links.getJSONObject(i);val bookId=l.getLong("bookId");val shelfId=l.getLong("shelfId");require(bookIds.contains(bookId)&&shelfIds.contains(shelfId)&&linkKeys.add("$bookId:$shelfId")){"Invalid or duplicate shelf relationship."}}
  for(i in 0 until goals.length()){val g=goals.getJSONObject(i);val goalYear=g.getInt("year");require(goalYear in 2000..2100&&g.getInt("target") in 1..10000&&goalYears.add(goalYear)){"Invalid or duplicate goal."}}
  val d=writableDatabase;d.beginTransaction()
  try{
   d.delete("book_shelves",null,null);d.delete("reading_goals",null,null);d.delete("shelves",null,null);d.delete("books",null,null)
   for(i in 0 until books.length()){val b=books.getJSONObject(i);val v=ContentValues().apply{put("id",b.getLong("id"));put("title",b.getString("title"));put("author",b.optString("author",""));put("total_pages",b.optInt("totalPages"));put("current_page",b.optInt("currentPage"));put("status",b.optString("status","WANT"));put("note",b.optString("note",""));put("created_at",b.optLong("createdAt",System.currentTimeMillis()));if(b.has("completedAt")&&!b.isNull("completedAt"))put("completed_at",b.getLong("completedAt"))};d.insertOrThrow("books",null,v)}
   for(i in 0 until shelves.length()){val s=shelves.getJSONObject(i);val v=ContentValues().apply{put("id",s.getLong("id"));put("name",s.getString("name").trim());put("created_at",System.currentTimeMillis())};d.insertOrThrow("shelves",null,v)}
   for(i in 0 until links.length()){val l=links.getJSONObject(i);val v=ContentValues().apply{put("book_id",l.getLong("bookId"));put("shelf_id",l.getLong("shelfId"))};d.insertOrThrow("book_shelves",null,v)}
   for(i in 0 until goals.length()){val g=goals.getJSONObject(i);val v=ContentValues().apply{put("year",g.getInt("year"));put("target",g.getInt("target"));put("updated_at",System.currentTimeMillis())};d.insertOrThrow("reading_goals",null,v)}
   d.setTransactionSuccessful()
  }finally{d.endTransaction()}
 }
}