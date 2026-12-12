package kr.co.dearbloom.domain.artist.dto.artist.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import kr.co.dearbloom.domain.artist.entity.artist.Region;
import kr.co.dearbloom.global.validation.validatator.ValidNickname;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Set;

@Getter
@NoArgsConstructor
public class ArtistCreateRequest {
    @NotBlank
    @ValidNickname
    @Schema(description = "닉네임 (2-12자의 한글, 영문, 숫자, _ 그리고 단어 사이 공백). 중복 불가.",
            example = "블룸작가")
    private String nickname;

    @Schema(description = "대표 이미지 CDN URL (presigned 업로드로 받은 fileUrl). 선택 항목이며, "
            + "보내지 않거나 null 이면 이미지 없이 생성됩니다.",
            example = "https://dev-cdn.dearbloom.co.kr/artist/uuid.webp")
    private String imageUrl;

    @NotEmpty(message = "활동 지역을 1개 이상 선택해주세요")
    @Schema(description = "활동 지역(다중 선택). 최소 1개 이상 필수입니다.",
            example = "[\"SEOUL\", \"GYEONGGI_NORTH\"]")
    private Set<Region> regionList;

    @Size(max = ArtistUniversityUpdateRequest.MAX_UNIVERSITY_COUNT,
            message = ArtistUniversityUpdateRequest.MAX_UNIVERSITY_MESSAGE)
    @Schema(description = "촬영 가능 학교 ID 목록(대학교 검색 API 의 universityId). 선택 항목이며, "
            + "보내지 않거나 빈 배열이면 학교 없이 생성됩니다. 최대 5개.",
            example = "[12, 34]")
    private Set<@NotNull(message = "학교 ID 는 비어 있을 수 없습니다") Long> universityIdList;
}
