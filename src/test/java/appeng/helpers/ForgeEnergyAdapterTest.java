package appeng.helpers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import net.neoforged.neoforge.transfer.transaction.Transaction;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.config.PowerUnit;
import appeng.blockentity.powersink.IExternalPowerSink;

class ForgeEnergyAdapterTest {

    @Test
    void testCommitLeftoverDoesNotBlockFutureInserts() {
        var sink = new TestPowerSink(1000);
        var adapter = new ForgeEnergyAdapter(sink);

        // Insert when sink has full capacity, then fill sink before commit so onRootCommit gets leftover.
        try (var tx = Transaction.open(null)) {
            assertEquals(500, adapter.insert(500, tx));
            sink.storedFe = 800; // Only 200 FE of capacity left at commit time -> 300 FE leftover
            tx.commit();
        }
        assertEquals(1000, sink.storedFe);

        // Drain the sink and verify adapter still accepts FE (regression test for #9041).
        sink.storedFe = 0;
        try (var tx = Transaction.open(null)) {
            int inserted = adapter.insert(500, tx);
            assertEquals(500, inserted);
            if (inserted > 0) {
                tx.commit();
            }
        }
        assertEquals(500, sink.storedFe);
    }

    @Test
    void testTwoAdaptersSharingSameSinkInOneTransaction() {
        var sink = new TestPowerSink(640);
        var adapterA = new ForgeEnergyAdapter(sink);
        var adapterB = new ForgeEnergyAdapter(sink);

        try (var tx = Transaction.open(null)) {
            assertEquals(512, adapterA.insert(512, tx));
            assertEquals(512, adapterB.insert(512, tx));
            tx.commit();
        }
        assertEquals(640, sink.storedFe);

        // Replace with empty capacity: adapterB must not be permanently stuck.
        sink.storedFe = 0;
        try (var tx = Transaction.open(null)) {
            int inserted = adapterB.insert(512, tx);
            assertEquals(512, inserted);
            if (inserted > 0) {
                tx.commit();
            }
        }
        assertEquals(512, sink.storedFe);
    }

    @Test
    void testMultipleInsertsInSameTransactionRespectDemand() {
        var sink = new TestPowerSink(150);
        var adapter = new ForgeEnergyAdapter(sink);

        try (var tx = Transaction.open(null)) {
            assertEquals(100, adapter.insert(100, tx));
            assertEquals(50, adapter.insert(100, tx));
            assertEquals(0, adapter.insert(100, tx));
            tx.commit();
        }
        assertEquals(150, sink.storedFe);
    }

    @Test
    void testAbortedTransactionRevertsBuffer() {
        var sink = new TestPowerSink(500);
        var adapter = new ForgeEnergyAdapter(sink);

        try (var tx = Transaction.open(null)) {
            assertEquals(300, adapter.insert(300, tx));
            // Abort without committing
        }
        assertEquals(0, sink.storedFe);

        try (var tx = Transaction.open(null)) {
            assertEquals(500, adapter.insert(500, tx));
            tx.commit();
        }
        assertEquals(500, sink.storedFe);
    }

    private static final class TestPowerSink implements IExternalPowerSink {
        private final double maxFe;
        private double storedFe;

        private TestPowerSink(double maxFe) {
            this.maxFe = maxFe;
        }

        @Override
        public double injectExternalPower(PowerUnit externalUnit, double amount, Actionable mode) {
            double feAmount = externalUnit.convertTo(PowerUnit.FE, amount);
            double accepted = Math.min(feAmount, Math.max(0, maxFe - storedFe));
            if (mode == Actionable.MODULATE) {
                storedFe += accepted;
            }
            return PowerUnit.FE.convertTo(externalUnit, feAmount - accepted);
        }

        @Override
        public double getExternalPowerDemand(PowerUnit externalUnit, double maxPowerRequired) {
            double maxFeReq = externalUnit.convertTo(PowerUnit.FE, maxPowerRequired);
            double demand = Math.min(maxFeReq, Math.max(0, maxFe - storedFe));
            return PowerUnit.FE.convertTo(externalUnit, demand);
        }

        @Override
        public double injectAEPower(double amt, Actionable mode) {
            return amt;
        }

        @Override
        public double getAEMaxPower() {
            return PowerUnit.FE.convertTo(PowerUnit.AE, maxFe);
        }

        @Override
        public double getAECurrentPower() {
            return PowerUnit.FE.convertTo(PowerUnit.AE, storedFe);
        }

        @Override
        public boolean isAEPublicPowerStorage() {
            return false;
        }

        @Override
        public AccessRestriction getPowerFlow() {
            return AccessRestriction.READ_WRITE;
        }

        @Override
        public double extractAEPower(double amt, Actionable mode, PowerMultiplier multiplier) {
            return 0;
        }
    }
}
