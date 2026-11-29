package com.example.modul_5;

import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.assertEquals;

public class PaintCalculatorTest {
    private BigDecimal n(String value) { return new BigDecimal(value); }

    @Test
    public void roomExampleNeedsThreeCans() {
        BigDecimal wall = PaintCalculator.wallArea(n("4"), n("3"), n("3"));
        assertEquals(0, n("42").compareTo(wall));
        BigDecimal net = wall.subtract(n("6"));
        assertEquals(0, n("7.2").compareTo(PaintCalculator.liters(net, n("2"), n("10"))));
        assertEquals(n("3"), PaintCalculator.cans(net, n("2"), n("10"), n("2.5")));
    }

    @Test
    public void exactCanBoundaryDoesNotBuyExtraCan() {
        assertEquals(n("2"), PaintCalculator.cans(n("25"), n("2"), n("10"), n("2.5")));
        assertEquals(n("3"), PaintCalculator.cans(n("25.0001"), n("2"), n("10"), n("2.5")));
    }

    @Test
    public void smallPositiveQuantityStillNeedsOneCan() {
        assertEquals(n("1"), PaintCalculator.cans(n("0.00001"), n("1"), n("10"), n("5")));
    }
}
