package com.hcltech.booksapi.member.service;

public class DuplicateMemberEmailException extends RuntimeException {

    public DuplicateMemberEmailException(String email) {
        super("A member with email " + email + " already exists");
    }
}
