package ru.khvastunova.bookdepository.database;

import android.database.Cursor;
import android.database.CursorWrapper;

import java.util.Date;
import java.util.UUID;

import ru.khvastunova.bookdepository.Book;
import ru.khvastunova.bookdepository.database.BookDbSchema.BookTable;

public class BookCursorWrapper extends CursorWrapper {
    public BookCursorWrapper(Cursor cursor) {
        super(cursor);
    }
    public Book getBook() {
        String uuidString = getString(getColumnIndex(BookTable.Cols.UUID));
        String title = getString(getColumnIndex(BookTable.Cols.TITLE));
        long date = getLong(getColumnIndex(BookTable.Cols.DATE));
        long time = getLong(getColumnIndex(BookTable.Cols.TIME));
        int isReaded = getInt(getColumnIndex(BookTable.Cols.READED));

        Book book = new Book(UUID.fromString(uuidString));
        book.setTitle(title);
        book.setDate(new Date(date));
        book.setTime(new Date(time));
        book.setReaded(isReaded != 0);
        return book;
    }
}