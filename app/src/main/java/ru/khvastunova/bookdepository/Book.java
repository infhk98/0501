package ru.khvastunova.bookdepository;

import java.sql.Time;
import java.util.Date;
import java.util.UUID;

public class Book {
    private UUID mId;
    private String mTitle;
    private Date mDate;
    private Date mTime;
    private boolean mReaded;
    public Book() {
        this(UUID.randomUUID());
    }
    public Book(UUID id) {
        mId = id;
        mDate = new Date();
        mTime = new Date();
        mTitle = "";
    }

    public String getPhotoFilename() {
        return "IMG_" + getId().toString() + ".jpg";
    }

    public UUID getId() {
        return mId;
    }
    public String getTitle() {
        return mTitle;
    }
    public void setTitle(String title) {
        mTitle = title;
    }
    public Date getDate() {
        return mDate;
    }
    public void setDate(Date date) {
        mDate = date;
    }
    public Date getTime() {
        return mTime;
    }
    public void setTime(Date time) {
        mTime = time;
    }
    public boolean isReaded() {
        return mReaded;
    }
    public void setReaded(boolean readed) {
        mReaded = readed;
    }
}
