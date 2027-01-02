package com.kazumaproject.markdownhelperkeyboard.setting_activity.ui.candidate_view_height_landscape_setting

import com.kazumaproject.markdownhelperkeyboard.R
import com.kazumaproject.markdownhelperkeyboard.setting_activity.ui.candidate_view_height_setting.CandidateViewHeightSettingFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CandidateHeightLandscapeSettingFragment : CandidateViewHeightSettingFragment() {
    override val isLandscape: Boolean = true
    override val layoutResId: Int
        get() = R.layout.fragment_candidate_height_landscape_setting
}
