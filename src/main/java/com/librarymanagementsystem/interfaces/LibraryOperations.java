package com.librarymanagementsystem.interfaces;

/** Combines the role interfaces. Clients should depend on the narrowest one they need. */
public interface LibraryOperations
        extends BookManagement,
                MemberManagement,
                Circulation,
                FineCalculation,
                Notification,
                
        LoanReporting {} 
