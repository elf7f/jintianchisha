package com.example.jintianchisha.common;

import java.util.List;

public record PageResponse<T>(long total, List<T> records) {
}
