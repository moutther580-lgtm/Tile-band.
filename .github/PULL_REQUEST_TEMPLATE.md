## Summary
Describe what changed and why in simple English.

## Definition of Done Checklist (CLAUDE.md)
- [ ] Follows locked instrument order (Harmonium, Tabla, Piano, Guitar)
- [ ] Physical `KeyEvent.keyCode` mapping used; `repeatCount > 0` ignored
- [ ] Exact Start Playing and Exit TTS wording untouched (or founder-approved and synced)
- [ ] Zero auto-TTS while playing; never force-toggles TalkBack/Jieshuo
- [ ] Zero new permissions (no `INTERNET`, no `VIBRATE`, no microphone)
- [ ] No ads, accounts, paywalls, analytics, or backend added
- [ ] Accessibility verified (labels, focus order, 48dp touch targets, contrast)
- [ ] Unit tests and GitHub Actions build pass
- [ ] Docs updated (`CLAUDE.md`, `CHANGELOG.md`, `DECISION_LOG.md`, `About & Credits` as applicable)
