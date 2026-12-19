package org.example.knockin.global.entity;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum RoommateDeleteMessageTemplate implements AlarmMessageTemplate {
    DELETE("%s님의 룸메이트 연결 해제", "%s님이 룸메이트 연결을 해제했어요.", "knockinrn://mypage");

    private final String title;
    private final String contents;
    private final String deepLink;

    public String formatTitle(Object... args) {
        return String.format(this.title, args);
    }

    public String formatContents(Object... args) {
        return String.format(this.contents, args);
    }

    public String formatDeepLink(Object... args) {
        return String.format(this.deepLink, args);
    }
}
