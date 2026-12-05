package edu.uic.cs342.client;

import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isDisabled;
import static org.testfx.matcher.base.NodeMatchers.isEnabled;
import static org.testfx.matcher.base.NodeMatchers.isInvisible;
import static org.testfx.matcher.base.NodeMatchers.isVisible;
import static org.testfx.matcher.control.LabeledMatchers.hasText;

class ClientScreenTest extends ApplicationTest {
    private FakeServerConnection fake;

    @Override
    public void start(Stage stage) throws Exception {
        fake = new FakeServerConnection();
        ClientSession.reset();
        ClientSession.setConnection(fake);      // no sockets or ports are used in these tests
        new ClientApp().start(stage);
    }

    // Types a name, connects, and lets the "server" welcome the player
    private void connectAndOpenGame(String name) throws Exception {
        clickOn("#playerNameField").write(name);
        clickOn("#connectButton");
        WaitForAsyncUtils.waitFor(2, TimeUnit.SECONDS, () -> !fake.sent.isEmpty());
        fake.receive("WELCOME|101");
        WaitForAsyncUtils.waitForFxEvents();
    }

    // ---------- connection screen controls and input ----------

    @Test
    void connectIsDisabledUntilANameIsEntered() {
        verifyThat("#connectButton", isDisabled());
        clickOn("#playerNameField").write("Alex");
        verifyThat("#connectButton", isEnabled());
    }

    @Test
    void connectSendsJoinWithThePlayerName() throws Exception {
        clickOn("#playerNameField").write("Alex");
        clickOn("#connectButton");
        WaitForAsyncUtils.waitFor(2, TimeUnit.SECONDS, () -> !fake.sent.isEmpty());
        assertEquals("JOIN|Alex", fake.sent.get(0));
    }

    @Test
    void unreachableServerShowsAnErrorOnTheConnectionScreen() throws Exception {
        fake.failConnect = true;
        clickOn("#playerNameField").write("Alex");
        clickOn("#connectButton");
        WaitForAsyncUtils.waitFor(2, TimeUnit.SECONDS,
                () -> lookup("#errorLabel").queryLabeled().getText().contains("Could not reach"));
        verifyThat("#statusLabel", hasText("Not connected · Server unavailable"));
        verifyThat("#connectButton", hasText("Retry connection"));
    }

    // ---------- navigation between screens ----------

    @Test
    void welcomeFromTheServerOpensTheGameScreen() throws Exception {
        connectAndOpenGame("Alex");
        verifyThat("#statusTitle", hasText("Place your wager"));
    }

    @Test
    void disconnectReturnsToTheConnectionScreenAndSendsQuit() throws Exception {
        connectAndOpenGame("Alex");
        clickOn("#disconnectButton");
        verifyThat("#connectButton", isVisible());
        assertTrue(fake.sent.contains("QUIT"));
    }

    // ---------- betting controls and enabled/disabled states ----------

    @Test
    void duringBettingOnlySubmitAndClearAreAvailable() throws Exception {
        connectAndOpenGame("Alex");
        verifyThat("#submitButton", isEnabled());
        verifyThat("#clearButton", isEnabled());
        verifyThat("#playButton", isInvisible());
        verifyThat("#foldButton", isInvisible());
    }

    @Test
    void afterTheDealPlayAndFoldAreEnabledAndTheWagerIsLocked() throws Exception {
        connectAndOpenGame("Alex");
        fake.receive("CARDS|14S,14H,14C");
        fake.receive("STATE|PLAY_FOLD|0|0");
        WaitForAsyncUtils.waitForFxEvents();
        verifyThat("#playButton", isEnabled());
        verifyThat("#foldButton", isEnabled());
        verifyThat("#submitButton", isInvisible());
        verifyThat("#anteField", isDisabled());
    }

    // ---------- server messages, results, and connection-error feedback ----------

    @Test
    void aRejectedWagerShowsTheServersMessage() throws Exception {
        connectAndOpenGame("Alex");
        interact(() -> ((TextField) lookup("#anteField").query()).setText("45"));
        clickOn("#submitButton");
        assertEquals("BET|45|0", fake.sent.get(fake.sent.size() - 1));

        fake.receive("ERROR|Ante must be between 5 and 25");
        WaitForAsyncUtils.waitForFxEvents();
        verifyThat("#statusTitle", hasText("Invalid wager"));
        verifyThat("#messageText", hasText("Ante must be between 5 and 25"));
    }

    @Test
    void theResultScreenShowsTheOutcomeFromTheServer() throws Exception {
        connectAndOpenGame("Alex");
        fake.receive("RESULT|7C,2D,7D|Pair|true|Three of a Kind|WIN|10|10|5|5");
        WaitForAsyncUtils.waitForFxEvents();
        verifyThat("#headlineLabel", hasText("Victory Alex!"));
        verifyThat("#handLabel", hasText("Three of a Kind"));
        verifyThat("#winningsTotal", hasText("+$10"));
    }

    @Test
    void losingTheConnectionDisablesActionsAndOffersReconnect() throws Exception {
        connectAndOpenGame("Alex");
        fake.receive("CARDS|14S,14H,14C");
        fake.receive("STATE|PLAY_FOLD|0|0");
        fake.loseConnection();
        WaitForAsyncUtils.waitForFxEvents();
        verifyThat("#connectionPill", hasText("Connection lost"));
        verifyThat("#playButton", isDisabled());
        verifyThat("#reconnectButton", isVisible());
    }
}