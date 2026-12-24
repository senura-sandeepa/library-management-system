package com.librarymanagementsystem.interfaces;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Member;

public interface Notification {
    void sendNotification(Member member, Book book);
}
