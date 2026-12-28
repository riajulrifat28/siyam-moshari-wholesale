package com.siyammoshari.app.data.db

import com.siyammoshari.app.data.entity.CustomerEntity
import com.siyammoshari.app.data.entity.OrderEntity
import com.siyammoshari.app.data.entity.OrderItemEntity
import com.siyammoshari.app.data.entity.ProductEntity

object SeedData {

    val initialProducts: List<ProductEntity> = listOf(
        ProductEntity(
            name = "কিং সাইজ প্যারাসুট মশারি",
            size = "কিং ৭x৭ ফুট",
            meshQuality = "প্রিমিয়াম প্যারাসুট নেট",
            color = "আকাশী",
            piecePrice = 550.0,
            wholesalePrice = 470.0,
            minWholesaleQty = 10,
            buyQtyForFree = 10,
            freeQty = 1
        ),
        ProductEntity(
            name = "কুইন সাইজ প্যারাসুট মশারি",
            size = "কুইন ৬x৭ ফুট",
            meshQuality = "প্রিমিয়াম প্যারাসুট নেট",
            color = "গোলাপি",
            piecePrice = 490.0,
            wholesalePrice = 420.0,
            minWholesaleQty = 10,
            buyQtyForFree = 10,
            freeQty = 1
        ),
        ProductEntity(
            name = "ডাবল চাইনিজ ফাইন নেট মশারি",
            size = "ডাবল ৫x৭ ফুট",
            meshQuality = "চাইনিজ ফাইন নেট",
            color = "সাদা",
            piecePrice = 440.0,
            wholesalePrice = 375.0,
            minWholesaleQty = 10,
            buyQtyForFree = 10,
            freeQty = 1
        ),
        ProductEntity(
            name = "কিং চাইনিজ ডাবল-ডোর মশারি",
            size = "কিং ৭x৭ ফুট",
            meshQuality = "চাইনিজ ফাইন নেট",
            color = "বেগুনি",
            piecePrice = 620.0,
            wholesalePrice = 530.0,
            minWholesaleQty = 10,
            buyQtyForFree = 10,
            freeQty = 1
        ),
        ProductEntity(
            name = "ডাবল কটন সুতি জাল মশারি",
            size = "ডাবল ৫x৭ ফুট",
            meshQuality = "কটন সুতি জাল",
            color = "সবুজ",
            piecePrice = 380.0,
            wholesalePrice = 320.0,
            minWholesaleQty = 10,
            buyQtyForFree = 10,
            freeQty = 1
        ),
        ProductEntity(
            name = "সিঙ্গেল কটন সুতি মশারি",
            size = "সিঙ্গেল ৪x৭ ফুট",
            meshQuality = "কটন সুতি জাল",
            color = "আকাশী",
            piecePrice = 300.0,
            wholesalePrice = 250.0,
            minWholesaleQty = 10,
            buyQtyForFree = 10,
            freeQty = 1
        ),
        ProductEntity(
            name = "ম্যাজিক ফোল্ডিং পপ-আপ মশারি (কিং)",
            size = "কিং ৭x৭ ফুট",
            meshQuality = "ম্যাজিক ফোল্ডিং নেট",
            color = "গোলাপি",
            piecePrice = 850.0,
            wholesalePrice = 740.0,
            minWholesaleQty = 10,
            buyQtyForFree = 10,
            freeQty = 1
        ),
        ProductEntity(
            name = "ম্যাজিক ফোল্ডিং পপ-আপ মশারি (কুইন)",
            size = "কুইন ৬x৭ ফুট",
            meshQuality = "ম্যাজিক ফোল্ডিং নেট",
            color = "সাদা",
            piecePrice = 760.0,
            wholesalePrice = 660.0,
            minWholesaleQty = 10,
            buyQtyForFree = 10,
            freeQty = 1
        )
    )

