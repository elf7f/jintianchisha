package com.example.jintianchisha.common;

import java.util.List;

/**
 * 分页结果的轻量封装。
 */
public record PageResponse<T>(long total, List<T> records) {
}
