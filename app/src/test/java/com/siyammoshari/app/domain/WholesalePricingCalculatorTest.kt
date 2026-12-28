package com.siyammoshari.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WholesalePricingCalculatorTest {

    private fun sampleInput(
        quantity: Int,
        minWholesaleQty: Int = 10,
        buyQtyForFree: Int = 10,
        freeQty: Int = 1
    ) = LinePricingInput(
        productId = 1L,
        productName = "কিং সাইজ প্যারাসুট মশারি",
        productSize = "কিং ৭x৭ ফুট",
        quantity = quantity,
        piecePrice = 550.0,
        wholesalePrice = 470.0,
        minWholesaleQty = minWholesaleQty,
        buyQtyForFree = buyQtyForFree,
        freeQty = freeQty
    )

    @Test
    fun belowWholesaleThresholdUsesPiecePriceAndZeroFreePieces() {
        val result = WholesalePricingCalculator.calculateLine(sampleInput(quantity = 9))

        assertFalse(result.isWholesaleRate)
        assertEquals(550.0, result.unitPriceUsed, 0.001)
        assertEquals(4950.0, result.lineTotal, 0.001)
        assertEquals(0.0, result.wholesaleSavings, 0.001)
        assertEquals(0, result.freePieces)
        assertEquals(9, result.totalDeliveredPieces)
    }

    @Test
    fun atWholesaleThresholdSwitchesToWholesalePriceAndGrantsOneFreePiece() {
        val result = WholesalePricingCalculator.calculateLine(sampleInput(quantity = 10))

        assertTrue(result.isWholesaleRate)
        assertEquals(470.0, result.unitPriceUsed, 0.001)
        assertEquals(5500.0, result.regularLineTotal, 0.001)
        assertEquals(4700.0, result.lineTotal, 0.001)
        assertEquals(800.0, result.wholesaleSavings, 0.001)
        assertEquals(1, result.freePieces)
        assertEquals(11, result.totalDeliveredPieces)
    }

    @Test
    fun buyTenGetOneFreeScalesAcrossMultiples() {
        assertEquals(1, WholesalePricingCalculator.calculateLine(sampleInput(19)).freePieces)
        assertEquals(2, WholesalePricingCalculator.calculateLine(sampleInput(20)).freePieces)
        assertEquals(3, WholesalePricingCalculator.calculateLine(sampleInput(35)).freePieces)
    }

    @Test
    fun zeroOrNegativeQuantityReturnsEmptyPricingResult() {
        val zero = WholesalePricingCalculator.calculateLine(sampleInput(0))
        val neg = WholesalePricingCalculator.calculateLine(sampleInput(-5))

        assertEquals(0, zero.quantity)
        assertEquals(0.0, zero.lineTotal, 0.001)
        assertEquals(0, neg.quantity)
        assertEquals(0.0, neg.lineTotal, 0.001)
    }

    @Test
    fun orderSummaryAggregatesRetailAndWholesaleLinesAccurately() {
        val line1 = sampleInput(quantity = 12) // wholesale: 12 * 470 = 5640, savings = 960, free = 1
        val line2 = LinePricingInput(
            productId = 2L,
            productName = "সিঙ্গেল সুতি মশারি",
            productSize = "সিঙ্গেল ৪x৭ ফুট",
            quantity = 5, // retail: 5 * 300 = 1500, savings = 0, free = 0
            piecePrice = 300.0,
            wholesalePrice = 250.0,
            minWholesaleQty = 10,
            buyQtyForFree = 10,
            freeQty = 1
        )
        val ignored = sampleInput(quantity = 0)

        val summary = WholesalePricingCalculator.calculateOrder(listOf(line1, line2, ignored))

        assertEquals(2, summary.lines.size)
        assertEquals(8100.0, summary.subtotalBeforeDiscount, 0.001)
        assertEquals(960.0, summary.wholesaleDiscount, 0.001)
        assertEquals(7140.0, summary.totalAmount, 0.001)
        assertEquals(17, summary.totalPaidPieces)
        assertEquals(1, summary.totalFreePieces)
        assertEquals(18, summary.totalDeliveredPieces)
    }
}
