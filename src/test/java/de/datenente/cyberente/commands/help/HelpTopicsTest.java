/*
 * MIT License
 *
 * Copyright (c) 2025 - 2026 KeksGauner, CyberEnte
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package de.datenente.cyberente.commands.help;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.datenente.cyberente.features.Feature;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.junit.jupiter.api.Test;

class HelpTopicsTest {

    static final Logger LOGGER = Logger.getLogger(HelpTopicsTest.class.getName());

    final HelpTopics topics = HelpTopics.bundled(LOGGER);

    @Test
    void everyTopicHasNameTitleAndText() {
        for (HelpTopics.Topic topic : this.topics.all()) {
            assertTrue(topic.name().matches("[a-z]+"), topic.name());
            assertFalse(topic.title().isBlank(), topic.name());
            assertFalse(topic.lines().isEmpty(), topic.name());
        }
        assertEquals(this.topics.all().size(), new HashSet<>(this.topics.names()).size(), "Themen doppelt");
    }

    @Test
    void linesAreValidMiniMessage() {
        MiniMessage strict = MiniMessage.builder().strict(true).build();
        for (HelpTopics.Topic topic : this.topics.all()) {
            for (String line : this.topics.lines(topic)) {
                assertDoesNotThrow(() -> strict.deserialize("<gray>" + line + "</gray>"), line);
            }
        }
    }

    @Test
    void findIgnoresCase() {
        assertEquals("signs", this.topics.find("Signs").orElseThrow().name());
        assertEquals("signs", this.topics.find("Schilder").orElseThrow().name());
        assertEquals(
                List.of("sit", "sitzen"),
                this.topics.find("sitzen").orElseThrow().keys());
        assertTrue(this.topics.find("gibtsnicht").isEmpty());
    }

    @Test
    void topicsNeedTheirPermission() {
        assertTrue(this.topics.names().containsAll(List.of("signs", "sit")));
        List<String> withoutPermissions = this.topics.visible(permission -> false).stream()
                .map(HelpTopics.Topic::name)
                .toList();
        assertFalse(withoutPermissions.contains("signs"));
        assertTrue(withoutPermissions.contains("sit"));
    }

    /** Another plugin with the same topics as here: every name is taken. */
    @Test
    void addedTopicsNeedAFreeName() {
        int before = this.topics.all().size();
        this.topics.add(HelpTopics.class, LOGGER);
        assertEquals(before, this.topics.all().size());

        HelpTopics empty = new HelpTopics(List.of());
        empty.add(HelpTopics.class, LOGGER);
        assertEquals(this.topics.names(), empty.names());
    }

    /** Features of other plugins can be switched off while the server runs. */
    @Test
    void aSwitchedOffTopicIsNotShown() {
        AtomicBoolean on = new AtomicBoolean(true);
        this.topics.showWhile("sit", on::get);
        HelpTopics.Topic sit = this.topics.find("sit").orElseThrow();
        assertTrue(this.topics.visible(permission -> true).contains(sit));

        on.set(false);
        assertFalse(this.topics.isShown(sit));
        assertFalse(this.topics.visible(permission -> true).contains(sit));
        assertTrue(this.topics.find("sit").isPresent(), "the name stays taken");
    }

    /** Every feature that is named exists, and the topics follow it. */
    @Test
    void featuresHideTheirTopicsAndLines() {
        Set<String> ids = Arrays.stream(Feature.values()).map(Feature::id).collect(Collectors.toSet());
        // Warps together with /npc of the core
        ids.add("warpNpc");
        for (HelpTopics.Topic topic : this.topics.all()) {
            assertTrue(topic.feature() == null || ids.contains(topic.feature()), topic.name());
            for (HelpTopics.Line line : topic.lines()) {
                assertTrue(line.feature() == null || ids.contains(line.feature()), line.text());
            }
        }
        Set<String> off = new HashSet<>(Set.of("signs", "deathSkull"));
        for (String id : ids) this.topics.feature(id, () -> !off.contains(id));
        HelpTopics.Topic death = this.topics.find("death").orElseThrow();
        assertFalse(this.topics.isShown(this.topics.find("signs").orElseThrow()));
        assertTrue(this.topics.isShown(death));
        assertEquals(2, this.topics.lines(death).size());
        assertEquals(1, this.topics.sections(death).size(), "a heading goes with its feature");

        off.addAll(List.of("deathMessages", "stats"));
        assertFalse(this.topics.isShown(death), "no line is left");
    }

    /** At a glance: short points below headings, and the first section says how it starts. */
    @Test
    void topicsAreGrouped() {
        for (HelpTopics.Topic topic : this.topics.all()) {
            assertTrue(topic.lines().getFirst().isHeading(), topic.name());
            for (HelpTopics.Section section : this.topics.sections(topic)) {
                assertTrue(section.lines().size() <= 7, topic.name() + ": " + section.title());
                for (String line : section.lines()) assertTrue(line.length() <= 230, line);
            }
        }
    }

    /** Files of older plugins have only lines. */
    @Test
    void linesWithoutAHeadingAreASection() {
        HelpTopics.Topic old = new HelpTopics.Topic(
                "old",
                HelpGroup.GENERAL,
                1,
                List.of(),
                List.of(),
                null,
                null,
                "Alt",
                List.of(
                        new HelpTopics.Line("one", null, false),
                        new HelpTopics.Line("Mehr", "more", true),
                        new HelpTopics.Line("two", null, false)));
        HelpTopics topics = new HelpTopics(List.of(old));
        assertEquals(
                List.of(new HelpTopics.Section(null, List.of("one")), new HelpTopics.Section("Mehr", List.of("two"))),
                topics.sections(old));
        topics.feature("more", () -> false);
        assertEquals(List.of("one"), topics.lines(old));
    }

    @Test
    void docsDescribeEveryTopic() throws IOException {
        String docs = Files.readString(Path.of("docs/help.md"), StandardCharsets.UTF_8);
        for (String name : this.topics.names()) {
            assertTrue(docs.contains("`/cyberente help " + name + "`"), "docs/help.md fehlt: " + name);
        }
    }
}
