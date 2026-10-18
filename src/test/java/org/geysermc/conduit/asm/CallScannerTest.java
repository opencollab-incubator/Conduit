package org.geysermc.conduit.asm;

import org.geysermc.conduit.ConduitContext;
import org.geysermc.conduit.Value;
import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CallScannerTest {
    @Test
    void ternaryKeepsTheValuesBeneathIt() throws URISyntaxException {
        ConduitContext context = ConduitContext.load(Path.of(FakeTexture.class.getProtectionDomain().getCodeSource().getLocation().toURI()));
        CallScanner scanner = new CallScanner(context.classLoader(), (owner, name, desc) -> false, match -> {});

        Value returned = scanner.traceCall("org/geysermc/conduit/asm/FakeTexture", "guard", null, List.of(new Value.Unknown("steve"))).returned();
        Value.Constructed texture = assertInstanceOf(Value.Constructed.class, returned);
        assertEquals(2, texture.args().size(), texture::toString);
        assertEquals(Value.literal("mod"), texture.args().getFirst());

        Value.Conditional path = assertInstanceOf(Value.Conditional.class, texture.args().get(1));
        assertEquals(Value.literal("guard"), path.then());
        assertEquals(Value.literal("guard_steve"), path.otherwise());
    }

    @Test
    void registeringLoopsUnroll() throws URISyntaxException {
        List<CallScanner.CallMatch> matches = trace("register");
        assertEquals(List.of(Value.literal(0), Value.literal(1), Value.literal(2), Value.literal(3)),
            matches.stream().map(match -> match.args().getFirst()).toList());
    }

    @Test
    void nestedLoopsShareOneBudget() throws URISyntaxException {
        List<CallScanner.CallMatch> matches = trace("registerVolume");
        assertTrue(!matches.isEmpty() && matches.size() <= 1 << 16, () -> matches.size() + " matches");
    }

    private static List<CallScanner.CallMatch> trace(String method) throws URISyntaxException {
        ConduitContext context = ConduitContext.load(Path.of(FakeLoops.class.getProtectionDomain().getCodeSource().getLocation().toURI()));
        List<CallScanner.CallMatch> matches = new ArrayList<>();
        CallScanner scanner = new CallScanner(context.classLoader(), (owner, name, desc) -> name.equals("add"), matches::add);
        scanner.traceCall("org/geysermc/conduit/asm/FakeLoops", method, null, List.of());
        return matches;
    }
}

final class FakeLoops {
    static void register() {
        for (int i = 0; i < 4; i++) {
            add(i);
        }
    }

    static void registerVolume() {
        for (int x = -40; x < 40; x++) {
            for (int y = -40; y < 40; y++) {
                for (int z = -40; z < 40; z++) {
                    add(x + y + z);
                }
            }
        }
    }

    static void add(int value) {
    }
}
