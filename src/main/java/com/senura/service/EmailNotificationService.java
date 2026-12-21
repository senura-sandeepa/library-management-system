package com.senura.service;

import com.senura.model.Member;
import com.senura.model.Book;

public class EmailNotificationService {

    public void sendBorrowNotification(Member member, Book book) {
        System.out.println(
                "Email sent to " + member.getEmail()
                        + ": You borrowed " + book.getTitle()
        );
    }

    public void sendReturnNotification(Member member, Book book) {
        System.out.println(
                "Email sent to " + member.getEmail()
                        + ": You returned " + book.getTitle()
        );
    }
}