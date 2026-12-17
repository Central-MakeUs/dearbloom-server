package kr.co.dearbloom.domain.artist.service.university;

import kr.co.dearbloom.domain.artist.entity.artist.Artist;
import kr.co.dearbloom.domain.artist.entity.university.ArtistUniversity;
import kr.co.dearbloom.domain.artist.repository.ArtistUniversityRepository;
import kr.co.dearbloom.domain.university.dto.UniversityWithArtistCountResponse;
import kr.co.dearbloom.domain.university.entity.University;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArtistUniversityQueryService {
    private final ArtistUniversityRepository artistUniversityRepository;

    /** 작가가 등록한 촬영 가능 학교. 없으면 빈 목록. */
    public List<University> findUniversities(Artist artist) {
        return artistUniversityRepository
                .findByArtistOrderByUniversityNameAscUniversityUniversityIdAsc(artist).stream()
                .map(ArtistUniversity::getUniversity)
                .toList();
    }

    /** 작가가 1명 이상 등록한 학교 목록(작가 수 포함). 학교별 페이지 목록용. */
    public List<UniversityWithArtistCountResponse> findUniversitiesWithArtistCount() {
        return artistUniversityRepository.findUniversitiesWithArtistCount();
    }
}
