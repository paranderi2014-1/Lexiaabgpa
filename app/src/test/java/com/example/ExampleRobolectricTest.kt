package com.example

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.export.DocumentExporter
import com.example.data.model.AppRole
import com.example.data.model.LegalField
import com.example.data.model.ParaguayanLegalCatalog
import com.example.data.model.UserProfile
import com.example.data.repository.ParaguayanLawData
import com.example.data.repository.PublicCitizenData
import com.example.data.security.SecurityManager
import com.example.ui.components.LexiaTopBar
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkCard
import com.example.ui.theme.LexIAParaguayTheme
import com.example.ui.theme.LexiaTheme
import com.example.ui.theme.LightBg
import com.example.ui.theme.LightCard
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.JudicialCalendarUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("LexIA Paraguay", appName)
  }

  @Test
  fun `paraguayan law catalog searches articles and generates checksums`() {
    assertTrue(ParaguayanLawData.paraguayanLaws.size >= 15)
    val labor = ParaguayanLawData.paraguayanLaws.filter { it.field == LegalField.LABORAL }
    assertTrue(labor.isNotEmpty())
    val hash = SecurityManager.generateSha256Checksum("EXP-001|Despacho")
    assertEquals(64, hash.length)
    assertTrue(SecurityManager.verifyPin("1234"))
    assertFalse(SecurityManager.verifyPin("0000"))
  }

  @Test
  fun `document exporter formats csv and printable report`() {
    val cases = ParaguayanLawData.sampleInitialCases("test-user")
    val deadlines = ParaguayanLawData.sampleInitialDeadlines("test-user")
    val csv = DocumentExporter.generateExcelCsv(cases, deadlines)
    assertTrue(csv.contains("EXPEDIENTES JUDICIALES"))
    assertTrue(csv.contains("PLAZOS PROCESALES"))
    val report = DocumentExporter.generatePrintableReportText(cases, deadlines)
    assertTrue(report.contains("LEXIA PARAGUAY"))
    assertTrue(report.contains("EXPEDIENTES MONITOREADOS"))
  }

  @Test
  fun `public citizen data covers required legal topics, guides, and glossary`() {
    val expectedTopics = listOf("Alquileres", "Despidos", "Divorcios", "Deudas", "Accidentes")
    expectedTopics.forEach { topic ->
      assertTrue(
        "Topic $topic must exist in citizenSearchTopics",
        PublicCitizenData.citizenSearchTopics.contains(topic)
      )
      assertTrue(
        "Topic $topic must have a citizen guide",
        PublicCitizenData.citizenGuides.any { it.topicTag.equals(topic, ignoreCase = true) }
      )
    }
    assertTrue(PublicCitizenData.citizenFaqs.size >= 4)
    assertTrue(PublicCitizenData.legalGlossary.size >= 6)
    assertTrue(PublicCitizenData.commonProcedures.size >= 3)
    assertTrue(PublicCitizenData.citizenGuides.all { it.sampleDocumentBody.isNotBlank() })
  }

  @Test
  fun `app role parsing and bacn direct links catalog are valid`() {
    assertEquals(AppRole.ADMIN, AppRole.fromRaw("ADMIN"))
    assertEquals(AppRole.ADMIN, AppRole.fromRaw("Administrador"))
    assertEquals(AppRole.CIUDADANO, AppRole.fromRaw("ciudadano"))
    assertEquals(AppRole.ABOGADO, AppRole.fromRaw("unknown_role"))

    assertTrue(ParaguayanLegalCatalog.bacnDirectLinks.size >= 6)
    assertTrue(
      ParaguayanLegalCatalog.bacnDirectLinks.all { link ->
        link.url.startsWith("https://www.bacn.gov.py/") &&
          link.title.isNotBlank() &&
          link.lawCodeOrArticle.isNotBlank()
      }
    )
  }

  @Test
  fun `judicial business days skip weekends properly`() {
    // Friday 2026-06-05 -> +1 business day = Monday 2026-06-08
    val fridayCal = Calendar.getInstance().apply {
      set(2026, Calendar.JUNE, 5, 10, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }
    val nextBusinessDayMillis = JudicialCalendarUtils.addJudicialBusinessDays(fridayCal.timeInMillis, 1)
    val resultCal = Calendar.getInstance().apply { timeInMillis = nextBusinessDayMillis }
    assertEquals(Calendar.MONDAY, resultCal.get(Calendar.DAY_OF_WEEK))
    assertEquals(8, resultCal.get(Calendar.DAY_OF_MONTH))

    // Monday 2026-06-08 -> +5 business days = Monday 2026-06-15
    val fiveDaysLaterMillis = JudicialCalendarUtils.addJudicialBusinessDays(nextBusinessDayMillis, 5)
    val fiveDaysCal = Calendar.getInstance().apply { timeInMillis = fiveDaysLaterMillis }
    assertEquals(Calendar.MONDAY, fiveDaysCal.get(Calendar.DAY_OF_WEEK))
    assertEquals(15, fiveDaysCal.get(Calendar.DAY_OF_MONTH))
  }

  @Test
  fun `dual theme applies exact light parchment and dark navy colors`() {
    var observedLightBg: Color? = null
    var observedLightCard: Color? = null
    var observedDarkBg: Color? = null
    var observedDarkCard: Color? = null

    composeTestRule.setContent {
      LexIAParaguayTheme(darkTheme = false) {
        observedLightBg = MaterialTheme.colorScheme.background
        observedLightCard = LexiaTheme.colors.card
      }
      LexIAParaguayTheme(darkTheme = true) {
        observedDarkBg = MaterialTheme.colorScheme.background
        observedDarkCard = LexiaTheme.colors.card
      }
    }

    assertEquals(LightBg, observedLightBg)
    assertEquals(LightCard, observedLightCard)
    assertEquals(DarkBg, observedDarkBg)
    assertEquals(DarkCard, observedDarkCard)
  }

  @Test
  fun `topbar triggers profile, theme, security vault, and admin actions`() {
    var profileToggled = false
    var themeToggled = false
    var securityOpened = false
    var adminOpened = false

    composeTestRule.setContent {
      LexIAParaguayTheme(darkTheme = false) {
        LexiaTopBar(
          selectedTab = AppTab.INICIO,
          userProfile = UserProfile.ABOGADO,
          isAdmin = true,
          isDarkTheme = false,
          isVaultUnlocked = false,
          onToggleProfile = { profileToggled = true },
          onToggleDarkTheme = { themeToggled = true },
          onOpenSecurity = { securityOpened = true },
          onOpenAdmin = { adminOpened = true }
        )
      }
    }

    composeTestRule.onNodeWithTag("toggle_profile_button").assertIsDisplayed().performClick()
    composeTestRule.onNodeWithTag("theme_toggle_button").assertIsDisplayed().performClick()
    composeTestRule.onNodeWithTag("security_button").assertIsDisplayed().performClick()
    composeTestRule.onNodeWithTag("top_bar_admin_button").assertIsDisplayed().performClick()

    assertTrue(profileToggled)
    assertTrue(themeToggled)
    assertTrue(securityOpened)
    assertTrue(adminOpened)
  }
}
