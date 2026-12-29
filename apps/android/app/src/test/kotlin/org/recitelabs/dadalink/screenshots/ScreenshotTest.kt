package org.recitelabs.dadalink.screenshots

import androidx.annotation.Keep
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Share
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.io.File
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.recitelabs.dadalink.R
import org.recitelabs.dadalink.core.designsystem.component.BottomBarItem
import org.recitelabs.dadalink.core.designsystem.component.DadaBottomBar
import org.recitelabs.dadalink.core.designsystem.icon.DadaIcons
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme
import org.recitelabs.dadalink.core.designsystem.theme.Script
import org.recitelabs.dadalink.core.domain.safety.PinPolicy
import org.recitelabs.dadalink.core.model.AgencyCheckResult
import org.recitelabs.dadalink.core.model.AgencyStatus
import org.recitelabs.dadalink.core.model.AppLanguage
import org.recitelabs.dadalink.core.model.Article
import org.recitelabs.dadalink.core.model.ArticleCategory
import org.recitelabs.dadalink.core.model.AssistantError
import org.recitelabs.dadalink.core.model.ChatMessage
import org.recitelabs.dadalink.core.model.ChatRole
import org.recitelabs.dadalink.core.model.Country
import org.recitelabs.dadalink.core.model.DisguiseMode
import org.recitelabs.dadalink.core.model.HelpContact
import org.recitelabs.dadalink.core.model.HelpContactKind
import org.recitelabs.dadalink.core.model.HelpSection
import org.recitelabs.dadalink.core.model.LogEntry
import org.recitelabs.dadalink.core.model.SourceRef
import org.recitelabs.dadalink.core.model.WagesSummary
import org.recitelabs.dadalink.core.testing.TestData
import org.recitelabs.dadalink.feature.assistant.AskScreen
import org.recitelabs.dadalink.feature.assistant.AskUiState
import org.recitelabs.dadalink.feature.disguise.calculator.CalculatorScreen
import org.recitelabs.dadalink.feature.disguise.calculator.CalculatorState
import org.recitelabs.dadalink.feature.disguise.calculator.Operator
import org.recitelabs.dadalink.feature.disguise.notes.NotesScreen
import org.recitelabs.dadalink.feature.disguise.unlock.PinUnlockScreen
import org.recitelabs.dadalink.feature.disguise.unlock.PinUnlockUiState
import org.recitelabs.dadalink.feature.health.HealthScreen
import org.recitelabs.dadalink.feature.help.HelpScreen
import org.recitelabs.dadalink.feature.help.HelpUiState
import org.recitelabs.dadalink.feature.home.HomeScreen
import org.recitelabs.dadalink.feature.home.HomeUiState
import org.recitelabs.dadalink.feature.journey.agency.AgencyCheckScreen
import org.recitelabs.dadalink.feature.journey.agency.AgencyCheckUiState
import org.recitelabs.dadalink.feature.journey.articles.ArticleScreen
import org.recitelabs.dadalink.feature.journey.articles.ArticlesScreen
import org.recitelabs.dadalink.feature.journey.articles.ArticlesUiState
import org.recitelabs.dadalink.feature.log.add.AddLogEntryScreen
import org.recitelabs.dadalink.feature.log.add.AddLogEntryUiState
import org.recitelabs.dadalink.feature.log.add.EntryField
import org.recitelabs.dadalink.feature.log.add.EntryKind
import org.recitelabs.dadalink.feature.log.list.EntryDetails
import org.recitelabs.dadalink.feature.log.list.LogScreen
import org.recitelabs.dadalink.feature.log.list.LogUiState
import org.recitelabs.dadalink.feature.onboarding.settings.SafetySettingsScreen
import org.recitelabs.dadalink.feature.onboarding.settings.SafetySettingsUiState
import org.recitelabs.dadalink.feature.onboarding.setup.ContactForm
import org.recitelabs.dadalink.feature.onboarding.setup.SafeSetupScreen
import org.recitelabs.dadalink.feature.onboarding.setup.SafeSetupUiState
import org.recitelabs.dadalink.feature.onboarding.welcome.WelcomeScreen
import org.recitelabs.dadalink.feature.onboarding.welcome.WelcomeUiState
import org.recitelabs.dadalink.feature.sos.SosScreen
import org.recitelabs.dadalink.feature.sos.SosSentScreen
import org.recitelabs.dadalink.feature.sos.SosUiState
import org.recitelabs.dadalink.feature.sos.navigation.ChannelStatus
import org.recitelabs.dadalink.feature.sos.navigation.SosSentRoute
import org.recitelabs.dadalink.ui.more.MoreScreen
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders key screens with sample data (Meron in Riyadh, her sister Almaz) to
 * apps/android/docs/screenshots. Record with `./gradlew :app:recordRoborazziDebug`;
 * during a plain `test` run the captures are skipped.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class ScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private val almazAm = TestData.almaz.copy(name = "አልማዝ", telegram = null)

    /** Saudi directory with the numbers, and their unverified status, from content/directory/sa.yaml. */
    private val directory = TestData.saudiDirectory.copy(
        sections = listOf(
            HelpSection(
                "",
                listOf(
                    HelpContact("sa-embassy", "Ethiopian Embassy, Riyadh", "", "+966 11 482 3919", null, false, HelpContactKind.EMBASSY),
                    HelpContact("sa-mhrsd", "Labour ministry", "", "19911", null, false, HelpContactKind.LABOUR),
                ),
            ),
        ),
    )

    private fun snap(name: String, script: Script = Script.Latin, content: @Composable () -> Unit) {
        compose.setContent { DadaTheme(script = script) { content() } }
        val dir = File(System.getProperty("user.dir"), "../docs/screenshots").canonicalFile
        compose.onRoot().captureRoboImage(File(dir, "$name.png").path)
    }

    @Test fun welcome() = snap("00_welcome") { WelcomeScreen(WelcomeUiState(selected = AppLanguage.AMHARIC), {}, {}) }

    @Test fun safeSetup() = snap("00b_safe_setup") {
        SafeSetupScreen(SafeSetupUiState(nickname = "Meron", pin = "20", contactName = "Almaz", contactRelation = "Sister", contactPhone = "+251 91 100 0000"), {}, {})
    }

    private val now = Instant.parse("2026-10-31T10:00:00Z")
    private val homeState = HomeUiState("Meron", TestData.almaz, Instant.parse("2026-10-29T10:00:00Z"), directory)

    /** A tab inside the real bottom bar, as MainApp shows it. */
    @Composable
    private fun InTab(tab: String, content: @Composable () -> Unit) = Column {
        Box(Modifier.weight(1f)) { content() }
        DadaBottomBar(
            items = listOf(
                BottomBarItem("home", stringResource(R.string.nav_home), DadaIcons.HomeOutline, DadaIcons.Home),
                BottomBarItem("ask", stringResource(R.string.nav_ask), DadaIcons.AskOutline),
                BottomBarItem("help", stringResource(R.string.nav_help), DadaIcons.CallOutline, DadaIcons.Call),
                BottomBarItem("more", stringResource(R.string.nav_more), DadaIcons.Menu),
            ),
            selectedKey = tab, onSelect = {}, sosLabel = "SOS", onSos = {},
        )
    }

    @Composable
    private fun Home(state: HomeUiState) = InTab("home") { HomeScreen(state, { _, _ -> }, {}, {}, {}, now = now) }

    private fun qualified(qualifiers: String, block: () -> Unit) {
        RuntimeEnvironment.setQualifiers(qualifiers)
        block()
    }

    @Test fun home() = snap("01_home") { Home(homeState) }

    @Test fun homeAmharic() = qualified("+am") {
        snap("01_home_am", Script.Ethiopic) { Home(homeState.copy(nickname = "ሜሮን", contact = almazAm, lastCheckIn = Instant.parse("2026-10-30T10:00:00Z"))) }
    }

    @Test fun homeOromo() = qualified("+om") { snap("01_home_om") { Home(homeState) } }

    @Test fun homeFirstRun() = snap("01b_home_no_contact") { Home(HomeUiState()) }

    /** She has checked in today: the card is done and the button steps back. */
    @Test fun homeCheckedIn() = snap("01d_home_checked_in") { Home(homeState.copy(lastCheckIn = now)) }

    @Test fun askStart() = snap("02b_ask_start") { AskScreen(AskUiState(), {}, {}, {}, {}) }

    @Test fun ask() = snap("02_ask_dada") {
        AskScreen(
            AskUiState(
                messages = listOf(
                    ChatMessage("1", ChatRole.USER, "Can my madam keep my passport?"),
                    ChatMessage(
                        "2", ChatRole.ASSISTANT,
                        "No, your passport is yours. In Saudi Arabia your employer is not allowed to keep it without your agreement. [1]\n\n" +
                            "## What you can do\n- Keep a clear photo of it in your private log. [1]\n- Write down the date it was taken. [1]\n" +
                            "- Contact your embassy or the labour ministry. [1]\n\nSources:\n[1] My employer took my passport",
                        sources = listOf(SourceRef("My employer took my passport", null, "passport-taken")),
                    ),
                ),
                rightsAnswers = setOf("2"),
                embassyNumber = "+966114823919",
            ),
            {}, {}, {}, {},
        )
    }

    /** Smallest phones with the largest common font setting: nothing may be cut off or overlap. */
    @Test fun homeLargeFont() = qualified("w320dp-h640dp") {
        RuntimeEnvironment.setFontScale(1.5f)
        snap("01c_home_small_large_font") { Home(homeState) }
    }

    @Test fun sosLargeFont() = qualified("w320dp-h640dp") {
        RuntimeEnvironment.setFontScale(1.5f)
        snap("04c_sos_small_large_font") {
            SosScreen(SosUiState(nickname = "Meron", contact = TestData.almaz, embassyNumber = "+966114823919"), hasPermissions = true, {}, {}, {}, {}, {})
        }
    }

    @Test fun askLargeFont() = qualified("w320dp-h640dp") {
        RuntimeEnvironment.setFontScale(1.5f)
        snap("02c_ask_small_large_font") {
            AskScreen(AskUiState(messages = listOf(ChatMessage("1", ChatRole.USER, "My salary is late"), ChatMessage("2", ChatRole.ASSISTANT, "", error = AssistantError.OFFLINE))), {}, {}, {}, {})
        }
    }

    @Test fun askAmharic() = qualified("+am") {
        snap("02_ask_dada_am", Script.Ethiopic) {
            AskScreen(
                AskUiState(
                    messages = listOf(
                        ChatMessage("1", ChatRole.USER, "አሠሪዬ ፓስፖርቴን ወሰደብኝ"),
                        ChatMessage(
                            "2", ChatRole.ASSISTANT,
                            "ፓስፖርትሽ የአንቺ ነው። ይህ ያንቺ ጥፋት አይደለም፤ እንዲመለስልሽ የመጠየቅ መብት አለሽ።\n\n" +
                                "## ምን ማድረግ ትችያለሽ\n1. ቅጂዎችን አስቀምጪ\n2. በረጋ መንፈስ ጠይቂ\n3. ጻፊው\n4. እርዳታ ጠይቂ",
                            sources = listOf(SourceRef("አሠሪዬ ፓስፖርቴን ወሰደ", null, "passport-taken")),
                        ),
                    ),
                    rightsAnswers = setOf("2"),
                    embassyNumber = "+966114823919",
                ),
                {}, {}, {}, {},
            )
        }
    }

    /** The Saudi groups as the server sends them, with their unverified status. */
    private val helpGroups = directory.copy(
        emergency = directory.emergency.copy(verified = false),
        sections = listOf(
            HelpSection("", listOf(directory.sections[0].contacts[0].copy(description = "Passport, documents, going home")), HelpContactKind.EMBASSY),
            HelpSection("", listOf(directory.sections[0].contacts[1].copy(description = "Unpaid salary, passport kept")), HelpContactKind.LABOUR),
        ),
    )

    @Composable
    private fun Help() = InTab("help") {
        HelpScreen(HelpUiState.Ready(Country.SAUDI_ARABIA, listOf(Country.SAUDI_ARABIA, Country.UAE, Country.KUWAIT, Country.LEBANON), helpGroups), null, {}, {}, {})
    }

    @Test fun help() = snap("03_help_numbers") { Help() }

    @Test fun sos() = snap("04_sos") {
        SosScreen(SosUiState(nickname = "Meron", contact = TestData.almaz.copy(telegram = null), embassyNumber = "+966114823919"), hasPermissions = true, {}, {}, {}, {}, {})
    }

    /** Two seconds into the hold. */
    @Test fun sosHolding() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            DadaTheme {
                SosScreen(SosUiState(nickname = "Meron", contact = TestData.almaz.copy(telegram = null), embassyNumber = "+966114823919"), hasPermissions = true, {}, {}, {}, {}, {})
            }
        }
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithContentDescription("Press and hold", substring = true).performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(1_900)
        val dir = File(System.getProperty("user.dir"), "../docs/screenshots").canonicalFile
        compose.onRoot().captureRoboImage(File(dir, "04d_sos_holding.png").path)
    }

    @Test fun sosAmharic() = qualified("+am") {
        snap("04_sos_am", Script.Ethiopic) {
            SosScreen(SosUiState(nickname = "ሜሮን", contact = almazAm, embassyNumber = "+966114823919"), hasPermissions = true, {}, {}, {}, {}, {})
        }
    }

    @Test fun sosNeedsLocation() = snap("04b_sos_location") {
        SosScreen(SosUiState(nickname = "Meron", contact = TestData.almaz, embassyNumber = null), hasPermissions = false, {}, {}, {}, {}, {})
    }

    @Test fun sosSent() = snap("05_sos_sent") {
        SosSentScreen(SosSentRoute("Almaz", ChannelStatus.SENT, ChannelStatus.QUEUED, "911"), {}, {}, {})
    }

    @Test fun sosNotSentYet() = snap("05b_sos_not_sent_yet") {
        SosSentScreen(SosSentRoute("Almaz", ChannelStatus.OPENED, ChannelStatus.QUEUED, "911", "+966114823919"), {}, {}, {})
    }

    private val entries = listOf(
        LogEntry.Incident(3, LocalDate.of(2026, 10, 20), "Madam took my phone for two days.", listOf("a")),
        LogEntry.Hours(2, LocalDate.of(2026, 10, 18), "", 16.0, false),
        LogEntry.Wage(1, LocalDate.of(2026, 9, 30), "September salary", 1000, 0, "SAR"),
        LogEntry.Wage(4, LocalDate.of(2026, 8, 31), "August salary", 1000, 400, "SAR"),
        LogEntry.Wage(5, LocalDate.of(2026, 7, 31), "", 1000, 1000, "SAR"),
    )

    @Composable
    private fun Log() = LogScreen(LogUiState.Ready(entries, WagesSummary(mapOf("SAR" to 1600L), 2)), {}, {}, {}, {})

    @Test fun log() = snap("06_private_log") { Log() }

    @Test fun logEntry() = snap("06b_log_entry") { Box(Modifier.background(DadaTheme.colors.ground).padding(top = 20.dp)) { EntryDetails(entries[3], {}) } }

    @Composable
    private fun AddWage(expected: String = "1000", received: String = "400", invalid: Set<EntryField> = emptySet()) = AddLogEntryScreen(
        AddLogEntryUiState(date = LocalDate.of(2026, 10, 31), expected = expected, received = received, currency = "SAR", invalid = invalid),
        {}, {}, {}, today = LocalDate.of(2026, 10, 31),
    )

    @Test fun addWage() = snap("06c_add_wage") { AddWage() }

    @Test fun addIncident() = snap("06d_add_incident") {
        AddLogEntryScreen(
            AddLogEntryUiState(kind = EntryKind.INCIDENT, date = LocalDate.of(2026, 10, 30), description = "Madam took my phone for two days."),
            {}, {}, {}, today = LocalDate.of(2026, 10, 31),
        )
    }

    @Test fun notes() = snap("07c_disguise_notes") { NotesScreen({}) }

    @Composable
    private fun Settings() = SafetySettingsScreen(
        SafetySettingsUiState(language = AppLanguage.ENGLISH, disguise = DisguiseMode.CALCULATOR, contactSaved = true),
        {}, {}, {}, {}, ContactForm("Almaz", "Sister", "+251911000000", "", emptySet(), {}, {}, {}, {}), {},
    )

    @Test fun settings() = qualified("h1300dp") { snap("13_safety_settings") { Settings() } }

    /** The real article text, straight from the bundled content. */
    private fun article(id: String, language: String): Article {
        val bundle = File(System.getProperty("user.dir"), "../core/content/src/main/assets/content/bundle.json").readText()
        val json = Json.parseToJsonElement(bundle).jsonObject.getValue("articles").jsonArray.map { it.jsonObject }.first { it.getValue("id").jsonPrimitive.content == id }
        fun text(key: String) = json.getValue(key).jsonObject.getValue(language).jsonPrimitive.content
        return Article(id, ArticleCategory.RIGHTS, null, text("title"), text("summary"), text("body"), null, isDraft = true)
    }

    @Test fun articlePage() = snap("09b_article") { ArticleScreen(article("passport-taken", "en"), {}, {}) }

    @Test fun calculator() = snap("07_disguise_calculator") {
        CalculatorScreen(CalculatorState(entry = "1250", accumulator = java.math.BigDecimal(200), pending = Operator.ADD), {})
    }

    @Test fun pinUnlock() = snap("07b_pin_unlock") { PinUnlockScreen(PinUnlockUiState(entered = "20"), {}, {}) }

    @Test fun agency() = snap("08_agency_check") {
        AgencyCheckScreen(AgencyCheckUiState(query = "Selam Foreign Employment", result = org.recitelabs.dadalink.core.model.AgencyCheckResult.NotFound), {}, {}, {}, {})
    }

    @Test fun rights() = snap("09_contract_rights") {
        ArticlesScreen(
            ArticlesUiState(
                category = ArticleCategory.RIGHTS,
                articles = listOf(
                    Article("rights-sa", ArticleCategory.RIGHTS, Country.SAUDI_ARABIA, "Your rights as a domestic worker in Saudi Arabia", "Saudi Arabia has a special regulation for domestic workers. It gives you a contract, monthly pay, a weekly day off, limits on working hours, and says your employer must not keep your passport.", "", null, false),
                    Article("passport-taken", ArticleCategory.RIGHTS, null, "My employer took my passport", "Your passport belongs to you. Here is what the law says in some countries, and safe steps you can take if your employer keeps it.", "", null, false),
                    Article("unpaid-wages", ArticleCategory.RIGHTS, null, "My employer is not paying my salary", "You have the right to be paid for your work. Keep a record of every payment and know where to complain.", "", null, false),
                    Article("rest-and-working-hours", ArticleCategory.RIGHTS, null, "Rest, sleep and my day off", "You need rest to stay healthy. Many countries give domestic workers daily rest and a weekly day off. Keep a log and know where to complain.", "", null, false),
                ),
                isLoading = false,
            ),
            {}, {}, {},
        )
    }

    @Test fun health() = snap("10_health") {
        HealthScreen(
            listOf(
                Article("pregnancy-abroad", ArticleCategory.HEALTH, null, "I think I am pregnant", "Finding out you are pregnant far from home can be frightening. You are not alone. Here is how to look after your health and get confidential help.", "", null, false),
                Article("loneliness-and-mental-health", ArticleCategory.HEALTH, null, "Feeling lonely, sad or stressed", "Missing home, feeling sad or worried is normal. Here are small things that can help, signs you need more help, and what to do if you feel you cannot go on.", "", null, false),
            ),
            {}, {}, {}, {},
        )
    }

    @Test fun returnHome() = snap("11_return") {
        ArticlesScreen(
            ArticlesUiState(
                category = ArticleCategory.RETURN,
                articles = listOf(
                    Article("arriving-home", ArticleCategory.RETURN, null, "Arriving home at Bole airport", "What usually happens when returnees land in Addis Ababa, and what help you can ask for with food, shelter, health, counselling and getting home.", "", null, false),
                    Article("claiming-unpaid-wages-after-return", ArticleCategory.RETURN, null, "Claiming unpaid wages after you are home", "Getting your unpaid pay from home is hard, but you can still try. Keep your evidence and ask the embassy, your agency and legal helpers.", "", null, false),
                ),
                services = TestData.saudiDirectory.sections.last().contacts,
                isLoading = false,
            ),
            {}, {}, {},
        )
    }

    @Test fun more() = snap("12_more") { InTab("more") { MoreScreen({}, "6.0.0") } }

    /** Every screen that is not covered above in this language or size. For looking at, not for the repository. */
    private fun variants(folder: String, language: String, script: Script = Script.Latin) {
        val articles = listOf("passport-taken", "unpaid-wages", "rest-and-working-hours").map { article(it, language) }
        val screens: List<Pair<String, @Composable () -> Unit>> = listOf(
            "00_welcome" to { WelcomeScreen(WelcomeUiState(selected = AppLanguage.AMHARIC), {}, {}) },
            "01_setup" to { SafeSetupScreen(SafeSetupUiState(pin = "1111", pinError = PinPolicy.Verdict.TOO_SIMPLE), {}, {}) },
            "02_help" to { Help() },
            "03_more" to { InTab("more") { MoreScreen({}, "6.0.0") } },
            "04_sos_sent" to { SosSentScreen(SosSentRoute("Almaz", ChannelStatus.SENT, ChannelStatus.QUEUED, "911", "+966114823919"), {}, {}, {}) },
            "05_sos_pending" to { SosSentScreen(SosSentRoute("Almaz", ChannelStatus.OPENED, ChannelStatus.FAILED, "911", "+966114823919"), {}, {}, {}) },
            "06_sos_failed" to { SosSentScreen(SosSentRoute("Almaz", ChannelStatus.FAILED, ChannelStatus.FAILED, "911"), {}, {}, {}) },
            "07_log" to { Log() },
            "08_log_empty" to { LogScreen(LogUiState.Ready(emptyList(), WagesSummary.Empty), {}, {}, {}, {}) },
            "09_entry" to { Box(Modifier.background(DadaTheme.colors.ground).padding(top = 20.dp)) { EntryDetails(entries[1], {}) } },
            "10_entry_wage" to { Box(Modifier.background(DadaTheme.colors.ground).padding(top = 20.dp)) { EntryDetails(entries[3], {}) } },
            "11_add_wage" to { AddWage() },
            "11b_add_wage_error" to { AddWage(expected = "", received = "", invalid = setOf(EntryField.EXPECTED)) },
            "11c_add_wage_paid" to { AddWage(received = "1000") },
            "11d_add_wage_long" to { AddWage(expected = "89500000", received = "4000000") },
            "11e_add_incident" to { AddLogEntryScreen(AddLogEntryUiState(kind = EntryKind.INCIDENT, date = LocalDate.of(2026, 10, 30)), {}, {}, {}, today = LocalDate.of(2026, 10, 31)) },
            "12_add_hours" to { AddLogEntryScreen(AddLogEntryUiState(kind = EntryKind.HOURS, date = LocalDate.of(2026, 10, 12), hours = "16"), {}, {}, {}, today = LocalDate.of(2026, 10, 31)) },
            "13_agency_found" to { AgencyCheckScreen(AgencyCheckUiState(query = "Selam", result = AgencyCheckResult.Found(TestData.licensedAgency)), {}, {}, {}, {}) },
            "14_agency_suspended" to {
                AgencyCheckScreen(AgencyCheckUiState(query = "Selam", result = AgencyCheckResult.Found(TestData.licensedAgency.copy(status = AgencyStatus.SUSPENDED))), {}, {}, {}, {})
            },
            "15_agency_missing" to { AgencyCheckScreen(AgencyCheckUiState(query = "Selam", result = AgencyCheckResult.NotFound), {}, {}, {}, {}) },
            "16_agency_offline" to { AgencyCheckScreen(AgencyCheckUiState(query = "Selam", result = AgencyCheckResult.Offline), {}, {}, {}, {}) },
            "17_rights" to { ArticlesScreen(ArticlesUiState(ArticleCategory.RIGHTS, articles = articles, isLoading = false), {}, {}, {}) },
            "18_return" to {
                ArticlesScreen(ArticlesUiState(ArticleCategory.RETURN, articles = articles.take(1), services = helpGroups.sections.last().contacts, isLoading = false), {}, {}, {})
            },
            "19_article" to { ArticleScreen(articles[0].copy(isDraft = false, reviewedBy = "Dr. Hana"), {}, {}) },
            "20_health" to { HealthScreen(articles.take(2), {}, {}, {}, {}) },
            "21_settings" to { Settings() },
            "22_pin_wrong" to { PinUnlockScreen(PinUnlockUiState(isWrong = true), {}, {}) },
            "23_pin_wait" to { PinUnlockScreen(PinUnlockUiState(lockoutSeconds = 30), {}, {}) },
            "24_home" to { Home(homeState.copy(directory = helpGroups)) },
            "25_home_checked_in" to { Home(homeState.copy(lastCheckIn = now)) },
            "26_ask_start" to { AskScreen(AskUiState(), {}, {}, {}, {}) },
            "27_ask_typing" to { AskScreen(AskUiState(messages = listOf(ChatMessage("1", ChatRole.USER, "?"), ChatMessage("2", ChatRole.ASSISTANT, "", isStreaming = true)), isAnswering = true), {}, {}, {}, {}) },
        )
        var current by mutableIntStateOf(0)
        compose.setContent { key(current) { DadaTheme(script = script) { screens[current].second() } } }
        val dir = File(System.getProperty("user.dir"), "build/variants/$folder")
        screens.indices.forEach { index ->
            current = index
            compose.waitForIdle()
            compose.onRoot().captureRoboImage(File(dir, "${screens[index].first}.png").path)
        }
    }

    @Test fun variantsAmharic() = qualified("+am") { variants("am", "am", Script.Ethiopic) }

    @Test fun variantsOromo() = qualified("+om") { variants("om", "om") }

    @Test fun variantsEnglish() = variants("en", "en")

    @Test fun variantsSmall() = qualified("w320dp-h640dp") {
        RuntimeEnvironment.setFontScale(1.5f)
        variants("small", "en")
    }

    /** Dialogs and sheets are separate windows, so they need the whole screen. */
    private fun snapWindow(name: String, content: @Composable () -> Unit, open: () -> Unit) {
        compose.setContent { DadaTheme { content() } }
        open()
        compose.waitForIdle()
        captureScreenRoboImage(File(File(System.getProperty("user.dir"), "build/variants/en"), "$name.png").path)
    }

    @Test fun variantEntrySheet() = snapWindow("30_entry_sheet", { Log() }) { compose.onNodeWithText("Hours").performClick() }

    @Test fun variantShareDialog() = snapWindow("31_share_dialog", { Log() }) { compose.onNodeWithText("Share").performClick() }

    @Test fun variantDatePicker() = snapWindow("32_date_picker", { AddWage() }) { compose.onNodeWithText("Pick date").performClick() }
}
