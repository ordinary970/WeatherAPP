# 晴雨天气（WeatherApp）

基于 Java + XML（View 体系）的 Android 天气应用，MVVM + Repository 分层，对接 Open-Meteo 免费接口（无需 API Key），支持多城市、24 小时逐时预报、7 天预报、离线缓存与动态天气背景。在 Android 16（API 36）真机上开发与验收。

> 数据来源 [Open-Meteo](https://open-meteo.com/)（CC BY 4.0）。

## 界面

| 首页（沉浸式动态背景） | 城市管理 | 离线回退 |
| :---: | :---: | :---: |
| ![首页](screenshots/home.png) | ![城市管理](screenshots/manage.png) | ![离线](screenshots/offline.png) |

## 功能

- **实时天气**：温度、体感、湿度、风速风向、气压、降水量，WMO 天气码 → 中文描述自建映射表
- **24 小时逐时预报**：横向列表 + 自定义 View 温度折线（Canvas 绘制，带最高/最低标注）
- **7 天预报**：每日天气现象与高低温，首行"今天"
- **多城市**：ViewPager2 左右滑切换，城市搜索（400ms 防抖 + 双查询合并 + 人口排序）、城市管理（切换 / 长按删除 / 最后一个不可删）
- **缓存策略**：Room 存接口原始 JSON，30 分钟新鲜度命中不发请求；网络失败回退过期缓存并在状态条标注"离线 · 更新于 hh:mm"
- **℃ / ℉ 全局切换**：SharedPreferences 持久化，切换不重新请求（版本号驱动重渲染）
- **动态背景**：按天气大类 + 昼夜切换 5 套渐变（晴日 / 晴夜 / 阴雨 / 雪 / 雾）
- **三态 UI**：加载 / 错误（可重试）/ 内容，下拉刷新（滚动中途不误触发）

## 技术栈

| 层 | 选型 |
| --- | --- |
| 语言 / UI | Java 17 + XML（AppCompat + Material 3，edge-to-edge 适配） |
| 架构 | MVVM：ViewModel + LiveData + Repository（单一数据源） |
| 网络 | OkHttp 4（超时 / 重试 / 状态码分流），JSON 手写 org.json 解析 |
| 存储 | Room 2（city / weather_cache 两表，外键级联，Migration 1→2） |
| 构建 | AGP 9.5.3 + Gradle 9.6，compileSdk 36 / targetSdk 36 / minSdk 24 |

## 架构

```mermaid
graph TD
    UI["Activity + Fragment + XML"] --> VM["ViewModel · LiveData UiState"]
    VM --> REPO["WeatherRepository（单一数据入口）"]
    REPO --> REMOTE["RemoteDataSource · OkHttp + 手写 JSON 解析"]
    REPO --> DB["Room · city / weather_cache"]
    REPO --> FRESH{"缓存 30 分钟内?"}
    FRESH -->|是| DB
    FRESH -->|否 / 下拉强制| REMOTE
    REMOTE -->|成功| DBW["覆盖写缓存"]
    REMOTE -->|失败| DBF["回退过期缓存 · 标注离线"]
```

缓存三段式（`WeatherRepository.loadWeather`）：

1. 非强制刷新且缓存新鲜（≤30 分钟）→ 直接命中，不发网络请求（`CACHE_FRESH`）
2. 否则请求网络，成功后覆盖写缓存并顺手清理 7 天前记录（`NETWORK`）
3. 网络失败但存在缓存 → 回退展示过期数据并标注"离线"（`STALE_OFFLINE`）；连缓存都没有才进入错误态

缓存存**原始 JSON 而非解析后的对象**：Schema 不随模型演进变化，且命中缓存与网络返回走同一条反序列化路径。

## 工程结构

```
com.wujiawei.weather
├── ui.main        MainActivity（ViewPager2 壳）/ CityWeatherFragment
│                  CityWeatherViewModel / UiState / TempLineChartView
│                  HourlyAdapter / DailyAdapter
├── ui.search      SearchActivity / SearchViewModel（400ms 防抖）
├── ui.manage      CityManageActivity
├── data.repository  WeatherRepository（缓存策略 / 搜索合并 / 归一化查重）
├── data.db        Room：AppDatabase / CityEntity / WeatherCacheEntity + DAO
├── data.remote    HttpUtil / WeatherApi / WeatherParser
├── model          City / CurrentWeather / HourlyItem / DailyItem / WeatherBundle
└── util           WmoCodeMapper / CachePolicy / TempFormat / CityMatcher
```

## 单元测试（20 个，JVM）

解析层（真实响应结构样本）、WMO 映射逐码段、URL 构造与中文编码、缓存新鲜度边界值（含系统时间回拨）、城市归一化查重（"长沙市/湖南" = "长沙/湖南省"）、℃/℉ 换算（含两刻度唯一交点 -40°）。

```bash
gradlew testDebugUnitTest
```

## 踩坑记录（全部真实踩到并修复）

1. **AGP 与 compileSdk 的兼容矩阵**：本机 AGP 9.5.3 只支持到 API 36.1，compileSdk 37 必须升 AGP 9.6 + Gradle 9.9.3——按官方兼容表回落到 compileSdk 36 闭环
2. **Manifest 类名不校验**：构建能过、运行时 `ActivityNotFoundException`；Manifest 与类迁移要同步改
3. **JVM 单测的 org.json 是空桩**：android.jar 里的 org.json 方法直接抛异常，须给 `testImplementation` 单独引入真实实现
4. **Windows 中文系统 javac 默认 GBK**：`compileOptions.encoding = "UTF-8"` 必须显式声明，否则中文常量进 APK 即乱码
5. **LiveData setValue 只允许主线程**：Repository 回调线程里 `setValue` 必崩，统一 `postValue`
6. **SwipeRefreshLayout 只检查直接子 View**：三态切换隔了一层 FrameLayout 导致"滚到一半也能拉出刷新"，用 `setOnChildScrollUpCallback` 委托给真正的 ScrollView
7. **GeoNames 数据源缺陷**：搜"长沙"不返回湖南省长沙市（只返回同名乡镇）——双查询合并（"长沙"+"长沙市"）按人口排序解决；HK 条目缺 country 字段按 ISO 代码补"中国香港"规范标注
8. **重复添加判定**：库里"长沙/湖南省"与接口"长沙市/湖南"是同一城市——归一化查重（去"省/市"后缀）

## 构建

环境：JDK 17+（Android Studio 自带 JBR 即可）、Android SDK Platform 36、Build Tools 36.0.0。

```bash
# debug
gradlew assembleDebug

# release（需先生成签名密钥，见 key.properties.template）
keytool -genkeypair -keystore weather-release.jks -alias weather -keyalg RSA -keysize 2048 -validity 10000
gradlew assembleRelease
```

产物：`app/build/outputs/apk/`。已在 Android 16（vivo）真机完成功能与离线场景验收。

## License

代码 MIT；天气数据 Open-Meteo，CC BY 4.0。

> AI生成
