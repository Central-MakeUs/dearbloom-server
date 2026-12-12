package kr.co.dearbloom.domain.artist.entity.university;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 작가-학교 복합 PK. 같은 작가가 같은 학교를 두 번 등록하는 것을 PK 로 막는다. */
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@EqualsAndHashCode
@Getter
@Embeddable
public class ArtistUniversityId implements Serializable {
    private Long artistId;

    private Long universityId;
}
