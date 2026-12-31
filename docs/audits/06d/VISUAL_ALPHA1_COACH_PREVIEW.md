# Visual Alpha 1.4 — Coach preview

Date: 2026-12-29. Isolated draft PR #6; previous exact source `94ebb43e03f292aa760d5c830907d8a06ca4752a` verified by [run #201](VISUAL_ALPHA1_PLAN_PREVIEW.md#hosted-result--run-201).

## Scope and acceptance
Replace the generic Coach placeholder with a distinct minimalist brand-led status panel, as approved in DESIGN_SYSTEM section 8 and COA-02. Clearly state that Coach is inactive and no personalized suggestions are produced. Explain that future suggestions will include reasons, alternatives and refusal. No fictitious dialogue, input field, recommendations, artificial activity plan, AI, voice, avatar, health data or persistent state. Reuse shared glyphs, theme and 48dp touch targets. Maintain existing Home action and provide direct navigation to existing sample Activities. No backend, storage, permissions, workflow or dependency changes.

## Candidate
- Dedicated CoachPanel, centered icon/status in solid primary container, concise localized copy and two functioning navigation actions. Detailed PreviewNotice unchanged.
- Regression checks inactive card and each action, including selected destination and inactive status on return.
- 53 resource keys across default, Czech and English sets; no hardcoded UI strings. Existing emulator capture adds eleventh mandatory image, Czech dark Coach, with updated mock checks. No CI workflow configuration changed.
- Exact base blobs verified; local architecture static check and 87 Python policy tests; no local Android SDK. Native build/Lint/Detekt, 11 instrumented tests and visual inspection pending.

## Next
Full Foundation mode on exact candidate, verify all 11 native tests and 11 images; inspect both dark Coach locales on compact screenshot. Keep larger font/TalkBack, physical device, independent notice/license review and release gates open. No distribution or merge.
