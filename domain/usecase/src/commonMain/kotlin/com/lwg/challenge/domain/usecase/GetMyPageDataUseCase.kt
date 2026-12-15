package com.lwg.challenge.domain.usecase

import com.lwg.challenge.domain.model.UserRecord
import com.lwg.challenge.domain.model.ledger.Ledger
import com.lwg.challenge.domain.model.user.CacheStrategy
import com.lwg.challenge.domain.model.user.UserInfo
import com.lwg.challenge.domain.repository.LedgerRepository
import com.lwg.challenge.domain.repository.RecordRepository
import com.lwg.challenge.domain.repository.UserInfoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEmpty

class GetMyPageDataUseCase(
    private val recordRepository: RecordRepository,
    private val userInfoRepository: UserInfoRepository,
    private val ledgerRepository: LedgerRepository,
) {
    // 한쪽이 실패해도 Loading 에 갇히지 않게 null 을 흘린다. 전적은 Empty 가 아니라 null 이어야 실패로 읽힌다.
    operator fun invoke(onError: (String) -> Unit): Flow<MyPageData> = combine(
        recordRepository.getMyRecord(onError)
            .map<UserRecord, UserRecord?> { it }
            .onEmpty { emit(null) },
        userInfoRepository.getUserInfo(onError, CacheStrategy.CACHE_FIRST)
            .map<UserInfo, UserInfo?> { it }
            .onEmpty { emit(null) },
        // 잔액은 자정 정산으로 앱이 모르는 사이 바뀌어 진입마다 받는다. 실패는 `—` 로만 보여 스낵바를 겹치지 않는다
        userInfoRepository.getMyPoints(onError = {})
            .map<Long, Long?> { it }
            .onEmpty { emit(null) },
        // 정산으로 앱이 모르는 사이 바뀌어 진입마다 받는다. 실패는 합계 칸의 `—` 로만 보인다
        ledgerRepository.getLedger(onError = {})
            .map<Ledger, Ledger?> { it }
            .onEmpty { emit(null) },
    ) { record, userInfo, myPoints, ledger ->
        MyPageData(
            record = record,
            userInfo = userInfo,
            myPoints = myPoints,
            ledger = ledger,
        )
    }
}

/**
 * 마이페이지 화면에 필요한 데이터 묶음 — 전적 + 내 정보 + 잔액 + 장부 합계.
 *
 * @property myPoints 조회에 실패하면 null. 음수일 수 있다
 * @property ledger 조회에 실패하면 null
 */
data class MyPageData(
    val record: UserRecord?,
    val userInfo: UserInfo? = null,
    val myPoints: Long? = null,
    val ledger: Ledger? = null,
)
