package com.server.energydesk.common.helpers;

import org.springframework.data.domain.PageRequest;

public final class PaginationHelper {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private PaginationHelper() {}

    public static PageRequest of(Integer page, Integer size) {
        int requestedPage = page == null || page < 0 ? DEFAULT_PAGE : page;
        int requestedSize = size == null || size <= 0 ? DEFAULT_SIZE : size;
        return PageRequest.of(requestedPage, Math.min(requestedSize, MAX_PAGE_SIZE));
    }
}
