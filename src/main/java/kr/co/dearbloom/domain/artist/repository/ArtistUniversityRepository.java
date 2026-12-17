package kr.co.dearbloom.domain.artist.repository;

import kr.co.dearbloom.domain.artist.entity.artist.Artist;
import kr.co.dearbloom.domain.artist.entity.university.ArtistUniversity;
import kr.co.dearbloom.domain.artist.entity.university.ArtistUniversityId;
import kr.co.dearbloom.domain.university.dto.UniversityWithArtistCountResponse;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArtistUniversityRepository extends JpaRepository<ArtistUniversity, ArtistUniversityId> {
    List<ArtistUniversity> findByArtist(Artist artist);

    // 응답 매핑용. 학교명 → ID 순(같은 이름의 캠퍼스끼리도 순서가 흔들리지 않게). university 는 LAZY 라 함께 가져온다.
    @EntityGraph(attributePaths = "university")
    List<ArtistUniversity> findByArtistOrderByUniversityNameAscUniversityUniversityIdAsc(Artist artist);

    /**
     * 작가가 1명 이상 등록한 학교와 작가 수. 학교명 → ID 순.
     * 연결 행이 있는 학교만 나오므로 "작가 0명" 학교는 자연히 빠진다.
     */
    @Query("""
            select new kr.co.dearbloom.domain.university.dto.UniversityWithArtistCountResponse(
                u.universityId, u.name, u.campusType, count(au))
            from ArtistUniversity au
            join au.university u
            group by u.universityId, u.name, u.campusType
            order by u.name asc, u.universityId asc
            """)
    List<UniversityWithArtistCountResponse> findUniversitiesWithArtistCount();

    // 회원 탈퇴 시 이 작가의 촬영 가능 학교를 모두 정리.
    void deleteByArtist(Artist artist);
}
