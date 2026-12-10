package kr.co.dearbloom.domain.artist.repository;

import kr.co.dearbloom.domain.artist.entity.artist.Artist;
import kr.co.dearbloom.domain.artist.entity.university.ArtistUniversity;
import kr.co.dearbloom.domain.artist.entity.university.ArtistUniversityId;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArtistUniversityRepository extends JpaRepository<ArtistUniversity, ArtistUniversityId> {
    List<ArtistUniversity> findByArtist(Artist artist);

    // 응답 매핑용. 학교명 → ID 순(같은 이름의 캠퍼스끼리도 순서가 흔들리지 않게). university 는 LAZY 라 함께 가져온다.
    @EntityGraph(attributePaths = "university")
    List<ArtistUniversity> findByArtistOrderByUniversityNameAscUniversityUniversityIdAsc(Artist artist);

    // 회원 탈퇴 시 이 작가의 촬영 가능 학교를 모두 정리.
    void deleteByArtist(Artist artist);
}
