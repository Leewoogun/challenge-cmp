package com.lwg.challenge.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lwg.challenge.designsystem.components.ChallengeBottomSheet
import com.lwg.challenge.designsystem.components.ChallengeBottomSheetContent
import com.lwg.challenge.designsystem.components.HorizontalDivider
import com.lwg.challenge.designsystem.components.VerticalSpacer
import com.lwg.challenge.designsystem.components.button.ChallengeTextButton
import com.lwg.challenge.designsystem.components.button.NormalButton
import com.lwg.challenge.designsystem.preview.ThemePreviews
import com.lwg.challenge.designsystem.theme.ChallengeTheme
import kotlinx.coroutines.launch

private const val RULES_PAGE_COUNT = 2
private const val OUTCOME_PAGE = 0
private const val POINT_PAGE = 1
private val POINT_BET_SUBTITLES = listOf(RULES_SUBTITLE_OUTCOME, RULES_SUBTITLE_POINT)

/** 계약서 카드 바로 아래에 두는 규칙 창 진입점. */
@Composable
fun ChallengeRulesEntryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ChallengeTextButton(
        text = RULES_ENTRY_TEXT,
        onClick = onClick,
        modifier = modifier,
        color = ChallengeTheme.colorScheme.text.point,
        textStyle = ChallengeTheme.typography.medium14,
        contentPadding = PaddingValues(start = 0.dp, end = 16.dp),
        leadingIcon = Icons.AutoMirrored.Outlined.HelpOutline,
    )
}

/**
 * 이기고 지는 규칙 설명 시트. 포인트 내기는 2페이지(탭 + 가로 스와이프), 텍스트 내기는 1페이지.
 * 닫았다 다시 열면 1페이지부터 보인다 — 호출부가 닫힐 때 composition 에서 빼기 때문.
 */
@Composable
fun ChallengeRulesSheet(
    isGroup: Boolean,
    isPointBet: Boolean,
    onDismiss: () -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { RULES_PAGE_COUNT })

    ChallengeBottomSheet(
        onDismiss = onDismiss,
        title = rulesTitle(isPointBet),
        subtitle = rulesSubtitle(isPointBet, pagerState.currentPage),
        reservedSubtitles = if (isPointBet) POINT_BET_SUBTITLES else emptyList(),
        scrollable = !isPointBet,
    ) {
        RulesBody(isGroup = isGroup, isPointBet = isPointBet, pagerState = pagerState)
    }
}

private fun rulesTitle(isPointBet: Boolean): String =
    if (isPointBet) RULES_TITLE_POINT_BET else RULES_TITLE_TEXT_BET

private fun rulesSubtitle(isPointBet: Boolean, page: Int): String =
    if (isPointBet && page == POINT_PAGE) RULES_SUBTITLE_POINT else RULES_SUBTITLE_OUTCOME

@Composable
private fun ColumnScope.RulesBody(
    isGroup: Boolean,
    isPointBet: Boolean,
    pagerState: PagerState,
) {
    if (!isPointBet) {
        RulesPage {
            OutcomePage(isGroup = isGroup, showTextBet = true)
            RulesFootnote()
        }
        return
    }

    val scope = rememberCoroutineScope()

    RulesTabRow(
        selectedPage = pagerState.currentPage,
        onTabClick = { page -> scope.launch { pagerState.animateScrollToPage(page) } },
    )

    // 탭 아래 본문만 스크롤해 페이지를 넘겨도 탭이 늘 보이게 한다
    // Pager 높이는 '지금 보이는 페이지' 중 최댓값이라, 두 페이지를 늘 함께 재지 않으면 스와이프마다 시트 높이가 튄다
    HorizontalPager(
        state = pagerState,
        modifier = Modifier.weight(1f, fill = false),
        beyondViewportPageCount = RULES_PAGE_COUNT - 1,
        verticalAlignment = Alignment.Top,
    ) { page ->
        RulesPage(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(top = 16.dp),
        ) {
            when (page) {
                OUTCOME_PAGE -> {
                    OutcomePage(isGroup = isGroup, showTextBet = false)
                    RulesFootnote()
                    NormalButton(
                        text = RULES_NEXT_BUTTON,
                        onClick = { scope.launch { pagerState.animateScrollToPage(POINT_PAGE) } },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = ChallengeTheme.typography.bold14,
                        trailingIcon = Icons.Rounded.ChevronRight,
                    )
                }
                else -> {
                    PointPage(isGroup = isGroup)
                    RulesFootnote()
                }
            }
        }
    }
}

