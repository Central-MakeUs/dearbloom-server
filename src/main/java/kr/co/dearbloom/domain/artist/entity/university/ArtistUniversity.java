package kr.co.dearbloom.domain.artist.entity.university;

import jakarta.persistence.*;
import kr.co.dearbloom.domain.artist.entity.artist.Artist;
import kr.co.dearbloom.domain.university.entity.University;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.domain.Persistable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 작가가 촬영 가능한 학교(다중 선택, 선택 항목). 작가 본인의 재학 여부와는 관계없다.
 * <p>
 * PK 를 직접 채우는 엔티티라 그냥 save 하면 Spring Data 가 기존 행으로 보고 merge(SELECT 선행)한다.
 * {@link Persistable} 로 저장 전(createdAt 이 비어 있음)임을 알려 바로 INSERT 하게 한다.
 */
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity
@EntityListeners(AuditingEntityListener.class)
public class ArtistUniversity implements Persistable<ArtistUniversityId> {
    @EmbeddedId
    private ArtistUniversityId id;

    @MapsId("artistId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artist_id", nullable = false)
    private Artist artist;

    @MapsId("universityId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "university_id", nullable = false)
    private University university;

    @CreatedDate
    @Column(nullable = false, updatable = false, columnDefinition = "TIMESTAMP(0)")
    private LocalDateTime createdAt;

    public ArtistUniversity(Artist artist, University university) {
        this.id = new ArtistUniversityId(artist.getArtistId(), university.getUniversityId());
        this.artist = artist;
        this.university = university;
    }

    @Override
    public boolean isNew() {
        return createdAt == null;
    }
}
