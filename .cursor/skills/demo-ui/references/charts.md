# 图表样式与请求说明

图表用于**仪表盘/统计页**，与 CRUD 列表页分离。样式与主题来自 `ui/src/theme/echarts.ts` 与 `demo-chart-card`。

## 样式容器

```vue
<div class="demo-chart-card">
  <h3 class="demo-card__title">销售趋势分析</h3>
  <div ref="chartRef" class="demo-chart-card__chart" />
</div>
```

| 类名                            | 用途        |
|-------------------------------|-----------|
| `demo-chart-card`             | 白底圆角卡片    |
| `demo-chart-card__chart`      | 高度 350px  |
| `demo-chart-card__chart--bar` | 柱状图 300px |

## 主题函数（无业务接口时）

纯前端 mock 数据演示：

```ts
import * as echarts from 'echarts'
import { demoTrendChartOption, demoPieChartOption, demoBarSeries } from '@/theme/echarts'

const chart = echarts.init(chartRef.value!)
chart.setOption(demoTrendChartOption(['1月', '2月'], [12000, 13200]))
```

## 对接后端统计接口时

若 Controller 提供统计 API，在 `hk-api/{module}/dashboard.ts` 声明路径，例如：

| 场景 | HTTP | 路径示例                     |
|----|------|--------------------------|
| 趋势 | GET  | `/dashboard/sales/trend` |
| 占比 | GET  | `/dashboard/source/pie`  |

```ts
export function getSalesTrend(params?: { beginTime?: string; endTime?: string }) {
  return request<{ categories: string[]; values: number[] }>({
    url: '/dashboard/sales/trend',
    method: 'get',
    params,
  })
}
```

```ts
const { data } = await getSalesTrend()
chart.setOption(demoTrendChartOption(data.categories, data.values))
```

## 配色（禁止手写偏离设计稿）

| 用途   | 常量                                      |
|------|-----------------------------------------|
| 主线/柱 | `DEMO_CHART_COLORS.primary` → `#2787f5` |
| 饼图序列 | `DEMO_CHART_PALETTE`                    |

## resize

```ts
import { useChartResize } from '@/composables/useChartResize'

const chartRef = ref<HTMLElement | null>(null)
const { setChart } = useChartResize()
onMounted(async () => {
  const chart = echarts.init(chartRef.value!)
  setChart(chart)
  chart.setOption(demoPieChartOption([...]))
})
```
