package com.prorrogacao_api.dto;

import java.util.List;

public record TeamSearchPageResponse(
        List<TeamSearchResult> content,
        int page,
        int size,
        long totalElements,
        boolean hasNext
) {
}