@Composable
private fun RulesTabRow(
    selectedPage: Int,
    onTabClick: (Int) -> Unit,
) {
    SecondaryTabRow(
        selectedTabIndex = selectedPage,
        containerColor = ChallengeTheme.colorScheme.background.card,
        contentColor = ChallengeTheme.colorScheme.text.point,
        indicator = {
            TabRowDefaults.SecondaryIndicator(
                modifier = Modifier.tabIndicatorOffset(selectedPage, matchContentSize = false),
                height = 2.dp,
                color = ChallengeTheme.colorScheme.point,
            )
        },
        divider = { HorizontalDivider() },
    ) {
        listOf(RULES_TAB_OUTCOME, RULES_TAB_POINT).forEachIndexed { page, label ->
            Tab(
                selected = selectedPage == page,
                onClick = { onTabClick(page) },
                selectedContentColor = ChallengeTheme.colorScheme.text.point,
                unselectedContentColor = ChallengeTheme.colorScheme.text.secondary,
                text = {
                    Text(text = label, style = ChallengeTheme.typography.bold14)
                },
            )
        }
    }
}

@Composable
private fun RulesPage(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        content = content,
    )
}

@Composable
private fun OutcomePage(isGroup: Boolean, showTextBet: Boolean) {
    RulesSection(title = RULES_WHO_WINS_TITLE) {
        RuleLines {
            RuleLine(Icons.Filled.CheckCircle, ChallengeTheme.colorScheme.success, RULES_WIN_VERIFIED)
            RuleLine(Icons.Filled.Cancel, ChallengeTheme.colorScheme.error, RULES_LOSE_UNVERIFIED)
            RuleLine(Icons.Filled.HorizontalRule, ChallengeTheme.colorScheme.icon.primary, RULES_DRAW_ALL_VERIFIED)
            RuleLine(Icons.Filled.Cancel, ChallengeTheme.colorScheme.error, RULES_ALL_LOSE)
        }
        if (isGroup) {
            RuleExamples(RULES_GROUP_EXAMPLES)
            RuleNote(RULES_GROUP_EXAMPLE_NOTE)
        } else {
            RuleExamples(RULES_ONE_ON_ONE_EXAMPLES)
        }
    }

    RulesSection(title = RULES_AI_TITLE) {
        RuleLines {
            RuleLine(Icons.Filled.ImageSearch, ChallengeTheme.colorScheme.icon.point, RULES_AI_CHECK)
            RuleLine(Icons.Filled.Cancel, ChallengeTheme.colorScheme.error, RULES_AI_REJECT)
            RuleLine(Icons.Filled.Info, ChallengeTheme.colorScheme.icon.secondary, RULES_AI_REASON)
        }
    }

    RulesSection(title = RULES_FORFEIT_TITLE) {
        RuleBody(RULES_FORFEIT)
    }

    if (showTextBet) {
        RulesSection(title = RULES_TEXT_BET_TITLE) {
            RuleBody(RULES_TEXT_BET)
            RuleExamples(RULES_TEXT_BET_EXAMPLES)
        }
    }
}

@Composable
private fun PointPage(isGroup: Boolean) {
    RulesSection(title = RULES_POT_TITLE) {
        RuleBody(RULES_POT)
    }

    RulesSection(title = RULES_PAYOUT_TITLE) {
        RuleLines {
            RuleLine(Icons.Filled.EmojiEvents, ChallengeTheme.colorScheme.icon.point, RULES_PAYOUT_SPLIT)
            RuleLine(Icons.Filled.Block, ChallengeTheme.colorScheme.icon.secondary, RULES_PAYOUT_VANISH)
            RuleLine(Icons.Filled.Flag, ChallengeTheme.colorScheme.error, RULES_PAYOUT_FORFEIT)
        }
    }

    RulesSection(title = RULES_POINT_EXAMPLE_TITLE) {
        if (isGroup) {
            RuleExamples(RULES_POINT_GROUP_EXAMPLES)
        } else {
            RuleExamples(RULES_POINT_ONE_ON_ONE_EXAMPLES)
        }
    }
}

