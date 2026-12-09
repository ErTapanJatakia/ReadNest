package com.readnest.app
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class LibraryDb(context: Context) : SQLiteOpenHelper(context, "readnest.db", null, 1) {
 override fun onCreate(db: SQLiteDatabase) {
  db.execSQL("CREATE TABLE books (id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,author TEXT NOT NULL DEFAULT '',total_pages INTEGER NOT NULL DEFAULT 0,current_page INTEGER NOT NULL DEFAULT 0,status TEXT NOT NULL DEFAULT 'WANT',note TEXT NOT NULL DEFAULT '',created_at INTEGER NOT NULL)")
  db.execSQL("CREATE INDEX idx_books_title ON books(title COLLATE NOCASE)")
 }
 override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) { /* Additive migrations only. */ }
 fun allBooks(query: String = ""): List<Book> {
  val result = mutableListOf<Book>()
  val selection = if (query.isBlank()) null else "title LIKE ? OR author LIKE ?"
  val args = if (query.isBlank()) null else arrayOf("%$query%", "%$query%")
  readableDatabase.query("books", null, selection, args, null, null, "title COLLATE NOCASE ASC").use { c ->
   while (c.moveToNext()) result += Book(c.getLong(0),c.getString(1),c.getString(2),c.getInt(3),c.getInt(4),c.getString(5),c.getString(6))
  }
  return result
 }
 fun saveBook(id: Long?, title: String, author: String, total: Int, current: Int, status: String, note: String): Long {
  val v = ContentValues().apply {
   put("title",title.trim()); put("author",author.trim()); put("total_pages",total)
   put("current_page",current); put("status",if(total>0 && current>=total) "COMPLETED" else status); put("note",note)
  }
  if (id == null) { v.put("created_at",System.currentTimeMillis()); return writableDatabase.insertOrThrow("books",null,v) }
  writableDatabase.update("books",v,"id=?",arrayOf(id.toString())); return id
 }
 fun deleteBook(id: Long) { writableDatabase.delete("books","id=?",arrayOf(id.toString())) }
 fun completedCount(): Int = readableDatabase.rawQuery("SELECT COUNT(*) FROM books WHERE status='COMPLETED'",null).use { if(it.moveToFirst()) it.getInt(0) else 0 }
}
