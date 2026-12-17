package kr.co.dearbloom.global.dto.response.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    /**
     * OauthAccount
     */
    NAME_ALREADY_EXISTS(HttpStatus.CONFLICT, "OauthAccount-409", "이미 존재하는 이름입니다."),

    /**
     * Member
     */
    MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "MEMBER-404", "Member를 찾을 수 없습니다."),
    REQUEST_UNAUTHORIZED_ACCESS(HttpStatus.UNAUTHORIZED, "MEMBER-401", "요청 권한이 없는 사용자입니다."),
    EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "MEMBER-409", "이미 존재하는 이메일입니다."),
    ROLE_NOT_AVAILABLE(HttpStatus.FORBIDDEN, "MEMBER-403", "요청한 역할에 대한 프로필이 없습니다."),
    ROLE_ACCESS_DENIED(HttpStatus.FORBIDDEN, "MEMBER-403", "현재 활성화된 역할로는 접근할 수 없습니다."),
    WITHDRAWN_MEMBER(HttpStatus.UNAUTHORIZED, "MEMBER-401", "탈퇴한 회원입니다."),

    /**
     * Customer / Artist
     */
    CUSTOMER_NOT_FOUND(HttpStatus.NOT_FOUND, "CUSTOMER-404", "고객 정보를 찾을 수 없습니다."),
    CUSTOMER_ALREADY_EXISTS(HttpStatus.CONFLICT, "CUSTOMER-409", "이미 고객 프로필이 존재합니다."),
    UNIVERSITY_NOT_FOUND(HttpStatus.NOT_FOUND, "UNIVERSITY-404", "학교 정보를 찾을 수 없습니다."),
    INVALID_UNIVERSITY(HttpStatus.BAD_REQUEST, "UNIVERSITY-400", "존재하지 않는 학교가 포함되어 있습니다."),
    NICKNAME_ALREADY_EXISTS(HttpStatus.CONFLICT, "MEMBER-409", "이미 존재하는 닉네임입니다."),
    ARTIST_NOT_FOUND(HttpStatus.NOT_FOUND, "ARTIST-404", "작가 정보를 찾을 수 없습니다."),
    ARTIST_ALREADY_EXISTS(HttpStatus.CONFLICT, "ARTIST-409", "이미 작가 프로필이 존재합니다."),

    /**
     * Artwork
     */
    ARTWORK_NOT_FOUND(HttpStatus.NOT_FOUND, "ARTWORK-404", "작품을 찾을 수 없습니다."),
    ARTWORK_ACCESS_DENIED(HttpStatus.FORBIDDEN, "ARTWORK-403", "해당 작품에 접근할 권한이 없습니다."),
    ARTWORK_ALREADY_SAVED(HttpStatus.CONFLICT, "ARTWORK-409", "이미 저장한 작품입니다."),
    ARTWORK_PACKAGE_NOT_FOUND(HttpStatus.NOT_FOUND, "ARTWORK-404", "작품 패키지를 찾을 수 없습니다."),

    /**
     * Schedule (작가 일정)
     */
    SCHEDULE_RULE_NOT_FOUND(HttpStatus.NOT_FOUND, "SCHEDULE-404", "일정 규칙을 찾을 수 없습니다."),
    INVALID_SCHEDULE_TIME(HttpStatus.BAD_REQUEST, "SCHEDULE-400", "일정 시간은 09:00~21:00, 30분 단위여야 하며 시작이 종료보다 앞서야 합니다."),

    /**
     * Inquiry
     */
    INQUIRY_SLOT_NOT_AVAILABLE(HttpStatus.CONFLICT, "INQUIRY-409", "선택한 날짜·시간에는 예약할 수 없습니다."),
    INQUIRY_INVALID_HEAD_COUNT(HttpStatus.BAD_REQUEST, "INQUIRY-400", "촬영 가능 인원 범위를 벗어났습니다."),
    INQUIRY_SCHOOL_REQUIRED(HttpStatus.BAD_REQUEST, "INQUIRY-400", "학교(대학 선택 또는 직접 입력)는 필수입니다."),
    INQUIRY_NOT_FOUND(HttpStatus.NOT_FOUND, "INQUIRY-404", "문의를 찾을 수 없습니다."),
    INQUIRY_ACCESS_DENIED(HttpStatus.FORBIDDEN, "INQUIRY-403", "해당 문의에 접근할 권한이 없습니다."),
    INQUIRY_INVALID_STATUS(HttpStatus.CONFLICT, "INQUIRY-409", "현재 문의 상태에서는 할 수 없는 동작입니다."),

    /**
     * Chat
     */
    CHAT_ROOM_NOT_FOUND(HttpStatus.NOT_FOUND, "CHAT-404", "채팅방을 찾을 수 없습니다."),
    CHAT_ACCESS_DENIED(HttpStatus.FORBIDDEN, "CHAT-403", "해당 채팅방에 접근할 권한이 없습니다."),

    /**
     * Shared Board
     */
    SHARED_BOARD_NOT_FOUND(HttpStatus.NOT_FOUND, "SHARED-BOARD-404", "공동보드를 찾을 수 없습니다."),
    SHARED_BOARD_ACCESS_DENIED(HttpStatus.FORBIDDEN, "SHARED-BOARD-403", "공동보드 방장만 할 수 있는 동작입니다."),
    SHARED_BOARD_OWNER_CANNOT_LEAVE(HttpStatus.FORBIDDEN, "SHARED-BOARD-403", "방장은 공동보드를 나갈 수 없습니다."),
    SHARED_BOARD_INVITE_CODE_INVALID(HttpStatus.NOT_FOUND, "SHARED-BOARD-404", "유효하지 않은 초대 링크입니다."),
    SHARED_BOARD_INVITE_CODE_GENERATION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "SHARED-BOARD-500", "초대 코드 생성에 실패했습니다."),
    SHARED_MEMBER_ALREADY_JOINED(HttpStatus.CONFLICT, "SHARED-MEMBER-409", "이미 참여 중인 공동보드입니다."),
    SHARED_MEMBER_NOT_JOINED(HttpStatus.FORBIDDEN, "SHARED-MEMBER-403", "참여 중인 공동보드가 아닙니다."),
    SHARED_ARTWORK_NOT_FOUND(HttpStatus.NOT_FOUND, "SHARED-ARTWORK-404", "공유작품을 찾을 수 없습니다."),
    SHARED_ARTWORK_ALREADY_SHARED(HttpStatus.CONFLICT, "SHARED-ARTWORK-409", "다른 참여자가 이미 담은 작품입니다."),
    SHARED_ARTWORK_ALREADY_LIKED(HttpStatus.CONFLICT, "SHARED-ARTWORK-409", "이미 좋아요한 공유작품입니다."),
    SHARED_COMMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "SHARED-COMMENT-404", "댓글을 찾을 수 없습니다."),
    SHARED_COMMENT_ACCESS_DENIED(HttpStatus.FORBIDDEN, "SHARED-COMMENT-403", "본인이 작성한 댓글만 삭제할 수 있습니다."),

    /**
     * Report
     */
    ALREADY_REPORTED(HttpStatus.CONFLICT, "REPORT-409", "이미 신고한 대상입니다."),

    /**
     * Notification
     */
    NOTIFICATION_NOT_FOUND(HttpStatus.NOT_FOUND, "NOTIFICATION-404", "알림을 찾을 수 없거나 접근 권한이 없습니다."),

    /**
     * 인증
     */
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH-401", "유효하지 않은 토큰입니다."),
    EXPIRED_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH-401", "액세스 토큰이 만료되었습니다."),
    INVALID_OAUTH_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH-401", "소셜 로그인 토큰이 유효하지 않습니다."),
    UNSUPPORTED_OAUTH_PROVIDER(HttpStatus.BAD_REQUEST, "AUTH-400", "지원하지 않는 OAuth 프로바이더입니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "SERVER-500", "서버 내부 오류가 발생했습니다."),

    /**
     * 프론트엔드 오류
     */
    EMPTY_CHECKED_LIST(HttpStatus.BAD_REQUEST, "CHECKED-LIST-400", "빈 배열은 허용되지 않습니다."),
    PARAMETER_BAD_REQUEST(HttpStatus.BAD_REQUEST, "PARAMETER-400", "잘못된 파라미터 입력입니다."),
    INVALID_CURSOR(HttpStatus.BAD_REQUEST, "CURSOR-400", "잘못된 cursor 입니다."),
    INVALID_FILE_URL(HttpStatus.BAD_REQUEST, "FILE-400", "파일 URL은 허용된 CDN 경로로 시작해야 합니다."),
    NICKNAME_EMPTY(HttpStatus.BAD_REQUEST, "NICKNAME-400", "닉네임은 비어있을 수 없습니다.");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
