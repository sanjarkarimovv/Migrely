# What's new (Play release notes)

Each release's text for Play Console › Create new release › Release notes. Play allows at most 500 characters per
language. en-US is the default, and other languages fall back to it.

## 1.6.0 (versionCode 19)

The text covers `v1.6.0` (release merge 7d28761e, built from e9daea3b). Version 2 (2026-12-06) replaces the 12-05 text,
which had only the "All day" line. New: D308 (#326, change `add-all-day-attack`, PR #335): "All day" for a past migraine
on one date before today, on the add screen and in its details; History shows the row as all day, and "Undo" after
switching it brings back the old times and any removed pain entries (facts from QA GO 1.6.0 on e9daea3b, including
process death). The labels are the app's own (`time_all_day`, `attack_all_day_row`, `docs/ux/326-all-day.md`).
"About 10% smaller download" is measured with `bundletool get-size total` on the AABs, over all device configurations:
1.5.0 3,223,754 to 3,281,077 bytes, 1.6.0 2,904,091 to 2,959,596 bytes, -9.9% and -9.8%. Not announced: D306 (the review
ask's timing, internal) and D307 edge-to-edge (no overlap before or after, nothing visible to claim). No health claim,
nothing about money or Premium (the switch is free). The es-419 block also goes into es-ES and es-US, and fr-FR into
fr-CA. French keeps U+00A0 before ":", "?" and "%" and inside « » as in 1.5.0; no U+202F is used. The French History
sentence quotes the app's label after `medical-reviewer` found "s'affiche sur toute la journée" ambiguous (ux wording,
not a health point). Characters, counted 2026-12-06 with Python `len()`: en-US 243, de-DE 289, es-419 270, pt-BR 267,
fr-FR 328 of 500. `medical-reviewer` PASS 2026-12-06 on all five blocks (not a clinician review, T31). Legal not needed:
no money or legal words.

```
<en-US>
New:
• “All day”: log a past migraine for the whole day when you don’t remember the times. History shows it as all day.
• Changed it by mistake? Tap “Undo” and everything goes back to how it was.
Improved:
• A smaller download: about 10% less.
</en-US>
```

```
<de-DE>
Neu:
• „Ganzer Tag“: Trage eine vergangene Migräne für den ganzen Tag ein, wenn du die Uhrzeiten nicht mehr weißt. Im Verlauf steht sie als ganzer Tag.
• Aus Versehen umgestellt? Tippe auf „Rückgängig“, dann ist alles wieder wie vorher.
Verbessert:
• Kleinerer Download: etwa 10 % weniger.
</de-DE>
```

```
<es-419>
Novedades:
• “Todo el día”: anota una migraña pasada para todo el día si no recuerdas las horas. En Historial aparece como todo el día.
• ¿Lo cambiaste por error? Toca “Deshacer” y todo vuelve a quedar como estaba.
Mejoras:
• Descarga más ligera: cerca de un 10 % menos.
</es-419>
```

```
<pt-BR>
Novidades:
• “O dia todo”: anote uma enxaqueca passada para o dia todo quando não lembrar os horários. No Histórico, ela aparece como o dia todo.
• Mudou sem querer? Toque em “Desfazer” e tudo volta a ser como antes.
Melhorias:
• Download menor: cerca de 10% a menos.
</pt-BR>
```

```
<fr-FR>
Nouveautés :
• « Toute la journée » : notez une migraine passée sur toute la journée si vous ne vous rappelez plus les heures. Dans l’Historique, elle est indiquée « Toute la journée ».
• Modifié par erreur ? Touchez « Annuler » et tout redevient comme avant.
Améliorations :
• Téléchargement plus léger : environ 10 % de moins.
</fr-FR>
```

## 1.5.0 (versionCode 18)

The text covers `develop` fd1e2ff6 since `v1.4.1`: D304 (Spanish, Portuguese (Brazil) and French, change
`add-es-pt-fr-localization`, #310 to #317), D305 (#318, PR #319: the "Still going?" card first when due) and #306 (#304,
#305). The new languages follow the phone's language list or, on Android 13 and later, Android's per-app language; the
PDF report stays in English (D304 (11)), so every block says so. The changed warning sign (item 9, D304 (18) (d)) is
announced only in de-DE, without quoting the item (medical-reviewer's wording, lead pick): the English item did not
change, and es, pt and fr are new. The "Still going?" bullet stays only while #318's fix (PR #319) is in the release SHA
and QA acceptance 1 (title and 72-hour line on first view at 200% portrait) passes in all five languages; otherwise
delete it from all five blocks and recount. Nothing about money or Premium. The es-419 block also goes into es-ES and
es-US, and fr-FR into fr-CA (D304 (12)). Other languages fall back to en-US. `medical-reviewer` and
`legal-finance-analyst` PASS 2026-12-03 (each had one CHANGE on the de-DE warning-sign bullet, applied word for word).
It does not say "medically reviewed" or "approved" (the clinician sign-off, T31, is open). Characters: en-US 307, de-DE
340, es-419 368, pt-BR 375, fr-FR 443 of 500.

```
<en-US>
New:
• Migrely in Spanish, Portuguese (Brazil) and French. It follows your phone's language, or the app language in Android 13 and later. The PDF report stays in English.
Fixes:
• When a migraine has lasted 72 hours, the "Still going?" card now comes first on Home, also with very large text.
• Small fixes.
</en-US>
```

```
<de-DE>
Neu:
• Migrely gibt es jetzt auch auf Spanisch, Portugiesisch (Brasilien) und Französisch.
Korrekturen:
• Dauert eine Migräne seit 72 Stunden an, steht „Hält sie noch an?“ jetzt zuerst auf der Startseite, auch bei sehr großer Schrift.
• Ein Punkt auf der Seite „Warnzeichen“ in den Einstellungen ist klarer formuliert.
• Kleine Korrekturen.
</de-DE>
```

```
<es-419>
Novedades:
• Migrely ahora está en español, portugués (Brasil) y francés. Sigue el idioma de tu teléfono, o el idioma de la app en Android 13 y posteriores. El informe en PDF para tu médico está en inglés.
Correcciones:
• Cuando una migraña lleva 72 horas, la tarjeta “¿Sigue?” ahora aparece primero en Inicio, también con el texto muy grande.
• Pequeñas correcciones.
</es-419>
```

```
<pt-BR>
Novidades:
• O Migrely agora está em português (Brasil), espanhol e francês. Ele segue o idioma do seu telefone, ou o idioma do app no Android 13 e posteriores. O relatório em PDF para o seu médico está em inglês.
Correções:
• Quando uma enxaqueca chega a 72 horas, o cartão “Continua?” agora aparece primeiro no Início, também com o texto muito grande.
• Pequenas correções.
</pt-BR>
```

```
<fr-FR>
Nouveautés :
• Migrely est maintenant en français, espagnol et portugais (Brésil). L’application suit la langue de votre téléphone, ou la langue de l’application sous Android 13 et versions ultérieures. Le rapport PDF pour votre médecin est en anglais.
Corrections :
• Quand une migraine dure depuis 72 heures, la carte « Toujours en cours ? » s’affiche désormais en premier sur l’Accueil, même avec un texte très grand.
• Petites corrections.
</fr-FR>
```

## 1.4.1 (versionCode 17)

Patch over `v1.4.0`, covering `develop` 1f06e038: #288 (the Settings "Warning signs" summary now names both the
emergency number and urgent medical advice, D171's two steps) and #280 (Rate, Share and the privacy policy link start
the other app in its own task, EC-SHR-14). The notes name the row, not its new medical wording, so no health sentence
is added or changed. #279 and the `/android-t2/` site page are tests and website only and are not announced. Only
en-US: German users see this text unless `aso-seo-specialist` adds a de-DE block (T79). The text is 138 of 500
characters.

```
<en-US>
• Clearer wording for the Warning signs summary in Settings.
• Rate, Share and the privacy policy now open outside the app.
• Small fixes.
</en-US>
```

## 1.4.0 (versionCode 16)

The text covers `develop` 860d03e4 since `v1.3.3`: D193 (#255), D197 (#278), D185, D186 and D188 (change 52, T72) and
D195 (change 59, T23) with the #274 and #276 fixes. German follows the phone's language list or, on Android 13 and later,
Android's per-app language; the PDF report and CSV stay English (D195 (4), (5)), so the notes say the PDF does. The credit
line is on by default (D186 (2)), so the notes say "now ends" and name the switch's screen. D188 (no review request for 3
days after a safety card) is not announced, and nothing asks for a rating or offers a reward. Only en-US: the de-DE
listing does not exist yet (T79), so German users see this text. `medical-reviewer` checked it on 2026-11-25 (all lines
PASS after its two replacements, which are applied word for word). It does not say "medically reviewed" or "approved"
(the clinician sign-off, T31, is open). The text is 497 of 500 characters.

```
<en-US>
New:
• Migrely in German. It follows your phone's language, or the app language in Android 13 and later. The PDF report stays in English.
• Settings has a "Share and rate" section.
• The doctor report now ends with one line naming Migrely. Turn it off in Doctor report.
Fixes:
• TalkBack moves in order on most scrolling pages and dialogs.
• At very large text, you can reach the "Still going?" card and all of the pain and effect dialogs.
• A setting that couldn't be saved no longer looks saved.
</en-US>
```

German, DRAFT (T79, aso-140, 2026-11-27). It mirrors the en-US text bullet for bullet, with the app's own German labels
("Hält sie noch an?", "Teilen und bewerten"). To fit 500 characters it is narrower than the English in three places, never wider:
the switch is "(abschaltbar)" without naming its screen, TalkBack names "die meisten scrollbaren Seiten" without "dialogs",
and "all of the pain and effect dialogs" became "die Dialoge zu Schmerz und Wirkung" (medical verdict: "Wirkung" is the app's label for the effect dialog). It needs `medical-reviewer`, and the owner pastes it
once the de-DE listing exists. The text is 494 of 500 characters. **It targets the next release, not 1.4.0:** 1.4.0 is already in review with en-US notes only, so German users see the English text for 1.4.0.

```
<de-DE>
Neu:
• Deutsch: Migrely folgt der Handysprache, ab Android 13 der App-Sprache. Der PDF-Bericht bleibt auf Englisch.
• „Teilen und bewerten“ ist neu in den Einstellungen.
• Der Bericht für die Arztpraxis endet mit einer Zeile zu Migrely (abschaltbar).
Korrekturen:
• TalkBack liest die meisten scrollbaren Seiten der Reihe nach.
• Bei sehr großer Schrift erreichst du „Hält sie noch an?“ und die Dialoge zu Schmerz und Wirkung.
• Eine nicht gespeicherte Einstellung wirkt nicht mehr gespeichert.
</de-DE>
```

## 1.3.3 (versionCode 15)

1.3.2 never reached users: QA gave NO-GO after the tag, for #259. 1.3.3 ships the same three fixes, D190 (#237), D191
(#239) and D192 (#245), plus the #259 fix (D194). That fix keeps TalkBack's focus on a field when the keyboard opens, which
restores the expected behaviour, so it adds no new claim and the 1.3.2 text is reused byte for byte. `medical-reviewer`
(med-132) checked this exact text on 2026-11-19, and nothing it describes has changed since. It does not say "medically
reviewed" or "approved" (the clinician sign-off, T31, is open). The text is 497 of 500 characters.

```
<en-US>
Fixes on medication screens and with large text:
• "Medication taken": a successful log now clears an earlier "Couldn't save" message, so it no longer covers what you logged.
• Edit medication: Save with an empty name now brings Name into view, and TalkBack says "Enter a name."
• Very large text in landscape: the line you are typing stays above the keyboard in a migraine's details, when logging or editing a medication, and in Delete all data. If needed, the top bar steps aside while you type.
</en-US>
```

## 1.3.2 (versionCode 14)

The text covers `develop` f70b6450 since `v1.3.1`: D190 (#237), D191 (#239) and D192 (#245). `aso-seo-specialist` (aso-132)
drafted it. `medical-reviewer` (med-132) checked it on 2026-11-19 against f70b6450 and narrowed it to what the code does:
"Medication taken" is the screen's title (the Home link is "Log medication"); the first bullet names the "Couldn't save"
message; the second says Name is brought into view; and the top bar steps aside only "if needed", because the trigger is the
measured room, not a font size. It does not say "medically reviewed" or "approved" (the clinician sign-off, T31, is open). The
text is 497 of 500 characters.

```
<en-US>
Fixes on medication screens and with large text:
• "Medication taken": a successful log now clears an earlier "Couldn't save" message, so it no longer covers what you logged.
• Edit medication: Save with an empty name now brings Name into view, and TalkBack says "Enter a name."
• Very large text in landscape: the line you are typing stays above the keyboard in a migraine's details, when logging or editing a medication, and in Delete all data. If needed, the top bar steps aside while you type.
</en-US>
```

## 1.3.1 (versionCode 13)

The text covers `develop` 9075aff8 since `v1.3.0`: D182 (T64) and D189 (#238, T74). `medical-reviewer` (med-131)
checked the text on 2026-11-18 against 9075aff8 and narrowed it to what the code does: the keyboard bullet names the
four screens, the message bullet does not claim every message, and the larger buttons are only on Home during a
migraine and on "Medication taken" opened from it. The Undo limit (D182 (3)) is not announced. It does not say
"medically reviewed" or "approved" (the clinician sign-off, T31, is open). The text is 494 of 500 characters.

```
<en-US>
Easier with TalkBack and "Time to take action":
• Closing the keyboard in a migraine's details, when logging or editing a medication, or in Delete all data no longer moves the page or pulls TalkBack off the field you were typing in.
• Messages such as "Saved." now follow Android's "Time to take action" setting and pause while TalkBack or keyboard focus is on them.
• Between "Migraine started" and "Migraine ended", message buttons on Home and on "Medication taken" opened from it are larger.
</en-US>
```

## 1.3.0 (versionCode 12)

The text covers `develop` e46f2b22 since `v1.2.1`: D177, D178, D180, D181 and D183. T64 (D182) is not in 1.3.0.
`medical-reviewer` checked the text on 2026-11-16, word for word against e46f2b22; bullets 1 and 4 changed on its
verdict. `legal-finance-analyst` passed the privacy bullet. It does not say "medically reviewed" or "approved" (the
clinician sign-off, T31, is open). Fixes that need no action from users (D172 to D176) are not announced. The text is
494 of 500 characters.

```
<en-US>
New:
• The daily reminder, if held up more than an hour past its time, now arrives quietly.
• While you type a note or a medication name, the line you are typing stays above the keyboard and the top bar with Back stays in place.
• Clearer privacy wording: no internet permission, how Premium is bought, what Android's own backup may copy.
Fixes:
• A goal on the first setup screen now reads "Keep track of my medication days".
• After a failed save, the next save that works replaces the error.
</en-US>
```

## 1.2.1 (versionCode 11)

Replaces 1.2.0, which was tagged but never uploaded (D170). Users never saw 1.2.0. 1.2.1 also rewrote the in-app
Warning signs page to follow the NHS emergency and urgent lists (D171, #194), so the notes now say so. They were
written for 1.2.0 and changed after the `v1.2.1` tag: the copy of this file in the tag is the 1.2.0 text, and the owner
pastes the notes from `develop` at upload. `medical-reviewer` checked the text on 2026-11-11, word for word against the v1.2.1
code and BRD D168, D169 and D171. It does not say "medically reviewed" or "approved" (the clinician sign-off, T31, is
open). 1.2.1 also keeps the diary and reminders
across an update after "Clear storage" on Android 8.0 (#193, #189). That fix is not announced: it needs no action from
users. The text is 496 of 500 characters.

```
<en-US>
New:
• Doctor visit: set your next visit's date in Reminders. Two days before, Migrely reminds you to make a report for your doctor (Premium).
• Lock screen reminders no longer name a medication or say that you logged a migraine.
• Settings, Warning signs, now follows NHS lists: when to call your local emergency number and when to get urgent medical advice.
Fixes:
• A quick second tap on Remove in a tag's menu no longer selects what was under it.
• A message no longer covers the safety card.
</en-US>
```

## 1.2.0 (versionCode 10), not published

Superseded by 1.2.1 (D170): tagged `v1.2.0`, never uploaded. Kept for the record.

The doctor visit reminder (D168), private lock screen notifications (D169) and the fixes for #161 (D164) and
#166, #167 (D165).

```
<en-US>
New:
• Doctor visit: set your next visit's date in Reminders. Two days before, Migrely reminds you to make a report for your doctor. The Doctor report can cover the time since your last visit.
• Lock screen reminders no longer name a medication or say that you logged a migraine.
Fixes:
• A quick second tap on Remove in a custom tag's menu no longer selects what was under it.
• On the Migraine screen, a message no longer covers the safety card, and "Couldn't save" clears once a save works.
</en-US>
```

## 1.1.1 (versionCode 9)

The hotfix for Google's rejection of 1.0.1 (D166) and the safety card (D167).

```
<en-US>
Fixes:
• With no internet connection, Premium's buttons now tell you you're offline instead of opening Google Play.
• Restore purchases no longer says no purchases were found when you're offline.
• The safety card after a first pain of 10 now scrolls into view.
Migrely now checks whether the phone is online ("view network connections") before opening Google Play. It still has no internet permission.
</en-US>
```

## 1.1.0 (versionCode 8)

1.0.2 was tagged but never shipped, so 1.1.0's notes cover everything since 1.0.1.

```
<en-US>
Fixes and improvements:
• A quick double tap is far less likely to press a second button by mistake, on a new screen, in a dialog or as one closes.
• Screens change faster.
• The Premium page says that purchases need Google Play and an internet connection. Your diary works offline.
• Clearer wording in History's medication summary and the Doctor report.
• Fixes for the date picker, Insights, the app shortcut and Undo.
</en-US>
```

## 1.0.2 (versionCode 7)

```
<en-US>
Fixes and accessibility improvements:
• The date picker fits in landscape, and the Doctor report's dates can be picked at large text sizes.
• A purchase finished while the app was closed shows at once.
• Insights always shows the period you chose.
• Starting a migraine from the app shortcut always shows the migraine screen.
• Undo is no longer offered for a migraine deleted before the phone's clock was set back.
</en-US>
```

## 1.0.1 (versionCode 6)

The first Production release. Its notes listed the 1.0.1 hotfixes. Because this was the first release, they read
oddly and were left as they were, so that the review would not restart (D126).
