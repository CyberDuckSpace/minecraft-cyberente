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

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import de.datenente.cyberente.utils.configuration.JsonFiles;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.logging.Logger;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/**
 * Short player guides for features without a command of their own, shown by {@code /cyberente help <topic>}.
 * The topics come from {@code help.json} in the jar (not a config), a plugin that builds on CyberEnte can add its own
 * ({@link #add}): fixed MiniMessage lines without player input; literal angle brackets are escaped with a backslash. {@code docs/help.md} holds the same topics for
 * reading outside the game.
 */
public final class HelpTopics {

    static final String RESOURCE = "help.json";

    private static final String SECTION = "section";

    /** Topics without an order come after the others. */
    private static final int LAST = 100;

    /**
     * One help topic: English lower-case name for the command, German aliases, the permission needed to see
     * it ({@code null} = everyone), the feature it belongs to ({@code null} = always there), title and the text lines.
     *
     * @param group where it is listed
     * @param order the smallest one comes first in its group
     * @param commands names of the commands that are listed in the same group
     */
    public record Topic(
            String name,
            HelpGroup group,
            int order,
            List<String> commands,
            List<String> aliases,
            @Nullable String permission,
            @Nullable String feature,
            String title,
            List<Line> lines) {

        /** Name and aliases, everything {@code /cyberente help <topic>} accepts. */
        public List<String> keys() {
            return Stream.concat(Stream.of(this.name), this.aliases.stream()).toList();
        }

        /** Whether a sender with these permissions may see the topic. */
        public boolean visibleFor(Predicate<String> hasPermission) {
            return this.permission == null || hasPermission.test(this.permission);
        }
    }

    /**
     * A line of a topic and the feature it is about, if the rest of the topic is there without it.
     *
     * @param isHeading whether it starts a {@link Section}; its feature counts for all lines of it
     */
    public record Line(String text, @Nullable String feature, boolean isHeading) {}

    /**
     * Lines that belong together.
     *
     * @param title null for the lines before the first heading
     */
    public record Section(@Nullable String title, List<String> lines) {}

    private final List<Topic> topics;

    /** Whether a feature named in {@code help.json} is on; without an entry it is. */
    private final Map<String, BooleanSupplier> features = new ConcurrentHashMap<>();

    /** Topics that are not always shown, by name. */
    private final Map<String, BooleanSupplier> conditions = new ConcurrentHashMap<>();

    HelpTopics(List<Topic> topics) {
        this.topics = new CopyOnWriteArrayList<>(topics);
    }

    /** The topics of CyberEnte. */
    public static HelpTopics bundled(Logger logger) {
        List<Topic> topics = load(HelpTopics.class, logger);
        if (topics.isEmpty()) throw new IllegalStateException(RESOURCE + " is missing or broken in the jar");
        return new HelpTopics(topics);
    }

    /**
     * Adds the topics of another plugin. Call it in its {@code onEnable}: the names go into the command tree, which is
     * built after all plugins are enabled. A topic with a name or alias that is taken is left out (logged).
     *
     * @param owner a class of that plugin, its jar holds {@code storage/help.json}; without it nothing is added (logged)
     */
    public synchronized void add(Class<?> owner, Logger logger) {
        for (Topic topic : load(owner, logger)) {
            if (topic.keys().stream().anyMatch(key -> find(key).isPresent())) {
                logger.warning("Help topic '" + topic.name() + "' is left out, its name or an alias is taken");
                continue;
            }
            this.topics.add(topic);
        }
    }

    /**
     * Shows a topic only while {@code shown} is true, for features that can be switched while the server runs. Its
     * names stay taken.
     */
    public void showWhile(String name, BooleanSupplier shown) {
        this.conditions.put(name, shown);
    }

    /** Shows the topics and lines that name this feature in {@code help.json} only while it is on. */
    public void feature(String feature, BooleanSupplier on) {
        this.features.put(feature, on);
    }

    /** Whether the topic is there at the moment, see {@link #showWhile} and {@link #feature}. */
    public boolean isShown(Topic topic) {
        BooleanSupplier shown = this.conditions.get(topic.name());
        return (shown == null || shown.getAsBoolean())
                && isOn(topic.feature())
                && !lines(topic).isEmpty();
    }

