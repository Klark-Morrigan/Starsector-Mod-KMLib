package kmlib.testfixtures.logging;

import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Pins what a capture through {@link LogAppenderFake} is worth, which is a contract every KM mod's
 * suites rest on rather than one this library's own code calls.
 *
 * <p>What only this can show is the process-global state the capture takes and puts back: a
 * logger's level, its additivity and its appenders all outlive the call, so a capture that failed
 * to take one would read the wrong thing and one that failed to give it back would leave the next
 * suite reading the wrong thing. What the capture then hands over is read by every suite that uses
 * it, which is where the rest of its behaviour is covered - but for the throwables and the messages
 * at one level, whose readings leave entries out and so are pinned here.
 *
 * <p>The level is what made this worth pinning. A class guarding a line behind
 * {@code isDebugEnabled} wrote nothing under a capture that never raised the level, and every case
 * reading that capture passed or failed on whether some unrelated log4j configuration had reached
 * the classpath - which reads as the code having chosen not to write the line.
 */
final class LogAppenderFakeTests {

    private static final String FIRST_LINE = "first";
    private static final String SECOND_LINE = "second";

    // The level a capture has to see past. Above debug, so a debug line is dropped by any capture
    // that leaves the level where it found it.
    private static final Level ABOVE_DEBUG = Level.WARN;

    private final Logger log = Logger.getLogger(LogAppenderFakeTests.class);

    @AfterEach
    void restoreTheLoggersOwnSettings() {

        // Every case here poses a level and an additivity, and both outlive the case: they are
        // log4j's, not JUnit's, so whatever a case left standing is what the next suite in this
        // JVM would be read under.
        log.setLevel(null);
        log.setAdditivity(true);
    }

    @Nested
    class CaptureLogOf {

        // The whole reason the capture takes the level. A class that guards its trace behind
        // isDebugEnabled writes nothing while the level stands above debug, so a capture that
        // left the level alone would report silence for a line the class does write.
        @Test
        void collectsALineTheStandingLevelWouldHaveDropped() {

            // ARRANGE
            log.setLevel(ABOVE_DEBUG);

            var expectedMessages = List.of(FIRST_LINE);

            // ACT
            var actualMessages = LogAppenderFake
                .captureLogOf(
                    LogAppenderFakeTests.class,
                    () -> {
                        if (log.isDebugEnabled()) {
                            log.debug(FIRST_LINE);
                        }
                    })
                .getMessages();

            // ASSERT
            assertThat(actualMessages)
                .containsExactlyElementsOf(expectedMessages);
        }

        @Test
        void putsTheLoggersOwnLevelBackAfterwards() {

            // ARRANGE
            log.setLevel(ABOVE_DEBUG);

            var expectedLevel = ABOVE_DEBUG;

            // ACT
            LogAppenderFake.captureLogOf(
                LogAppenderFakeTests.class,
                () -> { });

            var actualLevel = log.getLevel();

            // ASSERT
            assertThat(actualLevel)
                .isEqualTo(expectedLevel);
        }

        // A logger stating no level of its own takes its ancestors', and that is a setting like
        // any other: a capture that put back the level it resolved to would pin this logger to
        // a level nobody chose, and the next change to an ancestor would stop reaching it.
        @Test
        void putsBackAnInheritedLevelAsInheritedRatherThanAsWhateverItResolvedTo() {

            // ARRANGE
            log.setLevel(null);

            // ACT
            LogAppenderFake.captureLogOf(
                LogAppenderFakeTests.class,
                () -> { });

            var actualLevel = log.getLevel();

            // ASSERT
            assertThat(actualLevel)
                .isNull();
        }

        // Off for the length of the capture, so a case's planted lines stay out of the run's
        // own output - and back afterwards, since a logger left detached from the root would
        // silence whatever this class writes for the rest of the JVM.
        @Test
        void putsAdditivityBackAfterwards() {

            // ARRANGE
            log.setAdditivity(true);

            // ACT
            LogAppenderFake.captureLogOf(
                LogAppenderFakeTests.class,
                () -> { });

            var isActuallyAdditive = log.getAdditivity();

            // ASSERT
            assertThat(isActuallyAdditive)
                .isTrue();
        }

