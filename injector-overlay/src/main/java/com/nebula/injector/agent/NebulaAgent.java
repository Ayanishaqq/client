
Java

package com.nebula.injector.agent;

import java.io.PrintStream;
import java.lang.instrument.Instrumentation;
import java.time.Instant;

/**
 * Experimental agent. For safety and compatibility, we recommend using the Fabric overlay mod instead.
 * This agent does not modify Minecraft code by default; it serves as a placeholder that could hook
 * render events with deeper integration, subject to user opt-in.
 */
public class NebulaAgent {
    public static void premain(String args, Instrumentation inst) {
        PrintStream out = System.out;
        out.println("[NebulaAgent] Loaded at " + Instant.now() + " with args=" + args);
        // TODO: Setup hooks with ByteBuddy/ASM if user opts-in. Disabled by default.
    }

    public static void agentmain(String args, Instrumentation inst) {
        premain(args, inst);
    }
}
