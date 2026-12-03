package com.example.library_manager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class BooksDatabase extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "library.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_BOOKS = "books";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_AUTHOR = "author";
    private static final String COLUMN_YEAR = "year_published";
    private static final String COLUMN_AVAILABLE = "available";

    public BooksDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_BOOKS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_TITLE + " TEXT NOT NULL, "
                + COLUMN_AUTHOR + " TEXT NOT NULL, "
                + COLUMN_YEAR + " INTEGER NOT NULL, "
                + COLUMN_AVAILABLE + " INTEGER NOT NULL CHECK (" + COLUMN_AVAILABLE + " IN (0, 1)))");

        String[][] sampleBooks = {
                {"Pride and Prejudice", "Jane Austen", "1813", "1"},
                {"The Great Gatsby", "F. Scott Fitzgerald", "1925", "1"},
                {"1984", "George Orwell", "1949", "0"},
                {"To Kill a Mockingbird", "Harper Lee", "1960", "1"},
                {"The Hobbit", "J. R. R. Tolkien", "1937", "1"}
        };
        for (String[] book : sampleBooks) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_TITLE, book[0]);
            values.put(COLUMN_AUTHOR, book[1]);
            values.put(COLUMN_YEAR, Integer.parseInt(book[2]));
            values.put(COLUMN_AVAILABLE, Integer.parseInt(book[3]));
            db.insertOrThrow(TABLE_BOOKS, null, values);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKS);
        onCreate(db);
    }

    public long addBook(String title, String author, int yearPublished, boolean available) {
        ContentValues values = bookValues(title, author, yearPublished, available);
        return getWritableDatabase().insertOrThrow(TABLE_BOOKS, null, values);
    }

    public int updateBook(long id, String title, String author, int yearPublished, boolean available) {
        ContentValues values = bookValues(title, author, yearPublished, available);
        return getWritableDatabase().update(TABLE_BOOKS, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    public int deleteBook(long id) {
        return getWritableDatabase().delete(TABLE_BOOKS, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    public List<Book> getBooks(String titleQuery) {
        List<Book> books = new ArrayList<>();
        String selection = null;
        String[] selectionArgs = null;
        if (titleQuery != null && !titleQuery.trim().isEmpty()) {
            selection = COLUMN_TITLE + " LIKE ? COLLATE NOCASE";
            selectionArgs = new String[]{"%" + titleQuery.trim() + "%"};
        }

        try (Cursor cursor = getReadableDatabase().query(TABLE_BOOKS,
                new String[]{COLUMN_ID, COLUMN_TITLE, COLUMN_AUTHOR, COLUMN_YEAR, COLUMN_AVAILABLE},
                selection, selectionArgs, null, null, COLUMN_TITLE + " COLLATE NOCASE ASC")) {
            while (cursor.moveToNext()) {
                books.add(new Book(
                        cursor.getLong(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getInt(3),
                        cursor.getInt(4) == 1
                ));
            }
        }
        return books;
    }

    public int getBookCount() {
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + TABLE_BOOKS, null)) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    private ContentValues bookValues(String title, String author, int yearPublished, boolean available) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, title);
        values.put(COLUMN_AUTHOR, author);
        values.put(COLUMN_YEAR, yearPublished);
        values.put(COLUMN_AVAILABLE, available ? 1 : 0);
        return values;
    }
}
