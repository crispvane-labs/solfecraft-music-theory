#!/usr/bin/env python3
"""Cross-platform 6-runtime parity, JSON interop, manifest, PNG chunk, and zero-PII audit runner."""

import getpass
import json
import os
import re
import shutil
import struct
import subprocess
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PLATFORMS = os.path.join(ROOT, "platforms")


def resolve_java() -> str:
    jh = os.environ.get("JAVA_HOME", "").strip()
    if jh:
        cand = os.path.join(jh, "bin", "java")
        if os.path.isfile(cand) and os.access(cand, os.X_OK):
            return cand
    hb = "/opt/homebrew/opt/openjdk@21/bin/java"
    if os.path.isfile(hb) and os.access(hb, os.X_OK):
        return hb
    found = shutil.which("java")
    if found:
        return found
    raise FileNotFoundError("Unable to locate Java 17+ runtime")


JAVA_BIN = resolve_java()

EXPECTED_ROOT = "186440d4af16b315b20656ef899cd44eb0ed2bf1031df8884c8fae2eb027c7ff"
EXPECTED_PHASE1_PARITY = "H|B|D-Dur|ハ|嬰ヘ|crotchet|C-sharp half-diminished seventh|Đ7|1,6,15|5,9"
EXPECTED_PHASE2_PARITY = "Em|G/B|-9|36|7|F/A|Am7-D7-Gmaj7|MThd|Ta-ka-di-mi|Ti-ri-ti-ri|8/16|vi->ii"
EXPECTED_PHASE3_PARITY = "Distinction|M3|d4|dièse|AP5-85|P5+P8|ANON_CODE|2bps-4sys|.nopq|72,74,76,77|C-qtr|72->71,65->64"
EXPECTED_PHASE4_PARITY = "1 2 3 4 5 1'|beams-above|S r G m P d N|10|Sa-Ma(4:3)|16m-Sam1|72M-M15-0,1,4,5,7,8,11|53EDO-17k-385c|7D-Shur-150c-SCL|InSen-0,1,5,7,10-ハ|ar:RTL/Music:LTR|١٢٣"
EXPECTED_PHASE5_PARITY = "BT-145ms-EchoMute|3x2-0,2,3,4-HapticSilent|Tabletop-408/24/408dp|Stylus-B2.0-S+4-HubD|Wake45m-1200b|Commuter-4s-minor sixth|Widget-Due3-vii°7->I|UMP64-40903C00C0000000-N60"
EXPECTED_PHASE6_PARITY = "YIN-440Hz-M69-Tenor|Riyaz-98pct-2c-Meend2|WAV-75pct-64000s--2st|Trans-3bars-ii7-V7-Imaj7|FastMix-48kHz-192f-4.0ms-16KBSafe|Tuner-53EDO-17k--2c|Onset-3hits-GuardTouchMidi|MTM_LESSON_V1-2d-535b8a4bc7a8"
EXPECTED_PHASE7_PARITY = "YT-4ch-00:00--14.2LUFS-PeakSafe|MTM_STEM_V1-4b-af2d1948e58f|BlogHTML-2ideas-APA7Note1-Ref0|MTM_STUDY_BRIEF_V1-2t-Redacted1|Pelog7-120,270,540,670,790c-ICIP|FFT1024-F0:220Hz-H5:1100Hz-Ah|WerckIII-A415-696c-FB65:52,55,59,60|XR-960dp-56t-AC9AMU8E01-ANON_CODE"
EXPECTED_PHASE8_PARITY = "VTT-3cues-42ch-KidsSafe-WCAGAA|SafeEar-75dB-GainCap-6dB-ParentGateOK|KidsCurwen-DoMiSol-Pent5-AC9AMU2-ZeroAds|SchemaLD-FamilyTrue-AdSenseSafe-0Clickbait|MTM_SOCRATIC_V1-3hints-GroundTruthOK|OrffPentC-DropFB-RecBAGC-Uke1Finger|PDSong-Twinkle1761-ChildD4B4-SafeKeyD|TV10ft-DPad4-CoopQuiz-KoalaPlatypus-0PII"
EXPECTED_PHASE9_PARITY = "YTShorts-1080x1920-Safe864x1040-180s-YouthOK|CLSGuard-0.000-Buf24px-TFATSafe-APA7Note1|ICS-RFC5545-20mPlay5mRest-0AttendeePII|MTM_ABC_V1-4bars-K:C-AnchorOK-0PII|SwitchScan-2Key-1200ms-Debounce250ms-WCAG22|BandSwap-ConcertBb-ClarC-AltoG-HornF|Dalcroze-SeatedSafe-4cues-Stretch15m-Inclusive|PrintSVG-A4-8cards-InkSave-RFC6962OK"
EXPECTED_PHASE10_PARITY = "YTStudio-DubDuck-12dB-SNR14dB-Thumb1280x720-SynthNone|AdsDestOK-BlogSVG-600x160-ClampSans-APA7Note1-Ref0|MTM_GEMINI_RUBRIC_V1-FreeOnly-4q-PII0-ADMTransparent|WCAG257-NoDrag1Tap-48dpGap8dp-4slots-Undo8|GuidoHex3-GammaUt-Duet4bars-ContraryOK-0Par58|SabineRT60-36m3-0.48s-ClearSpeech-SafeVol70dB|WindStringSafe-Ratio1to1-Cap10m-BowWB_LH_UH-NonMed|CraftWheelSVG-A4-12Keys-Window7-InkSave-RFC6962OK"
EXPECTED_PHASE11_PARITY = "LyricIPA-PD1761-4syl-SolfegeDoReMi-NoMic|BeatCue-2HzFlashSafe-SRTVTT-14LUFS-KidsOK|OrchCheck-4parts-LowLimOK-0Cross-NonMed|A11yBlog-WCAG22AA-4p5to1-TFAT24px-APA7Note1|MTM_STUDY_PLAN_V1-FreeOnly-5d-0Halluc-PII0|RhythmPieSVG-A4-5frac-Dial3to2-RFC6962OK|FocusOrder-WCAG2411-5keys-NeutralUI-DeXOK|BeatFork-440Hz-M3Just-0.0HzPure-NoMic"
EXPECTED_PHASE12_PARITY = "BreathPhrase-PD1567-4bars-2Breath-NonMed-NoMic|AudioDesc-WCAG125-3cues-150WPM-14LUFS-KidsOK|HandSpan-Child7st-RevoiceOK-0Strain-NonMed|BlogFAQ-WCAG22AA-3QA-ClampSans-APA7Note1-AdsOK|MTM_QUIZ_VERIFY_V1-FreeOnly-1Key3Dist-0Halluc-PII0|DominoSVG-A4-12tiles-InkSave-RFC6962OK|CalmDisplay-WCAG233-AAA7to1-0Anim-EInkDeXOK|HarmSeries-A2_110Hz-H1to8-H7m31c-Safe75dB-NoMic"
EXPECTED_PHASE13_PARITY = "OrnamentLab-PD1720-4orn-TrillUpper-NoMic|SubSpeed-14CPS-2L42ch-Min1p5s-KidsOK|VoiceHint-V7toI-TiDo_FaMi-0Par58-Offline|BlogTOC-WCAG22AA-4sec-2min-APA7Note1-AdsOK|MTM_CURR_ALIGN_V1-FreeOnly-Grade1to5-0Drift-PII0|BingoSVG-A4-4x4_16cells-InkSave-RFC6962OK|SplitGuard-WCAG134-PortraitLand-48dp-NeutralUI|FretMath-650mm-Fret12_325mm-PythP5-NoMic"
EXPECTED_PHASE14_PARITY = "MetricMod-120to160BPM-4to3-NoMic|LoudGuard-14LUFS-m1p0dBTP-Fade50ms-KidsOK|ModalSwap-CMaj-4borrow-iv_bVI_bVII-Offline|BlogAlt-WCAG111-AltOK-CLS0-APA7Note1-AdsOK|MTM_MASTERY_V1-FreeOnly-85pct-4tier-PII0|LedgerSVG-A4-8strips-InkSave-RFC6962OK|ScaleGuard-WCAG144-200pct-Focus2px-NeutralUI|PipeMath-A440Hz-Open390mm-Stop195mm-NoMic"
EXPECTED_PHASE15_PARITY = "CompMeter-6_8vs3_4-2dotted-3plus3-NoMic|EndScreen-1920x1080-20sSafe-0Clickbait-KidsOK|SecDom-CMaj-3targets-V7ofV_vi_ii-Offline|BlogCrumb-WCAG248-3levels-CanonicalOK-APA7Note1-AdsOK|MTM_GENTLE_GOAL_V1-FreeOnly-0DarkPat-10mGoal-PII0|OstinatoSVG-A4-6cards-InkSave-RFC6962OK|TapCancel-WCAG252-UpEvent-UndoOK-NeutralUI|DecibelMath-1m80dB-2m74dB-4m68dB-Safe75dB-NoMic"
EXPECTED_PHASE16_PARITY = "Syncopate-4_4-UpbeatAmp-Tied4to1-NoMic|DescCheck-00_00-3ch10s-0Spam-KidsOK|ChromPred-CMin-4chords-bII6_ItFrGer6-Offline|BlogPrint-WCAG22AA-PrintCSS-ClampSans-APA7Note1-AdsOK|MTM_INCLUSIVE_V1-FreeOnly-Max20w-0Bias-PII0|ChordDeckSVG-A4-8cards-InkSave-RFC6962OK|TooltipGuard-WCAG1413-EscDismiss-TapOK-NeutralUI|PeriodMath-A440Hz-2p27ms-OctHalve-NoMic"
EXPECTED_PHASE17_PARITY = "Hemiola-3vs2-6eighths-BarSpan2-NoMic|CaptionSafe-4p5to1-Margin5pct-2Lines-KidsOK|CadenceLab-CMaj-5types-PAC_IAC_HC_DC_PC-Offline|BlogTable-WCAG131-ScopeCaption-ScrollX-APA7Note1-AdsOK|MTM_NOTE_SAFE_V1-FreeOnly-0Names-0Paths-PII0|SolfegeLadderSVG-A4-8strips-InkSave-RFC6962OK|TargetSize-WCAG258-48dpMin-Gap8dp-NeutralUI|WaveLenMath-A440Hz-0p78m-343ms-NoMic"
EXPECTED_PHASE18_PARITY = "DotRhythm-4_4-Dot1p5x-DblDot1p75x-NoMic|TitleLang-BCP47enAU-Max70ch-0AllCaps-KidsOK|SuspLab-CMaj-4types-43_98_76_23-Offline|BlogHead-WCAG246-1H1-NoSkip-APA7Note1-AdsOK|MTM_JARGON_V1-FreeOnly-GlossOK-0Unexplained-PII0|DynArtSVG-A4-8cards-InkSave-RFC6962OK|ErrPrev-WCAG334-ConfirmUndo-0AutoLoss-NeutralUI|CentMath-P5_3to2-701p96c-Plus1p96c-NoMic"
EXPECTED_PHASE19_PARITY = "TupletLab-3in2_0p67x-5in4_0p80x-NoMic|ThumbGuard-1280x720-4p5to1-Text20pct-KidsOK|PedalLab-CMaj-TonicC_DomG-4chords-Offline|BlogLink-WCAG244-0Generic-NoOpener-APA7Note1-AdsOK|MTM_ENCOURAGE_V1-FreeOnly-GrowthOK-0Shame-PII0|TempoDeckSVG-A4-8cards-InkSave-RFC6962OK|HelpGuard-WCAG326-ConsistentPos-Offline0Net-NeutralUI|TetRatio-2pow1_12-1p0595-A440_As466-NoMic"
EXPECTED_PHASE20_PARITY = "Anacrusis-4_4-Pickup1b-Final3b-NoMic|PlaylistGuard-EduCat-Seq8-Max3Tags-KidsOK|SeqLab-CMaj-Desc5ths-8chords-Offline|BlogQuote-WCAG22AA-BlockCite-APA7Note1-AdsOK|MTM_HANDOUT_V1-FreeOnly-PD1931OK-0PII|ClefDeckSVG-A4-8cards-InkSave-RFC6962OK|NoReEntry-WCAG337-LocalOnly-0Cloud-NeutralUI|FreqMidi-A440Hz-M69-C261p63-M60-NoMic"
EXPECTED_PHASE21_PARITY = "AsymMeter-5_8_3p2-7_8_2p2p3-NoMic|AudioSpec-48kHz-24bit-0Clip-KidsOK|Dia7Lab-CMaj-7chords-Maj7Min7Dom7HalfDim-Offline|BlogGloss-WCAG22AA-DL_DT_DD-APA7Note1-AdsOK|MTM_PACE_V1-FreeOnly-5to15m-Rest2m-0PII|IntDeckSVG-A4-8cards-InkSave-RFC6962OK|FocusClear-WCAG2411-16dpPad-0Obscured-NeutralUI|BpmMath-500ms_120BPM-1000ms_60BPM-NoMic"
EXPECTED_PHASE22_PARITY = "BackbeatLab-4_4_B2B4-6_8_B1B4-NoMic|VideoSpec-1080p-30fps-8Mbps-KidsOK|InvLab-CMaj-Root53-First6-Sec64-Offline|BlogCode-WCAG22AA-PreCode-ScrollX-APA7Note1-AdsOK|MTM_WARMUP_V1-FreeOnly-3m10m2m-0PII|ModeDeckSVG-A4-8cards-InkSave-RFC6962OK|LiveReg-WCAG413-Polite-0FocusSteal-NeutralUI|OctaveMath-C4_261p63-C5_523p25-A3_220-NoMic"
EXPECTED_PHASE23_PARITY = "SwingLab-Straight50pct-Triplet67pct-NoMic|MonoCompat-Corr0p85-0PhaseInv-KidsOK|KeyPairLab-CMaj-RelAMin0Acc-ParCMin3b-Offline|BlogSkip-WCAG22AA-SkipToMain-APA7Note1-AdsOK|MTM_SIGHT_V1-FreeOnly-3TierRamp-0PII|KeySigDeckSVG-A4-8cards-InkSave-RFC6962OK|InputGuard-WCAG331-LabelErr-0ColorOnly-NeutralUI|RatioMath-P8_2to1-P5_3to2-P4_4to3-M3_5to4-NoMic"
EXPECTED_PHASE24_PARITY = "PolyGrid-3vs2_LCM6-4vs3_LCM12-NoMic|EndFade-2sOut-0LoudJump-16x9Safe-KidsOK|PentaBlues-CMaj5-AMinBlues6_b5Eb-Offline|BlogFig-WCAG22AA-LazyDims-APA7Note1-AdsOK|MTM_EARSET_V1-FreeOnly-4IntSet-0PII|RhythmRestSVG-A4-8cards-InkSave-RFC6962OK|TitleGuard-WCAG242-UniqueTitle-0EmptyH-NeutralUI|SubdivMs-120BPM-Q500-E250-S125-NoMic"
EXPECTED_PHASE25_PARITY = "MeterShift-3_4to4_4-7Beats-NoMic|NoiseFloor-m60dBFS-Trim1s-KidsOK|SymScale-WT6-OctDim8-Offline|BlogLang-WCAG311-enAU-LinearDOM-APA7Note1-AdsOK|MTM_MILESTONE_V1-FreeOnly-D1_3_7_14-0PII|CadenceDeckSVG-A4-8cards-InkSave-RFC6962OK|NonTextUI-WCAG1411-4p2to1-0HiddenBorder-NeutralUI|OvertoneCents-H2_1200-H3_1902-H4_2400-H5_2786-NoMic"
EXPECTED_PHASE26_PARITY = "DotQtrPulse-9_8_3b-12_8_4b-NoMic|DcOffset-0p00-m1p0dBTP-48kHz-KidsOK|AugDimLab-CAug_4p4-CDim_3p3-Offline|BlogTime-WCAG22AA-ISO8601-APA7Note1-AdsOK|MTM_REP_V1-FreeOnly-30_30_40-0PII|OrnDeckSVG-A4-8cards-InkSave-RFC6962OK|TapAlt-WCAG251-SingleTap-0PinchLock-NeutralUI|TetCents-m2_100-M3_400-P5_700-P8_1200-NoMic"
EXPECTED_PHASE27_PARITY = "CutTime-4_4_4q-2_2_2h-NoMic|LraSpec-m14LUFS-LRA6p5LU-KidsOK|SusAddLab-Csus2-Csus4-Cadd9-Offline|BlogAbbr-WCAG314-AbbrTitle-APA7Note1-AdsOK|MTM_PROG_V1-FreeOnly-I_V_vi_IV-0PII|FormDeckSVG-A4-8cards-InkSave-RFC6962OK|KeyTrap-WCAG214-RemapOK-0BrowserTrap-NeutralUI|PitchCal-A415_m101c-A440_0c-A442_p8c-NoMic"
EXPECTED_PHASE28_PARITY = "TripFeel-Straight50-Trip33-Shuf67-NoMic|DlgLufs-m14LUFS-m1dBTP-Clr18dB-KidsOK|SixthLab-C6_0479-Cm6_0379-Offline|BlogLand-WCAG131-MainArtNav-APA7Note1-AdsOK|MTM_CADENCE_V1-FreeOnly-PAC_IAC_HC_DC-0PII|InvDeckSVG-A4-8cards-InkSave-RFC6962OK|TimeGuard-WCAG221-Pause10x-0AutoExp-NeutralUI|SemiFreq-C4_261p63-E4_329p63-G4_392p00-NoMic"
EXPECTED_PHASE29_PARITY = "OffBeat-4_4-Slots1357-300ms-NoMic|IntroTrim-m14LUFS-Lead500ms-Tail1000ms-KidsOK|NinthLab-Cmaj9-Cm9-C9-Offline|BlogMeas-WCAG247-75ch-APA7Note1-AdsOK|MTM_KEYSIG_V1-FreeOnly-C0_G1s_D2s_F1b-0PII|DegDeckSVG-A4-8cards-InkSave-RFC6962OK|TabOrder-WCAG243-Seq0-0PosTab-NeutralUI|OctRatio-A2_110-A3_220-A4_440-A5_880-NoMic"
EXPECTED_PHASE30_PARITY = "DotEighth-3to1-375ms125ms-120BPM-NoMic|Headroom-m1dBTP-0Clips-m14LUFS-KidsOK|TriSub-G7_Db7-SharedBF-6st-Offline|BlogPart-WCAG312-LangItDe-APA7Note1-AdsOK|MTM_MODE_V1-FreeOnly-IonDorMixAeo-0PII|QualDeckSVG-A4-8cards-InkSave-RFC6962OK|TxtSpace-WCAG1412-1p5LH-0Clip-NeutralUI|FifthBeat-G4_392p00-Just392p44-0p89Hz-m2c-NoMic"
EXPECTED_PHASE31_PARITY = "DblDot-7to1-875ms125ms-120BPM-NoMic|SmpRate-48kHz-24bit-0Alias-KidsOK|AltDom-G7b9-G7s9-G7s5-Offline|BlogCite-WCAG131-CiteTag-APA7Note1-AdsOK|MTM_INV_V1-FreeOnly-R53_F6_S64-0PII|MeterDeckSVG-A4-8cards-InkSave-RFC6962OK|MotAlt-WCAG254-0ShakeOnly-TapOK-NeutralUI|ThirdBeat-E4_329p63-Just327p03-10p38Hz-p14c-NoMic"
EXPECTED_PHASE32_PARITY = "QuinSep-5in4_100ms-4in4_125ms-120BPM-NoMic|StBal-0p0dB-Corr0p90-m14LUFS-KidsOK|QuartQuint-C4th_0510-C5th_0714-Offline|BlogDet-WCAG412-DetSum-APA7Note1-AdsOK|MTM_INTQUAL_V1-FreeOnly-m3M3P4P5-0PII|ArticDeckSVG-A4-8cards-InkSave-RFC6962OK|FocApp-WCAG2413-2dp-4p8to1-NeutralUI|FourthBeat-F4_349p23-Just348p83-1p18Hz-p2c-NoMic"
EXPECTED_PHASE33_PARITY = "CrossRhy-4v3_12p-5v3_15p-NoMic|CrestGrd-12dB-m1dBTP-m14LUFS-KidsOK|UpStruct-DoverC_s11-FsoverC_6st-Offline|BlogDfn-WCAG313-DfnId-APA7Note1-AdsOK|MTM_SCALE_V1-FreeOnly-MajNatHarMel-0PII|ClefRefSVG-A4-8cards-InkSave-RFC6962OK|Reflow320-WCAG1410-0HorizScr-NeutralUI|Min3Beat-Eb4_311p13-Just313p95-14p12Hz-m16c-NoMic"
EXPECTED_PHASE34_PARITY = "MetGrid-6_8x6-9_8x9-NoMic|SibGrd-5to8kHz-m18dB-m14LUFS-KidsOK|Drop2Lab-Cmaj7_G3C4E4B4-16st-Offline|BlogKbd-WCAG131-KbdTag-APA7Note1-AdsOK|MTM_TRIAD_V1-FreeOnly-MajMinDimAug-0PII|KeyCircSVG-A4-8cards-InkSave-RFC6962OK|FocVis-WCAG2412-0Overlap-100Vis-NeutralUI|Maj6Beat-A4_440p00-Just436p04-11p87Hz-p16c-NoMic"
EXPECTED_PHASE35_PARITY = "CompDot-12_8x12-4_4x8-NoMic|RumbGrd-HPF80Hz-m36dB-m14LUFS-KidsOK|Drop3Lab-Cmaj7_E3C4G4B4-19st-Offline|BlogSamp-WCAG131-SampTag-APA7Note1-AdsOK|MTM_SEVENTH_V1-FreeOnly-MajMinDomHd-0PII|IntRefSVG-A4-8cards-InkSave-RFC6962OK|DragAlt-WCAG257-0DragOnly-Tap100-NeutralUI|Min6Beat-Ab4_415p30-Just418p60-16p48Hz-m14c-NoMic"
EXPECTED_PHASE36_PARITY = "AllaBrv-2_2x4-3_2x6-NoMic|PopGrd-120Hz-m24dB-m14LUFS-KidsOK|RootlessA-Cmaj9_E4G4B4D5-10st-Offline|BlogVar-WCAG131-VarTag-APA7Note1-AdsOK|MTM_CADTYPE_V1-FreeOnly-AuthPlagHalfDec-0PII|TempoRefSVG-A4-8cards-InkSave-RFC6962OK|TgtSpc-WCAG258-48dpMin-8dpGap-NeutralUI|Maj2Beat-D4_293p66-Just294p33-5p31Hz-m4c-NoMic"
EXPECTED_PHASE37_PARITY = "OddSub-5_4_3p2-7_4_4p3-NoMic|RevGrd-RT60_0p40s-DRR12dB-m14LUFS-KidsOK|RootlessB-Cmaj9_B3D4E4G4-8st-Offline|BlogMark-WCAG143-MarkTag-APA7Note1-AdsOK|MTM_RHYGRID_V1-FreeOnly-W_H_Q_E-0PII|DynRefSVG-A4-8cards-InkSave-RFC6962OK|HelpLoc-WCAG326-4TabsFixed-0Net-NeutralUI|Maj7Beat-B4_493p88-Just490p55-26p68Hz-p12c-NoMic"
EXPECTED_PHASE38_PARITY = "AddMet-9_8_2223-11_8_3332-NoMic|DuckGrd-m12dB-Atk30ms-Rel250ms-KidsOK|ShellLab-Cmaj7_C3E3B3-C7_C3E3Bb3-Offline|BlogQuote-WCAG131-QuoteCite-APA7Note1-AdsOK|MTM_SCALDEG_V1-FreeOnly-1_3_5_7-0PII|ExprRefSVG-A4-8cards-InkSave-RFC6962OK|RedEnt-WCAG337-0Retype-0Cloud-NeutralUI|Min7Beat-Bb4_466p16-Just470p93-23p81Hz-m18c-NoMic"
EXPECTED_FIRST50_PARITY = "P1Inst16-VSCO2_CC0-FluidR3_MIT-68MBcap-SafeSPL|P2OffAI12-BasicPitch_Apache2-RAMOnly-0Net-36MBcap|P3PDScore16-OpenScore_CC0-Bach371-RFC6962OK-24MBcap|P4Acoust6-IR4_RT60_0p35to3p40s-JustAB-EQ6-m14LUFS"
EXPECTED_FINAL46_PARITY = "P4Part2_6-TimbreGrooveSPL-8MBcap-m14LUFS|P5Engrave12-SMuFL_OFL11-Braille-Charts-10p5MBcap|P6Dict12-20LangIPA-NeutralExams-8p5MBcap|P7HubUX10-WCAG22AA-MIDI2-TalkBack-5p5MBcap|P8Gov6-OpenLicenses-PrintPDF-16KB-400of400"


