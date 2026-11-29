package com.peijian.pda.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.peijian.pda.BuildConfig
import com.peijian.pda.R
import com.peijian.pda.ui.AppViewModel
import com.peijian.pda.ui.Screen

/**
 * 工作台式首页：
 *  1. 顶部状态卡（应用名/版本/在库/待传/rev；有待传时整卡告警色）
 *  2. 中部主操作 2×2 图标卡（扫码出库高亮）
 *  3. 底部固定工具条（数据同步 / 导出报表 / 设置）+ 版本尾行
 */
@Composable
fun HomeScreen(vm: AppViewModel, onNavigate: (Screen) -> Unit, onSettings: () -> Unit) {
    val stockBoxes by vm.stockBoxCount.collectAsStateWithLifecycle(initialValue = 0)
    val stockParts by vm.stockPartCount.collectAsStateWithLifecycle(initialValue = 0)
    val unsynced by vm.unsyncedShipments.collectAsStateWithLifecycle(initialValue = 0)
    val unsyncedChecks by vm.unsyncedChecks.collectAsStateWithLifecycle(initialValue = 0)
    val settings by vm.settings.collectAsStateWithLifecycle()
    val pending = unsynced + unsyncedChecks

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // 顶部状态卡
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (pending > 0) Color(0xFFC62828) else MaterialTheme.colorScheme.primary
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(Modifier.padding(14.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            stringResource(R.string.app_name),
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("v${BuildConfig.VERSION_NAME}", color = Color(0xFFD6E4FF), fontSize = 11.sp)
                    }
                    Text(
                        if (pending > 0) "待上传 $pending 条" else "已同步",
                        color = if (pending > 0) Color(0xFFFFD54F) else Color(0xFFBBDEFB),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    HeaderStat("在库", "$stockBoxes 箱")
                    HeaderStat("物料", "$stockParts 种")
                    HeaderStat("数据版本", "${settings.lastRev}")
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // 主操作 2×2
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HomeActionCard(
                    Icons.Filled.QrCodeScanner, "扫码出库", "整箱发出登记",
                    highlight = true, modifier = Modifier.weight(1f)
                ) { onNavigate(Screen.OUTBOUND) }
                HomeActionCard(
                    Icons.Filled.Checklist, "库存盘点", "扫箱核对在库",
                    modifier = Modifier.weight(1f)
                ) { onNavigate(Screen.STOCKTAKE) }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HomeActionCard(
                    Icons.Filled.Dashboard, "数据看板", "库存与同步概览",
                    modifier = Modifier.weight(1f)
                ) { onNavigate(Screen.DASHBOARD) }
                HomeActionCard(
                    Icons.Filled.History, "记录查询", "发货 / 盘点 / 箱",
                    modifier = Modifier.weight(1f)
                ) { onNavigate(Screen.RECORDS) }
            }
        }

        Spacer(Modifier.height(10.dp))

        // 底部固定工具条
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onNavigate(Screen.SYNC) },
                modifier = Modifier.weight(1f).height(52.dp)
            ) { Text("数据同步", fontSize = 13.sp) }
            OutlinedButton(
                onClick = { onNavigate(Screen.EXPORT) },
                modifier = Modifier.weight(1f).height(52.dp)
            ) { Text("导出报表", fontSize = 13.sp) }
            OutlinedButton(
                onClick = onSettings,
                modifier = Modifier.weight(1f).height(52.dp)
            ) { Text("设置", fontSize = 13.sp) }
        }

        Text(
            "@qudings 2026.11.26  v${BuildConfig.VERSION_NAME}",
            fontSize = 11.sp,
            color = Color(0xFF9E9E9E),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 6.dp, bottom = 2.dp)
        )
    }
}

@Composable
private fun HeaderStat(label: String, value: String) {
    Column {
        Text(value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color(0xFFBBDEFB), fontSize = 10.sp)
    }
}

@Composable
private fun HomeActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        val contentColor = if (highlight) Color.White else MaterialTheme.colorScheme.onSurface
        Column(Modifier.padding(12.dp)) {
            Icon(icon, contentDescription = title, tint = contentColor, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(8.dp))
            Text(title, color = contentColor, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(
                subtitle,
                color = if (highlight) Color(0xFFD6E4FF) else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }
    }
}