    val initialCustomers: List<CustomerEntity> = listOf(
        CustomerEntity(
            name = "হাজী আব্দুল করিম",
            phone = "01711-458920",
            area = "ভুলতা, রূপগঞ্জ",
            shopName = "করিম বেডিং হাউজ"
        ),
        CustomerEntity(
            name = "মোঃ রফিকুল ইসলাম",
            phone = "01819-332145",
            area = "গাউছিয়া, রূপগঞ্জ",
            shopName = "গাউছিয়া বস্ত্র বিতান"
        ),
        CustomerEntity(
            name = "মোঃ সোহেল রানা",
            phone = "01912-674310",
            area = "তারাবো, রূপগঞ্জ",
            shopName = "সোহেল এন্টারপ্রাইজ"
        ),
        CustomerEntity(
            name = "নজরুল ইসলাম ভূঁইয়া",
            phone = "01715-908234",
            area = "মুড়াপাড়া, রূপগঞ্জ",
            shopName = "ভূঁইয়া মশারি ও বেডিং"
        ),
        CustomerEntity(
            name = "মোঃ কামরুল হাসান",
            phone = "01675-219876",
            area = "কাঞ্চন, রূপগঞ্জ",
            shopName = "হাসান ভ্যারাইটিজ"
        )
    )

    val rupganjAreaSuggestions: List<String> = listOf(
        "রূপগঞ্জ",
        "ভুলতা, রূপগঞ্জ",
        "গাউছিয়া, রূপগঞ্জ",
        "তারাবো, রূপগঞ্জ",
        "মুড়াপাড়া, রূপগঞ্জ",
        "কাঞ্চন, রূপগঞ্জ"
    )

    val sizeSuggestions: List<String> = listOf(
        "কিং ৭x৭ ফুট",
        "কুইন ৬x৭ ফুট",
        "ডাবল ৫x৭ ফুট",
        "সিঙ্গেল ৪x৭ ফুট"
    )

    val meshQualitySuggestions: List<String> = listOf(
        "প্রিমিয়াম প্যারাসুট নেট",
        "চাইনিজ ফাইন নেট",
        "কটন সুতি জাল",
        "ম্যাজিক ফোল্ডিং নেট"
    )

    val colorSuggestions: List<String> = listOf(
        "আকাশী",
        "গোলাপি",
        "সাদা",
        "সবুজ",
        "বেগুনি"
    )

    fun sampleInitialOrder(nowMillis: Long): Pair<OrderEntity, List<OrderItemEntity>> {
        val oneDayAgo = nowMillis - 24L * 60L * 60L * 1000L
        val order = OrderEntity(
            customerId = 1L,
            customerName = "হাজী আব্দুল করিম",
            customerPhone = "01711-458920",
            customerArea = "ভুলতা, রূপগঞ্জ",
            orderDate = oneDayAgo,
            subtotal = 15400.0,
            wholesaleDiscount = 2200.0,
            totalFreePieces = 3,
            totalAmount = 13200.0,
            note = "ভুলতা বাজারে সকাল ১০টায় ডেলিভারি"
        )
        val items = listOf(
            OrderItemEntity(
                orderId = 0L,
                productId = 1L,
                productName = "কিং সাইজ প্যারাসুট মশারি",
                productSize = "কিং ৭x৭ ফুট",
                quantity = 20,
                freePieces = 2,
                unitPriceUsed = 470.0,
                isWholesaleRate = true,
                lineTotal = 9400.0
            ),
            OrderItemEntity(
                orderId = 0L,
                productId = 5L,
                productName = "ডাবল কটন সুতি জাল মশারি",
                productSize = "ডাবল ৫x৭ ফুট",
                quantity = 10,
                freePieces = 1,
                unitPriceUsed = 320.0,
                isWholesaleRate = true,
                lineTotal = 3200.0
            ),
            OrderItemEntity(
                orderId = 0L,
                productId = 6L,
                productName = "সিঙ্গেল কটন সুতি মশারি",
                productSize = "সিঙ্গেল ৪x৭ ফুট",
                quantity = 2,
                freePieces = 0,
                unitPriceUsed = 300.0,
                isWholesaleRate = false,
                lineTotal = 600.0
            )
        )
        return order to items
    }
}
