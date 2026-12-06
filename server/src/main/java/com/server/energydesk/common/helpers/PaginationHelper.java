package com.server.energydesk.common.helpers;

import org.springframework.data.domain.PageRequest;

public class PaginationHelper {
    private final static int DEFAULT_PAGE = 0;
    private final static int DEFAULT_SIZE = 10;
    public static PageRequest of(Integer page, Integer size) {
        return PageRequest.of(
                page == null || page < DEFAULT_PAGE ? DEFAULT_PAGE : page,
                size == null || size < 0 ? DEFAULT_SIZE : size
        );
    }
}
