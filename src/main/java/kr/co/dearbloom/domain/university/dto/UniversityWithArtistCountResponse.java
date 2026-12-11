package kr.co.dearbloom.domain.university.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** 작가가 1명 이상 등록한 학교와, 그 학교를 촬영 가능 학교로 등록한 작가 수. */
public record UniversityWithArtistCountResponse(
        @Schema(description = "학교 ID", example = "1")
        Long universityId,
        @Schema(description = "학교명", example = "서울대학교")
        String name,
        @Schema(description = "캠퍼스 구분", example = "본교")
        String campusType,
        @Schema(description = "이 학교를 등록한 작가 수", example = "3")
        long artistCount
) {
}
