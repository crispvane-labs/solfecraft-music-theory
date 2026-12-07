package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.MetronomeTimeSignature
import au.curatedtech.musictheorymaster.audio.SynthVoice
import au.curatedtech.musictheorymaster.audio.WavBouncePreset
import au.curatedtech.musictheorymaster.data.DailyGoalPreset
import au.curatedtech.musictheorymaster.data.PinnedFeaturesCodec
import au.curatedtech.musictheorymaster.data.ProgressBackupCodec
import au.curatedtech.musictheorymaster.data.UserProgress
import au.curatedtech.musictheorymaster.data.WorksheetTemplate
import au.curatedtech.musictheorymaster.navigation.CadenceDestination
import au.curatedtech.musictheorymaster.ui.theme.AppThemeMode
import au.curatedtech.musictheorymaster.viewmodel.LessonTabMode
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MasterSearchCatalogTest {

    @Test
    fun emptyQuery_returnsEmptyListToKeepPathClean() {
        assertTrue(MasterSearchCatalog.search("").isEmpty())
        assertTrue(MasterSearchCatalog.search("   ").isEmpty())
        assertEquals(0, MasterSearchCatalog.countMatches(""))
        assertEquals(0, MasterSearchCatalog.countMatches("   "))
    }

    @Test
    fun catalogIntegrity_uniqueIdsAndNonBlankFields() {
        val all = MasterSearchCatalog.items
        assertTrue("Expected 600+ comprehensive master search items, got ${all.size}", all.size >= 600)
        val ids = HashSet<String>(all.size)
        for (item in all) {
            assertTrue("Duplicate MasterSearchItem id: ${item.id}", ids.add(item.id))
            assertFalse("Blank title for ${item.id}", item.title.isBlank())
            assertFalse("Blank subtitle for ${item.id}", item.subtitle.isBlank())
            assertFalse("Blank badge for ${item.id}", item.command.badge.isBlank())
            assertTrue("Empty keywords for ${item.id}", item.keywords.isNotEmpty())
        }
    }

    @Test
    fun allFiveDockTabs_haveSearchRightOfToolsAndAreTopRanked() {
        val dockTabs = CadenceDestination.entries
        assertEquals(
            listOf("Path", "Lesson", "Harmony", "Tools", "Search"),
            dockTabs.map { it.label },
        )
        assertEquals("tools", dockTabs[3].route)
        assertEquals("search", dockTabs[4].route)

        assertEquals(MasterSearchCatalog.JumpTab.PATH, MasterSearchCatalog.search("path tab").first().command.tab)
        assertEquals(MasterSearchCatalog.JumpTab.LESSON, MasterSearchCatalog.search("lesson tab").first().command.tab)
        assertEquals(MasterSearchCatalog.JumpTab.HARMONY, MasterSearchCatalog.search("harmony tab").first().command.tab)
        assertEquals(MasterSearchCatalog.JumpTab.TOOLS, MasterSearchCatalog.search("tools tab").first().command.tab)
        assertEquals(MasterSearchCatalog.JumpTab.SEARCH, MasterSearchCatalog.search("search tab").first().command.tab)
        assertEquals(MasterSearchCatalog.JumpTab.SEARCH, MasterSearchCatalog.search("pinned features").first().command.tab)
    }

    @Test
    fun pinAndUnpinFeatures_persistsOrderRoundTripsBackupAndResolvesEveryFeature() {
        var pinned = emptyList<String>()
        // Tap "Pin" on three features across different tabs
        pinned = PinnedFeaturesCodec.toggle(pinned, "tools:metronome")
        pinned = PinnedFeaturesCodec.toggle(pinned, "feature-361")
        pinned = PinnedFeaturesCodec.toggle(pinned, "harmony-eardeck-jazzharmony")
        assertEquals(listOf("tools:metronome", "feature-361", "harmony-eardeck-jazzharmony"), pinned)

        // Encode/decode persistence (simulating DataStore restart)
        val encoded = PinnedFeaturesCodec.encode(pinned)
        val decoded = PinnedFeaturesCodec.decode(encoded)
        assertEquals(pinned, decoded)

        // Resolve for display in Search tab "Pinned features" section
        val resolved = MasterSearchCatalog.resolvePinnedItems(decoded)
        assertEquals(3, resolved.size)
        assertEquals("tools:metronome", resolved[0].first)
        assertTrue(resolved[1].second.title.contains("361"))
        assertEquals(EarDeckMode.JazzHarmony, resolved[2].second.command.earDeckMode)

        // Tap yellow star symbol on "feature-361" -> unpins and reverts cleanly
        val afterUnpin = PinnedFeaturesCodec.toggle(decoded, "feature-361")
        assertEquals(listOf("tools:metronome", "harmony-eardeck-jazzharmony"), afterUnpin)

        // Round-trip through SHA-256 verified ProgressBackupCodec
        val backupJson = ProgressBackupCodec.encode(UserProgress(pinnedFeatureIds = afterUnpin))
        val imported = ProgressBackupCodec.decodeAndValidate(backupJson, requireValidChecksum = true)
        assertTrue(imported is au.curatedtech.musictheorymaster.data.BackupImportResult.Success)
        assertEquals(
            afterUnpin,
            (imported as au.curatedtech.musictheorymaster.data.BackupImportResult.Success).progress.pinnedFeatureIds,
        )

        // Verify EVERY item ID and EVERY anchorId in MasterSearchCatalog resolves cleanly when pinned
        for (item in MasterSearchCatalog.items) {
            assertNotNull("Pin key '${item.id}' failed to resolve", MasterSearchCatalog.resolvePinnedItem(item.id))
            item.command.anchorId?.let { anchor ->
                assertNotNull("Anchor pin key '$anchor' failed to resolve", MasterSearchCatalog.resolvePinnedItem(anchor))
            }
        }
    }

    @Test
    fun allElevenLessonTabModesAndNestedSubTabs_areMappedAndSearchable() {
        val mappedModes = MasterSearchCatalog.items.mapNotNull { it.command.lessonModeName }.toSet()
        for (mode in LessonTabMode.entries) {
            assertTrue("LessonTabMode.${mode.name} missing from MasterSearchCatalog", mode.name in mappedModes)
        }

        // Verify all 3 SpeedReader sub-modes (0, 1, 2)
        for (sub in 0..2) {
            assertTrue(
                "Missing SpeedReader subMode=$sub",
                MasterSearchCatalog.items.any { it.command.lessonModeName == "SpeedReader" && it.command.speedSubMode == sub },
            )
        }
        // Verify all 6 SATB sub-tabs (0..5)
        for (sub in 0..5) {
            assertTrue(
                "Missing SatbLab subTab=$sub",
                MasterSearchCatalog.items.any { it.command.lessonModeName == "SatbLab" && it.command.satbSubTabIndex == sub },
            )
        }
        // Verify all 10 AnalysisLab sub-tabs (0..9)
        for (sub in 0..9) {
            assertTrue(
                "Missing AnalysisLab subTab=$sub",
                MasterSearchCatalog.items.any { it.command.lessonModeName == "AnalysisLab" && it.command.analysisSubTabIndex == sub },
            )
        }
        // Verify all 6 Transposer sub-tabs (0..5)
        for (sub in 0..5) {
            assertTrue(
                "Missing Transposer subTab=$sub",
                MasterSearchCatalog.items.any { it.command.lessonModeName == "Transposer" && it.command.transposerSubTabIndex == sub },
            )
        }
        // Verify all 3 TermsLab sub-modes (0..2)
        for (sub in 0..2) {
            assertTrue(
                "Missing TermsLab subMode=$sub",
                MasterSearchCatalog.items.any { it.command.lessonModeName == "TermsLab" && it.command.termsSubModeIndex == sub },
            )
        }

        // Spot-check deep nested keywords
        assertTrue(MasterSearchCatalog.search("schenkerian ursatz").any { it.command.lessonModeName == "AnalysisLab" && it.command.analysisSubTabIndex == 7 })
        assertTrue(MasterSearchCatalog.search("12-tone serial matrix").any { it.command.lessonModeName == "AnalysisLab" && it.command.analysisSubTabIndex == 6 })
        assertTrue(MasterSearchCatalog.search("tonnetz coltrane").any { it.command.lessonModeName == "AnalysisLab" && it.command.analysisSubTabIndex == 5 })
        assertTrue(MasterSearchCatalog.search("partimento prinner").any { it.command.lessonModeName == "AnalysisLab" && it.command.analysisSubTabIndex == 8 })
        assertTrue(MasterSearchCatalog.search("messiaen").any { it.command.lessonModeName == "AnalysisLab" && it.command.analysisSubTabIndex == 9 })
        assertTrue(MasterSearchCatalog.search("fugue stretto").any { it.command.lessonModeName == "SatbLab" && it.command.satbSubTabIndex == 3 })
        assertTrue(MasterSearchCatalog.search("invertible counterpoint").any { it.command.lessonModeName == "SatbLab" && it.command.satbSubTabIndex == 5 })
        assertTrue(MasterSearchCatalog.search("custom study decks").any { it.command.lessonModeName == "CustomDecks" })
    }

    @Test
    fun allTwelveHarmonyEarDeckModes_areMappedAndAutoSelected() {
        for (earMode in EarDeckMode.entries) {
            val hits = MasterSearchCatalog.search(earMode.label, limit = 50)
            assertTrue(
                "EarDeckMode.${earMode.name} (${earMode.label}) not found via search",
                hits.any { it.command.tab == MasterSearchCatalog.JumpTab.HARMONY && it.command.earDeckMode == earMode },
            )
        }
        assertTrue(MasterSearchCatalog.search("barry harris").any { it.command.earDeckMode == EarDeckMode.JazzHarmony })
        assertTrue(MasterSearchCatalog.search("bebop enclosure").any { it.command.earDeckMode == EarDeckMode.JazzHarmony })
        assertTrue(MasterSearchCatalog.search("compound intervals").any { it.command.earDeckMode == EarDeckMode.AdvancedEar })
    }

    @Test
    fun allUserSettingsAndPreferenceEnums_areMappedAndSearchable() {
        //Learner profile dialog
        assertTrue(MasterSearchCatalog.search("edit learner name").any { it.command.openPathProfileDialog })

        // Every SynthVoice
        for (v in SynthVoice.entries) {
            assertTrue("Missing SynthVoice ${v.label}", MasterSearchCatalog.search(v.label, limit = 50).any { it.command.anchorId == "tools:synth_voice" })
        }
        // Every AppThemeMode
        for (tm in AppThemeMode.entries) {
            assertTrue("Missing AppThemeMode ${tm.label}", MasterSearchCatalog.search(tm.label, limit = 50).any { it.command.anchorId == "tools:theme_a11y" })
        }
        // Every StaffClefMode & KeyLabelMode
        for (clef in StaffClefMode.entries) {
            assertTrue("Missing StaffClefMode ${clef.label}", MasterSearchCatalog.search(clef.label, limit = 50).any { it.command.anchorId == "tools:clef_labels" })
        }
        for (kl in KeyLabelMode.entries) {
            assertTrue("Missing KeyLabelMode ${kl.label}", MasterSearchCatalog.search(kl.label, limit = 50).any { it.command.anchorId == "tools:clef_labels" })
        }
        // Every MetronomeTimeSignature
        for (ts in MetronomeTimeSignature.entries) {
            assertTrue("Missing MetronomeTimeSignature ${ts.label}", MasterSearchCatalog.search("metronome ${ts.label}", limit = 50).any { it.command.anchorId == "tools:metronome" })
        }
        // Every DailyGoalPreset
        for (goal in DailyGoalPreset.entries) {
            assertTrue("Missing DailyGoalPreset ${goal.label}", MasterSearchCatalog.search(goal.label, limit = 50).any { it.command.anchorId == "path:daily_goal" })
        }
        // Every FretboardInstrument
        for (fb in FretboardInstrument.entries) {
            assertTrue("Missing FretboardInstrument ${fb.label}", MasterSearchCatalog.search(fb.shortLabel, limit = 50).any { it.command.anchorId == "tools:fretboard" })
        }
        // Every TransposingInstrument
        for (ti in TransposingInstrument.entries) {
            assertTrue("Missing TransposingInstrument ${ti.label}", MasterSearchCatalog.search(ti.label, limit = 50).any { it.command.lessonModeName == "Transposer" })
        }
        // Every WorksheetTemplate & WavBouncePreset
        for (tpl in WorksheetTemplate.entries) {
            assertTrue("Missing WorksheetTemplate ${tpl.label}", MasterSearchCatalog.search(tpl.shortLabel, limit = 50).any { it.command.anchorId == "tools:PrintableWorksheetCard" })
        }
        for (wav in WavBouncePreset.entries) {
            assertTrue("Missing WavBouncePreset ${wav.title}", MasterSearchCatalog.search(wav.shortLabel, limit = 50).any { it.command.anchorId == "tools:WavBounceExportCard" })
        }

        // Core preference keywords
        val settingQueries = mapOf(
            "streak reminder" to "path:DailyStreakReminderCard",
            "haptics vibration" to "tools:sound_haptics",
            "success chimes" to "tools:sound_haptics",
            "tap tempo swing" to "tools:metronome",
            "415 hz baroque" to "tools:drone_a4",
            "432 hz" to "tools:drone_a4",
            "442 hz" to "tools:drone_a4",
            "usb midi" to "tools:usb_midi",
            "encrypted .mtmenc" to "tools:backup_safety",
            "reset progress" to "tools:backup_safety",
            "teacher csv" to "tools:teacher_csv",
            "privacy audit" to "tools:privacy_audit",
            "privacy policy" to "tools:about_licenses",
            "studio profiles" to "tools:StudioProfilesCard",
            "studio pin" to "tools:StudioPinAuditCard",
        )
        for ((q, expectedAnchor) in settingQueries) {
            assertTrue(
                "Setting query '$q' did not resolve to $expectedAnchor",
                MasterSearchCatalog.search(q, limit = 40).any { it.command.anchorId == expectedAnchor },
            )
        }
    }

    @Test
    fun allCurriculumLessonsKeysScalesProgressionsAndMusicalTerms_areSearchable() {
        for (lesson in MusicTheoryCatalog.curriculumLessons) {
            val hits = MasterSearchCatalog.search(lesson.title, limit = 40)
            assertTrue("Lesson '${lesson.title}' not found", hits.any { it.command.lessonId == lesson.id })
        }
        for (tKey in MusicTheoryCatalog.transpositionKeys) {
            val hits = MasterSearchCatalog.search(tKey.majorDisplayName, limit = 40)
            assertTrue("Key '${tKey.majorDisplayName}' not found", hits.any { it.command.transposedKeyId == tKey.id })
        }
        for (sf in MusicTheoryCatalog.scaleFormulas.distinctBy { it.name }) {
            val hits = MasterSearchCatalog.search(sf.name, limit = 40)
            assertTrue("Scale '${sf.name}' not found", hits.any { it.command.anchorId == "tools:scale_formulas" })
        }
        for (preset in MusicTheoryCatalog.progressionPresets) {
            val hits = MasterSearchCatalog.search(preset.tag, limit = 40)
            assertTrue("Progression '${preset.tag}' not found", hits.any { it.command.anchorId == "tools:progression_pad" })
        }
        for (term in MusicalTermsCatalog.allTerms) {
            val hits = MasterSearchCatalog.search(term.term, limit = 60)
            assertTrue(
                "Musical term '${term.term}' not found",
                hits.any { it.command.lessonModeName == "TermsLab" && it.command.termsInitialQuery == term.term },
            )
        }
    }

    @Test
    fun allNinetySixFlagshipFeatures305To400AndAllBundledLicensesAndAll354ScreenCards_areMapped() {
        for (fid in 305..400) {
            val hits = MasterSearchCatalog.search("Feature $fid", limit = 30)
            assertTrue(
                "Flagship Feature #$fid missing or unlinked",
                hits.any { it.command.tab == MasterSearchCatalog.JumpTab.TOOLS && it.command.featureId400 == fid && it.command.anchorId != null },
            )
            val hashHits = MasterSearchCatalog.search("#$fid", limit = 30)
            assertTrue("Hashtag query #$fid did not match Feature $fid", hashHits.any { it.command.featureId400 == fid })
        }

        for ((idx, notice) in BundledAssetLicenseInspector.notices.withIndex()) {
            val hits = MasterSearchCatalog.search(notice.title, limit = 30)
            assertTrue(
                "Bundled license notice '${notice.title}' missing",
                hits.any { it.command.anchorId == "tools:bundled_license_inspector" && it.command.featureId400 == 1000 + idx },
            )
        }

        assertEquals(354, MasterSearchScreenItems.items.size)
        for (cardItem in MasterSearchScreenItems.items) {
            assertNotNull("Null anchorId on ${cardItem.id}", cardItem.command.anchorId)
            val hits = MasterSearchCatalog.search(cardItem.title, limit = 80)
            assertTrue("Screen card '${cardItem.title}' (${cardItem.id}) not searchable by title", hits.any { it.id == cardItem.id })
        }
    }

    @Test
    fun normalizer_handlesDiacriticsEnharmonicsPunctuationAndMultiWordQueries() {
        // Diacritics (Solfège -> solfege, Burgmüller -> burgmuller)
        assertTrue(MasterSearchCatalog.search("solfege").any { it.title.contains("Solfège") || it.title.contains("Solfege") || it.title.contains("Scale Degrees") })
        assertTrue(MasterSearchCatalog.search("burgmuller").any { it.command.featureId400 == 341 })

        // Enharmonic accidentals (F♯ == F# == F sharp; B♭ == Bb == B flat)
        assertTrue(MasterSearchCatalog.search("f sharp major").any { it.command.transposedKeyId == "Fs" })
        assertTrue(MasterSearchCatalog.search("f# major").any { it.command.transposedKeyId == "Fs" })
        assertTrue(MasterSearchCatalog.search("b flat clarinet").any { it.command.lessonModeName == "Transposer" })
        assertTrue(MasterSearchCatalog.search("bb clarinet").any { it.command.lessonModeName == "Transposer" })

        // Hyphen / slash / space equivalence
        assertTrue(MasterSearchCatalog.search("drop2").isNotEmpty())
        assertTrue(MasterSearchCatalog.search("drop-2").isNotEmpty())
        assertTrue(MasterSearchCatalog.search("sm2").isNotEmpty())
        assertTrue(MasterSearchCatalog.search("apa7").any { it.command.tab == MasterSearchCatalog.JumpTab.HARMONY })
        assertTrue(MasterSearchCatalog.search("apa 7").any { it.command.tab == MasterSearchCatalog.JumpTab.HARMONY })
        assertTrue(MasterSearchCatalog.search("9/8 aksak").isNotEmpty())
    }

    @Test
    fun everyReferencedAnchorId_existsVerbatimInUiSourceFiles() {
        val uiRoot = File("src/main/java/au/curatedtech/musictheorymaster/ui")
        if (!uiRoot.exists()) return
        val uiCorpus = uiRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .joinToString("\n") { it.readText() }

        val referencedAnchors = MasterSearchCatalog.items
            .mapNotNull { it.command.anchorId }
            .toSet()
        assertTrue("Expected 380+ distinct UI anchors, got ${referencedAnchors.size}", referencedAnchors.size >= 380)

        for (anchor in referencedAnchors) {
            assertTrue(
                "Anchor \"$anchor\" is referenced in MasterSearchCatalog but missing from UI screens!",
                uiCorpus.contains("\"$anchor\""),
            )
        }
    }
}
