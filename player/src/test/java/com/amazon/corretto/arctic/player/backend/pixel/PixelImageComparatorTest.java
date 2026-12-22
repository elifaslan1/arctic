package com.amazon.corretto.arctic.player.backend.pixel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.amazon.corretto.arctic.common.model.TestId;
import com.amazon.corretto.arctic.common.model.event.ScreenshotCheck;
import com.amazon.corretto.arctic.common.model.gui.ScreenArea;
import org.junit.jupiter.api.Test;

class PixelImageComparatorTest {
    @Test
    void stopsAfterFirstPassingAlternative() {
        CountingCheck check = new CountingCheck(Path.of("match.png"));
        PixelImageComparator comparator = comparator(check);

        boolean result = comparator.compare(current(), saved("first.png", "match.png", "later.png"),
                new TestId("test", "case"), "scope");

        assertTrue(result);
        assertEquals(2, check.invocations);
    }

    @Test
    void evaluatesEveryAlternativeWhenNonePasses() {
        CountingCheck check = new CountingCheck(Path.of("never.png"));
        PixelImageComparator comparator = comparator(check);

        boolean result = comparator.compare(current(), saved("first.png", "second.png", "third.png"),
                new TestId("test", "case"), "scope");

        assertFalse(result);
        assertEquals(3, check.invocations);
    }

    private static PixelImageComparator comparator(final CountingCheck check) {
        return new PixelImageComparator(Set.of(check), false, null, "", false, null);
    }

    private static ScreenshotCheck current() {
        ScreenshotCheck current = new ScreenshotCheck();
        current.setImage(new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB));
        return current;
    }

    private static ScreenshotCheck saved(final String... names) {
        ScreenshotCheck saved = new ScreenshotCheck();
        saved.setFilename(Path.of(names[0]));
        saved.setAlternativeImages(new LinkedHashSet<>(List.of(Path.of(names[1]), Path.of(names[2]))));
        saved.setHashMode("MD5");
        saved.setHashValue("unused");
        saved.setSa(new ScreenArea(0, 0, 1, 1));
        saved.setShades(List.of());
        return saved;
    }

    private static final class CountingCheck implements PixelCheck {
        private final Path passingPath;
        private int invocations;

        private CountingCheck(final Path passingPath) {
            this.passingPath = passingPath;
        }

        @Override
        public boolean isSufficient() {
            return true;
        }

        @Override
        public int getPriority() {
            return 0;
        }

        @Override
        public Type getType() {
            return Type.HASH;
        }

        @Override
        public List<Type> getDependencyChecks() {
            return List.of();
        }

        @Override
        public boolean doCheck(final PixelCheckResult result, final Path alternative) {
            return passingPath.equals(alternative);
        }

        @Override
        public void doDiff(final Path alternative,
                           final com.amazon.corretto.arctic.player.model.ArcticDiffImages diffImages) {
        }

        @Override
        public boolean check(final PixelCheckResult result, final Path alternative) {
            invocations++;
            return PixelCheck.super.check(result, alternative);
        }
    }
}
