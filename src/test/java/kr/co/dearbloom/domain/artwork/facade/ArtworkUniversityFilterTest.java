package kr.co.dearbloom.domain.artwork.facade;

import kr.co.dearbloom.domain.artist.dto.artist.request.ArtistCreateRequest;
import kr.co.dearbloom.domain.artist.entity.artist.Artist;
import kr.co.dearbloom.domain.artist.entity.artist.Region;
import kr.co.dearbloom.domain.artist.repository.ArtistRepository;
import kr.co.dearbloom.domain.artist.service.university.ArtistUniversityQueryService;
import kr.co.dearbloom.domain.artwork.dto.request.ArtworkQueryRequest;
import kr.co.dearbloom.domain.artwork.dto.response.ArtworkPageResponse;
import kr.co.dearbloom.domain.artwork.dto.response.ArtworkSummaryResponse;
import kr.co.dearbloom.domain.artwork.entity.Artwork;
import kr.co.dearbloom.domain.artwork.repository.ArtworkRepository;
import kr.co.dearbloom.domain.member.entity.Member;
import kr.co.dearbloom.domain.member.facade.MemberFacade;
import kr.co.dearbloom.domain.member.repository.MemberRepository;
import kr.co.dearbloom.domain.university.dto.UniversityWithArtistCountResponse;
import kr.co.dearbloom.domain.university.entity.University;
import kr.co.dearbloom.domain.university.repository.UniversityRepository;
import kr.co.dearbloom.global.auth.resolver.ViewerContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/** 학교별 작품 조회(GET /api/artworks?universityId=) 와 작가가 있는 학교 목록 검증. */
@SpringBootTest
class ArtworkUniversityFilterTest {
    @Autowired ArtworkQueryFacade artworkQueryFacade;
    @Autowired ArtistUniversityQueryService artistUniversityQueryService;
    @Autowired MemberFacade memberFacade;
    @Autowired MemberRepository memberRepository;
    @Autowired ArtistRepository artistRepository;
    @Autowired ArtworkRepository artworkRepository;
    @Autowired UniversityRepository universityRepository;

    // 실행마다 새로 만드는 학교라 다른 테스트가 남긴 데이터와 섞이지 않는다.
    private Long shared;
    private Long onlyA;
    private Long empty;

    private Artist artistA;
    private Artist artistB;

    @BeforeEach
    void setUp() {
        shared = university("공유대학교");
        onlyA = university("에이대학교");
        empty = university("빈대학교");

        artistA = newArtist(Set.of(shared, onlyA));
        artistB = newArtist(Set.of(shared));
        newArtist(null); // 학교를 등록하지 않은 작가
    }

    private Long university(String name) {
        return universityRepository.save(University.builder()
                .name(name + System.nanoTime()).campusType("본교").region("서울").address("주소").build())
                .getUniversityId();
    }

    private Artist newArtist(Set<Long> universityIds) {
        Member member = memberRepository.save(Member.builder()
                .name("학교필터").email("filter-" + System.nanoTime() + "@t.co").build());
        ArtistCreateRequest request = new ArtistCreateRequest();
        ReflectionTestUtils.setField(request, "nickname", "f" + (System.nanoTime() % 100_000_000L));
        ReflectionTestUtils.setField(request, "regionList", Set.of(Region.SEOUL));
        ReflectionTestUtils.setField(request, "universityIdList", universityIds);
        Long artistId = memberFacade.createArtist(member, request).artist().artistId();
        return artistRepository.findById(artistId).orElseThrow();
    }

    private Long artwork(Artist artist) {
        return artworkRepository.save(Artwork.builder()
                .artist(artist).artworkName("작품").minHeadCount(1).lowestPrice(10_000).build())
                .getArtworkId();
    }

    private ArtworkPageResponse page(Long universityId) {
        ArtworkQueryRequest request = new ArtworkQueryRequest();
        request.setUniversityId(universityId);
        return artworkQueryFacade.getArtworkPage(request, ViewerContext.guest());
    }

    private static List<Long> ids(ArtworkPageResponse page) {
        return page.artworkList().stream().map(ArtworkSummaryResponse::artworkId).toList();
    }

    @Test
    void 그_학교를_등록한_작가의_작품만_최신순으로_조회한다() {
        Long a1 = artwork(artistA);
        Long b1 = artwork(artistB);
        Long a2 = artwork(artistA);

        ArtworkPageResponse sharedPage = page(shared);
        assertThat(ids(sharedPage)).containsExactly(a2, b1, a1);
        assertThat(sharedPage.totalCount()).isEqualTo(3);

        ArtworkPageResponse onlyAPage = page(onlyA);
        assertThat(ids(onlyAPage)).containsExactly(a2, a1);
        assertThat(onlyAPage.totalCount()).isEqualTo(2);

        assertThat(page(empty).artworkList()).isEmpty();
        assertThat(page(Long.MAX_VALUE).totalCount()).isZero();
    }

    @Test
    void 첫_화면_캐시가_있어도_학교_필터는_캐시를_타지_않는다() {
        Long a1 = artwork(artistA);
        page(null); // 파라미터 없는 첫 화면 → 캐시 적재

        assertThat(ids(page(onlyA))).containsExactly(a1);
    }

    @Test
    void 작가가_있는_학교만_작가_수와_함께_나온다() {
        List<UniversityWithArtistCountResponse> found = artistUniversityQueryService
                .findUniversitiesWithArtistCount().stream()
                .filter(u -> Set.of(shared, onlyA, empty).contains(u.universityId()))
                .toList();

        assertThat(found).extracting(UniversityWithArtistCountResponse::universityId, UniversityWithArtistCountResponse::artistCount)
                .containsExactlyInAnyOrder(
                        tuple(shared, 2L),
                        tuple(onlyA, 1L));
    }
}
