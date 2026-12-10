package kr.co.dearbloom.domain.artist.facade;

import jakarta.validation.Validator;
import kr.co.dearbloom.domain.artist.dto.artist.request.ArtistCreateRequest;
import kr.co.dearbloom.domain.artist.dto.artist.request.ArtistTravelFeeUpdateRequest;
import kr.co.dearbloom.domain.artist.dto.artist.request.ArtistUniversityUpdateRequest;
import kr.co.dearbloom.domain.artist.dto.artist.response.ArtistDetailResponse;
import kr.co.dearbloom.domain.artist.dto.artist.response.ArtistUniversityResponse;
import kr.co.dearbloom.domain.artist.entity.artist.Artist;
import kr.co.dearbloom.domain.artist.entity.artist.Region;
import kr.co.dearbloom.domain.artist.entity.university.ArtistUniversity;
import kr.co.dearbloom.domain.artist.entity.university.ArtistUniversityId;
import kr.co.dearbloom.domain.artist.repository.ArtistRepository;
import kr.co.dearbloom.domain.artist.repository.ArtistUniversityRepository;
import kr.co.dearbloom.domain.member.entity.Member;
import kr.co.dearbloom.domain.member.facade.MemberFacade;
import kr.co.dearbloom.domain.member.repository.MemberRepository;
import kr.co.dearbloom.domain.university.entity.University;
import kr.co.dearbloom.domain.university.repository.UniversityRepository;
import kr.co.dearbloom.global.dto.response.exception.CustomException;
import kr.co.dearbloom.global.dto.response.exception.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** 작가의 촬영 가능 학교 — 온보딩 등록 / 조회 / 전체 교체 / 탈퇴 정리 검증. */
@SpringBootTest
class ArtistUniversityTest {
    private static final long UNKNOWN_ID = Long.MAX_VALUE;

    @Autowired MemberFacade memberFacade;
    @Autowired ArtistFacade artistFacade;
    @Autowired MemberRepository memberRepository;
    @Autowired ArtistRepository artistRepository;
    @Autowired ArtistUniversityRepository artistUniversityRepository;
    @Autowired UniversityRepository universityRepository;
    @Autowired JdbcTemplate jdbcTemplate;
    @Autowired Validator validator;

    private Long seoul;
    private Long sejong;
    private Long other;

    @BeforeEach
    void setUp() {
        seoul = university("가나대학교", "서울캠퍼스");
        sejong = university("가나대학교", "세종캠퍼스");
        other = university("다라대학교", "본교");
    }

    private Long university(String name, String campusType) {
        return universityRepository.save(University.builder()
                .name(name).campusType(campusType).region("서울").address("주소").build()).getUniversityId();
    }

    // 롤백 없이 실제 DB 에 남으므로 닉네임/이메일은 실행마다 유일해야 한다.
    private Member newMember() {
        return memberRepository.save(Member.builder()
                .name("학교테스트").email("univ-" + System.nanoTime() + "@t.co").build());
    }

    private ArtistCreateRequest createRequest(Set<Long> universityIds) {
        ArtistCreateRequest request = new ArtistCreateRequest();
        ReflectionTestUtils.setField(request, "nickname", "u" + (System.nanoTime() % 100_000_000L));
        ReflectionTestUtils.setField(request, "regionList", Set.of(Region.SEOUL));
        ReflectionTestUtils.setField(request, "universityIdList", universityIds);
        return request;
    }

    private ArtistUniversityUpdateRequest updateRequest(Set<Long> universityIds) {
        ArtistUniversityUpdateRequest request = new ArtistUniversityUpdateRequest();
        ReflectionTestUtils.setField(request, "universityIdList", universityIds);
        return request;
    }

    // 트랜잭션 밖에서 조회 → @CurrentArtist 가 주입하는 것과 같은 detached 상태
    private Artist newArtist(Set<Long> universityIds) {
        Long artistId = memberFacade.createArtist(newMember(), createRequest(universityIds)).artist().artistId();
        return artistRepository.findById(artistId).orElseThrow();
    }

    private static Long[] ids(ArtistDetailResponse response) {
        return response.universityList().stream()
                .map(ArtistUniversityResponse::universityId).toArray(Long[]::new);
    }

    @Test
    void 온보딩에서_받은_학교를_학교명_순으로_조회한다() {
        ArtistDetailResponse response = artistFacade.getMyInfo(newArtist(Set.of(other, sejong, seoul)));

        assertThat(ids(response)).containsExactly(seoul, sejong, other);
        assertThat(response.universityList().getFirst())
                .isEqualTo(new ArtistUniversityResponse(seoul, "가나대학교", "서울캠퍼스"));
    }

