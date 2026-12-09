package com.readnest.app

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LibraryDbInstrumentedTest {
 private val context:Context get()=ApplicationProvider.getApplicationContext()
 private lateinit var db:LibraryDb

 @Before fun setUp(){context.deleteDatabase("readnest.db");db=LibraryDb(context)}
 @After fun tearDown(){db.close();context.deleteDatabase("readnest.db")}

 private fun createLegacyDatabase(version:Int) {
  val file=context.getDatabasePath("readnest.db")
  file.parentFile?.mkdirs()
  val legacy=SQLiteDatabase.openOrCreateDatabase(file,null)
  legacy.execSQL("CREATE TABLE books (id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,author TEXT NOT NULL DEFAULT '',total_pages INTEGER NOT NULL DEFAULT 0,current_page INTEGER NOT NULL DEFAULT 0,status TEXT NOT NULL DEFAULT 'WANT',note TEXT NOT NULL DEFAULT '',created_at INTEGER NOT NULL)")
  legacy.execSQL("CREATE INDEX idx_books_title ON books(title COLLATE NOCASE)")
  val values=ContentValues().apply{put("id",41L);put("title","Legacy title");put("author","Legacy author");put("total_pages",250);put("current_page",100);put("status","COMPLETED");put("note","Keep this note");put("created_at",1700000000000L)}
  legacy.insertOrThrow("books",null,values)
  if(version>=2){
   legacy.execSQL("CREATE TABLE shelves (id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL COLLATE NOCASE UNIQUE,created_at INTEGER NOT NULL)")
   legacy.execSQL("CREATE TABLE book_shelves (book_id INTEGER NOT NULL REFERENCES books(id) ON DELETE CASCADE,shelf_id INTEGER NOT NULL REFERENCES shelves(id) ON DELETE CASCADE,PRIMARY KEY(book_id,shelf_id))")
   legacy.execSQL("CREATE TABLE reading_goals (year INTEGER PRIMARY KEY,target INTEGER NOT NULL CHECK(target>0),updated_at INTEGER NOT NULL)")
   legacy.execSQL("INSERT INTO shelves(id,name,created_at) VALUES(7,'Archive',1700000000000)")
   legacy.execSQL("INSERT INTO book_shelves(book_id,shelf_id) VALUES(41,7)")
   legacy.execSQL("INSERT INTO reading_goals(year,target,updated_at) VALUES(2026,24,1700000000000)")
  }
  legacy.version=version
  legacy.close()
 }

 @Test fun upgradesPopulatedV1DatabaseWithoutLosingBooks(){
  createLegacyDatabase(1)
  val upgraded=db.writableDatabase
  assertEquals(3,upgraded.version)
  upgraded.rawQuery("SELECT title,author,note,completed_at FROM books WHERE id=41",null).use{c->
   assertTrue(c.moveToFirst());assertEquals("Legacy title",c.getString(0));assertEquals("Legacy author",c.getString(1));assertEquals("Keep this note",c.getString(2));assertTrue(c.isNull(3))
  }
  assertEquals(0,db.allShelves().size)
  assertEquals(0,db.completedCount(2026))
 }

 @Test fun upgradesPopulatedV2DatabaseAndPreservesRelationsAndGoals(){
  createLegacyDatabase(2)
  val upgraded=db.writableDatabase
  assertEquals(3,upgraded.version)
  assertEquals("Archive",db.allShelves().single().name)
  assertEquals(24,db.goal(2026))
  assertEquals(7L,db.shelfForBook(41))
  assertEquals(0,db.completedCount(2026))
  upgraded.rawQuery("SELECT completed_at FROM books WHERE id=41",null).use{c->assertTrue(c.moveToFirst());assertTrue(c.isNull(0))}
 }

 @Test fun completionTimestampIsStableAndAnnualCountTracksStatus(){
  val id=db.saveBook(null,"Finished","Author",100,100,"READING","")
  val currentYear=java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
  assertEquals(1,db.completedCount(currentYear))
  val before=db.writableDatabase.rawQuery("SELECT completed_at FROM books WHERE id=?",arrayOf(id.toString())).use{c->c.moveToFirst();c.getLong(0)}
  db.saveBook(id,"Finished","Author",100,100,"COMPLETED","edited")
  val after=db.writableDatabase.rawQuery("SELECT completed_at FROM books WHERE id=?",arrayOf(id.toString())).use{c->c.moveToFirst();c.getLong(0)}
  assertEquals(before,after)
  db.saveBook(id,"Finished","Author",100,50,"READING","")
  assertEquals(0,db.completedCount(currentYear))
 }

 @Test fun backupRoundTripPreservesCompletionTimestampAndRelationships(){
  val id=db.saveBook(null,"Backup book","Writer",80,80,"READING","A note")
  val shelf=db.createShelf("Favourites");db.setBookShelf(id,shelf);db.setGoal(2026,20)
  val backup=db.exportJson()
  db.saveBook(null,"Temporary","",0,0,"WANT","")
  db.restoreJson(backup)
  assertEquals(1,db.allBooks().size);assertEquals(shelf,db.shelfForBook(id));assertEquals(20,db.goal(2026))
  assertEquals(1,db.completedCount(java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)))
 }

 @Test fun invalidBackupDoesNotReplaceExistingLibrary(){
  db.saveBook(null,"Keep me","",0,0,"WANT","")
  val invalid="""{"format":"ReadNestBackup","schemaVersion":1,"books":[{"id":1,"title":"Bad","status":"WANT","createdAt":1}],"shelves":[],"bookShelves":[{"bookId":1,"shelfId":999}],"goals":[]}"""
  try{db.restoreJson(invalid);fail("Invalid shelf reference must be rejected")}catch(_:IllegalArgumentException){}
  assertEquals("Keep me",db.allBooks().single().title)
 }

 @Test fun malformedBackupDoesNotReplaceExistingLibrary(){
  db.saveBook(null,"Keep me","",0,0,"WANT","")
  try{db.restoreJson("{not-json");fail("Malformed JSON must be rejected")}catch(_:Exception){}
  assertEquals("Keep me",db.allBooks().single().title)
 }
 @Test fun invalidCompletionTimestampDoesNotReplaceExistingLibrary(){
  db.saveBook(null,"Keep me","",0,0,"WANT","")
  val invalid="""{"format":"ReadNestBackup","schemaVersion":1,"books":[{"id":1,"title":"Bad timestamp","totalPages":0,"currentPage":0,"status":"WANT","createdAt":1,"completedAt":123}],"shelves":[],"bookShelves":[],"goals":[]}"""
  try{db.restoreJson(invalid);fail("A completion timestamp on a non-completed book must be rejected")}catch(_:IllegalArgumentException){}
  assertEquals("Keep me",db.allBooks().single().title)
 }

 @Test fun duplicateShelfRelationshipsDoNotReplaceExistingLibrary(){
  db.saveBook(null,"Keep me","",0,0,"WANT","")
  val invalid="""{"format":"ReadNestBackup","schemaVersion":1,"books":[{"id":1,"title":"Book","totalPages":0,"currentPage":0,"status":"WANT","createdAt":1}],"shelves":[{"id":2,"name":"Shelf"}],"bookShelves":[{"bookId":1,"shelfId":2},{"bookId":1,"shelfId":2}],"goals":[]}"""
  try{db.restoreJson(invalid);fail("Duplicate shelf relationships must be rejected")}catch(_:IllegalArgumentException){}
  assertEquals("Keep me",db.allBooks().single().title)
 }

 @Test fun failedRestoreTransactionRollsBackExistingLibrary(){
  db.saveBook(null,"Keep me","",0,0,"WANT","")
  db.writableDatabase.execSQL("CREATE TRIGGER fail_readnest_restore BEFORE INSERT ON books WHEN NEW.title='Force failure' BEGIN SELECT RAISE(ABORT,'forced restore failure'); END")
  val backup="""{"format":"ReadNestBackup","schemaVersion":1,"books":[{"id":1,"title":"Force failure","totalPages":0,"currentPage":0,"status":"WANT","createdAt":1}],"shelves":[],"bookShelves":[],"goals":[]}"""
  try{db.restoreJson(backup);fail("The forced database failure must abort restore")}catch(_:Exception){}
  assertEquals("Keep me",db.allBooks().single().title)
 }

}