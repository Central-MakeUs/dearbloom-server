package kr.co.dearbloom.domain.artist.dto.artist.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Set;

@Getter
@NoArgsConstructor
public class ArtistUniversityUpdateRequest {
    /** 작가 한 명이 등록할 수 있는 촬영 가능 학교 수. 온보딩과 수정이 같은 값을 쓴다. */
    public static final int MAX_UNIVERSITY_COUNT = 5;
    public static final String MAX_UNIVERSITY_MESSAGE =
            "촬영 가능 학교는 최대 " + MAX_UNIVERSITY_COUNT + "개까지 선택할 수 있습니다";

    @NotNull(message = "촬영 가능 학교 목록을 보내주세요")
    @Size(max = MAX_UNIVERSITY_COUNT, message = MAX_UNIVERSITY_MESSAGE)
    @Schema(description = "촬영 가능 학교 ID 목록(대학교 검색 API 의 universityId). 보낸 값으로 전체 교체되며, "
            + "빈 배열을 보내면 전부 삭제됩니다. 최대 5개.",
            example = "[12, 34]")
    private Set<@NotNull(message = "학교 ID 는 비어 있을 수 없습니다") Long> universityIdList;
}