def assert_true(cond: bool, msg: str) -> None:
    if not cond:
        raise AssertionError(msg)


def verify_six_runtime_roots() -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_ets = os.path.join(PLATFORMS, "harmonyos-next/UniversalSnippetVaultBridge.ets")

    pwa_root = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computeVaultMerkleRootHex, defaultStarterSnippets } from './src/vault_codec.mjs'; const r = await computeVaultMerkleRootHex(defaultStarterSnippets()); console.log(r.rootHashHex);",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_root == EXPECTED_ROOT, f"PWA root mismatch: {pwa_root}")

    ext_root = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computeVaultMerkleRoot, starterSnippets } from './src/theory_core.mjs'; console.log(await computeVaultMerkleRoot(starterSnippets()));",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_root == EXPECTED_ROOT, f"WebExtension root mismatch: {ext_root}")

    jvm_out = subprocess.check_output(
        [JAVA_BIN, "-cp", os.path.join(java_dir, "out"), "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli"],
        text=True,
    )
    m = re.search(r"JVM_STARTER_VAULT_MERKLE_ROOT=([0-9a-f]{64})", jvm_out)
    assert_true(m is not None and m.group(1) == EXPECTED_ROOT, f"JVM root mismatch: {jvm_out}")

    tmp_mts = "/tmp/mtm_harmony_audit.mts"
    shutil.copyfile(harmony_ets, tmp_mts)
    harmony_root = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ UniversalSnippetVaultBridge }} from '{tmp_mts}'; console.log(UniversalSnippetVaultBridge.computeMerkleRootHex(UniversalSnippetVaultBridge.starterSnippets()));",
        ],
        text=True,
    ).strip()
    assert_true(harmony_root == EXPECTED_ROOT, f"HarmonyOS NEXT root mismatch: {harmony_root}")

    xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.platform.CrossPlatformContractsTest.xml",
    )
    assert_true(os.path.isfile(xml_path), f"Missing Kotlin XML report: {xml_path}")
    txt = open(xml_path, "r", encoding="utf-8").read()
    km = re.search(r"KOTLIN_STARTER_VAULT_MERKLE_ROOT=([0-9a-f]{64})", txt)
    assert_true(km is not None and km.group(1) == EXPECTED_ROOT, "Kotlin root hash missing or mismatched in XML")

    swift_txt = open(os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/UniversalSnippetVault.swift"), encoding="utf-8").read()
    assert_true('formatVersion = "MTM_SNIPPET_VAULT_V1"' in swift_txt, "Swift formatVersion mismatch")


def verify_cross_runtime_json_interop() -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")

    pwa_json = subprocess.check_output(
        ["node", "--input-type=module", "-e", "import { encodeVault, defaultStarterSnippets } from './src/vault_codec.mjs'; process.stdout.write(await encodeVault(defaultStarterSnippets()));"],
        cwd=pwa_dir,
        text=True,
    )
    ext_json = subprocess.check_output(
        ["node", "--input-type=module", "-e", "import { encodePortableVault, starterSnippets } from './src/theory_core.mjs'; process.stdout.write(await encodePortableVault(starterSnippets()));"],
        cwd=ext_dir,
        text=True,
    )
    java_json = subprocess.check_output(
        [JAVA_BIN, "-cp", os.path.join(java_dir, "out"), "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli", "--export"],
        text=True,
    )

    files = {
        "pwa": "/tmp/mtm_interop_pwa.json",
        "webext": "/tmp/mtm_interop_webext.json",
        "java": "/tmp/mtm_interop_java.json",
    }
    open(files["pwa"], "w", encoding="utf-8").write(pwa_json)
    open(files["webext"], "w", encoding="utf-8").write(ext_json)
    open(files["java"], "w", encoding="utf-8").write(java_json)

    # Verify Java accepts both PWA and WebExtension exports
    for label in ("pwa", "webext", "java"):
        out = subprocess.check_output(
            [JAVA_BIN, "-cp", os.path.join(java_dir, "out"), "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli", "--verify", files[label]],
            text=True,
        )
        assert_true(f"VERIFIED_OK root={EXPECTED_ROOT}" in out, f"Java failed verifying {label}: {out}")

    # Verify PWA accepts WebExt & Java JSONs
    subprocess.check_call(
        [
            "node", "--input-type=module", "-e",
            f"import fs from 'node:fs'; import {{ decodeAndVerifyVault }} from './src/vault_codec.mjs'; for (const p of ['{files['webext']}', '{files['java']}']) {{ const r = await decodeAndVerifyVault(fs.readFileSync(p, 'utf8')); if (r.merkleRootHex !== '{EXPECTED_ROOT}' || r.snippets.length !== 3) throw new Error('PWA interop fail ' + p); }}",
        ],
        cwd=pwa_dir,
    )

    # Verify WebExtension accepts PWA & Java JSONs
    subprocess.check_call(
        [
            "node", "--input-type=module", "-e",
            f"import fs from 'node:fs'; import {{ decodeAndVerifyPortableVault }} from './src/theory_core.mjs'; for (const p of ['{files['pwa']}', '{files['java']}']) {{ const r = await decodeAndVerifyPortableVault(fs.readFileSync(p, 'utf8')); if (r.merkleRootHex !== '{EXPECTED_ROOT}' || r.snippets.length !== 3) throw new Error('WebExt interop fail ' + p); }}",
        ],
        cwd=ext_dir,
    )


def verify_png_clean(path: str) -> tuple[int, int, int]:
    data = open(path, "rb").read()
    assert_true(data[:8] == b"\x89PNG\r\n\x1a\n", f"Bad PNG signature: {path}")
    off = 8
    chunks = []
    width = height = color_type = -1
    while off + 12 <= len(data):
        length = struct.unpack(">I", data[off:off + 4])[0]
        ctype = data[off + 4:off + 8].decode("ascii", errors="strict")
        chunks.append(ctype)
        if ctype == "IHDR":
            width, height, bit_depth, color_type = struct.unpack(">IIBB", data[off + 8:off + 18])
            assert_true(bit_depth == 8, f"Expected 8-bit PNG in {path}, got {bit_depth}")
        off += 12 + length
    assert_true(chunks[0] == "IHDR" and chunks[-1] == "IEND", f"Invalid PNG frame: {path}")
    assert_true(all(c in ("IHDR", "IDAT", "IEND") for c in chunks), f"Unexpected metadata chunks {chunks} in {path}")
    return width, height, color_type


def verify_store_submission_kit() -> None:
    gradle_txt = open(os.path.join(ROOT, "app/build.gradle.kts"), encoding="utf-8").read()
    assert_true('versionName = "1.0.0"' in gradle_txt, "Android versionName must be 1.0.0")
    assert_true("compileSdk = 36" in gradle_txt and "targetSdk = 36" in gradle_txt, "Android SDK targets must be 36")

    play_dir = os.path.join(ROOT, "store-assets/google-play")
    cws_dir = os.path.join(PLATFORMS, "webextension-mv3/store-assets")
    expected_assets = [
        (play_dir, "icon-512x512.png", 512, 512, 6, False),
        (play_dir, "feature-graphic-1024x500.png", 1024, 500, 2, False),
        (play_dir, "phone-1-midnight-fastmixer-onset-1080x1920.png", 1080, 1920, 2, True),
        (play_dir, "phone-2-sheet-pitch-curriculum-1080x1920.png", 1080, 1920, 2, True),
        (play_dir, "phone-3-dyslexia-riyaz-transcription-1080x1920.png", 1080, 1920, 2, True),
        (play_dir, "phone-4-eink-wav-microtonal-tuner-1080x1920.png", 1080, 1920, 2, True),
        (play_dir, "tablet7-1-harmony-and-tools-1200x1920.png", 1200, 1920, 2, True),
        (play_dir, "tablet7-2-pedagogy-and-rhythm-1200x1920.png", 1200, 1920, 2, True),
        (play_dir, "tablet10-1-foldable-tabletop-studio-1920x1200.png", 1920, 1200, 2, True),
        (play_dir, "tablet10-2-global-musicology-and-vault-1920x1200.png", 1920, 1200, 2, True),
        (cws_dir, "cws-screenshot-1-popup-and-vault-1280x800.png", 1280, 800, 2, True),
        (cws_dir, "cws-screenshot-2-six-phase-parity-1280x800.png", 1280, 800, 2, True),
        (cws_dir, "cws-small-promo-tile-440x280.png", 440, 280, 2, False),
        (cws_dir, "cws-marquee-promo-tile-1400x560.png", 1400, 560, 2, False),
    ]
    for folder, fname, exp_w, exp_h, exp_ct, check_ratio in expected_assets:
        p = os.path.join(folder, fname)
        assert_true(os.path.isfile(p), f"Missing store asset: {p}")
        sz = os.path.getsize(p)
        assert_true(0 < sz < 1_048_576, f"Store asset {fname} exceeds 1 MiB cap: {sz}")
        w, h, ct = verify_png_clean(p)
        assert_true((w, h, ct) == (exp_w, exp_h, exp_ct), f"Asset spec mismatch for {fname}: got {(w, h, ct)} expected {(exp_w, exp_h, exp_ct)}")
        if check_ratio:
            ratio = max(w, h) / min(w, h)
            assert_true(ratio <= 2.0, f"Screenshot aspect ratio > 2:1 for {fname}: {ratio:.2f}")

    listing_md = open(os.path.join(play_dir, "GOOGLE_PLAY_LISTING_COPY.md"), encoding="utf-8").read()
    blocks = re.findall(r"```text\n(.*?)\n```", listing_md, re.DOTALL)
    assert_true(len(blocks) >= 3, "Missing title/short/full text blocks in GOOGLE_PLAY_LISTING_COPY.md")
    title_s, short_s, full_s = blocks[0].strip(), blocks[1].strip(), blocks[2].strip()
    assert_true(len(title_s) <= 30, f"Play title exceeds 30 chars: {len(title_s)}")
    assert_true(len(short_s) <= 80, f"Play short description exceeds 80 chars: {len(short_s)}")
    assert_true(len(full_s) <= 4000, f"Play full description exceeds 4000 chars: {len(full_s)}")
    assert_true(os.path.isfile(os.path.join(ROOT, "docs/PRIVACY_POLICY_ZERO_PII.md")), "Missing PRIVACY_POLICY_ZERO_PII.md")
    assert_true(os.path.isfile(os.path.join(ROOT, "docs/STORE_COMPLIANCE_AND_DATA_SAFETY_V28.md")), "Missing STORE_COMPLIANCE_AND_DATA_SAFETY_V28.md")
    assert_true(os.path.isfile(os.path.join(ROOT, "docs/MASTER_PLAN_WORKFLOW_2026.md")), "Missing MASTER_PLAN_WORKFLOW_2026.md")
    assert_true(os.path.isfile(os.path.join(ROOT, "docs/STORE_READINESS_KIT_STEP9.md")), "Missing STORE_READINESS_KIT_STEP9.md")
    assert_true(os.path.isfile(os.path.join(ROOT, "docs/ROADMAP_STATUS_V34.md")), "Missing ROADMAP_STATUS_V34.md")
    assert_true(os.path.isfile(os.path.join(ROOT, "docs/STORE_COMPLIANCE_AND_DATA_SAFETY_V34.md")), "Missing STORE_COMPLIANCE_AND_DATA_SAFETY_V34.md")
    assert_true(os.path.isfile(os.path.join(ROOT, "app/gradle.lockfile")), "Missing pinned app/gradle.lockfile")


def verify_manifests_and_assets() -> None:
    cws_manifest = json.load(open(os.path.join(PLATFORMS, "webextension-mv3/manifest.json"), encoding="utf-8"))
    assert_true(cws_manifest["manifest_version"] == 3, "Chrome MV3 version check failed")
    assert_true("author" not in cws_manifest, "Deprecated author key present in Chrome manifest.json")
    assert_true(len(cws_manifest["description"]) <= 132, "Chrome description > 132 chars")
    assert_true(cws_manifest.get("permissions") == ["storage"], "Unexpected Chrome permissions")
    assert_true(cws_manifest.get("incognito") == "split", "Missing incognito split mode")

    ff_manifest = json.load(open(os.path.join(PLATFORMS, "webextension-mv3/manifest.firefox.json"), encoding="utf-8"))
    assert_true("gecko" in ff_manifest.get("browser_specific_settings", {}), "Firefox gecko settings missing")

    pwa_manifest = json.load(open(os.path.join(PLATFORMS, "pwa-universal-snippet-vault/manifest.webmanifest"), encoding="utf-8"))
    assert_true(pwa_manifest.get("display") == "standalone", "PWA display mode must be standalone")
    pwa_srcs = [i.get("src") for i in pwa_manifest.get("icons", [])]
    assert_true("./icons/icon-192.png" in pwa_srcs and "./icons/icon-512.png" in pwa_srcs, "PWA PNG icons missing in manifest")

    for p in (
        os.path.join(PLATFORMS, "webextension-mv3/icons/icon16.png"),
        os.path.join(PLATFORMS, "webextension-mv3/icons/icon48.png"),
        os.path.join(PLATFORMS, "webextension-mv3/icons/icon128.png"),
        os.path.join(PLATFORMS, "pwa-universal-snippet-vault/icons/icon-192.png"),
        os.path.join(PLATFORMS, "pwa-universal-snippet-vault/icons/icon-512.png"),
    ):
        verify_png_clean(p)

    flatpak = json.load(open(os.path.join(PLATFORMS, "desktop-posix-jvm/packaging/org.solfecraft.MusicTheory.flatpak.json"), encoding="utf-8"))
    assert_true(flatpak.get("app-id") == "org.solfecraft.MusicTheory", "Flatpak app-id must use neutral org.solfecraft.MusicTheory")
    finish_args = flatpak.get("finish-args", [])
    assert_true("--share=network" not in finish_args, "Flatpak must not request network access")
    assert_true("--device=all" not in finish_args, "Flatpak must not request overly broad --device=all")
    assert_true(isinstance(flatpak.get("modules"), list) and len(flatpak["modules"]) > 0, "Flatpak modules missing")

    harmony_dir = os.path.join(PLATFORMS, "harmonyos-next")
    harmony_mod = json.load(open(os.path.join(harmony_dir, "module.json5"), encoding="utf-8"))
    assert_true(harmony_mod["module"].get("requestPermissions") == [], "HarmonyOS NEXT module must have zero permissions")
    assert_true(os.path.isfile(os.path.join(harmony_dir, "ets/entryability/EntryAbility.ets")), "Missing EntryAbility.ets")
    assert_true(os.path.isfile(os.path.join(harmony_dir, "ets/pages/Index.ets")), "Missing Index.ets")
    assert_true(os.path.isfile(os.path.join(harmony_dir, "resources/base/profile/main_pages.json")), "Missing main_pages.json")
    verify_store_submission_kit()


def _load_sensitive_developer_tokens() -> set[str]:
    dyn_tokens: set[str] = set()
    generic_ci_users = {"runner", "root", "ubuntu", "github", "actions", "vscode", "admin", "user", "nobody"}
    cur_user = (os.environ.get("USER") or getpass.getuser() or "").strip()
    if cur_user and len(cur_user) >= 3 and cur_user.lower() not in generic_ci_users:
        dyn_tokens.add(cur_user.lower())
    local_attr_path = os.path.join(PLATFORMS, "webextension-mv3/store-attribution.local.json")
    if os.path.isfile(local_attr_path):
        try:
            attr = json.load(open(local_attr_path, "r", encoding="utf-8"))
            dev_name = str(attr.get("developerName", "")).strip()
            dev_email = str(attr.get("developerEmail", "")).strip()
            for word in dev_name.split():
                if len(word) >= 4:
                    dyn_tokens.add(word.lower())
            if "@" in dev_email:
                local_part = dev_email.split("@", 1)[0].strip()
                if len(local_part) >= 4:
                    dyn_tokens.add(local_part.lower())
                dyn_tokens.add(dev_email.lower())
        except Exception:
            pass
    return dyn_tokens


def verify_security_and_zero_pii() -> None:
    scan_roots = [
        os.path.join(ROOT, "app/src/main"),
        os.path.join(ROOT, "docs"),
        os.path.join(ROOT, "platforms"),
        os.path.join(ROOT, "store-assets"),
    ]
    banned_icon_re = re.compile(r"Icons\.Filled\.(VolumeUp|FactCheck|Send|List|ArrowBack|ArrowForward)\b")
    net_re = re.compile(r"(HttpURLConnection|OkHttp|Retrofit|WebView|java\.net\.URL)")
    local_user_re = re.compile(r"/Users" + r"/(?!sample/|tester/|dev/|admin/)[A-Za-z0-9._-]+", re.IGNORECASE)
    devconsole_url_re = re.compile(r"webstore/" + r"devconsole", re.IGNORECASE)

    dyn_tokens = _load_sensitive_developer_tokens()
    pii_re = (
        re.compile("|".join(re.escape(t) for t in sorted(dyn_tokens)), re.IGNORECASE)
        if dyn_tokens
        else None
    )

    for base in scan_roots:
        for dirpath, dirnames, filenames in os.walk(base):
            dirnames[:] = [d for d in dirnames if d not in (".build", "dist", "out", ".git")]
            for fname in filenames:
                if " (1)" in fname or " (2)" in fname:
                    raise AssertionError(f"Google Drive conflict file detected: {os.path.join(dirpath, fname)}")
                if fname == "store-attribution.local.json":
                    continue
                fpath = os.path.join(dirpath, fname)
                if fname.endswith((".png", ".jar", ".class", ".zip", ".webp", ".ttf", ".otf")):
                    continue
                txt = open(fpath, "r", encoding="utf-8", errors="ignore").read()
                if local_user_re.search(txt):
                    raise AssertionError(f"Local OS username/path leaked in {fpath}")
                if devconsole_url_re.search(txt):
                    raise AssertionError(f"Private Dev Console URL leaked in {fpath}")
                if pii_re is not None and pii_re.search(txt):
                    raise AssertionError(f"Developer PII leaked inside Git-tracked source tree in {fpath}")
                if fpath.startswith(os.path.join(ROOT, "app/src/main")):
                    if banned_icon_re.search(txt):
                        raise AssertionError(f"Deprecated Material icon in {fpath}")
                    if net_re.search(txt):
                        raise AssertionError(f"Disallowed network client in {fpath}")


def verify_phase1_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p1_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase1PedagogyBridge.ets")

    pwa_p1 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase1ParityVector } from './src/phase1_pedagogy.mjs'; console.log(computePhase1ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p1 == EXPECTED_PHASE1_PARITY, f"PWA Phase 1 parity mismatch: {pwa_p1}")

    ext_p1 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase1ParityVector } from './src/theory_core.mjs'; console.log(computePhase1ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p1 == EXPECTED_PHASE1_PARITY, f"WebExtension Phase 1 parity mismatch: {ext_p1}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase1-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE1_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE1_PARITY, f"JVM Phase 1 parity mismatch: {jvm_out}")

    tmp_p1_mts = "/tmp/mtm_p1_harmony_audit.mts"
    shutil.copyfile(harmony_p1_ets, tmp_p1_mts)
    harmony_p1 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase1PedagogyBridge }} from '{tmp_p1_mts}'; console.log(Phase1PedagogyBridge.computePhase1ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p1 == EXPECTED_PHASE1_PARITY, f"HarmonyOS Phase 1 parity mismatch: {harmony_p1}")

    swift_p1_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase1PedagogyCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase1ParityVector()" in swift_p1_txt and "Đ7" in swift_p1_txt, "Swift Phase 1 contract missing")

    p1_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase1PedagogyEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p1_xml_path):
        assert_true(os.path.isfile(p1_xml_path), f"Missing Kotlin Phase 1 XML report: {p1_xml_path}")
        p1_xml_txt = open(p1_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE1_PARITY=([^<\n]+)", p1_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE1_PARITY, f"Kotlin Phase 1 parity mismatch in XML: {p1_xml_path}")


def verify_phase2_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p2_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase2SongwritingBridge.ets")

    pwa_p2 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase2ParityVector } from './src/phase2_songwriting.mjs'; console.log(computePhase2ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p2 == EXPECTED_PHASE2_PARITY, f"PWA Phase 2 parity mismatch: {pwa_p2}")

    ext_p2 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase2ParityVector } from './src/theory_core.mjs'; console.log(computePhase2ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p2 == EXPECTED_PHASE2_PARITY, f"WebExtension Phase 2 parity mismatch: {ext_p2}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase2-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE2_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE2_PARITY, f"JVM Phase 2 parity mismatch: {jvm_out}")

    tmp_p2_mts = "/tmp/mtm_p2_harmony_audit.mts"
    shutil.copyfile(harmony_p2_ets, tmp_p2_mts)
    harmony_p2 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase2SongwritingBridge }} from '{tmp_p2_mts}'; console.log(Phase2SongwritingBridge.computePhase2ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p2 == EXPECTED_PHASE2_PARITY, f"HarmonyOS Phase 2 parity mismatch: {harmony_p2}")

    swift_p2_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase2SongwritingCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase2ParityVector()" in swift_p2_txt and "builtInTuningCount = 36" in swift_p2_txt, "Swift Phase 2 contract missing")

    p2_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase2SongwritingEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p2_xml_path):
        assert_true(os.path.isfile(p2_xml_path), f"Missing Kotlin Phase 2 XML report: {p2_xml_path}")
        p2_xml_txt = open(p2_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE2_PARITY=([^<\n]+)", p2_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE2_PARITY, f"Kotlin Phase 2 parity mismatch in XML: {p2_xml_path}")


def verify_phase3_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p3_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase3ExamsBrailleBridge.ets")

    pwa_p3 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase3ParityVector } from './src/phase3_exams_braille.mjs'; console.log(computePhase3ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p3 == EXPECTED_PHASE3_PARITY, f"PWA Phase 3 parity mismatch: {pwa_p3}")

    ext_p3 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase3ParityVector } from './src/theory_core.mjs'; console.log(computePhase3ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p3 == EXPECTED_PHASE3_PARITY, f"WebExtension Phase 3 parity mismatch: {ext_p3}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase3-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE3_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE3_PARITY, f"JVM Phase 3 parity mismatch: {jvm_out}")

    tmp_p3_mts = "/tmp/mtm_p3_harmony_audit.mts"
    shutil.copyfile(harmony_p3_ets, tmp_p3_mts)
    harmony_p3 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase3ExamsBrailleBridge }} from '{tmp_p3_mts}'; console.log(Phase3ExamsBrailleBridge.computePhase3ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p3 == EXPECTED_PHASE3_PARITY, f"HarmonyOS Phase 3 parity mismatch: {harmony_p3}")

    swift_p3_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase3ExamsBrailleCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase3ParityVector()" in swift_p3_txt and "decodePerkinsCellLabel" in swift_p3_txt, "Swift Phase 3 contract missing")

    p3_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase3ExamBrailleEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p3_xml_path):
        assert_true(os.path.isfile(p3_xml_path), f"Missing Kotlin Phase 3 XML report: {p3_xml_path}")
        p3_xml_txt = open(p3_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE3_PARITY=([^<\n]+)", p3_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE3_PARITY, f"Kotlin Phase 3 parity mismatch in XML: {p3_xml_path}")


def verify_phase4_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p4_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase4GlobalMusicologyBridge.ets")

    pwa_p4 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase4ParityVector } from './src/phase4_global_musicology.mjs'; console.log(computePhase4ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p4 == EXPECTED_PHASE4_PARITY, f"PWA Phase 4 parity mismatch: {pwa_p4}")

    ext_p4 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase4ParityVector } from './src/theory_core.mjs'; console.log(computePhase4ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p4 == EXPECTED_PHASE4_PARITY, f"WebExtension Phase 4 parity mismatch: {ext_p4}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase4-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE4_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE4_PARITY, f"JVM Phase 4 parity mismatch: {jvm_out}")

    tmp_p4_mts = "/tmp/mtm_p4_harmony_audit.mts"
    shutil.copyfile(harmony_p4_ets, tmp_p4_mts)
    harmony_p4 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase4GlobalMusicologyBridge }} from '{tmp_p4_mts}'; console.log(Phase4GlobalMusicologyBridge.computePhase4ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p4 == EXPECTED_PHASE4_PARITY, f"HarmonyOS Phase 4 parity mismatch: {harmony_p4}")

    swift_p4_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase4GlobalMusicologyCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase4ParityVector()" in swift_p4_txt and "melakartaSummary" in swift_p4_txt, "Swift Phase 4 contract missing")

    p4_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase4GlobalMusicologyEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p4_xml_path):
        assert_true(os.path.isfile(p4_xml_path), f"Missing Kotlin Phase 4 XML report: {p4_xml_path}")
        p4_xml_txt = open(p4_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE4_PARITY=([^<\n]+)", p4_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE4_PARITY, f"Kotlin Phase 4 parity mismatch in XML: {p4_xml_path}")


def verify_phase5_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p5_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase5HardwareMidi2Bridge.ets")

    pwa_p5 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase5ParityVector } from './src/phase5_hardware_midi2.mjs'; console.log(computePhase5ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p5 == EXPECTED_PHASE5_PARITY, f"PWA Phase 5 parity mismatch: {pwa_p5}")

    ext_p5 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase5ParityVector } from './src/theory_core.mjs'; console.log(computePhase5ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p5 == EXPECTED_PHASE5_PARITY, f"WebExtension Phase 5 parity mismatch: {ext_p5}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase5-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE5_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE5_PARITY, f"JVM Phase 5 parity mismatch: {jvm_out}")

    tmp_p5_mts = "/tmp/mtm_p5_harmony_audit.mts"
    shutil.copyfile(harmony_p5_ets, tmp_p5_mts)
    harmony_p5 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase5HardwareMidi2Bridge }} from '{tmp_p5_mts}'; console.log(Phase5HardwareMidi2Bridge.computePhase5ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p5 == EXPECTED_PHASE5_PARITY, f"HarmonyOS Phase 5 parity mismatch: {harmony_p5}")

    swift_p5_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase5HardwareMidi2Core.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase5ParityVector()" in swift_p5_txt and "encodeMidi2NoteOnUmpToken" in swift_p5_txt, "Swift Phase 5 contract missing")

    p5_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase5HardwareHapticsMidiEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p5_xml_path):
        assert_true(os.path.isfile(p5_xml_path), f"Missing Kotlin Phase 5 XML report: {p5_xml_path}")
        p5_xml_txt = open(p5_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE5_PARITY=([^<\n]+)", p5_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE5_PARITY, f"Kotlin Phase 5 parity mismatch in XML: {p5_xml_path}")


def verify_phase6_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p6_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase6AudioDspCurriculumBridge.ets")

    pwa_p6 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase6ParityVector } from './src/phase6_dsp_curriculum.mjs'; console.log(await computePhase6ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p6 == EXPECTED_PHASE6_PARITY, f"PWA Phase 6 parity mismatch: {pwa_p6}")

    ext_p6 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase6ParityVector } from './src/theory_core.mjs'; console.log(await computePhase6ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p6 == EXPECTED_PHASE6_PARITY, f"WebExtension Phase 6 parity mismatch: {ext_p6}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase6-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE6_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE6_PARITY, f"JVM Phase 6 parity mismatch: {jvm_out}")

    tmp_p6_mts = "/tmp/mtm_p6_harmony_audit.mts"
    shutil.copyfile(harmony_p6_ets, tmp_p6_mts)
    harmony_p6 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase6AudioDspCurriculumBridge }} from '{tmp_p6_mts}'; console.log(await Phase6AudioDspCurriculumBridge.computePhase6ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p6 == EXPECTED_PHASE6_PARITY, f"HarmonyOS Phase 6 parity mismatch: {harmony_p6}")

    swift_p6_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase6AudioDspCurriculumCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase6ParityVector()" in swift_p6_txt and "sealLessonPackToken" in swift_p6_txt, "Swift Phase 6 contract missing")

    p6_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase6AudioDspCurriculumEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p6_xml_path):
        assert_true(os.path.isfile(p6_xml_path), f"Missing Kotlin Phase 6 XML report: {p6_xml_path}")
        p6_xml_txt = open(p6_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE6_PARITY=([^<\n]+)", p6_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE6_PARITY, f"Kotlin Phase 6 parity mismatch in XML: {p6_xml_path}")


def verify_phase7_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p7_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase7CreatorMusicologyXrBridge.ets")

    pwa_p7 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase7ParityVector } from './src/phase7_creator_xr.mjs'; console.log(await computePhase7ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p7 == EXPECTED_PHASE7_PARITY, f"PWA Phase 7 parity mismatch: {pwa_p7}")

    ext_p7 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase7ParityVector } from './src/theory_core.mjs'; console.log(await computePhase7ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p7 == EXPECTED_PHASE7_PARITY, f"WebExtension Phase 7 parity mismatch: {ext_p7}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase7-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE7_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE7_PARITY, f"JVM Phase 7 parity mismatch: {jvm_out}")

    tmp_p7_mts = "/tmp/mtm_p7_harmony_audit.mts"
    shutil.copyfile(harmony_p7_ets, tmp_p7_mts)
    harmony_p7 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase7CreatorMusicologyXrBridge }} from '{tmp_p7_mts}'; console.log(await Phase7CreatorMusicologyXrBridge.computePhase7ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p7 == EXPECTED_PHASE7_PARITY, f"HarmonyOS Phase 7 parity mismatch: {harmony_p7}")

    swift_p7_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase7CreatorMusicologyXrCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase7ParityVector()" in swift_p7_txt and "sealStarterStemToken" in swift_p7_txt, "Swift Phase 7 contract missing")

    p7_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase7CreatorMusicologyXrEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p7_xml_path):
        assert_true(os.path.isfile(p7_xml_path), f"Missing Kotlin Phase 7 XML report: {p7_xml_path}")
        p7_xml_txt = open(p7_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE7_PARITY=([^<\n]+)", p7_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE7_PARITY, f"Kotlin Phase 7 parity mismatch in XML: {p7_xml_path}")


def verify_phase8_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p8_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase8FamilySafeBridge.ets")

    pwa_p8 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase8ParityVector } from './src/phase8_family_safe.mjs'; console.log(computePhase8ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p8 == EXPECTED_PHASE8_PARITY, f"PWA Phase 8 parity mismatch: {pwa_p8}")

    ext_p8 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase8ParityVector } from './src/theory_core.mjs'; console.log(computePhase8ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p8 == EXPECTED_PHASE8_PARITY, f"WebExtension Phase 8 parity mismatch: {ext_p8}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase8-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE8_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE8_PARITY, f"JVM Phase 8 parity mismatch: {jvm_out}")

    tmp_p8_mts = "/tmp/mtm_p8_harmony_audit.mts"
    shutil.copyfile(harmony_p8_ets, tmp_p8_mts)
    harmony_p8 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase8FamilySafeBridge }} from '{tmp_p8_mts}'; console.log(Phase8FamilySafeBridge.computePhase8ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p8 == EXPECTED_PHASE8_PARITY, f"HarmonyOS Phase 8 parity mismatch: {harmony_p8}")

    swift_p8_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase8FamilySafeCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase8ParityVector()" in swift_p8_txt and "safeListeningToken" in swift_p8_txt, "Swift Phase 8 contract missing")

    p8_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase8FamilySafeEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p8_xml_path):
        assert_true(os.path.isfile(p8_xml_path), f"Missing Kotlin Phase 8 XML report: {p8_xml_path}")
        p8_xml_txt = open(p8_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE8_PARITY=([^<\n]+)", p8_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE8_PARITY, f"Kotlin Phase 8 parity mismatch in XML: {p8_xml_path}")


def verify_phase9_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p9_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase9LifecycleFamilyBridge.ets")

    pwa_p9 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase9ParityVector } from './src/phase9_lifecycle_family.mjs'; console.log(await computePhase9ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p9 == EXPECTED_PHASE9_PARITY, f"PWA Phase 9 parity mismatch: {pwa_p9}")

    ext_p9 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase9ParityVector } from './src/theory_core.mjs'; console.log(await computePhase9ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p9 == EXPECTED_PHASE9_PARITY, f"WebExtension Phase 9 parity mismatch: {ext_p9}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase9-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE9_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE9_PARITY, f"JVM Phase 9 parity mismatch: {jvm_out}")

    tmp_p9_mts = "/tmp/mtm_p9_harmony_audit.mts"
    shutil.copyfile(harmony_p9_ets, tmp_p9_mts)
    harmony_p9 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase9LifecycleFamilyBridge }} from '{tmp_p9_mts}'; console.log(Phase9LifecycleFamilyBridge.computePhase9ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p9 == EXPECTED_PHASE9_PARITY, f"HarmonyOS Phase 9 parity mismatch: {harmony_p9}")

    swift_p9_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase9LifecycleFamilyCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase9ParityVector()" in swift_p9_txt and "bandSwapToken" in swift_p9_txt, "Swift Phase 9 contract missing")
    assert_true(
        os.path.isfile(os.path.join(PLATFORMS, "apple-swift-shell/PrivacyInfo.xcprivacy")),
        "Missing Apple PrivacyInfo.xcprivacy manifest",
    )

    p9_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase9FamilyLifecycleEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p9_xml_path):
        assert_true(os.path.isfile(p9_xml_path), f"Missing Kotlin Phase 9 XML report: {p9_xml_path}")
        p9_xml_txt = open(p9_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE9_PARITY=([^<\n]+)", p9_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE9_PARITY, f"Kotlin Phase 9 parity mismatch in XML: {p9_xml_path}")


def verify_phase10_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p10_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase10StudioPedagogyBridge.ets")

    pwa_p10 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase10ParityVector } from './src/phase10_studio_pedagogy.mjs'; console.log(await computePhase10ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p10 == EXPECTED_PHASE10_PARITY, f"PWA Phase 10 parity mismatch: {pwa_p10}")

    ext_p10 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase10ParityVector } from './src/theory_core.mjs'; console.log(await computePhase10ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p10 == EXPECTED_PHASE10_PARITY, f"WebExtension Phase 10 parity mismatch: {ext_p10}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase10-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE10_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE10_PARITY, f"JVM Phase 10 parity mismatch: {jvm_out}")

    tmp_p10_mts = "/tmp/mtm_p10_harmony_audit.mts"
    shutil.copyfile(harmony_p10_ets, tmp_p10_mts)
    harmony_p10 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase10StudioPedagogyBridge }} from '{tmp_p10_mts}'; console.log(Phase10StudioPedagogyBridge.computePhase10ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p10 == EXPECTED_PHASE10_PARITY, f"HarmonyOS Phase 10 parity mismatch: {harmony_p10}")

    swift_p10_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase10StudioPedagogyCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase10ParityVector()" in swift_p10_txt and "evaluateSabineToken" in swift_p10_txt, "Swift Phase 10 contract missing")

    p10_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase10StudioPedagogyEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p10_xml_path):
        assert_true(os.path.isfile(p10_xml_path), f"Missing Kotlin Phase 10 XML report: {p10_xml_path}")
        p10_xml_txt = open(p10_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE10_PARITY=([^<\n]+)", p10_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE10_PARITY, f"Kotlin Phase 10 parity mismatch in XML: {p10_xml_path}")


def verify_phase11_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p11_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase11GlobalStudioBridge.ets")

    pwa_p11 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase11ParityVector } from './src/phase11_global_studio.mjs'; console.log(await computePhase11ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p11 == EXPECTED_PHASE11_PARITY, f"PWA Phase 11 parity mismatch: {pwa_p11}")

    ext_p11 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase11ParityVector } from './src/theory_core.mjs'; console.log(await computePhase11ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p11 == EXPECTED_PHASE11_PARITY, f"WebExtension Phase 11 parity mismatch: {ext_p11}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase11-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE11_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE11_PARITY, f"JVM Phase 11 parity mismatch: {jvm_out}")

    tmp_p11_mts = "/tmp/mtm_p11_harmony_audit.mts"
    shutil.copyfile(harmony_p11_ets, tmp_p11_mts)
    harmony_p11 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase11GlobalStudioBridge }} from '{tmp_p11_mts}'; console.log(Phase11GlobalStudioBridge.computePhase11ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p11 == EXPECTED_PHASE11_PARITY, f"HarmonyOS Phase 11 parity mismatch: {harmony_p11}")

    swift_p11_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase11GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase11ParityVector()" in swift_p11_txt and "evaluateBeatForkToken" in swift_p11_txt, "Swift Phase 11 contract missing")

    p11_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase11GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p11_xml_path):
        assert_true(os.path.isfile(p11_xml_path), f"Missing Kotlin Phase 11 XML report: {p11_xml_path}")
        p11_xml_txt = open(p11_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE11_PARITY=([^<\n]+)", p11_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE11_PARITY, f"Kotlin Phase 11 parity mismatch in XML: {p11_xml_path}")


def verify_phase12_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p12_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase12GlobalStudioBridge.ets")

    pwa_p12 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase12ParityVector } from './src/phase12_global_studio.mjs'; console.log(await computePhase12ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p12 == EXPECTED_PHASE12_PARITY, f"PWA Phase 12 parity mismatch: {pwa_p12}")

    ext_p12 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase12ParityVector } from './src/theory_core.mjs'; console.log(await computePhase12ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p12 == EXPECTED_PHASE12_PARITY, f"WebExtension Phase 12 parity mismatch: {ext_p12}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase12-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE12_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE12_PARITY, f"JVM Phase 12 parity mismatch: {jvm_out}")

    tmp_p12_mts = "/tmp/mtm_p12_harmony_audit.mts"
    shutil.copyfile(harmony_p12_ets, tmp_p12_mts)
    harmony_p12 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase12GlobalStudioBridge }} from '{tmp_p12_mts}'; console.log(Phase12GlobalStudioBridge.computePhase12ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p12 == EXPECTED_PHASE12_PARITY, f"HarmonyOS Phase 12 parity mismatch: {harmony_p12}")

    swift_p12_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase12GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase12ParityVector()" in swift_p12_txt and "evaluateHarmonicSeriesToken" in swift_p12_txt, "Swift Phase 12 contract missing")

    p12_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase12GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p12_xml_path):
        assert_true(os.path.isfile(p12_xml_path), f"Missing Kotlin Phase 12 XML report: {p12_xml_path}")
        p12_xml_txt = open(p12_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE12_PARITY=([^<\n]+)", p12_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE12_PARITY, f"Kotlin Phase 12 parity mismatch in XML: {p12_xml_path}")


def verify_phase13_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p13_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase13GlobalStudioBridge.ets")

    pwa_p13 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase13ParityVector } from './src/phase13_global_studio.mjs'; console.log(await computePhase13ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p13 == EXPECTED_PHASE13_PARITY, f"PWA Phase 13 parity mismatch: {pwa_p13}")

    ext_p13 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase13ParityVector } from './src/theory_core.mjs'; console.log(await computePhase13ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p13 == EXPECTED_PHASE13_PARITY, f"WebExtension Phase 13 parity mismatch: {ext_p13}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase13-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE13_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE13_PARITY, f"JVM Phase 13 parity mismatch: {jvm_out}")

    tmp_p13_mts = "/tmp/mtm_p13_harmony_audit.mts"
    shutil.copyfile(harmony_p13_ets, tmp_p13_mts)
    harmony_p13 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase13GlobalStudioBridge }} from '{tmp_p13_mts}'; console.log(Phase13GlobalStudioBridge.computePhase13ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p13 == EXPECTED_PHASE13_PARITY, f"HarmonyOS Phase 13 parity mismatch: {harmony_p13}")

    swift_p13_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase13GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase13ParityVector()" in swift_p13_txt and "evaluateFretMathToken" in swift_p13_txt, "Swift Phase 13 contract missing")

    p13_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase13GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p13_xml_path):
        assert_true(os.path.isfile(p13_xml_path), f"Missing Kotlin Phase 13 XML report: {p13_xml_path}")
        p13_xml_txt = open(p13_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE13_PARITY=([^<\n]+)", p13_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE13_PARITY, f"Kotlin Phase 13 parity mismatch in XML: {p13_xml_path}")


def verify_phase14_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p14_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase14GlobalStudioBridge.ets")

    pwa_p14 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase14ParityVector } from './src/phase14_global_studio.mjs'; console.log(await computePhase14ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p14 == EXPECTED_PHASE14_PARITY, f"PWA Phase 14 parity mismatch: {pwa_p14}")

    ext_p14 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase14ParityVector } from './src/theory_core.mjs'; console.log(await computePhase14ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p14 == EXPECTED_PHASE14_PARITY, f"WebExtension Phase 14 parity mismatch: {ext_p14}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase14-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE14_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE14_PARITY, f"JVM Phase 14 parity mismatch: {jvm_out}")

    tmp_p14_mts = "/tmp/mtm_p14_harmony_audit.mts"
    shutil.copyfile(harmony_p14_ets, tmp_p14_mts)
    harmony_p14 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase14GlobalStudioBridge }} from '{tmp_p14_mts}'; console.log(Phase14GlobalStudioBridge.computePhase14ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p14 == EXPECTED_PHASE14_PARITY, f"HarmonyOS Phase 14 parity mismatch: {harmony_p14}")

    swift_p14_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase14GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase14ParityVector()" in swift_p14_txt and "evaluatePipeLengthToken" in swift_p14_txt, "Swift Phase 14 contract missing")

    p14_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase14GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p14_xml_path):
        assert_true(os.path.isfile(p14_xml_path), f"Missing Kotlin Phase 14 XML report: {p14_xml_path}")
        p14_xml_txt = open(p14_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE14_PARITY=([^<\n]+)", p14_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE14_PARITY, f"Kotlin Phase 14 parity mismatch in XML: {p14_xml_path}")


def verify_phase15_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p15_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase15GlobalStudioBridge.ets")

    pwa_p15 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase15ParityVector } from './src/phase15_global_studio.mjs'; console.log(await computePhase15ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p15 == EXPECTED_PHASE15_PARITY, f"PWA Phase 15 parity mismatch: {pwa_p15}")

    ext_p15 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase15ParityVector } from './src/theory_core.mjs'; console.log(await computePhase15ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p15 == EXPECTED_PHASE15_PARITY, f"WebExtension Phase 15 parity mismatch: {ext_p15}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase15-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE15_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE15_PARITY, f"JVM Phase 15 parity mismatch: {jvm_out}")

    tmp_p15_mts = "/tmp/mtm_p15_harmony_audit.mts"
    shutil.copyfile(harmony_p15_ets, tmp_p15_mts)
    harmony_p15 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase15GlobalStudioBridge }} from '{tmp_p15_mts}'; console.log(Phase15GlobalStudioBridge.computePhase15ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p15 == EXPECTED_PHASE15_PARITY, f"HarmonyOS Phase 15 parity mismatch: {harmony_p15}")

    swift_p15_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase15GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase15ParityVector()" in swift_p15_txt and "evaluateDecibelDistanceToken" in swift_p15_txt, "Swift Phase 15 contract missing")

    p15_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase15GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p15_xml_path):
        assert_true(os.path.isfile(p15_xml_path), f"Missing Kotlin Phase 15 XML report: {p15_xml_path}")
        p15_xml_txt = open(p15_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE15_PARITY=([^<\n]+)", p15_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE15_PARITY, f"Kotlin Phase 15 parity mismatch in XML: {p15_xml_path}")


def verify_phase16_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p16_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase16GlobalStudioBridge.ets")

    pwa_p16 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase16ParityVector } from './src/phase16_global_studio.mjs'; console.log(await computePhase16ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p16 == EXPECTED_PHASE16_PARITY, f"PWA Phase 16 parity mismatch: {pwa_p16}")

    ext_p16 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase16ParityVector } from './src/theory_core.mjs'; console.log(await computePhase16ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p16 == EXPECTED_PHASE16_PARITY, f"WebExtension Phase 16 parity mismatch: {ext_p16}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase16-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE16_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE16_PARITY, f"JVM Phase 16 parity mismatch: {jvm_out}")

    tmp_p16_mts = "/tmp/mtm_p16_harmony_audit.mts"
    shutil.copyfile(harmony_p16_ets, tmp_p16_mts)
    harmony_p16 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase16GlobalStudioBridge }} from '{tmp_p16_mts}'; console.log(Phase16GlobalStudioBridge.computePhase16ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p16 == EXPECTED_PHASE16_PARITY, f"HarmonyOS Phase 16 parity mismatch: {harmony_p16}")

    swift_p16_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase16GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase16ParityVector()" in swift_p16_txt and "evaluateWavePeriodToken" in swift_p16_txt, "Swift Phase 16 contract missing")

    p16_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase16GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p16_xml_path):
        assert_true(os.path.isfile(p16_xml_path), f"Missing Kotlin Phase 16 XML report: {p16_xml_path}")
        p16_xml_txt = open(p16_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE16_PARITY=([^<\n]+)", p16_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE16_PARITY, f"Kotlin Phase 16 parity mismatch in XML: {p16_xml_path}")


def verify_phase17_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p17_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase17GlobalStudioBridge.ets")

    pwa_p17 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase17ParityVector } from './src/phase17_global_studio.mjs'; console.log(await computePhase17ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p17 == EXPECTED_PHASE17_PARITY, f"PWA Phase 17 parity mismatch: {pwa_p17}")

    ext_p17 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase17ParityVector } from './src/theory_core.mjs'; console.log(await computePhase17ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p17 == EXPECTED_PHASE17_PARITY, f"WebExtension Phase 17 parity mismatch: {ext_p17}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase17-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE17_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE17_PARITY, f"JVM Phase 17 parity mismatch: {jvm_out}")

    tmp_p17_mts = "/tmp/mtm_p17_harmony_audit.mts"
    shutil.copyfile(harmony_p17_ets, tmp_p17_mts)
    harmony_p17 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase17GlobalStudioBridge }} from '{tmp_p17_mts}'; console.log(Phase17GlobalStudioBridge.computePhase17ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p17 == EXPECTED_PHASE17_PARITY, f"HarmonyOS Phase 17 parity mismatch: {harmony_p17}")

    swift_p17_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase17GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase17ParityVector()" in swift_p17_txt and "evaluateWavelengthToken" in swift_p17_txt, "Swift Phase 17 contract missing")

    p17_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase17GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p17_xml_path):
        assert_true(os.path.isfile(p17_xml_path), f"Missing Kotlin Phase 17 XML report: {p17_xml_path}")
        p17_xml_txt = open(p17_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE17_PARITY=([^<\n]+)", p17_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE17_PARITY, f"Kotlin Phase 17 parity mismatch in XML: {p17_xml_path}")


def verify_phase18_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p18_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase18GlobalStudioBridge.ets")

    pwa_p18 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase18ParityVector } from './src/phase18_global_studio.mjs'; console.log(await computePhase18ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p18 == EXPECTED_PHASE18_PARITY, f"PWA Phase 18 parity mismatch: {pwa_p18}")

    ext_p18 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase18ParityVector } from './src/theory_core.mjs'; console.log(await computePhase18ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p18 == EXPECTED_PHASE18_PARITY, f"WebExtension Phase 18 parity mismatch: {ext_p18}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase18-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE18_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE18_PARITY, f"JVM Phase 18 parity mismatch: {jvm_out}")

    tmp_p18_mts = "/tmp/mtm_p18_harmony_audit.mts"
    shutil.copyfile(harmony_p18_ets, tmp_p18_mts)
    harmony_p18 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase18GlobalStudioBridge }} from '{tmp_p18_mts}'; console.log(Phase18GlobalStudioBridge.computePhase18ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p18 == EXPECTED_PHASE18_PARITY, f"HarmonyOS Phase 18 parity mismatch: {harmony_p18}")

    swift_p18_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase18GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase18ParityVector()" in swift_p18_txt and "evaluateCentDeviationToken" in swift_p18_txt, "Swift Phase 18 contract missing")

    p18_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase18GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p18_xml_path):
        assert_true(os.path.isfile(p18_xml_path), f"Missing Kotlin Phase 18 XML report: {p18_xml_path}")
        p18_xml_txt = open(p18_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE18_PARITY=([^<\n]+)", p18_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE18_PARITY, f"Kotlin Phase 18 parity mismatch in XML: {p18_xml_path}")


def verify_phase19_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p19_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase19GlobalStudioBridge.ets")

    pwa_p19 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase19ParityVector } from './src/phase19_global_studio.mjs'; console.log(await computePhase19ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p19 == EXPECTED_PHASE19_PARITY, f"PWA Phase 19 parity mismatch: {pwa_p19}")

    ext_p19 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase19ParityVector } from './src/theory_core.mjs'; console.log(await computePhase19ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p19 == EXPECTED_PHASE19_PARITY, f"WebExtension Phase 19 parity mismatch: {ext_p19}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase19-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE19_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE19_PARITY, f"JVM Phase 19 parity mismatch: {jvm_out}")

    tmp_p19_mts = "/tmp/mtm_p19_harmony_audit.mts"
    shutil.copyfile(harmony_p19_ets, tmp_p19_mts)
    harmony_p19 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase19GlobalStudioBridge }} from '{tmp_p19_mts}'; console.log(Phase19GlobalStudioBridge.computePhase19ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p19 == EXPECTED_PHASE19_PARITY, f"HarmonyOS Phase 19 parity mismatch: {harmony_p19}")

    swift_p19_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase19GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase19ParityVector()" in swift_p19_txt and "evaluateSemitoneRatioToken" in swift_p19_txt, "Swift Phase 19 contract missing")

    p19_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase19GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p19_xml_path):
        assert_true(os.path.isfile(p19_xml_path), f"Missing Kotlin Phase 19 XML report: {p19_xml_path}")
        p19_xml_txt = open(p19_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE19_PARITY=([^<\n]+)", p19_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE19_PARITY, f"Kotlin Phase 19 parity mismatch in XML: {p19_xml_path}")


def verify_phase20_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p20_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase20GlobalStudioBridge.ets")

    pwa_p20 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase20ParityVector } from './src/phase20_global_studio.mjs'; console.log(await computePhase20ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p20 == EXPECTED_PHASE20_PARITY, f"PWA Phase 20 parity mismatch: {pwa_p20}")

    ext_p20 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase20ParityVector } from './src/theory_core.mjs'; console.log(await computePhase20ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p20 == EXPECTED_PHASE20_PARITY, f"WebExtension Phase 20 parity mismatch: {ext_p20}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase20-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE20_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE20_PARITY, f"JVM Phase 20 parity mismatch: {jvm_out}")

    tmp_p20_mts = "/tmp/mtm_p20_harmony_audit.mts"
    shutil.copyfile(harmony_p20_ets, tmp_p20_mts)
    harmony_p20 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase20GlobalStudioBridge }} from '{tmp_p20_mts}'; console.log(Phase20GlobalStudioBridge.computePhase20ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p20 == EXPECTED_PHASE20_PARITY, f"HarmonyOS Phase 20 parity mismatch: {harmony_p20}")

    swift_p20_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase20GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase20ParityVector()" in swift_p20_txt and "evaluateFrequencyToMidiToken" in swift_p20_txt, "Swift Phase 20 contract missing")

    p20_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase20GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p20_xml_path):
        assert_true(os.path.isfile(p20_xml_path), f"Missing Kotlin Phase 20 XML report: {p20_xml_path}")
        p20_xml_txt = open(p20_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE20_PARITY=([^<\n]+)", p20_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE20_PARITY, f"Kotlin Phase 20 parity mismatch in XML: {p20_xml_path}")


def verify_phase21_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p21_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase21GlobalStudioBridge.ets")

    pwa_p21 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase21ParityVector } from './src/phase21_global_studio.mjs'; console.log(await computePhase21ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p21 == EXPECTED_PHASE21_PARITY, f"PWA Phase 21 parity mismatch: {pwa_p21}")

    ext_p21 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase21ParityVector } from './src/theory_core.mjs'; console.log(await computePhase21ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p21 == EXPECTED_PHASE21_PARITY, f"WebExtension Phase 21 parity mismatch: {ext_p21}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase21-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE21_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE21_PARITY, f"JVM Phase 21 parity mismatch: {jvm_out}")

    tmp_p21_mts = "/tmp/mtm_p21_harmony_audit.mts"
    shutil.copyfile(harmony_p21_ets, tmp_p21_mts)
    harmony_p21 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase21GlobalStudioBridge }} from '{tmp_p21_mts}'; console.log(Phase21GlobalStudioBridge.computePhase21ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p21 == EXPECTED_PHASE21_PARITY, f"HarmonyOS Phase 21 parity mismatch: {harmony_p21}")

    swift_p21_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase21GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase21ParityVector()" in swift_p21_txt and "evaluateBeatIntervalBpmToken" in swift_p21_txt, "Swift Phase 21 contract missing")

    p21_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase21GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p21_xml_path):
        assert_true(os.path.isfile(p21_xml_path), f"Missing Kotlin Phase 21 XML report: {p21_xml_path}")
        p21_xml_txt = open(p21_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE21_PARITY=([^<\n]+)", p21_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE21_PARITY, f"Kotlin Phase 21 parity mismatch in XML: {p21_xml_path}")


def verify_phase22_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p22_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase22GlobalStudioBridge.ets")

    pwa_p22 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase22ParityVector } from './src/phase22_global_studio.mjs'; console.log(await computePhase22ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p22 == EXPECTED_PHASE22_PARITY, f"PWA Phase 22 parity mismatch: {pwa_p22}")

    ext_p22 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase22ParityVector } from './src/theory_core.mjs'; console.log(await computePhase22ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p22 == EXPECTED_PHASE22_PARITY, f"WebExtension Phase 22 parity mismatch: {ext_p22}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase22-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE22_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE22_PARITY, f"JVM Phase 22 parity mismatch: {jvm_out}")

    tmp_p22_mts = "/tmp/mtm_p22_harmony_audit.mts"
    shutil.copyfile(harmony_p22_ets, tmp_p22_mts)
    harmony_p22 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase22GlobalStudioBridge }} from '{tmp_p22_mts}'; console.log(Phase22GlobalStudioBridge.computePhase22ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p22 == EXPECTED_PHASE22_PARITY, f"HarmonyOS Phase 22 parity mismatch: {harmony_p22}")

    swift_p22_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase22GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase22ParityVector()" in swift_p22_txt and "evaluateOctaveDoublingToken" in swift_p22_txt, "Swift Phase 22 contract missing")

    p22_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase22GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p22_xml_path):
        assert_true(os.path.isfile(p22_xml_path), f"Missing Kotlin Phase 22 XML report: {p22_xml_path}")
        p22_xml_txt = open(p22_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE22_PARITY=([^<\n]+)", p22_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE22_PARITY, f"Kotlin Phase 22 parity mismatch in XML: {p22_xml_path}")


def verify_phase23_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p23_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase23GlobalStudioBridge.ets")

    pwa_p23 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase23ParityVector } from './src/phase23_global_studio.mjs'; console.log(await computePhase23ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p23 == EXPECTED_PHASE23_PARITY, f"PWA Phase 23 parity mismatch: {pwa_p23}")

    ext_p23 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase23ParityVector } from './src/theory_core.mjs'; console.log(await computePhase23ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p23 == EXPECTED_PHASE23_PARITY, f"WebExtension Phase 23 parity mismatch: {ext_p23}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase23-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE23_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE23_PARITY, f"JVM Phase 23 parity mismatch: {jvm_out}")

    tmp_p23_mts = "/tmp/mtm_p23_harmony_audit.mts"
    shutil.copyfile(harmony_p23_ets, tmp_p23_mts)
    harmony_p23 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase23GlobalStudioBridge }} from '{tmp_p23_mts}'; console.log(Phase23GlobalStudioBridge.computePhase23ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p23 == EXPECTED_PHASE23_PARITY, f"HarmonyOS Phase 23 parity mismatch: {harmony_p23}")

    swift_p23_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase23GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase23ParityVector()" in swift_p23_txt and "evaluateIntervalRatioToken" in swift_p23_txt, "Swift Phase 23 contract missing")

    p23_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase23GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p23_xml_path):
        assert_true(os.path.isfile(p23_xml_path), f"Missing Kotlin Phase 23 XML report: {p23_xml_path}")
        p23_xml_txt = open(p23_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE23_PARITY=([^<\n]+)", p23_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE23_PARITY, f"Kotlin Phase 23 parity mismatch in XML: {p23_xml_path}")


def verify_phase24_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p24_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase24GlobalStudioBridge.ets")

    pwa_p24 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase24ParityVector } from './src/phase24_global_studio.mjs'; console.log(await computePhase24ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p24 == EXPECTED_PHASE24_PARITY, f"PWA Phase 24 parity mismatch: {pwa_p24}")

    ext_p24 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase24ParityVector } from './src/theory_core.mjs'; console.log(await computePhase24ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p24 == EXPECTED_PHASE24_PARITY, f"WebExtension Phase 24 parity mismatch: {ext_p24}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase24-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE24_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE24_PARITY, f"JVM Phase 24 parity mismatch: {jvm_out}")

    tmp_p24_mts = "/tmp/mtm_p24_harmony_audit.mts"
    shutil.copyfile(harmony_p24_ets, tmp_p24_mts)
    harmony_p24 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase24GlobalStudioBridge }} from '{tmp_p24_mts}'; console.log(Phase24GlobalStudioBridge.computePhase24ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p24 == EXPECTED_PHASE24_PARITY, f"HarmonyOS Phase 24 parity mismatch: {harmony_p24}")

    swift_p24_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase24GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase24ParityVector()" in swift_p24_txt and "evaluateSubdivisionMsToken" in swift_p24_txt, "Swift Phase 24 contract missing")

    p24_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase24GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p24_xml_path):
        assert_true(os.path.isfile(p24_xml_path), f"Missing Kotlin Phase 24 XML report: {p24_xml_path}")
        p24_xml_txt = open(p24_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE24_PARITY=([^<\n]+)", p24_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE24_PARITY, f"Kotlin Phase 24 parity mismatch in XML: {p24_xml_path}")


def verify_phase25_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p25_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase25GlobalStudioBridge.ets")

    pwa_p25 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase25ParityVector } from './src/phase25_global_studio.mjs'; console.log(await computePhase25ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p25 == EXPECTED_PHASE25_PARITY, f"PWA Phase 25 parity mismatch: {pwa_p25}")

    ext_p25 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase25ParityVector } from './src/theory_core.mjs'; console.log(await computePhase25ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p25 == EXPECTED_PHASE25_PARITY, f"WebExtension Phase 25 parity mismatch: {ext_p25}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase25-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE25_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE25_PARITY, f"JVM Phase 25 parity mismatch: {jvm_out}")

    tmp_p25_mts = "/tmp/mtm_p25_harmony_audit.mts"
    shutil.copyfile(harmony_p25_ets, tmp_p25_mts)
    harmony_p25 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase25GlobalStudioBridge }} from '{tmp_p25_mts}'; console.log(Phase25GlobalStudioBridge.computePhase25ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p25 == EXPECTED_PHASE25_PARITY, f"HarmonyOS Phase 25 parity mismatch: {harmony_p25}")

    swift_p25_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase25GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase25ParityVector()" in swift_p25_txt and "evaluateOvertoneCentsToken" in swift_p25_txt, "Swift Phase 25 contract missing")

    p25_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase25GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p25_xml_path):
        assert_true(os.path.isfile(p25_xml_path), f"Missing Kotlin Phase 25 XML report: {p25_xml_path}")
        p25_xml_txt = open(p25_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE25_PARITY=([^<\n]+)", p25_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE25_PARITY, f"Kotlin Phase 25 parity mismatch in XML: {p25_xml_path}")


def verify_phase26_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p26_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase26GlobalStudioBridge.ets")

    pwa_p26 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase26ParityVector } from './src/phase26_global_studio.mjs'; console.log(await computePhase26ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p26 == EXPECTED_PHASE26_PARITY, f"PWA Phase 26 parity mismatch: {pwa_p26}")

    ext_p26 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase26ParityVector } from './src/theory_core.mjs'; console.log(await computePhase26ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p26 == EXPECTED_PHASE26_PARITY, f"WebExtension Phase 26 parity mismatch: {ext_p26}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase26-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE26_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE26_PARITY, f"JVM Phase 26 parity mismatch: {jvm_out}")

    tmp_p26_mts = "/tmp/mtm_p26_harmony_audit.mts"
    shutil.copyfile(harmony_p26_ets, tmp_p26_mts)
    harmony_p26 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase26GlobalStudioBridge }} from '{tmp_p26_mts}'; console.log(Phase26GlobalStudioBridge.computePhase26ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p26 == EXPECTED_PHASE26_PARITY, f"HarmonyOS Phase 26 parity mismatch: {harmony_p26}")

    swift_p26_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase26GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase26ParityVector()" in swift_p26_txt and "evaluateSemitoneCentsToken" in swift_p26_txt, "Swift Phase 26 contract missing")

    p26_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase26GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p26_xml_path):
        assert_true(os.path.isfile(p26_xml_path), f"Missing Kotlin Phase 26 XML report: {p26_xml_path}")
        p26_xml_txt = open(p26_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE26_PARITY=([^<\n]+)", p26_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE26_PARITY, f"Kotlin Phase 26 parity mismatch in XML: {p26_xml_path}")


def verify_phase27_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p27_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase27GlobalStudioBridge.ets")

    pwa_p27 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase27ParityVector } from './src/phase27_global_studio.mjs'; console.log(await computePhase27ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p27 == EXPECTED_PHASE27_PARITY, f"PWA Phase 27 parity mismatch: {pwa_p27}")

    ext_p27 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase27ParityVector } from './src/theory_core.mjs'; console.log(await computePhase27ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p27 == EXPECTED_PHASE27_PARITY, f"WebExtension Phase 27 parity mismatch: {ext_p27}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase27-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE27_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE27_PARITY, f"JVM Phase 27 parity mismatch: {jvm_out}")

    tmp_p27_mts = "/tmp/mtm_p27_harmony_audit.mts"
    shutil.copyfile(harmony_p27_ets, tmp_p27_mts)
    harmony_p27 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase27GlobalStudioBridge }} from '{tmp_p27_mts}'; console.log(Phase27GlobalStudioBridge.computePhase27ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p27 == EXPECTED_PHASE27_PARITY, f"HarmonyOS Phase 27 parity mismatch: {harmony_p27}")

    swift_p27_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase27GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase27ParityVector()" in swift_p27_txt and "evaluateConcertPitchToken" in swift_p27_txt, "Swift Phase 27 contract missing")

    p27_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase27GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p27_xml_path):
        assert_true(os.path.isfile(p27_xml_path), f"Missing Kotlin Phase 27 XML report: {p27_xml_path}")
        p27_xml_txt = open(p27_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE27_PARITY=([^<\n]+)", p27_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE27_PARITY, f"Kotlin Phase 27 parity mismatch in XML: {p27_xml_path}")


def verify_phase28_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p28_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase28GlobalStudioBridge.ets")

    pwa_p28 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase28ParityVector } from './src/phase28_global_studio.mjs'; console.log(await computePhase28ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p28 == EXPECTED_PHASE28_PARITY, f"PWA Phase 28 parity mismatch: {pwa_p28}")

    ext_p28 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase28ParityVector } from './src/theory_core.mjs'; console.log(await computePhase28ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p28 == EXPECTED_PHASE28_PARITY, f"WebExtension Phase 28 parity mismatch: {ext_p28}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase28-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE28_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE28_PARITY, f"JVM Phase 28 parity mismatch: {jvm_out}")

    tmp_p28_mts = "/tmp/mtm_p28_harmony_audit.mts"
    shutil.copyfile(harmony_p28_ets, tmp_p28_mts)
    harmony_p28 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase28GlobalStudioBridge }} from '{tmp_p28_mts}'; console.log(Phase28GlobalStudioBridge.computePhase28ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p28 == EXPECTED_PHASE28_PARITY, f"HarmonyOS Phase 28 parity mismatch: {harmony_p28}")

    swift_p28_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase28GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase28ParityVector()" in swift_p28_txt and "evaluateSemitoneFreqToken" in swift_p28_txt, "Swift Phase 28 contract missing")

    p28_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase28GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p28_xml_path):
        assert_true(os.path.isfile(p28_xml_path), f"Missing Kotlin Phase 28 XML report: {p28_xml_path}")
        p28_xml_txt = open(p28_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE28_PARITY=([^<\n]+)", p28_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE28_PARITY, f"Kotlin Phase 28 parity mismatch in XML: {p28_xml_path}")


def verify_phase29_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p29_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase29GlobalStudioBridge.ets")

    pwa_p29 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase29ParityVector } from './src/phase29_global_studio.mjs'; console.log(await computePhase29ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p29 == EXPECTED_PHASE29_PARITY, f"PWA Phase 29 parity mismatch: {pwa_p29}")

    ext_p29 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase29ParityVector } from './src/theory_core.mjs'; console.log(await computePhase29ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p29 == EXPECTED_PHASE29_PARITY, f"WebExtension Phase 29 parity mismatch: {ext_p29}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase29-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE29_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE29_PARITY, f"JVM Phase 29 parity mismatch: {jvm_out}")

    tmp_p29_mts = "/tmp/mtm_p29_harmony_audit.mts"
    shutil.copyfile(harmony_p29_ets, tmp_p29_mts)
    harmony_p29 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase29GlobalStudioBridge }} from '{tmp_p29_mts}'; console.log(Phase29GlobalStudioBridge.computePhase29ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p29 == EXPECTED_PHASE29_PARITY, f"HarmonyOS Phase 29 parity mismatch: {harmony_p29}")

    swift_p29_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase29GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase29ParityVector()" in swift_p29_txt and "evaluateOctaveRatioToken" in swift_p29_txt, "Swift Phase 29 contract missing")

    p29_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase29GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p29_xml_path):
        assert_true(os.path.isfile(p29_xml_path), f"Missing Kotlin Phase 29 XML report: {p29_xml_path}")
        p29_xml_txt = open(p29_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE29_PARITY=([^<\n]+)", p29_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE29_PARITY, f"Kotlin Phase 29 parity mismatch in XML: {p29_xml_path}")


def verify_phase30_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p30_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase30GlobalStudioBridge.ets")

    pwa_p30 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase30ParityVector } from './src/phase30_global_studio.mjs'; console.log(await computePhase30ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p30 == EXPECTED_PHASE30_PARITY, f"PWA Phase 30 parity mismatch: {pwa_p30}")

    ext_p30 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase30ParityVector } from './src/theory_core.mjs'; console.log(await computePhase30ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p30 == EXPECTED_PHASE30_PARITY, f"WebExtension Phase 30 parity mismatch: {ext_p30}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase30-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE30_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE30_PARITY, f"JVM Phase 30 parity mismatch: {jvm_out}")

    tmp_p30_mts = "/tmp/mtm_p30_harmony_audit.mts"
    shutil.copyfile(harmony_p30_ets, tmp_p30_mts)
    harmony_p30 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase30GlobalStudioBridge }} from '{tmp_p30_mts}'; console.log(Phase30GlobalStudioBridge.computePhase30ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p30 == EXPECTED_PHASE30_PARITY, f"HarmonyOS Phase 30 parity mismatch: {harmony_p30}")

    swift_p30_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase30GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase30ParityVector()" in swift_p30_txt and "evaluateFifthBeatToken" in swift_p30_txt, "Swift Phase 30 contract missing")

    p30_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase30GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p30_xml_path):
        assert_true(os.path.isfile(p30_xml_path), f"Missing Kotlin Phase 30 XML report: {p30_xml_path}")
        p30_xml_txt = open(p30_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE30_PARITY=([^<\n]+)", p30_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE30_PARITY, f"Kotlin Phase 30 parity mismatch in XML: {p30_xml_path}")


def verify_phase31_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p31_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase31GlobalStudioBridge.ets")

    pwa_p31 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase31ParityVector } from './src/phase31_global_studio.mjs'; console.log(await computePhase31ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p31 == EXPECTED_PHASE31_PARITY, f"PWA Phase 31 parity mismatch: {pwa_p31}")

    ext_p31 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase31ParityVector } from './src/theory_core.mjs'; console.log(await computePhase31ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p31 == EXPECTED_PHASE31_PARITY, f"WebExtension Phase 31 parity mismatch: {ext_p31}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase31-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE31_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE31_PARITY, f"JVM Phase 31 parity mismatch: {jvm_out}")

    tmp_p31_mts = "/tmp/mtm_p31_harmony_audit.mts"
    shutil.copyfile(harmony_p31_ets, tmp_p31_mts)
    harmony_p31 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase31GlobalStudioBridge }} from '{tmp_p31_mts}'; console.log(Phase31GlobalStudioBridge.computePhase31ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p31 == EXPECTED_PHASE31_PARITY, f"HarmonyOS Phase 31 parity mismatch: {harmony_p31}")

    swift_p31_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase31GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase31ParityVector()" in swift_p31_txt and "evaluateThirdBeatToken" in swift_p31_txt, "Swift Phase 31 contract missing")

    p31_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase31GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p31_xml_path):
        assert_true(os.path.isfile(p31_xml_path), f"Missing Kotlin Phase 31 XML report: {p31_xml_path}")
        p31_xml_txt = open(p31_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE31_PARITY=([^<\n]+)", p31_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE31_PARITY, f"Kotlin Phase 31 parity mismatch in XML: {p31_xml_path}")


def verify_phase32_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p32_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase32GlobalStudioBridge.ets")

    pwa_p32 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase32ParityVector } from './src/phase32_global_studio.mjs'; console.log(await computePhase32ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p32 == EXPECTED_PHASE32_PARITY, f"PWA Phase 32 parity mismatch: {pwa_p32}")

    ext_p32 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase32ParityVector } from './src/theory_core.mjs'; console.log(await computePhase32ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p32 == EXPECTED_PHASE32_PARITY, f"WebExtension Phase 32 parity mismatch: {ext_p32}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase32-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE32_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE32_PARITY, f"JVM Phase 32 parity mismatch: {jvm_out}")

    tmp_p32_mts = "/tmp/mtm_p32_harmony_audit.mts"
    shutil.copyfile(harmony_p32_ets, tmp_p32_mts)
    harmony_p32 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase32GlobalStudioBridge }} from '{tmp_p32_mts}'; console.log(Phase32GlobalStudioBridge.computePhase32ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p32 == EXPECTED_PHASE32_PARITY, f"HarmonyOS Phase 32 parity mismatch: {harmony_p32}")

    swift_p32_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase32GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase32ParityVector()" in swift_p32_txt and "evaluateFourthBeatToken" in swift_p32_txt, "Swift Phase 32 contract missing")

    p32_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase32GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p32_xml_path):
        assert_true(os.path.isfile(p32_xml_path), f"Missing Kotlin Phase 32 XML report: {p32_xml_path}")
        p32_xml_txt = open(p32_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE32_PARITY=([^<\n]+)", p32_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE32_PARITY, f"Kotlin Phase 32 parity mismatch in XML: {p32_xml_path}")


def verify_phase33_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p33_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase33GlobalStudioBridge.ets")

    pwa_p33 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase33ParityVector } from './src/phase33_global_studio.mjs'; console.log(await computePhase33ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p33 == EXPECTED_PHASE33_PARITY, f"PWA Phase 33 parity mismatch: {pwa_p33}")

    ext_p33 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase33ParityVector } from './src/theory_core.mjs'; console.log(await computePhase33ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p33 == EXPECTED_PHASE33_PARITY, f"WebExtension Phase 33 parity mismatch: {ext_p33}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase33-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE33_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE33_PARITY, f"JVM Phase 33 parity mismatch: {jvm_out}")

    tmp_p33_mts = "/tmp/mtm_p33_harmony_audit.mts"
    shutil.copyfile(harmony_p33_ets, tmp_p33_mts)
    harmony_p33 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase33GlobalStudioBridge }} from '{tmp_p33_mts}'; console.log(Phase33GlobalStudioBridge.computePhase33ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p33 == EXPECTED_PHASE33_PARITY, f"HarmonyOS Phase 33 parity mismatch: {harmony_p33}")

    swift_p33_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase33GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase33ParityVector()" in swift_p33_txt and "evaluateMinorThirdBeatToken" in swift_p33_txt, "Swift Phase 33 contract missing")

    p33_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase33GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p33_xml_path):
        assert_true(os.path.isfile(p33_xml_path), f"Missing Kotlin Phase 33 XML report: {p33_xml_path}")
        p33_xml_txt = open(p33_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE33_PARITY=([^<\n]+)", p33_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE33_PARITY, f"Kotlin Phase 33 parity mismatch in XML: {p33_xml_path}")


def verify_phase34_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p34_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase34GlobalStudioBridge.ets")

    pwa_p34 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase34ParityVector } from './src/phase34_global_studio.mjs'; console.log(await computePhase34ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p34 == EXPECTED_PHASE34_PARITY, f"PWA Phase 34 parity mismatch: {pwa_p34}")

    ext_p34 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase34ParityVector } from './src/theory_core.mjs'; console.log(await computePhase34ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p34 == EXPECTED_PHASE34_PARITY, f"WebExtension Phase 34 parity mismatch: {ext_p34}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase34-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE34_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE34_PARITY, f"JVM Phase 34 parity mismatch: {jvm_out}")

    tmp_p34_mts = "/tmp/mtm_p34_harmony_audit.mts"
    shutil.copyfile(harmony_p34_ets, tmp_p34_mts)
    harmony_p34 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase34GlobalStudioBridge }} from '{tmp_p34_mts}'; console.log(Phase34GlobalStudioBridge.computePhase34ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p34 == EXPECTED_PHASE34_PARITY, f"HarmonyOS Phase 34 parity mismatch: {harmony_p34}")

    swift_p34_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase34GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase34ParityVector()" in swift_p34_txt and "evaluateMajorSixthBeatToken" in swift_p34_txt, "Swift Phase 34 contract missing")

    p34_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase34GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p34_xml_path):
        assert_true(os.path.isfile(p34_xml_path), f"Missing Kotlin Phase 34 XML report: {p34_xml_path}")
        p34_xml_txt = open(p34_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE34_PARITY=([^<\n]+)", p34_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE34_PARITY, f"Kotlin Phase 34 parity mismatch in XML: {p34_xml_path}")


def verify_phase35_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p35_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase35GlobalStudioBridge.ets")

    pwa_p35 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase35ParityVector } from './src/phase35_global_studio.mjs'; console.log(await computePhase35ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p35 == EXPECTED_PHASE35_PARITY, f"PWA Phase 35 parity mismatch: {pwa_p35}")

    ext_p35 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase35ParityVector } from './src/theory_core.mjs'; console.log(await computePhase35ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p35 == EXPECTED_PHASE35_PARITY, f"WebExtension Phase 35 parity mismatch: {ext_p35}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase35-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE35_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE35_PARITY, f"JVM Phase 35 parity mismatch: {jvm_out}")

    tmp_p35_mts = "/tmp/mtm_p35_harmony_audit.mts"
    shutil.copyfile(harmony_p35_ets, tmp_p35_mts)
    harmony_p35 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase35GlobalStudioBridge }} from '{tmp_p35_mts}'; console.log(Phase35GlobalStudioBridge.computePhase35ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p35 == EXPECTED_PHASE35_PARITY, f"HarmonyOS Phase 35 parity mismatch: {harmony_p35}")

    swift_p35_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase35GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase35ParityVector()" in swift_p35_txt and "evaluateMinorSixthBeatToken" in swift_p35_txt, "Swift Phase 35 contract missing")

    p35_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase35GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p35_xml_path):
        assert_true(os.path.isfile(p35_xml_path), f"Missing Kotlin Phase 35 XML report: {p35_xml_path}")
        p35_xml_txt = open(p35_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE35_PARITY=([^<\n]+)", p35_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE35_PARITY, f"Kotlin Phase 35 parity mismatch in XML: {p35_xml_path}")


def verify_phase36_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p36_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase36GlobalStudioBridge.ets")

    pwa_p36 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase36ParityVector } from './src/phase36_global_studio.mjs'; console.log(await computePhase36ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p36 == EXPECTED_PHASE36_PARITY, f"PWA Phase 36 parity mismatch: {pwa_p36}")

    ext_p36 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase36ParityVector } from './src/theory_core.mjs'; console.log(await computePhase36ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p36 == EXPECTED_PHASE36_PARITY, f"WebExtension Phase 36 parity mismatch: {ext_p36}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase36-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE36_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE36_PARITY, f"JVM Phase 36 parity mismatch: {jvm_out}")

    tmp_p36_mts = "/tmp/mtm_p36_harmony_audit.mts"
    shutil.copyfile(harmony_p36_ets, tmp_p36_mts)
    harmony_p36 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase36GlobalStudioBridge }} from '{tmp_p36_mts}'; console.log(Phase36GlobalStudioBridge.computePhase36ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p36 == EXPECTED_PHASE36_PARITY, f"HarmonyOS Phase 36 parity mismatch: {harmony_p36}")

    swift_p36_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase36GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase36ParityVector()" in swift_p36_txt and "evaluateMajorSecondBeatToken" in swift_p36_txt, "Swift Phase 36 contract missing")

    p36_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase36GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p36_xml_path):
        assert_true(os.path.isfile(p36_xml_path), f"Missing Kotlin Phase 36 XML report: {p36_xml_path}")
        p36_xml_txt = open(p36_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE36_PARITY=([^<\n]+)", p36_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE36_PARITY, f"Kotlin Phase 36 parity mismatch in XML: {p36_xml_path}")


def verify_phase37_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p37_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase37GlobalStudioBridge.ets")

    pwa_p37 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase37ParityVector } from './src/phase37_global_studio.mjs'; console.log(await computePhase37ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p37 == EXPECTED_PHASE37_PARITY, f"PWA Phase 37 parity mismatch: {pwa_p37}")

    ext_p37 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase37ParityVector } from './src/theory_core.mjs'; console.log(await computePhase37ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p37 == EXPECTED_PHASE37_PARITY, f"WebExtension Phase 37 parity mismatch: {ext_p37}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase37-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE37_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE37_PARITY, f"JVM Phase 37 parity mismatch: {jvm_out}")

    tmp_p37_mts = "/tmp/mtm_p37_harmony_audit.mts"
    shutil.copyfile(harmony_p37_ets, tmp_p37_mts)
    harmony_p37 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase37GlobalStudioBridge }} from '{tmp_p37_mts}'; console.log(Phase37GlobalStudioBridge.computePhase37ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p37 == EXPECTED_PHASE37_PARITY, f"HarmonyOS Phase 37 parity mismatch: {harmony_p37}")

    swift_p37_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase37GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase37ParityVector()" in swift_p37_txt and "evaluateMajorSeventhBeatToken" in swift_p37_txt, "Swift Phase 37 contract missing")

    p37_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase37GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p37_xml_path):
        assert_true(os.path.isfile(p37_xml_path), f"Missing Kotlin Phase 37 XML report: {p37_xml_path}")
        p37_xml_txt = open(p37_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE37_PARITY=([^<\n]+)", p37_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE37_PARITY, f"Kotlin Phase 37 parity mismatch in XML: {p37_xml_path}")


def verify_phase38_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_p38_ets = os.path.join(PLATFORMS, "harmonyos-next/Phase38GlobalStudioBridge.ets")

    pwa_p38 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase38ParityVector } from './src/phase38_global_studio.mjs'; console.log(computePhase38ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_p38 == EXPECTED_PHASE38_PARITY, f"PWA Phase 38 parity mismatch: {pwa_p38}")

    ext_p38 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computePhase38ParityVector } from './src/theory_core.mjs'; console.log(await computePhase38ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_p38 == EXPECTED_PHASE38_PARITY, f"WebExtension Phase 38 parity mismatch: {ext_p38}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--phase38-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_PHASE38_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE38_PARITY, f"JVM Phase 38 parity mismatch: {jvm_out}")

    tmp_p38_mts = "/tmp/mtm_p38_harmony_audit.mts"
    shutil.copyfile(harmony_p38_ets, tmp_p38_mts)
    harmony_p38 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Phase38GlobalStudioBridge }} from '{tmp_p38_mts}'; console.log(Phase38GlobalStudioBridge.computePhase38ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_p38 == EXPECTED_PHASE38_PARITY, f"HarmonyOS Phase 38 parity mismatch: {harmony_p38}")

    swift_p38_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Phase38GlobalStudioCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computePhase38ParityVector()" in swift_p38_txt and "evaluateMinorSeventhBeatRate" in swift_p38_txt, "Swift Phase 38 contract missing")

    p38_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Phase38GlobalStudioEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(p38_xml_path):
        assert_true(os.path.isfile(p38_xml_path), f"Missing Kotlin Phase 38 XML report: {p38_xml_path}")
        p38_xml_txt = open(p38_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_PHASE38_PARITY=([^<\n]+)", p38_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_PHASE38_PARITY, f"Kotlin Phase 38 parity mismatch in XML: {p38_xml_path}")


def verify_first50_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_f50_ets = os.path.join(PLATFORMS, "harmonyos-next/First50ExpansionBridge.ets")

    pwa_f50 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computeFirst50ParityVector } from './src/expansion_first50.mjs'; console.log(computeFirst50ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_f50 == EXPECTED_FIRST50_PARITY, f"PWA First-50 parity mismatch: {pwa_f50}")

    ext_f50 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computeFirst50ParityVector } from './src/theory_core.mjs'; console.log(await computeFirst50ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_f50 == EXPECTED_FIRST50_PARITY, f"WebExtension First-50 parity mismatch: {ext_f50}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--first50-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_FIRST50_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_FIRST50_PARITY, f"JVM First-50 parity mismatch: {jvm_out}")

    tmp_f50_mts = "/tmp/mtm_first50_harmony_audit.mts"
    shutil.copyfile(harmony_f50_ets, tmp_f50_mts)
    harmony_f50 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ First50ExpansionBridge }} from '{tmp_f50_mts}'; console.log(First50ExpansionBridge.computeFirst50ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_f50 == EXPECTED_FIRST50_PARITY, f"HarmonyOS First-50 parity mismatch: {harmony_f50}")

    swift_f50_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/First50ExpansionCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computeFirst50ParityVector()" in swift_f50_txt and "expectedFirst50Parity" in swift_f50_txt, "Swift First-50 contract missing")

    f50_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.First50ExpansionEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(f50_xml_path):
        assert_true(os.path.isfile(f50_xml_path), f"Missing Kotlin First-50 XML report: {f50_xml_path}")
        f50_xml_txt = open(f50_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_FIRST50_PARITY=([^<\n]+)", f50_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_FIRST50_PARITY, f"Kotlin First-50 parity mismatch in XML: {f50_xml_path}")


def verify_final46_six_runtime_parity(require_kotlin_xml: bool = True) -> None:
    pwa_dir = os.path.join(PLATFORMS, "pwa-universal-snippet-vault")
    ext_dir = os.path.join(PLATFORMS, "webextension-mv3")
    java_dir = os.path.join(PLATFORMS, "desktop-posix-jvm")
    harmony_f46_ets = os.path.join(PLATFORMS, "harmonyos-next/Final46ExpansionBridge.ets")

    pwa_f46 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computeFinal46ParityVector } from './src/expansion_final46.mjs'; console.log(computeFinal46ParityVector());",
        ],
        cwd=pwa_dir,
        text=True,
    ).strip()
    assert_true(pwa_f46 == EXPECTED_FINAL46_PARITY, f"PWA Final-46 parity mismatch: {pwa_f46}")

    ext_f46 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            "import { computeFinal46ParityVector } from './src/theory_core.mjs'; console.log(computeFinal46ParityVector());",
        ],
        cwd=ext_dir,
        text=True,
    ).strip()
    assert_true(ext_f46 == EXPECTED_FINAL46_PARITY, f"WebExtension Final-46 parity mismatch: {ext_f46}")

    jvm_out = subprocess.check_output(
        [
            JAVA_BIN,
            "-cp", os.path.join(java_dir, "out"),
            "au.curatedtech.musictheorymaster.desktop.UniversalVaultCli",
            "--final46-check",
        ],
        text=True,
    )
    jm = re.search(r"JVM_FINAL46_PARITY=(.+)", jvm_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_FINAL46_PARITY, f"JVM Final-46 parity mismatch: {jvm_out}")

    tmp_f46_mts = "/tmp/mtm_final46_harmony_audit.mts"
    shutil.copyfile(harmony_f46_ets, tmp_f46_mts)
    harmony_f46 = subprocess.check_output(
        [
            "node", "--input-type=module", "-e",
            f"import {{ Final46ExpansionBridge }} from '{tmp_f46_mts}'; console.log(Final46ExpansionBridge.computeFinal46ParityVector());",
        ],
        text=True,
    ).strip()
    assert_true(harmony_f46 == EXPECTED_FINAL46_PARITY, f"HarmonyOS Final-46 parity mismatch: {harmony_f46}")

    swift_f46_txt = open(
        os.path.join(PLATFORMS, "apple-swift-shell/Sources/MusicTheoryMasterCore/Final46ExpansionCore.swift"),
        encoding="utf-8",
    ).read()
    assert_true("computeFinal46ParityVector()" in swift_f46_txt and "expectedFinal46Parity" in swift_f46_txt, "Swift Final-46 contract missing")

    f46_xml_path = os.path.join(
        ROOT,
        "app/build/test-results/testDebugUnitTest/TEST-au.curatedtech.musictheorymaster.model.Final46ExpansionEnginesTest.xml",
    )
    if require_kotlin_xml or os.path.isfile(f46_xml_path):
        assert_true(os.path.isfile(f46_xml_path), f"Missing Kotlin Final-46 XML report: {f46_xml_path}")
        f46_xml_txt = open(f46_xml_path, "r", encoding="utf-8").read()
        km = re.search(r"KOTLIN_FINAL46_PARITY=([^<\n]+)", f46_xml_txt)
        assert_true(km is not None and km.group(1).strip() == EXPECTED_FINAL46_PARITY, f"Kotlin Final-46 parity mismatch in XML: {f46_xml_path}")


