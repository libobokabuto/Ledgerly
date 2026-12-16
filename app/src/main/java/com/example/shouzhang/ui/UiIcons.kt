package com.example.shouzhang.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.example.shouzhang.R

/**
 * App-wide linear icon set based on Tabler Icons (MIT), bundled as vector drawables.
 * Keeping every call site on this object avoids mixing Material filled / outlined icons
 * with the Tabler stroke style inside the same hierarchy.
 */
object UiIcons {
    val ArrowLeft: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_arrow_left)
    val ArrowBackUp: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_arrow_back_up)
    val ChevronLeft: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_chevron_left)
    val ChevronRight: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_chevron_right)
    val Plus: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_plus)
    val Close: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_x)
    val Search: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_search)
    val Trash: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_trash)
    val ArrowsExchange: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_arrows_exchange)
    val Adjustments: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_adjustments)
    val Home: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_home)
    val Calendar: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_calendar)
    val ChartBar: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_chart_bar)
    val Wallet: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_wallet)
    val Receipt: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_receipt)
    val Notebook: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_notebook)
    val Category: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_category)
    val Coins: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_coins)
    val Exchange: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_exchange)
    val Database: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_database)
    val BellRinging: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_bell_ringing)
    val Refresh: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_refresh)
    val DeviceMobileVibration: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_device_mobile_vibration)
    val EyeOff: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_eye_off)
    val Moon: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_moon)
    val Contrast: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_contrast)
    val InfoCircle: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_info_circle)
    val Folder: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_folder)
    val Lock: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_lock)
    val AlertTriangle: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_alert_triangle)
    val Coffee: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_coffee)
    val ToolsKitchen: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_tools_kitchen_2)
    val Bus: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_bus)
    val ShoppingBag: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_shopping_bag)
    val ReceiptRefund: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_receipt_refund)
    val TrendingUp: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_trending_up)
    val Dots: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_dots)
    val BuildingBank: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_building_bank)
    val CreditCard: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_credit_card)
    val CashBanknote: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_cash_banknote)
    val Gift: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_gift)
    val CloudDownload: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_cloud_download)
    val FileImport: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_file_import)
    val FileUpload: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_file_upload)
    val Inbox: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_inbox)
    val CircleCheck: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_circle_check)
}