        // A case whose subject is a fault still has to leave the logger clean: an appender left
        // attached goes on collecting whatever the rest of the suite writes, and the next case
        // reads a tally that is not its own.
        @Test
        void takesTheAppenderBackOffWhenTheWorkThrows() {

            // ARRANGE
            var expectedMessages = List.of(FIRST_LINE);

            assertThatThrownBy(() -> LogAppenderFake.captureLogOf(
                LogAppenderFakeTests.class,
                () -> {
                    throw new IllegalStateException("the work faulted");
                }))
                .isInstanceOf(IllegalStateException.class);

            // ACT
            var actualMessages = LogAppenderFake
                .captureLogOf(
                    LogAppenderFakeTests.class,
                    () -> log.warn(FIRST_LINE))
                .getMessages();

            // ASSERT
            assertThat(actualMessages)
                .containsExactlyElementsOf(expectedMessages);
        }

        // The case the stated level exists for: a guarded trace that must cost nothing while
        // its level is off, which a capture holding every level could never show.
        @Test
        void dropsALineBelowTheLevelTheCaptureWasToldToHold() {

            // ARRANGE
            var expectedMessages = List.of(SECOND_LINE);

            // ACT
            var actualMessages = LogAppenderFake
                .captureLogOf(
                    LogAppenderFakeTests.class,
                    ABOVE_DEBUG,
                    () -> {
                        if (log.isDebugEnabled()) {
                            log.debug(FIRST_LINE);
                        }
                        log.warn(SECOND_LINE);
                    })
                .getMessages();

            // ASSERT
            assertThat(actualMessages)
                .containsExactlyElementsOf(expectedMessages);
        }

        @Test
        void putsTheLoggersOwnLevelBackAfterACaptureAtAStatedLevel() {

            // ARRANGE
            log.setLevel(Level.ERROR);

            var expectedLevel = Level.ERROR;

            // ACT
            LogAppenderFake.captureLogOf(
                LogAppenderFakeTests.class,
                ABOVE_DEBUG,
                () -> { });

            var actualLevel = log.getLevel();

            // ASSERT
            assertThat(actualLevel)
                .isEqualTo(expectedLevel);
        }

        @Test
        void collectsNothingWrittenAfterTheCaptureCloses() {

            // ARRANGE
            var expectedMessages = List.of(FIRST_LINE);

            var appenderFake = LogAppenderFake.captureLogOf(
                LogAppenderFakeTests.class,
                () -> log.warn(FIRST_LINE));

            // ACT
            log.warn(SECOND_LINE);

            var actualMessages = appenderFake.getMessages();

            // ASSERT
            assertThat(actualMessages)
                .containsExactlyElementsOf(expectedMessages);
        }
    }

    @Nested
    class GetMessagesAt {

        // The reading exists for a call that writes at several levels while the case asks about one:
        // a registration warns of a clash and also traces the row it made.
        @Test
        void answersOnlyWhatWasSaidAtTheLevelInOrder() {

            // ARRANGE
            var expectedMessages = List.of(FIRST_LINE, SECOND_LINE);

            var appenderFake = LogAppenderFake.captureLogOf(
                LogAppenderFakeTests.class,
                () -> {
                    log.warn(FIRST_LINE);
                    log.debug("a trace");
                    log.error("a failure");
                    log.warn(SECOND_LINE);
                });

            // ACT
            var actualMessages = appenderFake.getMessagesAt(Level.WARN);

            // ASSERT
            assertThat(actualMessages)
                .containsExactlyElementsOf(expectedMessages);
        }

        // Exact rather than at-or-above: a case asking what was warned of must not read an error as one.
        @Test
        void leavesOutWhatWasSaidAboveTheLevel() {

            // ARRANGE
            var appenderFake = LogAppenderFake.captureLogOf(
                LogAppenderFakeTests.class,
                () -> log.error(FIRST_LINE));

            // ACT
            var actualMessages = appenderFake.getMessagesAt(Level.WARN);

            // ASSERT
            assertThat(actualMessages)
                .isEmpty();
        }
    }

    @Nested
    class GetThrowables {

        // The one reading that chooses what to hand over: a line logged without a trace has no
        // throwable to answer, and a null in its place would read as a trace that was lost.
        @Test
        void answersEachLoggedThrowableInOrderAndLeavesOutEntriesCarryingNone() {

            // ARRANGE
            var firstFailure = new IllegalStateException(FIRST_LINE);
            var secondFailure = new IllegalArgumentException(SECOND_LINE);

            var expectedThrowables = List.<Throwable>of(firstFailure, secondFailure);

            var appenderFake = LogAppenderFake.captureLogOf(
                LogAppenderFakeTests.class,
                () -> {
                    log.error(FIRST_LINE, firstFailure);
                    log.warn("no trace");
                    log.error(SECOND_LINE, secondFailure);
                });

            // ACT
            var actualThrowables = appenderFake.getThrowables();

            // ASSERT
            assertThat(actualThrowables)
                .containsExactlyElementsOf(expectedThrowables);
        }
    }
}
