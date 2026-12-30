package com.hcltech.booksapi.member.service;

public class MemberNotFoundException extends RuntimeException {

    public MemberNotFoundException(Long id) {
        super("Member with id " + id + " was not found");
    }
}