def verify_signing_hygiene_and_portable_bundles(require_mapping: bool = True) -> None:
    gitignore_txt = open(os.path.join(ROOT, ".gitignore"), encoding="utf-8").read()
    for pat in ("keystore.properties", "*.jks", "*.keystore", "*.p12"):
        assert_true(pat in gitignore_txt, f".gitignore missing secret protection pattern: {pat}")

    gradle_txt = open(os.path.join(ROOT, "app/build.gradle.kts"), encoding="utf-8").read()
    for needle in ("MTM_UPLOAD_STORE_FILE", "keystore.properties", "enableV2Signing = true", "enableV3Signing = true"):
        assert_true(needle in gradle_txt, f"app/build.gradle.kts missing opt-in release signing clause: {needle}")

    for dirpath, dirnames, filenames in os.walk(ROOT):
        dirnames[:] = [d for d in dirnames if d not in (".git", ".gradle", "build", "app/build")]
        if os.path.relpath(dirpath, ROOT).startswith("app/build"):
            continue
        for fname in filenames:
            low = fname.lower()
            if low == "keystore.properties" or low.endswith((".jks", ".keystore", ".p12", ".pfx")):
                raise AssertionError(f"Signing secret/keystore detected inside workspace: {os.path.join(dirpath, fname)}")

    jar_path = os.path.join(PLATFORMS, "desktop-posix-jvm/dist/mtm-universal-vault-cli-1.0.0.jar")
    assert_true(os.path.isfile(jar_path), f"Missing portable Desktop JAR: {jar_path}")
    jar_out = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase9-check"],
        text=True,
    )
    jm = re.search(r"JVM_PHASE9_PARITY=(.+)", jar_out)
    assert_true(jm is not None and jm.group(1).strip() == EXPECTED_PHASE9_PARITY, f"Portable JAR Phase 9 parity mismatch: {jar_out}")
    jar_out10 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase10-check"],
        text=True,
    )
    jm10 = re.search(r"JVM_PHASE10_PARITY=(.+)", jar_out10)
    assert_true(jm10 is not None and jm10.group(1).strip() == EXPECTED_PHASE10_PARITY, f"Portable JAR Phase 10 parity mismatch: {jar_out10}")
    jar_out11 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase11-check"],
        text=True,
    )
    jm11 = re.search(r"JVM_PHASE11_PARITY=(.+)", jar_out11)
    assert_true(jm11 is not None and jm11.group(1).strip() == EXPECTED_PHASE11_PARITY, f"Portable JAR Phase 11 parity mismatch: {jar_out11}")
    jar_out12 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase12-check"],
        text=True,
    )
    jm12 = re.search(r"JVM_PHASE12_PARITY=(.+)", jar_out12)
    assert_true(jm12 is not None and jm12.group(1).strip() == EXPECTED_PHASE12_PARITY, f"Portable JAR Phase 12 parity mismatch: {jar_out12}")
    jar_out13 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase13-check"],
        text=True,
    )
    jm13 = re.search(r"JVM_PHASE13_PARITY=(.+)", jar_out13)
    assert_true(jm13 is not None and jm13.group(1).strip() == EXPECTED_PHASE13_PARITY, f"Portable JAR Phase 13 parity mismatch: {jar_out13}")
    jar_out14 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase14-check"],
        text=True,
    )
    jm14 = re.search(r"JVM_PHASE14_PARITY=(.+)", jar_out14)
    assert_true(jm14 is not None and jm14.group(1).strip() == EXPECTED_PHASE14_PARITY, f"Portable JAR Phase 14 parity mismatch: {jar_out14}")
    jar_out15 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase15-check"],
        text=True,
    )
    jm15 = re.search(r"JVM_PHASE15_PARITY=(.+)", jar_out15)
    assert_true(jm15 is not None and jm15.group(1).strip() == EXPECTED_PHASE15_PARITY, f"Portable JAR Phase 15 parity mismatch: {jar_out15}")
    jar_out16 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase16-check"],
        text=True,
    )
    jm16 = re.search(r"JVM_PHASE16_PARITY=(.+)", jar_out16)
    assert_true(jm16 is not None and jm16.group(1).strip() == EXPECTED_PHASE16_PARITY, f"Portable JAR Phase 16 parity mismatch: {jar_out16}")
    jar_out17 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase17-check"],
        text=True,
    )
    jm17 = re.search(r"JVM_PHASE17_PARITY=(.+)", jar_out17)
    assert_true(jm17 is not None and jm17.group(1).strip() == EXPECTED_PHASE17_PARITY, f"Portable JAR Phase 17 parity mismatch: {jar_out17}")
    jar_out18 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase18-check"],
        text=True,
    )
    jm18 = re.search(r"JVM_PHASE18_PARITY=(.+)", jar_out18)
    assert_true(jm18 is not None and jm18.group(1).strip() == EXPECTED_PHASE18_PARITY, f"Portable JAR Phase 18 parity mismatch: {jar_out18}")
    jar_out19 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase19-check"],
        text=True,
    )
    jm19 = re.search(r"JVM_PHASE19_PARITY=(.+)", jar_out19)
    assert_true(jm19 is not None and jm19.group(1).strip() == EXPECTED_PHASE19_PARITY, f"Portable JAR Phase 19 parity mismatch: {jar_out19}")
    jar_out20 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase20-check"],
        text=True,
    )
    jm20 = re.search(r"JVM_PHASE20_PARITY=(.+)", jar_out20)
    assert_true(jm20 is not None and jm20.group(1).strip() == EXPECTED_PHASE20_PARITY, f"Portable JAR Phase 20 parity mismatch: {jar_out20}")
    jar_out21 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase21-check"],
        text=True,
    )
    jm21 = re.search(r"JVM_PHASE21_PARITY=(.+)", jar_out21)
    assert_true(jm21 is not None and jm21.group(1).strip() == EXPECTED_PHASE21_PARITY, f"Portable JAR Phase 21 parity mismatch: {jar_out21}")
    jar_out22 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase22-check"],
        text=True,
    )
    jm22 = re.search(r"JVM_PHASE22_PARITY=(.+)", jar_out22)
    assert_true(jm22 is not None and jm22.group(1).strip() == EXPECTED_PHASE22_PARITY, f"Portable JAR Phase 22 parity mismatch: {jar_out22}")
    jar_out23 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase23-check"],
        text=True,
    )
    jm23 = re.search(r"JVM_PHASE23_PARITY=(.+)", jar_out23)
    assert_true(jm23 is not None and jm23.group(1).strip() == EXPECTED_PHASE23_PARITY, f"Portable JAR Phase 23 parity mismatch: {jar_out23}")
    jar_out24 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase24-check"],
        text=True,
    )
    jm24 = re.search(r"JVM_PHASE24_PARITY=(.+)", jar_out24)
    assert_true(jm24 is not None and jm24.group(1).strip() == EXPECTED_PHASE24_PARITY, f"Portable JAR Phase 24 parity mismatch: {jar_out24}")
    jar_out25 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase25-check"],
        text=True,
    )
    jm25 = re.search(r"JVM_PHASE25_PARITY=(.+)", jar_out25)
    assert_true(jm25 is not None and jm25.group(1).strip() == EXPECTED_PHASE25_PARITY, f"Portable JAR Phase 25 parity mismatch: {jar_out25}")
    jar_out26 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase26-check"],
        text=True,
    )
    jm26 = re.search(r"JVM_PHASE26_PARITY=(.+)", jar_out26)
    assert_true(jm26 is not None and jm26.group(1).strip() == EXPECTED_PHASE26_PARITY, f"Portable JAR Phase 26 parity mismatch: {jar_out26}")
    jar_out27 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase27-check"],
        text=True,
    )
    jm27 = re.search(r"JVM_PHASE27_PARITY=(.+)", jar_out27)
    assert_true(jm27 is not None and jm27.group(1).strip() == EXPECTED_PHASE27_PARITY, f"Portable JAR Phase 27 parity mismatch: {jar_out27}")
    jar_out28 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase28-check"],
        text=True,
    )
    jm28 = re.search(r"JVM_PHASE28_PARITY=(.+)", jar_out28)
    assert_true(jm28 is not None and jm28.group(1).strip() == EXPECTED_PHASE28_PARITY, f"Portable JAR Phase 28 parity mismatch: {jar_out28}")
    jar_out29 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase29-check"],
        text=True,
    )
    jm29 = re.search(r"JVM_PHASE29_PARITY=(.+)", jar_out29)
    assert_true(jm29 is not None and jm29.group(1).strip() == EXPECTED_PHASE29_PARITY, f"Portable JAR Phase 29 parity mismatch: {jar_out29}")
    jar_out30 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase30-check"],
        text=True,
    )
    jm30 = re.search(r"JVM_PHASE30_PARITY=(.+)", jar_out30)
    assert_true(jm30 is not None and jm30.group(1).strip() == EXPECTED_PHASE30_PARITY, f"Portable JAR Phase 30 parity mismatch: {jar_out30}")
    jar_out31 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase31-check"],
        text=True,
    )
    jm31 = re.search(r"JVM_PHASE31_PARITY=(.+)", jar_out31)
    assert_true(jm31 is not None and jm31.group(1).strip() == EXPECTED_PHASE31_PARITY, f"Portable JAR Phase 31 parity mismatch: {jar_out31}")
    jar_out32 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase32-check"],
        text=True,
    )
    jm32 = re.search(r"JVM_PHASE32_PARITY=(.+)", jar_out32)
    assert_true(jm32 is not None and jm32.group(1).strip() == EXPECTED_PHASE32_PARITY, f"Portable JAR Phase 32 parity mismatch: {jar_out32}")
    jar_out33 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase33-check"],
        text=True,
    )
    jm33 = re.search(r"JVM_PHASE33_PARITY=(.+)", jar_out33)
    assert_true(jm33 is not None and jm33.group(1).strip() == EXPECTED_PHASE33_PARITY, f"Portable JAR Phase 33 parity mismatch: {jar_out33}")
    jar_out34 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase34-check"],
        text=True,
    )
    jm34 = re.search(r"JVM_PHASE34_PARITY=(.+)", jar_out34)
    assert_true(jm34 is not None and jm34.group(1).strip() == EXPECTED_PHASE34_PARITY, f"Portable JAR Phase 34 parity mismatch: {jar_out34}")
    jar_out35 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase35-check"],
        text=True,
    )
    jm35 = re.search(r"JVM_PHASE35_PARITY=(.+)", jar_out35)
    assert_true(jm35 is not None and jm35.group(1).strip() == EXPECTED_PHASE35_PARITY, f"Portable JAR Phase 35 parity mismatch: {jar_out35}")
    jar_out36 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase36-check"],
        text=True,
    )
    jm36 = re.search(r"JVM_PHASE36_PARITY=(.+)", jar_out36)
    assert_true(jm36 is not None and jm36.group(1).strip() == EXPECTED_PHASE36_PARITY, f"Portable JAR Phase 36 parity mismatch: {jar_out36}")
    jar_out37 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase37-check"],
        text=True,
    )
    jm37 = re.search(r"JVM_PHASE37_PARITY=(.+)", jar_out37)
    assert_true(jm37 is not None and jm37.group(1).strip() == EXPECTED_PHASE37_PARITY, f"Portable JAR Phase 37 parity mismatch: {jar_out37}")
    jar_out38 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--phase38-check"],
        text=True,
    )
    jm38 = re.search(r"JVM_PHASE38_PARITY=(.+)", jar_out38)
    assert_true(jm38 is not None and jm38.group(1).strip() == EXPECTED_PHASE38_PARITY, f"Portable JAR Phase 38 parity mismatch: {jar_out38}")
    jar_out50 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--first50-check"],
        text=True,
    )
    jm50 = re.search(r"JVM_FIRST50_PARITY=(.+)", jar_out50)
    assert_true(jm50 is not None and jm50.group(1).strip() == EXPECTED_FIRST50_PARITY, f"Portable JAR First-50 parity mismatch: {jar_out50}")
    jar_out46 = subprocess.check_output(
        [JAVA_BIN, "-jar", jar_path, "--final46-check"],
        text=True,
    )
    jm46 = re.search(r"JVM_FINAL46_PARITY=(.+)", jar_out46)
    assert_true(jm46 is not None and jm46.group(1).strip() == EXPECTED_FINAL46_PARITY, f"Portable JAR Final-46 parity mismatch: {jar_out46}")

    pwa_zip = os.path.join(PLATFORMS, "pwa-universal-snippet-vault/dist/mtm-offline-pwa-1.0.0.zip")
    assert_true(os.path.isfile(pwa_zip), f"Missing portable Offline PWA ZIP: {pwa_zip}")
    local_user_b = re.compile(rb"/Users" + rb"/(?!sample/|tester/|dev/|admin/)[A-Za-z0-9._-]+", re.I)
    devconsole_b = re.compile(rb"webstore/" + rb"devconsole", re.I)
    with zipfile.ZipFile(pwa_zip, "r") as zf:
        infos = zf.infolist()
        assert_true(len(infos) >= 22, f"Expected >= 22 entries in Offline PWA ZIP, got {len(infos)}")
        for info in infos:
            raw = zf.read(info.filename)
            if not info.filename.endswith(".png"):
                assert_true(not local_user_b.search(raw) and not devconsole_b.search(raw), f"Disallowed PII/path in PWA ZIP entry: {info.filename}")

    mapping_path = os.path.join(ROOT, "app/build/outputs/mapping/release/mapping.txt")
    if require_mapping or os.path.isfile(mapping_path):
        assert_true(os.path.isfile(mapping_path), f"Missing R8 mapping.txt: {mapping_path}")
        dyn_bytes = [
            re.compile(re.escape(tok.encode("utf-8")), re.I)
            for tok in sorted(_load_sensitive_developer_tokens())
        ]
        checks = [local_user_b, devconsole_b, *dyn_bytes]
        tail = b""
        with open(mapping_path, "rb") as mf:
            while True:
                chunk = mf.read(4 * 1024 * 1024)
                if not chunk:
                    break
                buf = tail + chunk
                for pat in checks:
                    if pat.search(buf):
                        raise AssertionError(f"PII/local-path leak matched inside R8 mapping.txt: {pat.pattern!r}")
                tail = buf[-256:]


