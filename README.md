# WORD QUEST 单词大冒险

雅思词汇学习小游戏（Android）。内置 5,013 个雅思词汇（词库来源：[ECDICT](https://github.com/skywind3000/ECDICT)，MIT 协议），按词频分雅思基础 / 雅思核心 / 雅思进阶三档。

## 玩法

- 单词闪电战：中英互选中选出正确答案，限时答题、连击加分
- 听力辨词：听发音选单词
- 拼写工坊：点字母瓷砖拼出单词

一局 10 题、三颗爱心，结算有星级评分和错题复习。

## 结构

- `assets/index.html` — 游戏本体（单文件网页，词库数据在里面）
- `src/com/young/wordquest/MainActivity.java` — Android WebView 壳
- `AndroidManifest.xml` / `build.sh` — 打包配置与一键构建脚本

发音音频（每个词一个 mp3）体积较大，未随源码入库；APK 构建时放在 `assets/audio/` 下，游戏会优先播放内置音频，缺失时回退到在线词典音频和系统 TTS。

## 构建

需要 JDK 17 和 Android SDK（platform 34 / build-tools 34），然后运行 `./build.sh`。
