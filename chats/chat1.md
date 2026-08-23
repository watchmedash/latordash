# Dashlator multilingual translator app

_Started 2026-08-23 10:37 UTC_

---

## User

Design a mobile app for a translator for english,hindu,arabic,nepali and tagalog, must be clean and compact and with tts and fully offline and name it Dashlator, we can use Google ML Kit Translation API and more just as long as their offline and free

## User

Design a mobile app for a translator for english,hindu,arabic,nepali and tagalog, must be clean and compact and with tts and fully offline and name it Dashlator, we can use Google ML Kit Translation API and more just as long as their offline and free

## Assistant

I'll explore the design system first, then ask a few questions before building.

_[tool: list_files]_

_[tool: read_file]_

_[tool: read_file]_

Noted — I'll assume "Hindu" means **Hindi** (the language). A few calls before I build:

_[tool: ask_user]_

Form's up — waiting on your answers (audience, screens, nav, offline visibility, TTS). Once you submit I'll build the prototype in the Industry style.

## User

Answered — who: Migrant workers in the Gulf (Nepali/Hindi/Tagalog ↔ Arabic/English), Travellers needing quick phrase lookup, Frontline staff — clinics, HR, site supervisors, General-purpose consumer translator; screens: Text translate (main), Voice / speech input, Conversation mode (two-sided), Phrasebook / saved favorites, Offline language pack manager, History, Settings, Onboarding / first-run language pick, Camer…; input: Both equally; nav: Bottom tab bar; packs: Loud — download state, pack sizes, offline badge always visible; tts: Speak on both input and output; script: Toggle; variations…

## Assistant

_[tool: copy_starter_component]_

_[tool: grep]_

Building the prototype now — Industry tokens, one live phone with all nine screens reachable.

_[tool: delete_file]_

_[tool: dc_write]_

_[tool: ready_for_verification]_

Dashlator is up as a working prototype in the Industry style — all nine screens live in one phone: tabs, language pair swap and picker, seven real phrases across English/Hindi/Arabic/Nepali/Tagalog with romanization toggle, phrasebook starring, history logging, conversation turns, camera scan, pack manager (102 MB bundled, no network permission), and settings. Speak buttons call the real speech engine, so voices depend on what your machine has.

Two things worth flagging: I read "Hindu" as Hindi, and the phrase corpus is seven phrases I wrote — a real build needs a sourced corpus. Nepali TTS is designed for absence, since most devices ship no Nepali voice.

## User

let's remove nepali then if most device doesn't have it, replace it with whatever pakistanis language is if tts is available for that

## User

let's remove nepali then if most device doesn't have it, replace it with whatever pakistanis language is if tts is available for that

