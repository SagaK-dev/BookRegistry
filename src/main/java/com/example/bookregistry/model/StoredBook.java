package com.example.bookregistry.model;

import java.util.List;

/**
 * books.ymlから読み取った本の内容を保持する不変データです。
 */
public record StoredBook(String title, String author, List<String> pages) {

    public StoredBook {
        // 呼び出し元で内容を書き換えられないよう、防御的コピーを保持します。
        pages = List.copyOf(pages);
    }
}
