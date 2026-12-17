package kr.co.dearbloom.domain.artist.dto.artist.response;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.co.dearbloom.domain.artist.entity.artist.Artist;
import kr.co.dearbloom.domain.artist.entity.artist.Region;
import kr.co.dearbloom.domain.university.entity.University;

import java.util.List;

/** 작가 정보 상세 조회 응답(프로필 / 작가 정보). */
public record ArtistDetailResponse(
        @Schema(description = "작가 ID", example = "1")
        Long artistId,

        @Schema(description = "작가 닉네임", example = "블루밍데이즈 스냅")
        String nickname,

        @Schema(description = "작가 소개. 미등록 시 null.", example = "촬영 전 상담부터 보정까지 정성을 담아 진행합니다.")
        String intro,

        @Schema(description = "활동 지역 목록", example = "[\"SEOUL\", \"GYEONGGI_NORTH\"]")
        List<String> regionList,

        @Schema(description = "촬영 가능 학교 목록(학교명 순). 미등록 시 빈 배열.")
        List<ArtistUniversityResponse> universityList,

        @Schema(description = "기타 안내(촬영 취소·환불 규정 등, 자유 형식 텍스트). 미등록 시 null.",
                example = "촬영 취소 및 변경은 2주 전까지 전액 환불 가능합니다.")
        String etcInfo,

        @Schema(description = "출장비 안내(자유 형식 텍스트). 미등록 시 null.",
                example = "서울 전지역 무료 / 경기 3만원~ / 그 외 지역 별도 문의")
        String travelFee,

        @Schema(description = "작가 대표 이미지 CDN URL. 미등록 시 null.",
                example = "https://dev-cdn.dearbloom.co.kr/artist/uuid.webp")
        String imageUrl
) {
    public static ArtistDetailResponse from(Artist artist, List<University> universities) {
        if (artist == null) {
            return null;
        }
        return new ArtistDetailResponse(
                artist.getArtistId(),
                artist.getNickname(),
                artist.getIntro(),
                Region.toSortedNames(artist.getRegions()),
                universities.stream().map(ArtistUniversityResponse::from).toList(),
                artist.getEtcInfo(),
                artist.getTravelFee(),
                artist.getImageUrl()
        );
    }
}
