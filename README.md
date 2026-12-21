# 个人记账管理系统

一个使用 Java Swing 编写的个人记账桌面程序，适合作为入门课程设计。项目不依赖第三方库，账目保存在项目目录下的 `ledger-data.txt` 文件中。

## 功能

- 添加收入或支出记录
- 查看全部记录
- 按月份筛选记录并查看当月统计
- 查看总收入、总支出和结余
- 修改和删除记录
- 在总览中查看月度收支趋势和支出类别
- 自动保存账目，重启后继续使用

每条记录包含编号、日期、类型、类别、金额和备注。日期可直接回车使用当天日期，金额支持最多两位小数。

## 项目结构

- `src/Main.java` 启动桌面界面
- `src/FinanceFrame.java` 提供总览、流水表格、统计图和记录编辑界面
- `src/LedgerManager.java` 负责记录管理、统计和文件读写
- `src/LedgerEntry.java` 保存单条收支记录的数据

金额使用 `BigDecimal` 计算，避免浮点数带来的金额精度误差。账本文件按行保存，每行包含编号、日期、类型、类别、金额和备注，各字段之间使用制表符分隔。

## 运行

项目已配好本地 Temurin JDK 17，放在 `.tools/jdk`。它只供本项目使用，不会修改系统 PATH 或安装全局 Java。

在 PowerShell 中从项目目录执行，程序会编译代码并打开桌面窗口：

```powershell
powershell -ExecutionPolicy Bypass -File .\run.ps1
```

`run.ps1` 会先编译再启动桌面界面。也可以单独执行 `powershell -ExecutionPolicy Bypass -File .\build.ps1` 来编译。

如果想在当前 PowerShell 窗口中临时使用这个 JDK，可执行：

```powershell
. .\env.ps1
java -version
```

以上环境变量只影响当前 PowerShell 进程和它启动的程序。程序首次保存账目时会在项目目录创建 `ledger-data.txt`。
