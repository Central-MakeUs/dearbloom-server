package kr.co.dearbloom.domain.university.service;

import kr.co.dearbloom.domain.university.entity.University;
import kr.co.dearbloom.domain.university.repository.UniversityRepository;
import kr.co.dearbloom.global.dto.response.exception.CustomException;
import kr.co.dearbloom.global.dto.response.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UniversityQueryService {
    private final UniversityRepository universityRepository;

    public University findById(Long universityId) {
        return universityRepository.findById(universityId)
                .orElseThrow(() -> new CustomException(ErrorCode.UNIVERSITY_NOT_FOUND));
    }

    /** 여러 학교를 한 번에 조회. 없는 ID 가 하나라도 섞여 있으면 입력 오류(400)로 본다. */
    public List<University> findAllByIds(Set<Long> universityIds) {
        List<University> universities = universityRepository.findAllById(universityIds);
        if (universities.size() != universityIds.size()) {
            throw new CustomException(ErrorCode.INVALID_UNIVERSITY);
        }
        return universities;
    }
}
