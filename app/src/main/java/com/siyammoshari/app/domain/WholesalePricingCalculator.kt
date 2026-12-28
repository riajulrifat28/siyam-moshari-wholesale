package com.siyammoshari.app.domain

import kotlin.math.max

data class LinePricingInput(
    val productId: Long,
    val productName: String,
    val productSize: String,
    val quantity: Int,
    val piecePrice: Double,
    val wholesalePrice: Double,
    val minWholesaleQty: Int = 10,
    val buyQtyForFree: Int = 10,
    val freeQty: Int = 1
)

data class LinePricingResult(
    val productId: Long,
    val productName: String,
    val productSize: String,
    val quantity: Int,
    val freePieces: Int,
    val unitPriceUsed: Double,
    val regularUnitPrice: Double,
    val isWholesaleRate: Boolean,
    val regularLineTotal: Double,
    val lineTotal: Double,
    val wholesaleSavings: Double,
    val freePiecesValue: Double
) {
    val totalDeliveredPieces: Int
        get() = quantity + freePieces
}

data class OrderPricingSummary(
    val lines: List<LinePricingResult>,
    val subtotalBeforeDiscount: Double,
    val wholesaleDiscount: Double,
    val totalAmount: Double,
    val totalPaidPieces: Int,
    val totalFreePieces: Int
) {
    val totalDeliveredPieces: Int
        get() = totalPaidPieces + totalFreePieces

    val isEmpty: Boolean
        get() = lines.isEmpty() || totalPaidPieces <= 0
}

/**
 * Pure wholesale pricing calculator for Siyam Moshari House.
 *
 * Rules:
 * 1. When ordered quantity >= minWholesaleQty (default 10), wholesalePrice applies instead of piecePrice.
 * 2. Automatic bonus pieces: for every [buyQtyForFree] paid pieces, the buyer gets [freeQty] free pieces
 *    (e.g., buy 10 get 1 free, buy 20 get 2 free).
 */
object WholesalePricingCalculator {

    fun calculateLine(input: LinePricingInput): LinePricingResult {
        val safeQty = max(0, input.quantity)
        if (safeQty == 0) {
            return LinePricingResult(
                productId = input.productId,
                productName = input.productName,
                productSize = input.productSize,
                quantity = 0,
                freePieces = 0,
                unitPriceUsed = input.piecePrice,
                regularUnitPrice = input.piecePrice,
                isWholesaleRate = false,
                regularLineTotal = 0.0,
                lineTotal = 0.0,
                wholesaleSavings = 0.0,
                freePiecesValue = 0.0
            )
        }

        val isWholesale = input.minWholesaleQty > 0 && safeQty >= input.minWholesaleQty
        val unitPriceUsed = if (isWholesale) input.wholesalePrice else input.piecePrice
        val regularLineTotal = input.piecePrice * safeQty
        val lineTotal = unitPriceUsed * safeQty
        val wholesaleSavings = max(0.0, regularLineTotal - lineTotal)

        val freePieces = if (input.buyQtyForFree > 0 && input.freeQty > 0) {
            (safeQty / input.buyQtyForFree) * input.freeQty
        } else {
            0
        }
        val freePiecesValue = freePieces * unitPriceUsed

        return LinePricingResult(
            productId = input.productId,
            productName = input.productName,
            productSize = input.productSize,
            quantity = safeQty,
            freePieces = freePieces,
            unitPriceUsed = unitPriceUsed,
            regularUnitPrice = input.piecePrice,
            isWholesaleRate = isWholesale,
            regularLineTotal = regularLineTotal,
            lineTotal = lineTotal,
            wholesaleSavings = wholesaleSavings,
            freePiecesValue = freePiecesValue
        )
    }

    fun calculateOrder(inputs: List<LinePricingInput>): OrderPricingSummary {
        val activeLines = inputs
            .filter { it.quantity > 0 }
            .map { calculateLine(it) }

        val subtotalBeforeDiscount = activeLines.sumOf { it.regularLineTotal }
        val totalAmount = activeLines.sumOf { it.lineTotal }
        val wholesaleDiscount = activeLines.sumOf { it.wholesaleSavings }
        val totalPaidPieces = activeLines.sumOf { it.quantity }
        val totalFreePieces = activeLines.sumOf { it.freePieces }

        return OrderPricingSummary(
            lines = activeLines,
            subtotalBeforeDiscount = subtotalBeforeDiscount,
            wholesaleDiscount = wholesaleDiscount,
            totalAmount = totalAmount,
            totalPaidPieces = totalPaidPieces,
            totalFreePieces = totalFreePieces
        )
    }
}
