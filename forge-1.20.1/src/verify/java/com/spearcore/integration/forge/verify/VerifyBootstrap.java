package com.spearcore.integration.forge.verify;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModList;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Entry point for the development-only verification harness. Added through source set
 * {@code verify} and activated only when {@code -Psci.verify}/{@code sci.verify} is set.
 */
public final class VerifyBootstrap {
    private static String mode;
    private static TestReport report;
    private static int stopAtTick = -1;
    private static boolean started;
    private static boolean reloadMode;
    private static int reloadPhase;
    private static int reloadPhaseStartTick = -1;

    private VerifyBootstrap() {
    }

    public static void init() {
        if (started) {
            return;
        }
        started = true;
        mode = System.getProperty("sci.verify", "none");
        Path out = Paths.get(System.getProperty("sci.verifyOut", "build/verify-results"));
        report = new TestReport(mode, out);
        if ("client".equals(mode) && net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) {
            try {
                Class.forName("com.spearcore.integration.forge.verify.ClientVerify").getMethod("init").invoke(null);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Failed to initialise client verification", e);
            }
            return;
        }
        MinecraftForge.EVENT_BUS.addListener(VerifyBootstrap::onServerStarted);
        MinecraftForge.EVENT_BUS.addListener(VerifyBootstrap::onServerTick);
        System.out.println("[SCI-VERIFY] initialized mode=" + mode);
    }

    private static void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        TestReport r = report;
        boolean deferReport = false;
        try {
            if ("reload".equals(mode)) {
                reloadMode = true;
                deferReport = true;
                reloadPhase = 0;
                reloadPhaseStartTick = server.getTickCount();
                Class.forName("com.spearcore.integration.forge.verify.ReloadVerify");
                return;
            }
            r.info("loaded.mods", ModList.get().getMods().stream().map(m -> m.getModId() + "@" + m.getVersion()).toList());
            r.info("loaded.tconstruct", ModList.get().isLoaded("tconstruct"));
            r.info("loaded.jsonthings", ModList.get().isLoaded("jsonthings"));
            r.check("spearcore.present", ModList.get().isLoaded("spearcore"),
                    "spearcore loaded=" + ModList.get().isLoaded("spearcore"));

            if (!ModList.get().isLoaded("tconstruct")) {
                var registered = java.util.List.of("tinkers_spear", "tinkers_spear_head", "tinkers_spear_head_cast",
                                "tinkers_spear_head_sand_cast", "tinkers_spear_head_red_sand_cast").stream()
                        .filter(id -> BuiltInRegistries.ITEM.containsKey(new ResourceLocation("spearcore_integration", id)))
                        .toList();
                r.check("item.integration.no_optional_item_without_tconstruct", registered.isEmpty(), "unexpected items=" + registered);
            }

            boolean examplePackPresent = BuiltInRegistries.ITEM.containsKey(new ResourceLocation("demo_pack", "test_spear"));
            r.info("example_pack.demo_pack_present", examplePackPresent);
            if (!ModList.get().isLoaded("jsonthings")) {
                r.check("jsonthings.example_absent_without_mod", !examplePackPresent,
                        "demo_pack:test_spear present=" + examplePackPresent);
            }
            if (ModList.get().isLoaded("tconstruct")) {
                Class.forName("com.spearcore.integration.forge.verify.TinkersVerify")
                        .getMethod("run", MinecraftServer.class, TestReport.class)
                        .invoke(null, server, r);
            }
            if (ModList.get().isLoaded("jsonthings")) {
                Class<?> jsonVerify = Class.forName("com.spearcore.integration.forge.verify.JsonVerify");
                if (examplePackPresent) {
                    jsonVerify.getMethod("run", MinecraftServer.class, TestReport.class)
                            .invoke(null, server, r);
                } else {
                    jsonVerify.getMethod("runNoPack", MinecraftServer.class, TestReport.class)
                            .invoke(null, server, r);
                }
            }
        } catch (Throwable t) {
            r.error("verify." + mode, unwrap(t));
        } finally {
            if (!deferReport) {
                r.write();
                // Give the dedicated server a few ticks to flush logs and player/level state.
                stopAtTick = server.getTickCount() + 5;
            }
        }
    }

    private static Throwable unwrap(Throwable t) {
        if (t instanceof java.lang.reflect.InvocationTargetException ite && ite.getCause() != null) {
            return ite.getCause();
        }
        return t;
    }

    private static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        MinecraftServer server = event.getServer();
        if (reloadMode) {
            try {
                if (reloadPhase == 0 && server.getTickCount() >= reloadPhaseStartTick + 5) {
                    reloadPhase = 1;
                    reloadPhaseStartTick = server.getTickCount();
                    TestReport r = report;
                    r.info("loaded.mods", ModList.get().getMods().stream().map(m -> m.getModId() + "@" + m.getVersion()).toList());
                    Class.forName("com.spearcore.integration.forge.verify.ReloadVerify")
                            .getMethod("beforeReload", MinecraftServer.class, TestReport.class)
                            .invoke(null, server, r);
                } else if (reloadPhase == 1 && server.getTickCount() >= reloadPhaseStartTick + 60) {
                    TestReport r = report;
                    Class.forName("com.spearcore.integration.forge.verify.ReloadVerify")
                            .getMethod("afterReload", MinecraftServer.class, TestReport.class)
                            .invoke(null, server, r);
                    r.write();
                    reloadMode = false;
                    stopAtTick = server.getTickCount() + 5;
                }
            } catch (Throwable t) {
                report.error("verify.reload", unwrap(t));
                report.write();
                reloadMode = false;
                stopAtTick = server.getTickCount() + 5;
            }
            return;
        }
        if (stopAtTick < 0) {
            return;
        }
        if (server.getTickCount() >= stopAtTick) {
            stopAtTick = -1;
            try {
                server.saveEverything(false, false, true);
            } catch (Throwable ignored) {
            }
            System.out.println("[SCI-VERIFY] stopping server");
            server.halt(false);
        }
    }
}