def main() -> int:
    pre_gradle = "--pre-gradle" in sys.argv[1:]
    verify_six_runtime_roots()
    verify_phase1_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase2_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase3_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase4_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase5_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase6_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase7_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase8_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase9_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase10_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase11_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase12_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase13_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase14_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase15_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase16_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase17_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase18_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase19_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase20_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase21_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase22_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase23_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase24_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase25_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase26_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase27_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase28_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase29_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase30_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase31_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase32_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase33_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase34_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase35_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase36_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase37_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_phase38_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_first50_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_final46_six_runtime_parity(require_kotlin_xml=not pre_gradle)
    verify_cross_runtime_json_interop()
    verify_manifests_and_assets()
    verify_security_and_zero_pii()
    verify_signing_hygiene_and_portable_bundles(require_mapping=not pre_gradle)
    print(
        f"ALL_CROSS_PLATFORM_AUDITS_PASSED root={EXPECTED_ROOT} "
        f"phase1={EXPECTED_PHASE1_PARITY} phase2={EXPECTED_PHASE2_PARITY} "
        f"phase3={EXPECTED_PHASE3_PARITY} phase4={EXPECTED_PHASE4_PARITY} "
        f"phase5={EXPECTED_PHASE5_PARITY} phase6={EXPECTED_PHASE6_PARITY} "
        f"phase7={EXPECTED_PHASE7_PARITY} phase8={EXPECTED_PHASE8_PARITY} "
        f"phase9={EXPECTED_PHASE9_PARITY} phase10={EXPECTED_PHASE10_PARITY} "
        f"phase11={EXPECTED_PHASE11_PARITY} phase12={EXPECTED_PHASE12_PARITY} "
        f"phase13={EXPECTED_PHASE13_PARITY} phase14={EXPECTED_PHASE14_PARITY} "
        f"phase15={EXPECTED_PHASE15_PARITY} phase16={EXPECTED_PHASE16_PARITY} "
        f"phase17={EXPECTED_PHASE17_PARITY} phase18={EXPECTED_PHASE18_PARITY} "
        f"phase19={EXPECTED_PHASE19_PARITY} phase20={EXPECTED_PHASE20_PARITY} "
        f"phase21={EXPECTED_PHASE21_PARITY} phase22={EXPECTED_PHASE22_PARITY} "
        f"phase23={EXPECTED_PHASE23_PARITY} phase24={EXPECTED_PHASE24_PARITY} "
        f"phase25={EXPECTED_PHASE25_PARITY} phase26={EXPECTED_PHASE26_PARITY} "
        f"phase27={EXPECTED_PHASE27_PARITY} phase28={EXPECTED_PHASE28_PARITY} "
        f"phase29={EXPECTED_PHASE29_PARITY} phase30={EXPECTED_PHASE30_PARITY} "
        f"phase31={EXPECTED_PHASE31_PARITY} phase32={EXPECTED_PHASE32_PARITY} "
        f"phase33={EXPECTED_PHASE33_PARITY} phase34={EXPECTED_PHASE34_PARITY} "
        f"phase35={EXPECTED_PHASE35_PARITY} phase36={EXPECTED_PHASE36_PARITY} "
        f"phase37={EXPECTED_PHASE37_PARITY} "
        f"phase38={EXPECTED_PHASE38_PARITY} "
        f"first50={EXPECTED_FIRST50_PARITY} "
        f"final46={EXPECTED_FINAL46_PARITY}"
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
