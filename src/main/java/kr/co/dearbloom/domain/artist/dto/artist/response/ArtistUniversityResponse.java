package kr.co.dearbloom.domain.artist.dto.artist.response;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.co.dearbloom.domain.university.entity.University;

/** 작가가 촬영 가능한 학교 1건. */
public record ArtistUniversityResponse(
        @Schema(description = "대학교 ID", example = "12")
        Long universityId,

        @Schema(description = "학교명", example = "홍익대학교")
        String name,

        @Schema(description = "캠퍼스 구분. 같은 이름의 학교를 구별할 때 씁니다.", example = "서울캠퍼스")
        String campusType
) {
    public static ArtistUniversityResponse from(University university) {
        return new ArtistUniversityResponse(
                university.getUniversityId(),
                university.getName(),
                university.getCampusType()
        );
    }
}
