package com.bestdatatable.missalanywhere.data.evangelizo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val ENGLISH_ATTRIBUTION = "Copyright © Confraternity of Christian Doctrine, USCCB"
private const val PORTUGUESE_ATTRIBUTION = "Tradução litúrgica da Bíblia"

private fun fixture(name: String): String {
    val stream = requireNotNull(
        object {}.javaClass.classLoader?.getResourceAsStream("fixtures/$name")
    ) { "Missing fixture $name" }
    return stream.bufferedReader(Charsets.UTF_8).readText()
}

class EvangelizoHtmlParserTest {

    // --- 2026-12-27 (The Holy Family - Feast), English: has a second reading ---

    @Test
    fun `parses liturgical title`() {
        val title = EvangelizoHtmlParser.parseSimpleField(fixture("20261227_liturgic_t.txt"))
        assertEquals("The Holy Family - Feast", title)
    }

    @Test
    fun `parses long reading title, stripping font tags`() {
        val reference = EvangelizoHtmlParser.parseSimpleField(fixture("20261227_reading_lt_GSP.txt"))
        assertEquals("Holy Gospel of Jesus Christ according to Saint Luke 2,22-40.", reference)
    }

    @Test
    fun `parses first reading text and attribution, decoding entities and quotes`() {
        val body = EvangelizoHtmlParser.parseReadingBody(fixture("20261227_reading_FR.txt"))
        assertTrue(body.text.startsWith("The word of the LORD came to Abram in a vision: \"Fear not, Abram!"))
        assertTrue(body.text.endsWith("Abraham gave the name Isaac to this son of his whom Sarah bore him."))
        assertFalse(body.text.contains("Copyright"))
        assertFalse(body.text.contains("subscribe"))
        assertFalse(body.text.contains("<br"))
        assertEquals(ENGLISH_ATTRIBUTION, body.attributionLine)
    }

    @Test
    fun `extracts the subscribe link from the invitation line`() {
        val body = EvangelizoHtmlParser.parseReadingBody(fixture("20261227_reading_FR.txt"))
        assertEquals("https://dailygospel.org/AM/gospel", body.sourceUrl)
        assertEquals("dailygospel.org", body.sourceLabel)
    }

    @Test
    fun `preserves verse breaks and blank stanza separators in the psalm`() {
        val body = EvangelizoHtmlParser.parseReadingBody(fixture("20261227_reading_PS.txt"))
        val lines = body.text.split("\n")
        assertEquals("Give thanks to the LORD, invoke his name;", lines.first())
        assertTrue("expected a blank line between stanzas", lines.contains(""))
    }

    @Test
    fun `decodes numeric entity for apostrophe in gospel text`() {
        val body = EvangelizoHtmlParser.parseReadingBody(fixture("20261227_reading_GSP.txt"))
        assertTrue(body.text.contains("The child's father and mother were amazed"))
    }

    @Test
    fun `second reading is present on 2026-12-27`() {
        val reference = EvangelizoHtmlParser.parseSimpleField(fixture("20261227_reading_lt_SR.txt"))
        val body = EvangelizoHtmlParser.parseReadingBody(fixture("20261227_reading_SR.txt"))
        assertEquals("Letter to the Hebrews 11,8.11-12.17-19.", reference)
        assertTrue(body.text.isNotBlank())
    }

    // --- 2026-12-28 (The Holy Innocents, martyrs - Feast), English: no second reading ---

    @Test
    fun `second reading reference is empty on a day with no second reading`() {
        val reference = EvangelizoHtmlParser.parseSimpleField(fixture("20261228_reading_lt_SR.txt"))
        assertEquals("", reference)
    }

    @Test
    fun `second reading text is only attribution and invitation on a day with no second reading`() {
        val body = EvangelizoHtmlParser.parseReadingBody(fixture("20261228_reading_SR.txt"))
        assertEquals("", body.text)
        assertEquals(ENGLISH_ATTRIBUTION, body.attributionLine)
    }

    @Test
    fun `other readings are still present on the day with no second reading`() {
        val firstReading = EvangelizoHtmlParser.parseReadingBody(fixture("20261228_reading_FR.txt"))
        val gospel = EvangelizoHtmlParser.parseReadingBody(fixture("20261228_reading_GSP.txt"))
        assertTrue(firstReading.text.isNotBlank())
        assertTrue(gospel.text.isNotBlank())
    }

    // --- Portuguese: same two dates, completely different attribution wording ---

    @Test
    fun `parses Portuguese liturgical title and reading text`() {
        val title = EvangelizoHtmlParser.parseSimpleField(fixture("PT_20261227_liturgic_t.txt"))
        assertEquals("Sagrada Família de Jesus, Maria e José – festa", title)

        val body = EvangelizoHtmlParser.parseReadingBody(fixture("PT_20261227_reading_FR.txt"))
        assertTrue(body.text.startsWith("Naqueles dias, foi dirigida a Abrão a palavra do Senhor numa visão"))
        assertFalse(body.text.contains("Copyright"))
        assertEquals(PORTUGUESE_ATTRIBUTION, body.attributionLine)
        assertEquals("evangelhoquotidiano.org", body.sourceLabel)
    }

    @Test
    fun `Portuguese day with no second reading is still detected correctly`() {
        val reference = EvangelizoHtmlParser.parseSimpleField(fixture("PT_20261228_reading_lt_SR.txt"))
        val body = EvangelizoHtmlParser.parseReadingBody(fixture("PT_20261228_reading_SR.txt"))
        assertEquals("", reference)
        assertEquals("", body.text)
        assertEquals(PORTUGUESE_ATTRIBUTION, body.attributionLine)
    }

    // --- Greek: the feed provides no attribution line at all for this language ---

    @Test
    fun `Greek reading has blank attribution but still parses its text`() {
        val body = EvangelizoHtmlParser.parseReadingBody(fixture("GR_20261227_reading_GSP.txt"))
        assertTrue(body.text.isNotBlank())
        assertNull(body.attributionLine)
        assertEquals("evaggeliokathemera.org", body.sourceLabel)
    }

    @Test
    fun `Greek day with no second reading is still detected correctly`() {
        val reference = EvangelizoHtmlParser.parseSimpleField(fixture("GR_20261228_reading_lt_SR.txt"))
        val body = EvangelizoHtmlParser.parseReadingBody(fixture("GR_20261228_reading_SR.txt"))
        assertEquals("", reference)
        assertEquals("", body.text)
    }

    // --- error page detection ---

    @Test
    fun `recognises the feed's usage error page`() {
        val errorPage = """
            <!DOCTYPE html>
            <html><body><font color=red><b>Error : wrong param</b></font></body></html>
        """.trimIndent()
        assertTrue(EvangelizoHtmlParser.looksLikeErrorPage(errorPage))
    }

    @Test
    fun `does not flag normal reading responses as an error page`() {
        assertFalse(EvangelizoHtmlParser.looksLikeErrorPage(fixture("20261227_reading_GSP.txt")))
    }

    @Test
    fun `missing reference field parses to blank, not null`() {
        val reference = EvangelizoHtmlParser.parseSimpleField("")
        assertEquals("", reference)
        val body = EvangelizoHtmlParser.parseReadingBody("")
        assertNull(body.attributionLine)
        assertNull(body.sourceUrl)
    }
}
