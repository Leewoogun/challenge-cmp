package com.lwg.challenge.domain.repository

import com.lwg.challenge.domain.model.challenge.BetEligibility
import com.lwg.challenge.domain.model.challenge.ChallengeArchive
import com.lwg.challenge.domain.model.challenge.ChallengeCreateInput
import com.lwg.challenge.domain.model.challenge.ChallengeDetail
import com.lwg.challenge.domain.model.challenge.ReceivedChallenge
import com.lwg.challenge.domain.model.challenge.WaitingChallenge
import com.lwg.challenge.domain.model.signature.Signature
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.YearMonth

/**
 * 챌린지 신청 / 응답 Repository.
 */
interface ChallengeRepository {

    fun getReceivedChallenges(
        onError: (String) -> Unit,
    ): Flow<List<ReceivedChallenge>>

    /** 내가 서명하고 시작을 기다리는 챌린지 전체. 1:1 보낸 도전장도 포함된다. */
    fun getWaitingChallenges(
        onError: (String) -> Unit,
    ): Flow<List<WaitingChallenge>>

    /**
     * 계약서 보관함 한 달치. 그 달의 종료된 챌린지가 `challengeDate` 내림차순으로 온다.
     */
    fun getChallengeArchive(
        month: YearMonth,
        onError: (String) -> Unit,
    ): Flow<ChallengeArchive>

    /**
     * 생성된 `challengeId` 를 [onSuccess] 로 넘기는 유일한 mutation.
     * 보낸 도전장 조회 API 가 없어, 생성 직후 취소(언두)를 걸 수 있는 handle 이 이 값뿐이다.
     */
    suspend fun createChallenge(
        input: ChallengeCreateInput,
        onSuccess: (challengeId: Long) -> Unit,
        onError: (String) -> Unit,
    )

    /** [userIds] 는 초대하려는 친구 1~4명. 판정은 조회 시점 값이라 생성 요청에서 서버가 다시 검사한다. */
    fun getBetEligibility(
        betPoint: Long,
        userIds: List<Long>,
        onError: (String) -> Unit,
    ): Flow<BetEligibility>

    fun getChallengeDetail(
        challengeId: Long,
        onError: (String) -> Unit,
    ): Flow<ChallengeDetail>

    suspend fun acceptChallenge(
        challengeId: Long,
        myMission: String,
        signature: Signature,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    )

    suspend fun rejectChallenge(
        challengeId: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    )

    /** 지금 시작. 대기 중인 사람을 빼고 서명자끼리 시작한다. 가능 여부는 상세의 `canStartNow` 가 정한다. */
    suspend fun startChallenge(
        challengeId: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    )

    /**
     * 기권. 성공하면 요청자는 즉시 패로 확정된다. 남은 사람이 1명이면 챌린지가 끝나고, 2명 이상이면 진행이 계속된다.
     *
     * 🔴 **멱등이 아니다** — 일회성 전이라, 두 번째 요청은 이미 기권했으므로 서버가 거부한다.
     */
    suspend fun forfeitChallenge(
        challengeId: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    )

    suspend fun cancelChallenge(
        challengeId: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    )
}