    @Test
    void 학교를_안_보내도_온보딩되고_빈_목록으로_조회된다() {
        assertThat(artistFacade.getMyInfo(newArtist(null)).universityList()).isEmpty();
        assertThat(artistFacade.getMyInfo(newArtist(Set.of())).universityList()).isEmpty();
    }

    @Test
    void 온보딩에_없는_학교가_섞이면_400_이고_작가가_생기지_않는다() {
        Member member = newMember();

        assertThatThrownBy(() -> memberFacade.createArtist(member, createRequest(Set.of(seoul, UNKNOWN_ID))))
                .isInstanceOf(CustomException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.INVALID_UNIVERSITY.getCode());

        assertThat(artistRepository.findByMember(member)).isEmpty();
    }

    @Test
    void 보낸_목록으로_전체_교체하고_유지된_학교의_등록_시각은_보존한다() {
        Artist artist = newArtist(Set.of(seoul, sejong));
        LocalDateTime registeredAt = LocalDateTime.of(2026, 1, 2, 3, 4, 5);
        jdbcTemplate.update("UPDATE artist_university SET created_at = ? WHERE artist_id = ?",
                registeredAt, artist.getArtistId());

        ArtistDetailResponse response = artistFacade.updateUniversities(artist, updateRequest(Set.of(seoul, other)));

        assertThat(ids(response)).containsExactly(seoul, other);
        assertThat(ids(artistFacade.getMyInfo(artist))).containsExactly(seoul, other);
        assertThat(createdAt(artist, seoul)).isEqualTo(registeredAt);
        assertThat(createdAt(artist, other)).isAfter(registeredAt);
    }

    private LocalDateTime createdAt(Artist artist, Long universityId) {
        return artistUniversityRepository.findById(new ArtistUniversityId(artist.getArtistId(), universityId))
                .map(ArtistUniversity::getCreatedAt).orElseThrow();
    }

    @Test
    void 빈_배열을_보내면_전부_삭제한다() {
        Artist artist = newArtist(Set.of(seoul, other));

        assertThat(artistFacade.updateUniversities(artist, updateRequest(Set.of())).universityList()).isEmpty();
        assertThat(artistUniversityRepository.findByArtist(artist)).isEmpty();
    }

    @Test
    void 수정에_없는_학교가_섞이면_400_이고_기존_목록이_유지된다() {
        Artist artist = newArtist(Set.of(seoul));

        assertThatThrownBy(() -> artistFacade.updateUniversities(artist, updateRequest(Set.of(other, UNKNOWN_ID))))
                .isInstanceOf(CustomException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.INVALID_UNIVERSITY.getCode());

        assertThat(ids(artistFacade.getMyInfo(artist))).containsExactly(seoul);
    }

    @Test
    void 다섯_개까지만_허용하고_null_은_거부한다() {
        Set<Long> five = Set.of(1L, 2L, 3L, 4L, 5L);
        Set<Long> six = Set.of(1L, 2L, 3L, 4L, 5L, 6L);

        assertThat(validator.validate(updateRequest(five))).isEmpty();
        assertThat(validator.validate(updateRequest(six))).hasSize(1);
        assertThat(validator.validate(updateRequest(null))).hasSize(1);
        assertThat(validator.validate(updateRequest(new HashSet<>(Arrays.asList(1L, null))))).hasSize(1);

        assertThat(validator.validate(createRequest(null))).isEmpty();
        assertThat(validator.validate(createRequest(five))).isEmpty();
        assertThat(validator.validate(createRequest(six))).hasSize(1);
    }

    @Test
    void 탈퇴하면_그_작가의_학교만_지운다() {
        Member member = newMember();
        memberFacade.createArtist(member, createRequest(Set.of(seoul, other)));
        Artist withdrawn = artistRepository.findByMember(member).orElseThrow();
        Artist remaining = newArtist(Set.of(seoul));

        memberFacade.withdraw(memberRepository.findById(member.getMemberId()).orElseThrow());

        assertThat(artistUniversityRepository.findByArtist(withdrawn)).isEmpty();
        assertThat(artistUniversityRepository.findByArtist(remaining)).hasSize(1);
    }

    @Test
    void 저장한_출장비가_작가_정보_조회에_나온다() {
        Artist artist = newArtist(null);
        ArtistTravelFeeUpdateRequest request = new ArtistTravelFeeUpdateRequest();
        ReflectionTestUtils.setField(request, "travelFee", "서울 무료");

        artistFacade.updateTravelFee(artist, request);

        assertThat(artistFacade.getMyInfo(artist).travelFee()).isEqualTo("서울 무료");
    }
}