    /** The lines of a topic without its headings and those of features that are off. */
    public List<String> lines(Topic topic) {
        return sections(topic).stream()
                .flatMap(section -> section.lines().stream())
                .toList();
    }

    /** The topic in parts, without what belongs to features that are off. The most important one comes first. */
    public List<Section> sections(Topic topic) {
        List<Section> sections = new ArrayList<>();
        String title = null;
        boolean isShown = true;
        List<String> lines = new ArrayList<>();
        for (Line line : topic.lines()) {
            if (line.isHeading()) {
                if (!lines.isEmpty()) sections.add(new Section(title, List.copyOf(lines)));
                lines.clear();
                title = line.text();
                isShown = isOn(line.feature());
            } else if (isShown && isOn(line.feature())) {
                lines.add(line.text());
            }
        }
        if (!lines.isEmpty()) sections.add(new Section(title, List.copyOf(lines)));
        return List.copyOf(sections);
    }

    private boolean isOn(@Nullable String feature) {
        BooleanSupplier on = feature == null ? null : this.features.get(feature);
        return on == null || on.getAsBoolean();
    }

    private static List<Topic> load(Class<?> owner, Logger logger) {
        Optional<JsonObject> root = JsonFiles.resource(owner, RESOURCE, logger);
        if (root.isEmpty()) return List.of();
        List<Topic> topics = new ArrayList<>();
        for (JsonElement element : root.get().getAsJsonArray("topics")) {
            JsonObject topic = element.getAsJsonObject();
            topics.add(new Topic(
                    topic.get("name").getAsString(),
                    group(topic),
                    topic.has("order") ? topic.get("order").getAsInt() : LAST,
                    topic.has("commands") ? strings(topic, "commands") : List.of(),
                    strings(topic, "aliases"),
                    optional(topic, "permission"),
                    optional(topic, "feature"),
                    topic.get("title").getAsString(),
                    lines(topic)));
        }
        return List.copyOf(topics);
    }

    /** Plugins from before the groups name none. */
    private static HelpGroup group(JsonObject topic) {
        return Optional.ofNullable(optional(topic, "group"))
                .flatMap(HelpGroup::find)
                .orElse(HelpGroup.GENERAL);
    }

    private static @Nullable String optional(JsonObject object, String member) {
        JsonElement value = object.get(member);
        return value == null || value.isJsonNull() ? null : value.getAsString();
    }

    /**
     * Each line is a text, or an object with {@code text} and {@code feature}. One with {@code "type": "section"} is the
     * heading of the lines after it; older versions show it as a line.
     */
    private static List<Line> lines(JsonObject topic) {
        List<Line> lines = new ArrayList<>();
        for (JsonElement line : topic.getAsJsonArray("lines")) {
            if (line instanceof JsonObject object) {
                boolean isHeading = SECTION.equals(optional(object, "type"));
                lines.add(new Line(object.get("text").getAsString(), optional(object, "feature"), isHeading));
            } else {
                lines.add(new Line(line.getAsString(), null, false));
            }
        }
        return List.copyOf(lines);
    }

    static List<String> strings(JsonObject object, String member) {
        List<String> values = new ArrayList<>();
        object.getAsJsonArray(member).forEach(value -> values.add(value.getAsString()));
        return List.copyOf(values);
    }

    /** All topics in display order. */
    public List<Topic> all() {
        return List.copyOf(this.topics);
    }

    /** All topic names in display order. */
    public List<String> names() {
        return this.topics.stream().map(Topic::name).toList();
    }

    /** The topics a sender with these permissions may see, in display order. */
    public List<Topic> visible(Predicate<String> hasPermission) {
        return this.topics.stream()
                .filter(topic -> isShown(topic) && topic.visibleFor(hasPermission))
                .toList();
    }

    /** The group of the topic that names this command. */
    Optional<HelpGroup> groupOf(String command) {
        return this.topics.stream()
                .filter(topic -> topic.commands().contains(command))
                .map(Topic::group)
                .findFirst();
    }

    /** The topic with this name or alias, ignoring case. */
    public Optional<Topic> find(String name) {
        String key = name.toLowerCase(Locale.ROOT);
        return this.topics.stream()
                .filter(topic -> topic.name().equals(key) || topic.aliases().contains(key))
                .findFirst();
    }
}
