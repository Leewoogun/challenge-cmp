package com.lwg.challenge.ui.components

import com.lwg.challenge.domain.model.challenge.RejectRule

/** 생성 선택 카드 제목 · 생성 계약서 `거절 시` 행 · 상세 참가 현황이 글자까지 같아야 해서 여기 한 곳에만 둔다. */
val RejectRule.label: String
    get() = when (this) {
        RejectRule.CANCEL_ALL -> "한 명이라도 거절하면 파기"
        RejectRule.CONTINUE -> "남은 사람끼리 진행"
    }
