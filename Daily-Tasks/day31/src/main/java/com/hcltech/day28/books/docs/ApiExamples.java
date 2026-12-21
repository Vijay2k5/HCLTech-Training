package com.hcltech.day28.books.docs;

public final class ApiExamples {
    public static final String BOOK = """
            {
              "id": 1,
              "authorId": 1,
              "isbn": "9780306406157",
              "title": "The Left Hand of Darkness",
              "author": "Ursula K. Le Guin",
              "category": "Science Fiction",
              "available": true
            }
            """;

    public static final String BOOK_LIST = "[" + BOOK + "]";

    public static final String BOOK_REQUEST = """
            {
              "isbn": "9780306406157",
              "title": "The Left Hand of Darkness",
              "author": "Ursula K. Le Guin",
              "category": "Science Fiction",
              "available": true
            }
            """;

    public static final String PATCH_REQUEST = """
            {
              "title": "The Left Hand of Darkness (Revised)",
              "available": false
            }
            """;

    public static final String BOOK_XML = """
            <book>
              <id>1</id>
              <authorId>1</authorId>
              <isbn>9780306406157</isbn>
              <title>The Left Hand of Darkness</title>
              <author>Ursula K. Le Guin</author>
              <category>Science Fiction</category>
              <available>true</available>
            </book>
            """;

    public static final String BOOK_LIST_XML = """
            <List>
              <item>
                <id>1</id>
                <authorId>1</authorId>
                <isbn>9780306406157</isbn>
                <title>The Left Hand of Darkness</title>
                <author>Ursula K. Le Guin</author>
                <category>Science Fiction</category>
                <available>true</available>
              </item>
            </List>
            """;

    public static final String VALIDATION_PROBLEM = """
            {
              "type": "about:blank",
              "title": "Validation failed",
              "status": 400,
              "detail": "Request validation failed",
              "instance": "/api/v1/books",
              "errors": [
                {"field": "isbn", "message": "must be a valid ISBN-10 or ISBN-13"},
                {"field": "title", "message": "must not be blank"}
              ]
            }
            """;

    public static final String MALFORMED_JSON_PROBLEM = """
            {
              "type": "about:blank",
              "title": "Validation failed",
              "status": 400,
              "detail": "Request body is malformed or contains an invalid value",
              "instance": "/api/v1/books",
              "errors": [
                {"field": "requestBody", "message": "must be valid JSON with correctly typed values"}
              ]
            }
            """;

    public static final String INVALID_FILTER_PROBLEM = """
            {
              "type": "about:blank",
              "title": "Validation failed",
              "status": 400,
              "detail": "Request parameter is invalid",
              "instance": "/api/v1/books",
              "errors": [
                {"field": "available", "message": "must have a valid value"}
              ]
            }
            """;

    public static final String INVALID_BOOK_ID_PROBLEM = """
            {
              "type": "about:blank",
              "title": "Validation failed",
              "status": 400,
              "detail": "Request parameter is invalid",
              "instance": "/api/v1/books/not-a-number",
              "errors": [
                {"field": "id", "message": "must have a valid value"}
              ]
            }
            """;

    public static final String INVALID_AUTHOR_ID_PROBLEM = """
            {
              "type": "about:blank",
              "title": "Validation failed",
              "status": 400,
              "detail": "Request parameter is invalid",
              "instance": "/api/v1/authors/not-a-number/books",
              "errors": [
                {"field": "authorId", "message": "must have a valid value"}
              ]
            }
            """;

    public static final String NOT_FOUND_PROBLEM = """
            {
              "type": "about:blank",
              "title": "Not Found",
              "status": 404,
              "detail": "Book not found: 42"
            }
            """;

    public static final String AUTHOR_NOT_FOUND_PROBLEM = """
            {
              "type": "about:blank",
              "title": "Not Found",
              "status": 404,
              "detail": "Author not found: 42"
            }
            """;

    public static final String DUPLICATE_ISBN_PROBLEM = """
            {
              "type": "about:blank",
              "title": "Conflict",
              "status": 409,
              "detail": "A book with ISBN 9780306406157 already exists."
            }
            """;

    private ApiExamples() {
    }
}