@Composable
private fun RulesSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = ChallengeTheme.typography.bold14,
            color = ChallengeTheme.colorScheme.text.primary,
            modifier = Modifier.semantics { heading() },
        )
        content()
    }
}

@Composable
private fun RuleLines(content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
}

@Composable
private fun RuleLine(icon: ImageVector, tint: Color, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp),
            tint = tint,
        )
        RuleBody(text)
    }
}

@Composable
private fun RuleBody(text: String) {
    Text(
        text = text,
        style = ChallengeTheme.typography.medium14,
        color = ChallengeTheme.colorScheme.text.primary,
    )
}

@Composable
private fun RuleExamples(examples: List<Pair<String, String>>) {
    examples.forEach { (situation, result) ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ChallengeTheme.colorScheme.background.cardSub)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = situation,
                style = ChallengeTheme.typography.medium12,
                color = ChallengeTheme.colorScheme.text.secondary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = result,
                style = ChallengeTheme.typography.bold12,
                color = ChallengeTheme.colorScheme.text.primary,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun RuleNote(text: String) {
    Text(
        text = text,
        style = ChallengeTheme.typography.medium12,
        color = ChallengeTheme.colorScheme.text.secondary,
    )
}

@Composable
private fun RulesFootnote() {
    Column {
        HorizontalDivider()
        VerticalSpacer(16.dp)
        RuleNote(RULES_FOOTNOTE)
    }
}

@ThemePreviews
@Composable
private fun ChallengeRulesEntryButtonPreview() {
    ChallengeTheme {
        Box(
            modifier = Modifier
                .background(ChallengeTheme.colorScheme.background.screen)
                .padding(24.dp),
        ) {
            ChallengeRulesEntryButton(onClick = {})
        }
    }
}

@ThemePreviews
@Composable
private fun ChallengeRulesSheetTextOneOnOnePreview() {
    ChallengeRulesSheetPreviewBox(isGroup = false, isPointBet = false)
}

@ThemePreviews
@Composable
private fun ChallengeRulesSheetTextGroupPreview() {
    ChallengeRulesSheetPreviewBox(isGroup = true, isPointBet = false)
}

@ThemePreviews
@Composable
private fun ChallengeRulesSheetPointOutcomeTabPreview() {
    ChallengeRulesSheetPreviewBox(isGroup = false, isPointBet = true)
}

@ThemePreviews
@Composable
private fun ChallengeRulesSheetPointPayoutTabOneOnOnePreview() {
    ChallengeRulesSheetPreviewBox(isGroup = false, isPointBet = true, initialPage = POINT_PAGE)
}

@ThemePreviews
@Composable
private fun ChallengeRulesSheetPointPayoutTabGroupPreview() {
    ChallengeRulesSheetPreviewBox(isGroup = true, isPointBet = true, initialPage = POINT_PAGE)
}

@Composable
private fun ChallengeRulesSheetPreviewBox(
    isGroup: Boolean,
    isPointBet: Boolean,
    initialPage: Int = OUTCOME_PAGE,
) {
    ChallengeTheme {
        Box(modifier = Modifier.background(ChallengeTheme.colorScheme.background.screen)) {
            val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { RULES_PAGE_COUNT })
            ChallengeBottomSheetContent(
                title = rulesTitle(isPointBet),
                subtitle = rulesSubtitle(isPointBet, pagerState.currentPage),
                scrollable = !isPointBet,
                modifier = Modifier.background(ChallengeTheme.colorScheme.background.card),
            ) {
                RulesBody(isGroup = isGroup, isPointBet = isPointBet, pagerState = pagerState)
            }
        }
    }
}
