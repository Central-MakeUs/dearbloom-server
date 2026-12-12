package kr.co.dearbloom.domain.artist.service.university;

import kr.co.dearbloom.domain.artist.entity.artist.Artist;
import kr.co.dearbloom.domain.artist.entity.university.ArtistUniversity;
import kr.co.dearbloom.domain.artist.repository.ArtistUniversityRepository;
import kr.co.dearbloom.domain.university.entity.University;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ArtistUniversityCommandService {
    private final ArtistUniversityRepository artistUniversityRepository;

    /**
     * 촬영 가능 학교 전체 교체. 빈 목록이면 전부 삭제한다.
     * 바뀐 것만 지우고 넣어서, 그대로 유지된 학교의 등록 시각(createdAt)은 보존한다.
     */
    public void replace(Artist artist, List<University> universities) {
        List<ArtistUniversity> current = artistUniversityRepository.findByArtist(artist);
        Set<Long> currentIds = current.stream()
                .map(row -> row.getId().getUniversityId())
                .collect(Collectors.toSet());
        Set<Long> requestedIds = universities.stream()
                .map(University::getUniversityId)
                .collect(Collectors.toSet());

        artistUniversityRepository.deleteAll(current.stream()
                .filter(row -> !requestedIds.contains(row.getId().getUniversityId()))
                .toList());
        artistUniversityRepository.saveAll(universities.stream()
                .filter(university -> !currentIds.contains(university.getUniversityId()))
                .map(university -> new ArtistUniversity(artist, university))
                .toList());
    }

    // 회원 탈퇴 시 이 작가의 촬영 가능 학교 전체 정리.
    public void deleteByArtist(Artist artist) {
        artistUniversityRepository.deleteByArtist(artist);
    }
}
